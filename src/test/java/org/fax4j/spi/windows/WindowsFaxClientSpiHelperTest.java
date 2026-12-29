package org.fax4j.spi.windows;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.Properties;
import java.util.stream.Stream;
import org.fax4j.FaxException;
import org.fax4j.FaxJob;
import org.fax4j.FaxJobStatus;
import org.fax4j.FaxMonitorEvent;
import org.fax4j.common.Logger;
import org.fax4j.spi.FaxJobImpl;
import org.fax4j.test.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class WindowsFaxClientSpiHelperTest {
    @Test
    public void nativeArchitectureSelectionTest() {
        for (String arch : new String[] { "amd64", "x86_64", " AMD64 " }) {
            Assertions.assertEquals("/org/fax4j/spi/windows/native/windows/x86_64/fax4j.dll",
                    WindowsFaxClientSpiHelper.getNativeLibraryResourceName(arch));
        }
        for (String arch : new String[] { "x86", "i386", "i486", "i586", "i686", " I686 " }) {
            Assertions.assertEquals("/org/fax4j/spi/windows/native/windows/x86/fax4j.dll",
                    WindowsFaxClientSpiHelper.getNativeLibraryResourceName(arch));
        }
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> WindowsFaxClientSpiHelper.getNativeLibraryResourceName("aarch64"));
        Assertions.assertTrue(exception.getMessage().contains("aarch64"));
        assertThrows(IllegalArgumentException.class, () -> WindowsFaxClientSpiHelper.getNativeLibraryResourceName(null));
        assertThrows(IllegalArgumentException.class, () -> WindowsFaxClientSpiHelper.getNativeLibraryResourceName(""));
        assertThrows(IllegalArgumentException.class, () -> WindowsFaxClientSpiHelper.getNativeLibraryResourceName("  "));
    }

    @Test
    public void nativePathOverridesBundledLibraryTest() {
        Logger logger = Mockito.mock(Logger.class);
        WindowsFaxClientSpiHelper.NativeLibraryAccess access = Mockito.mock(WindowsFaxClientSpiHelper.NativeLibraryAccess.class);
        Assertions.assertTrue(WindowsFaxClientSpiHelper.tryLoadNativeLibrary(logger, "Windows 11", "amd64", access));
        Mockito.verify(access).loadLibrary();
        Mockito.verifyNoMoreInteractions(access);
    }

    @Test
    public void bundledLibrarySelectedWhenNativePathFailsTest() {
        for (String arch : new String[] { "amd64", "x86_64", "x86", "i386", "i486", "i586", "i686" }) {
            Logger logger = Mockito.mock(Logger.class);
            WindowsFaxClientSpiHelper.NativeLibraryAccess access = Mockito.mock(WindowsFaxClientSpiHelper.NativeLibraryAccess.class);
            Mockito.doThrow(new UnsatisfiedLinkError("not found")).when(access).loadLibrary();
            String resource = WindowsFaxClientSpiHelper.getNativeLibraryResourceName(arch);
            Mockito.when(access.getResource(resource)).thenReturn(new ByteArrayInputStream(new byte[] { 1 }));
            Assertions.assertTrue(WindowsFaxClientSpiHelper.tryLoadNativeLibrary(logger, "Windows 11", arch, access));
            org.mockito.InOrder order = Mockito.inOrder(access);
            order.verify(access).loadLibrary();
            order.verify(access).getResource(resource);
            order.verify(access).load(Mockito.argThat(path -> new File(path).isAbsolute()));
            order.verifyNoMoreInteractions();
        }
    }

    private static void assertLoadError(Logger logger, String os, String arch, String resource, Throwable cause) {
        ArgumentCaptor<Object[]> messages = ArgumentCaptor.forClass(Object[].class);
        ArgumentCaptor<Throwable> causes = ArgumentCaptor.forClass(Throwable.class);
        Mockito.verify(logger).logError(messages.capture(), causes.capture());
        String message = java.util.Arrays.toString(messages.getValue());
        Assertions.assertTrue(message.contains(String.valueOf(os)));
        Assertions.assertTrue(message.contains(String.valueOf(arch)));
        Assertions.assertTrue(message.contains(resource));
        if (cause != null) {
            Assertions.assertSame(cause, causes.getValue());
        } else {
            Assertions.assertNotNull(causes.getValue().getMessage());
        }
    }

    @Test
    public void unsupportedPlatformLogsDiagnosticTest() {
        for (String[] platform : new String[][] { { "Windows 11", "unsupported-arch" }, { "Windows", "" },
                { "Windows", null }, { "Linux", "amd64" }, { null, "amd64" } }) {
            Logger logger = Mockito.mock(Logger.class);
            WindowsFaxClientSpiHelper.NativeLibraryAccess access = Mockito.mock(WindowsFaxClientSpiHelper.NativeLibraryAccess.class);
            Assertions.assertFalse(WindowsFaxClientSpiHelper.tryLoadNativeLibrary(logger, platform[0], platform[1], access));
            Mockito.verifyNoInteractions(access);
            assertLoadError(logger, platform[0], platform[1], "unavailable", null);
        }
    }

    @Test
    public void missingResourceLogsDiagnosticTest() {
        Logger logger = Mockito.mock(Logger.class);
        WindowsFaxClientSpiHelper.NativeLibraryAccess access = Mockito.mock(WindowsFaxClientSpiHelper.NativeLibraryAccess.class);
        Mockito.doThrow(new UnsatisfiedLinkError("external not found")).when(access).loadLibrary();
        Assertions.assertFalse(WindowsFaxClientSpiHelper.tryLoadNativeLibrary(logger, "Windows", "x86", access));
        assertLoadError(logger, "Windows", "x86", WindowsFaxClientSpiHelper.getNativeLibraryResourceName("x86"), null);
        Mockito.verify(access, Mockito.never()).load(Mockito.anyString());
    }

    @Test
    public void bundledLoadFailureLogsCauseTest() {
        Logger logger = Mockito.mock(Logger.class);
        WindowsFaxClientSpiHelper.NativeLibraryAccess access = Mockito.mock(WindowsFaxClientSpiHelper.NativeLibraryAccess.class);
        Mockito.doThrow(new UnsatisfiedLinkError("external not found")).when(access).loadLibrary();
        String resource = WindowsFaxClientSpiHelper.getNativeLibraryResourceName("amd64");
        Mockito.when(access.getResource(resource)).thenReturn(new ByteArrayInputStream(new byte[] { 1 }));
        UnsatisfiedLinkError cause = new UnsatisfiedLinkError("invalid DLL");
        Mockito.doThrow(cause).when(access).load(Mockito.anyString());
        Assertions.assertFalse(WindowsFaxClientSpiHelper.tryLoadNativeLibrary(logger, "Windows 11", "amd64", access));
        assertLoadError(logger, "Windows 11", "amd64", resource, cause);
    }

    @Test
    public void nativeExtractionUsesFreshFilesTest() throws Exception {
        Path root = Files.createTempDirectory(Paths.get("target"), "native-test-");
        try {
            byte[] x86 = "win32".getBytes(StandardCharsets.UTF_8);
            byte[] x64 = "win64".getBytes(StandardCharsets.UTF_8);
            File first = WindowsFaxClientSpiHelper.extractNativeLibrary(new ByteArrayInputStream(x86), root.toFile());
            File second = WindowsFaxClientSpiHelper.extractNativeLibrary(new ByteArrayInputStream(x64), root.toFile());
            Assertions.assertNotEquals(first, second);
            Assertions.assertArrayEquals(x86, Files.readAllBytes(first.toPath()));
            Assertions.assertArrayEquals(x64, Files.readAllBytes(second.toPath()));
            assertThrows(java.io.IOException.class,
                    () -> WindowsFaxClientSpiHelper.extractNativeLibrary(null, root.toFile()));
        } finally {
            deleteTree(root);
        }
    }

    @Test
    public void executableExtractionRequiresWin32DllAndUsesFreshDirectoryTest() throws Exception {
        Path root = Files.createTempDirectory(Paths.get("target"), "exe-test-");
        try {
            byte[] exe = "executable".getBytes(StandardCharsets.UTF_8);
            byte[] dll = "win32".getBytes(StandardCharsets.UTF_8);
            Assertions.assertNull(WindowsFaxClientSpiHelper.extractExecutable(
                    new ByteArrayInputStream(exe), null, root.toFile()));
            File first = WindowsFaxClientSpiHelper.extractExecutable(new ByteArrayInputStream(exe),
                    new ByteArrayInputStream(dll), root.toFile());
            File second = WindowsFaxClientSpiHelper.extractExecutable(new ByteArrayInputStream(exe),
                    new ByteArrayInputStream(dll), root.toFile());
            Assertions.assertNotEquals(first.getParentFile(), second.getParentFile());
            Assertions.assertArrayEquals(exe, Files.readAllBytes(first.toPath()));
            Assertions.assertArrayEquals(dll, Files.readAllBytes(new File(first.getParentFile(), "fax4j.dll").toPath()));
        } finally {
            deleteTree(root);
        }
    }

    private static void deleteTree(Path root) throws Exception {
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(path);
            }
        }
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getServerNameFromConfigurationEmptyValueTest() throws Exception {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.windows.server.name", "");
        WindowsFaxClientSpi faxClientSpi = (WindowsFaxClientSpi) TestUtil
                .createFaxClientSpi(WindowsFaxClientSpi.class.getName(), configuration);
        String output = WindowsFaxClientSpiHelper.getServerNameFromConfiguration(faxClientSpi);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getServerNameFromConfigurationNotEmptyValueTest() throws Exception {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.windows.server.name", "abc");
        WindowsFaxClientSpi faxClientSpi = (WindowsFaxClientSpi) TestUtil
                .createFaxClientSpi(WindowsFaxClientSpi.class.getName(), configuration);
        String output = WindowsFaxClientSpiHelper.getServerNameFromConfiguration(faxClientSpi);
        Assertions.assertNotNull(output);
        Assertions.assertEquals("abc", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void validateFaxJobIDIntValidTest() throws Exception {
        WindowsFaxClientSpiHelper.validateFaxJobID(1);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void validateFaxJobIDIntInvalidTest() throws Exception {
        assertThrows(FaxException.class, () ->
            WindowsFaxClientSpiHelper.validateFaxJobID(0));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void validateFaxJobIDStringValidTest() throws Exception {
        WindowsFaxClientSpiHelper.validateFaxJobID("123");
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void validateFaxJobIDStringInvalidZeroTest() throws Exception {
        assertThrows(FaxException.class, () ->
            WindowsFaxClientSpiHelper.validateFaxJobID("0"));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void validateFaxJobIDStringInvalidEmptyTest() throws Exception {
        assertThrows(FaxException.class, () ->
            WindowsFaxClientSpiHelper.validateFaxJobID(""));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void validateFaxJobIDStringInvalidNullStringTest() throws Exception {
        assertThrows(FaxException.class, () ->
            WindowsFaxClientSpiHelper.validateFaxJobID((String) null));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void validateFaxJobIDStringInvalidNonNumericTest() throws Exception {
        assertThrows(NumberFormatException.class, () ->
            WindowsFaxClientSpiHelper.validateFaxJobID("abc"));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void validateFaxJobIDStringInvalidNullFaxJobTest() throws Exception {
        assertThrows(FaxException.class, () ->
            WindowsFaxClientSpiHelper.validateFaxJobID((FaxJob) null));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void validateFaxJobIDIntValidFaxJobTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setID("123");
        WindowsFaxClientSpiHelper.validateFaxJobID(faxJob);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobIDValidTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setID("123");
        int faxJobID = WindowsFaxClientSpiHelper.getFaxJobID(faxJob);
        Assertions.assertEquals(123, faxJobID);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobIDInvalidTest() throws Exception {
        assertThrows(NumberFormatException.class, () -> {
            FaxJob faxJob = new FaxJobImpl();
            faxJob.setID("abc");
            WindowsFaxClientSpiHelper.getFaxJobID(faxJob);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringNullTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper.getFaxJobStatusFromWindowsFaxJobStatusString(null);
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.UNKNOWN, faxJobStatus);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringEmptyStringTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper.getFaxJobStatusFromWindowsFaxJobStatusString("");
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.UNKNOWN, faxJobStatus);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringUnknownValueTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper.getFaxJobStatusFromWindowsFaxJobStatusString("abcd");
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.UNKNOWN, faxJobStatus);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringWindowsPendingValueTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper
                .getFaxJobStatusFromWindowsFaxJobStatusString("JS_PENDING");
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.PENDING, faxJobStatus);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringWindowsPausedValueTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper.getFaxJobStatusFromWindowsFaxJobStatusString("JS_PAUSED");
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.PENDING, faxJobStatus);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringWindowsRetryingValueTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper
                .getFaxJobStatusFromWindowsFaxJobStatusString("JS_RETRYING");
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.PENDING, faxJobStatus);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringWindowsInProgressValueTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper
                .getFaxJobStatusFromWindowsFaxJobStatusString("JS_INPROGRESS");
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.IN_PROGRESS, faxJobStatus);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringWindowsFailedValueTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper.getFaxJobStatusFromWindowsFaxJobStatusString("JS_FAILED");
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.ERROR, faxJobStatus);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringWindowsNoLineValueTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper.getFaxJobStatusFromWindowsFaxJobStatusString("JS_NOLINE");
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.ERROR, faxJobStatus);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobStatusFromWindowsFaxJobStatusStringWindowsRetriesExceededValueTest() throws Exception {
        FaxJobStatus faxJobStatus = WindowsFaxClientSpiHelper
                .getFaxJobStatusFromWindowsFaxJobStatusString("JS_RETRIES_EXCEEDED");
        Assertions.assertNotNull(faxJobStatus);
        Assertions.assertSame(FaxJobStatus.ERROR, faxJobStatus);
    }

    @Test
    public void windowsQueueStatusCodesMapAndRemainAvailableOnMonitorEventTest() {
        Object[][] statuses = {
                { 0L, FaxJobStatus.PENDING, "JS_PENDING" },
                { 1L, FaxJobStatus.IN_PROGRESS, "JS_INPROGRESS" },
                { 2L, FaxJobStatus.PENDING, "JS_DELETING" },
                { 4L, FaxJobStatus.ERROR, "JS_FAILED" },
                { 8L, FaxJobStatus.PENDING, "JS_PAUSED" },
                { 16L, FaxJobStatus.ERROR, "JS_NOLINE" },
                { 32L, FaxJobStatus.PENDING, "JS_RETRYING" },
                { 64L, FaxJobStatus.ERROR, "JS_RETRIES_EXCEEDED" },
                { 65L, FaxJobStatus.UNKNOWN, "UNKNOWN" }
        };
        for (Object[] status : statuses) {
            long queueStatus = (Long) status[0];
            FaxJob job = new FaxJobImpl();
            FaxJobStatus mapped = WindowsFaxClientSpiHelper
                    .getFaxJobStatusFromWindowsFaxJobStatusResponse(queueStatus + "|536870920", job);
            Assertions.assertSame(status[1], mapped, "Queue status code " + queueStatus);
            Assertions.assertEquals(status[2],
                    job.getProperty(WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.QUEUE_STATUS_PROPERTY_KEY
                            .toString(), null));
            Assertions.assertEquals(String.format(java.util.Locale.ROOT, "0x%08X", queueStatus),
                    job.getProperty(WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.QUEUE_STATUS_CODE_PROPERTY_KEY
                            .toString(), null));
            Assertions.assertEquals("FPS_COMPLETED",
                    job.getProperty(WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.DEVICE_STATUS_PROPERTY_KEY
                            .toString(), null));
            Assertions.assertEquals("0x20000008",
                    job.getProperty(WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.DEVICE_STATUS_CODE_PROPERTY_KEY
                            .toString(), null));
            FaxMonitorEvent event = new FaxMonitorEvent(FaxMonitorEvent.FaxMonitorEventID.FAX_JOB_STATUS_CHANGE, job,
                    mapped);
            Assertions.assertEquals(String.format(java.util.Locale.ROOT, "0x%08X", queueStatus),
                    event.getFaxJob().getProperty(
                            WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.QUEUE_STATUS_CODE_PROPERTY_KEY
                                    .toString(), null));
        }
    }

    @Test
    public void windowsDeviceStatusNamesPreserveQueueLifecycleMappingTest() {
        Object[][] statuses = {
                { 0x20000001L, "FPS_DIALING" },
                { 0x20000002L, "FPS_SENDING" },
                { 0x20000004L, "FPS_RECEIVING" },
                { 0x20000008L, "FPS_COMPLETED" },
                { 0x20000010L, "FPS_HANDLED" },
                { 0x20000020L, "FPS_UNAVAILABLE" },
                { 0x20000040L, "FPS_BUSY" },
                { 0x20000080L, "FPS_NO_ANSWER" },
                { 0x20000100L, "FPS_BAD_ADDRESS" },
                { 0x20000200L, "FPS_NO_DIAL_TONE" },
                { 0x20000400L, "FPS_DISCONNECTED" },
                { 0x20000800L, "FPS_FATAL_ERROR" },
                { 0x20001000L, "FPS_NOT_FAX_CALL" },
                { 0x20002000L, "FPS_CALL_DELAYED" },
                { 0x20004000L, "FPS_CALL_BLACKLISTED" },
                { 0x20008000L, "FPS_INITIALIZING" },
                { 0x20010000L, "FPS_OFFLINE" },
                { 0x20020000L, "FPS_RINGING" },
                { 0x20100000L, "FPS_AVAILABLE" },
                { 0x20200000L, "FPS_ABORTING" },
                { 0x20400000L, "FPS_ROUTING" },
                { 0x20800000L, "FPS_ANSWERED" },
                { 0x12345678L, "UNKNOWN" }
        };
        for (Object[] status : statuses) {
            long deviceStatus = (Long) status[0];
            FaxJob job = new FaxJobImpl();
            FaxJobStatus mapped = WindowsFaxClientSpiHelper
                    .getFaxJobStatusFromWindowsFaxJobStatusResponse("0|" + deviceStatus, job);
            Assertions.assertSame(FaxJobStatus.PENDING, mapped, "Device status code " + deviceStatus);
            Assertions.assertEquals(status[1],
                    job.getProperty(WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.DEVICE_STATUS_PROPERTY_KEY
                            .toString(), null));
            Assertions.assertEquals(String.format(java.util.Locale.ROOT, "0x%08X", deviceStatus),
                    job.getProperty(WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.DEVICE_STATUS_CODE_PROPERTY_KEY
                            .toString(), null));
        }
    }

    @Test
    public void malformedWindowsNativeStatusResponseIsUnknownTest() {
        FaxJob job = new FaxJobImpl();
        Assertions.assertSame(FaxJobStatus.UNKNOWN,
                WindowsFaxClientSpiHelper.getFaxJobStatusFromWindowsFaxJobStatusResponse("not-a-code", job));
        Assertions.assertNull(job.getProperty(
                WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.QUEUE_STATUS_CODE_PROPERTY_KEY.toString(), null));
    }
}