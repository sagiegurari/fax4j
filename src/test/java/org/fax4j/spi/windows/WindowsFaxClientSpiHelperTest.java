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
import org.fax4j.common.Logger;
import org.fax4j.spi.FaxJobImpl;
import org.fax4j.test.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Assumptions;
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
        for (String arch : new String[] { "amd64", "x86_64", "AMD64" }) {
            Assertions.assertEquals("/org/fax4j/spi/windows/native/windows/x86_64/fax4j.dll",
                    WindowsFaxClientSpiHelper.getNativeLibraryResourceName(arch));
        }
        for (String arch : new String[] { "x86", "i386", "i486", "i586", "i686" }) {
            Assertions.assertEquals("/org/fax4j/spi/windows/native/windows/x86/fax4j.dll",
                    WindowsFaxClientSpiHelper.getNativeLibraryResourceName(arch));
        }
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> WindowsFaxClientSpiHelper.getNativeLibraryResourceName("aarch64"));
        Assertions.assertTrue(exception.getMessage().contains("aarch64"));
        assertThrows(IllegalArgumentException.class, () -> WindowsFaxClientSpiHelper.getNativeLibraryResourceName(null));
    }

    @Test
    public void unsupportedArchitectureLogsDiagnosticAndTriesNativePathTest() {
        Assumptions.assumeFalse(WindowsFaxClientSpiHelper.isNativeLibraryLoaded());
        Logger logger = Mockito.mock(Logger.class);
        WindowsFaxClientSpiHelper.loadNativeLibrary(logger, "Test Windows", "unsupported-arch");

        ArgumentCaptor<Object[]> messages = ArgumentCaptor.forClass(Object[].class);
        ArgumentCaptor<Throwable> causes = ArgumentCaptor.forClass(Throwable.class);
        Mockito.verify(logger, Mockito.atLeastOnce()).logError(messages.capture(), causes.capture());
        String message = java.util.Arrays.toString(messages.getAllValues().get(0));
        Assertions.assertTrue(message.contains("Test Windows"));
        Assertions.assertTrue(message.contains("unsupported-arch"));
        Assertions.assertTrue(message.contains("unavailable"));
        Assertions.assertInstanceOf(IllegalArgumentException.class, causes.getAllValues().get(0));
        Assertions.assertTrue(Mockito.mockingDetails(logger).getInvocations().stream()
                .anyMatch(invocation -> java.util.Arrays.toString((Object[]) invocation.getArgument(0))
                        .contains("native path")));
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
}