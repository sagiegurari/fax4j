package org.fax4j.spi.windows;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.Locale;
import org.fax4j.FaxException;
import org.fax4j.FaxJob;
import org.fax4j.FaxJobStatus;
import org.fax4j.common.Logger;
import org.fax4j.spi.FaxClientSpi;
import org.fax4j.spi.windows.WindowsFaxClientSpi.FaxClientSpiConfigurationConstants;
import org.fax4j.util.IOHelper;
import org.fax4j.util.ProcessExecutorHelper.ProcessOutput;

/**
 * This is a helper class for the windows based SPIs.
 *
 * @author Sagie Gur-Ari
 * @version 1.02
 * @since 0.41.5
 */
public final class WindowsFaxClientSpiHelper {
    /** The loaded native library flag */
    private static boolean nativeLibraryLoaded = false;
    /** The extracted executable */
    private static File executableFile;
    /** The lock used to synchronize native calls */
    public static final Object NATIVE_LOCK = new Object();

    /**
     * This is the class constructor.
     */
    private WindowsFaxClientSpiHelper() {
        super();
    }

    /**
     * Extracts the executable and its Win32 DLL into a fresh directory.
     */
    public static void extractNativeResources() {
        synchronized (WindowsFaxClientSpiHelper.NATIVE_LOCK) {
            if (executableFile == null) {
                try {
                    executableFile = extractExecutable(
                            WindowsFaxClientSpiHelper.class.getResourceAsStream("fax4j.exe"),
                            WindowsFaxClientSpiHelper.class.getResourceAsStream(getNativeLibraryResourceName("x86")),
                            IOHelper.getFax4jInternalTemporaryDirectory());
                } catch (IOException exception) {
                    throw new FaxException("Unable to extract Windows executable resources.", exception);
                }
            }
        }
    }

    static File getExecutableFile() {
        synchronized (WindowsFaxClientSpiHelper.NATIVE_LOCK) {
            return executableFile;
        }
    }

    static String getNativeLibraryResourceName(String architecture) {
        String arch = architecture == null ? "" : architecture.trim().toLowerCase(Locale.ROOT);
        if ("amd64".equals(arch) || "x86_64".equals(arch)) {
            return "/org/fax4j/spi/windows/native/windows/x86_64/fax4j.dll";
        }
        if ("x86".equals(arch) || "i386".equals(arch) || "i486".equals(arch)
                || "i586".equals(arch) || "i686".equals(arch)) {
            return "/org/fax4j/spi/windows/native/windows/x86/fax4j.dll";
        }
        throw new IllegalArgumentException("Unsupported Windows JNI architecture: " + architecture);
    }

    static File extractNativeLibrary(InputStream resource, File directory) throws IOException {
        if (resource == null) {
            throw new IOException("Windows JNI library resource not found.");
        }
        try (InputStream input = resource) {
            File file = File.createTempFile("fax4j-jni-", ".dll", directory);
            file.deleteOnExit();
            Files.copy(input, file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            return file;
        }
    }

    static File extractExecutable(InputStream exeResource, InputStream dllResource, File directory) throws IOException {
        try (InputStream exe = exeResource; InputStream dll = dllResource) {
            if (exe == null || dll == null) {
                return null;
            }
            File target = Files.createTempDirectory(directory.toPath(), "fax4j-exe-").toFile();
            target.deleteOnExit();
            File exeFile = new File(target, "fax4j.exe");
            File dllFile = new File(target, "fax4j.dll");
            exeFile.deleteOnExit();
            dllFile.deleteOnExit();
            Files.copy(dll, dllFile.toPath());
            Files.copy(exe, exeFile.toPath());
            return exeFile;
        }
    }

    /**
     * Loads the native library if not loaded before.
     *
     * @param logger
     *            The logger
     */
    public static void loadNativeLibrary(Logger logger) {
        loadNativeLibrary(logger, System.getProperty("os.name"), System.getProperty("os.arch"));
    }

    static void loadNativeLibrary(Logger logger, String osName, String architecture) {
        synchronized (WindowsFaxClientSpiHelper.NATIVE_LOCK) {
            if (!WindowsFaxClientSpiHelper.nativeLibraryLoaded) {
                WindowsFaxClientSpiHelper.nativeLibraryLoaded = tryLoadNativeLibrary(logger, osName, architecture,
                        new NativeLibraryAccess() {
                            @Override
                            public void loadLibrary() {
                                System.loadLibrary("fax4j");
                            }

                            @Override
                            public InputStream getResource(String name) {
                                return WindowsFaxClientSpiHelper.class.getResourceAsStream(name);
                            }

                            @Override
                            public void load(String path) {
                                System.load(path);
                            }
                        });
            }
        }
    }

    interface NativeLibraryAccess {
        void loadLibrary();

        InputStream getResource(String name);

        void load(String path);
    }

    static boolean tryLoadNativeLibrary(Logger logger, String osName, String architecture, NativeLibraryAccess access) {
        String resource = null;
        try {
            if (osName == null || !osName.trim().toLowerCase(Locale.ROOT).startsWith("windows")) {
                throw new IllegalArgumentException("Unsupported operating system: " + osName);
            }
            resource = getNativeLibraryResourceName(architecture);
            try {
                access.loadLibrary();
                logger.logDebug(new Object[] { "Loaded native library from native path." }, null);
                return true;
            } catch (UnsatisfiedLinkError | SecurityException exception) {
                logger.logDebug(new Object[] { "Unable to load native library from native path." }, exception);
            }
            File dll = extractNativeLibrary(access.getResource(resource), IOHelper.getFax4jInternalTemporaryDirectory());
            access.load(dll.getAbsolutePath());
            logger.logDebug(new Object[] { "Loaded bundled native library." }, null);
            return true;
        } catch (IOException | IllegalArgumentException | UnsatisfiedLinkError | SecurityException exception) {
            logger.logError(new Object[] { "Error while loading native library. OS: ", osName,
                    ", os.arch: ", architecture, ", resource: ", resource == null ? "unavailable" : resource },
                    exception);
            return false;
        }
    }

    /**
     * This function returns true if the native library was loaded.
     *
     * @return True if the native library was loaded
     */
    public static boolean isNativeLibraryLoaded() {
        synchronized (WindowsFaxClientSpiHelper.NATIVE_LOCK) {
            return WindowsFaxClientSpiHelper.nativeLibraryLoaded;
        }
    }

    /**
     * This function returns the server name from the SPI configuration.
     *
     * @param faxClientSpi
     *            The fax client SPI
     * @return The server name
     */
    public static String getServerNameFromConfiguration(FaxClientSpi faxClientSpi) {
        // get logger
        Logger logger = faxClientSpi.getLogger();

        // get fax server name
        String faxServerName = faxClientSpi
                .getConfigurationValue(FaxClientSpiConfigurationConstants.FAX_SERVER_NAME_PROPERTY_KEY);
        logger.logDebug(new Object[] { "Fax server name: ", faxServerName }, null);

        return faxServerName;
    }

    /**
     * This function returns the fax job ID (if valid). If fax job ID is not valid, an error will be thrown.
     *
     * @param faxJob
     *            The fax job object
     * @return The fax job ID
     */
    public static int getFaxJobID(FaxJob faxJob) {
        if (faxJob == null) {
            throw new FaxException("Fax job not provided.");
        }

        // get fax job ID
        String faxJobID = faxJob.getID();
        WindowsFaxClientSpiHelper.validateFaxJobID(faxJobID);
        int faxJobIDInt = Integer.parseInt(faxJobID);

        return faxJobIDInt;
    }

    /**
     * This function validates the provided fax job ID (not checking fax server, only format). In case of an invalid ID,
     * an error will be thrown.
     *
     * @param faxJob
     *            The fax job holding the ID to validate
     */
    public static void validateFaxJobID(FaxJob faxJob) {
        WindowsFaxClientSpiHelper.getFaxJobID(faxJob);
    }

    /**
     * This function validates the provided fax job ID (not checking fax server, only format). In case of an invalid ID,
     * an error will be thrown.
     *
     * @param faxJobID
     *            The fax job ID to validate
     */
    public static void validateFaxJobID(String faxJobID) {
        if (faxJobID == null || faxJobID.length() == 0) {
            throw new FaxException("Fax job ID not provided.");
        }
        int faxJobIDInt = Integer.parseInt(faxJobID);
        WindowsFaxClientSpiHelper.validateFaxJobID(faxJobIDInt);
    }

    /**
     * This function validates the provided fax job ID (not checking fax server, only format). In case of an invalid ID,
     * an error will be thrown.
     *
     * @param faxJobID
     *            The fax job ID to validate
     */
    public static void validateFaxJobID(int faxJobID) {
        if (faxJobID == 0) {
            throw new FaxException("Invalid fax job ID provided: " + faxJobID);
        }
    }

    /**
     * This function returns the fax job status based on the windows fax job status string value.
     *
     * @param faxJobStatusStr
     *            The fax job status string value
     * @return The fax job status
     */
    public static FaxJobStatus getFaxJobStatusFromWindowsFaxJobStatusString(String faxJobStatusStr) {
        FaxJobStatus faxJobStatus = FaxJobStatus.UNKNOWN;
        if (faxJobStatusStr != null && faxJobStatusStr.length() > 0) {
            if (faxJobStatusStr.equalsIgnoreCase("JS_PENDING") || faxJobStatusStr.equalsIgnoreCase("JS_PAUSED")
                    || faxJobStatusStr.equalsIgnoreCase("JS_RETRYING")
                    || faxJobStatusStr.equalsIgnoreCase("JS_DELETING")) {
                faxJobStatus = FaxJobStatus.PENDING;
            } else if (faxJobStatusStr.equalsIgnoreCase("JS_INPROGRESS")) {
                faxJobStatus = FaxJobStatus.IN_PROGRESS;
            } else if (faxJobStatusStr.equalsIgnoreCase("JS_FAILED") || faxJobStatusStr.equalsIgnoreCase("JS_NOLINE")
                    || faxJobStatusStr.equalsIgnoreCase("JS_RETRIES_EXCEEDED")) {
                faxJobStatus = FaxJobStatus.ERROR;
            }
        }

        return faxJobStatus;
    }

    static FaxJobStatus getFaxJobStatusFromWindowsFaxJobStatusResponse(String response, FaxJob faxJob) {
        FaxJobStatus faxJobStatus = FaxJobStatus.UNKNOWN;
        if (response != null && faxJob != null) {
            String[] statusCodes = response.split("\\|", -1);
            if (statusCodes.length == 2) {
                try {
                    long queueStatus = Long.parseLong(statusCodes[0]);
                    long deviceStatus = Long.parseLong(statusCodes[1]);
                    faxJob.setProperty(WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.QUEUE_STATUS_PROPERTY_KEY
                            .toString(), getWindowsFaxQueueStatusName(queueStatus));
                    faxJob.setProperty(
                            WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.QUEUE_STATUS_CODE_PROPERTY_KEY
                                    .toString(), formatWindowsFaxStatusCode(queueStatus));
                    faxJob.setProperty(WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.DEVICE_STATUS_PROPERTY_KEY
                            .toString(), getWindowsFaxDeviceStatusName(deviceStatus));
                    faxJob.setProperty(
                            WindowsFaxClientSpi.FaxJobExtendedPropertyConstants.DEVICE_STATUS_CODE_PROPERTY_KEY
                                    .toString(), formatWindowsFaxStatusCode(deviceStatus));
                    faxJobStatus = getFaxJobStatusFromWindowsFaxJobQueueStatus(queueStatus);
                } catch (NumberFormatException exception) {
                    faxJobStatus = FaxJobStatus.UNKNOWN;
                }
            }
        }

        return faxJobStatus;
    }

    static FaxJobStatus getFaxJobStatusFromWindowsFaxJobQueueStatus(long queueStatus) {
        FaxJobStatus faxJobStatus = FaxJobStatus.UNKNOWN;
        if (queueStatus == 0 || queueStatus == 2 || queueStatus == 8 || queueStatus == 32) {
            faxJobStatus = FaxJobStatus.PENDING;
        } else if (queueStatus == 1) {
            faxJobStatus = FaxJobStatus.IN_PROGRESS;
        } else if (queueStatus == 4 || queueStatus == 16 || queueStatus == 64) {
            faxJobStatus = FaxJobStatus.ERROR;
        }

        return faxJobStatus;
    }

    private static String getWindowsFaxQueueStatusName(long queueStatus) {
        String status = "UNKNOWN";
        switch ((int) queueStatus) {
        case 0:
            status = "JS_PENDING";
            break;
        case 1:
            status = "JS_INPROGRESS";
            break;
        case 2:
            status = "JS_DELETING";
            break;
        case 4:
            status = "JS_FAILED";
            break;
        case 8:
            status = "JS_PAUSED";
            break;
        case 16:
            status = "JS_NOLINE";
            break;
        case 32:
            status = "JS_RETRYING";
            break;
        case 64:
            status = "JS_RETRIES_EXCEEDED";
            break;
        default:
            break;
        }

        return status;
    }

    private static String getWindowsFaxDeviceStatusName(long deviceStatus) {
        String status = "UNKNOWN";
        switch ((int) deviceStatus) {
        case 0x20000001:
            status = "FPS_DIALING";
            break;
        case 0x20000002:
            status = "FPS_SENDING";
            break;
        case 0x20000004:
            status = "FPS_RECEIVING";
            break;
        case 0x20000008:
            status = "FPS_COMPLETED";
            break;
        case 0x20000010:
            status = "FPS_HANDLED";
            break;
        case 0x20000020:
            status = "FPS_UNAVAILABLE";
            break;
        case 0x20000040:
            status = "FPS_BUSY";
            break;
        case 0x20000080:
            status = "FPS_NO_ANSWER";
            break;
        case 0x20000100:
            status = "FPS_BAD_ADDRESS";
            break;
        case 0x20000200:
            status = "FPS_NO_DIAL_TONE";
            break;
        case 0x20000400:
            status = "FPS_DISCONNECTED";
            break;
        case 0x20000800:
            status = "FPS_FATAL_ERROR";
            break;
        case 0x20001000:
            status = "FPS_NOT_FAX_CALL";
            break;
        case 0x20002000:
            status = "FPS_CALL_DELAYED";
            break;
        case 0x20004000:
            status = "FPS_CALL_BLACKLISTED";
            break;
        case 0x20008000:
            status = "FPS_INITIALIZING";
            break;
        case 0x20010000:
            status = "FPS_OFFLINE";
            break;
        case 0x20020000:
            status = "FPS_RINGING";
            break;
        case 0x20100000:
            status = "FPS_AVAILABLE";
            break;
        case 0x20200000:
            status = "FPS_ABORTING";
            break;
        case 0x20400000:
            status = "FPS_ROUTING";
            break;
        case 0x20800000:
            status = "FPS_ANSWERED";
            break;
        default:
            break;
        }

        return status;
    }

    private static String formatWindowsFaxStatusCode(long statusCode) {
        return String.format(Locale.ROOT, "0x%08X", statusCode);
    }

    /**
     * This function returns the relevant part from the process output.
     *
     * @param processOutput
     *            The process output
     * @param prefix
     *            The prefix to look for in the output
     * @return The relevant output part
     */
    public static String getOutputPart(ProcessOutput processOutput, String prefix) {
        // get output
        String output = processOutput.getOutputText();

        if (output != null) {
            // set flag
            boolean validOutput = false;

            int index = output.indexOf(prefix);
            if (index != -1) {
                // get index
                index = index + prefix.length();

                if (output.length() > index) {
                    // get output
                    output = output.substring(index);

                    output = output.trim();
                    index = output.indexOf("\n");
                    if (index != -1) {
                        output = output.substring(0, index);
                        output = output.trim();
                    }

                    if (output.length() > 0) {
                        // set flag
                        validOutput = true;
                    }
                }
            }

            if (!validOutput) {
                output = null;
            }
        }

        return output;
    }
}
