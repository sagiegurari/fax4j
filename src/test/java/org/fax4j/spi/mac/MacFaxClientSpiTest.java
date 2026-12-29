package org.fax4j.spi.mac;

import java.util.Properties;
import java.util.List;
import java.nio.file.Files;
import java.nio.file.Path;
import org.fax4j.FaxException;
import org.fax4j.FaxJob;
import org.fax4j.common.FaxActionType;
import org.fax4j.spi.FaxJobImpl;
import org.fax4j.spi.process.ExitCodeProcessOutputValidator;
import org.fax4j.spi.process.ProcessOutputValidator;
import org.fax4j.test.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 *
 * @author Sagie Gur-Ari
 */
public class MacFaxClientSpiTest {
    /** The fax client SPI */
    private MacFaxClientSpi faxClientSpi;
    /** The command string value */
    private String command;
    @TempDir
    Path temporaryDirectory;

    /**
     * Sets up the SPI instance.
     *
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.command = "echo";

        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.mac.submit.command", this.command);
        configuration.setProperty("org.fax4j.spi.mac.print.queue.parameter", "testp2");
        configuration.setProperty("org.fax4j.spi.mac.print.queue.name", "testp3");
        configuration.setProperty("org.fax4j.spi.mac.general.parameters", "testp4");
        configuration.setProperty("org.fax4j.spi.mac.phone.parameter", "testp5");
        configuration.setProperty("org.fax4j.spi.mac.fax.to.parameter", "testp6");
        this.faxClientSpi = (MacFaxClientSpi) TestUtil.createFaxClientSpi(MacFaxClientSpi.class.getName(),
                configuration);
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeImplMissingPrintQueueNameTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            Properties configuration = new Properties();
            configuration.setProperty("org.fax4j.spi.mac.submit.command", this.command);
            configuration.setProperty("org.fax4j.spi.mac.print.queue.parameter", "testp2");
            configuration.setProperty("org.fax4j.spi.mac.print.queue.name", "");
            configuration.setProperty("org.fax4j.spi.mac.general.parameters", "testp4");
            configuration.setProperty("org.fax4j.spi.mac.phone.parameter", "testp5");
            configuration.setProperty("org.fax4j.spi.mac.fax.to.parameter", "testp6");
            TestUtil.createFaxClientSpi(MacFaxClientSpi.class.getName(), configuration);
        });
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeImplDefaultValuesTest() throws Exception {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.mac.submit.command", "");
        configuration.setProperty("org.fax4j.spi.mac.print.queue.parameter", "");
        configuration.setProperty("org.fax4j.spi.mac.print.queue.name", "testp3");
        configuration.setProperty("org.fax4j.spi.mac.general.parameters", "");
        configuration.setProperty("org.fax4j.spi.mac.phone.parameter", "");
        configuration.setProperty("org.fax4j.spi.mac.fax.to.parameter", "");
        this.faxClientSpi = (MacFaxClientSpi) TestUtil.createFaxClientSpi(MacFaxClientSpi.class.getName(),
                configuration);
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setTargetAddress("123123123");
        faxJob.setTargetName("TARGET_NAME");
        faxJob.setFilePath("test_file");
        Path document = Files.writeString(this.temporaryDirectory.resolve("fax file.pdf"), "test");
        faxJob.setFilePath(document.toString());
        List<String> output = this.faxClientSpi.createSubmitFaxCommand(faxJob);
        Assertions.assertEquals(List.of("lp", "-d", "testp3", "-o", "phone=123123123", "--",
                document.toString()), output);
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMacProcessOutputValidatorTest() throws Exception {
        ProcessOutputValidator output = this.faxClientSpi.createMacProcessOutputValidator();
        Assertions.assertNotNull(output);
        Assertions.assertEquals(ExitCodeProcessOutputValidator.class, output.getClass());
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createSubmitFaxCommandTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setTargetAddress("123123123");
        faxJob.setTargetName("TARGET_NAME");
        faxJob.setFilePath("test_file");
        Path document = Files.writeString(this.temporaryDirectory.resolve("-fax file.pdf"), "test");
        faxJob.setFilePath(document.toString());
        List<String> output = this.faxClientSpi.createSubmitFaxCommand(faxJob);
        Assertions.assertEquals(List.of(this.command, "testp2", "testp3", "testp4", "testp5=123123123",
                "--", document.toString()), output);
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void submitFaxJobImplTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setSenderName("TEST");
        faxJob.setTargetName("TEST");
        faxJob.setTargetAddress("123");
        faxJob.setSenderEmail("TEST");
        faxJob.setSenderFaxNumber("111");
        faxJob.setFilePath(Files.writeString(this.temporaryDirectory.resolve("test.pdf"), "test").toString());
        MacFaxClientSpi spy = Mockito.spy(this.faxClientSpi);
        Mockito.doReturn(null).when(spy).executeProcess(Mockito.anyList(), Mockito.eq(FaxActionType.SUBMIT_FAX_JOB));
        spy.submitFaxJobImpl(faxJob);
        Mockito.verify(spy).executeProcess(List.of(this.command, "testp2", "testp3", "testp4", "testp5=123",
                "--", faxJob.getFilePath()), FaxActionType.SUBMIT_FAX_JOB);
    }

    @Test
    public void rejectsInvalidInputsTest() throws Exception {
        FaxJob job = new FaxJobImpl();
        job.setFilePath(Files.writeString(this.temporaryDirectory.resolve("test.pdf"), "test").toString());
        for (String phone : new String[] { "", "123 -o media=A4", "$(echo 123)", "++" }) {
            job.setTargetAddress(phone);
            assertThrows(FaxException.class, () -> this.faxClientSpi.createSubmitFaxCommand(job));
        }
        job.setTargetAddress("123");
        job.setFilePath(this.temporaryDirectory.resolve("missing.pdf").toString());
        assertThrows(FaxException.class, () -> this.faxClientSpi.createSubmitFaxCommand(job));
        job.setFilePath(this.temporaryDirectory.toString());
        assertThrows(FaxException.class, () -> this.faxClientSpi.createSubmitFaxCommand(job));
        assertThrows(FaxException.class, () -> this.faxClientSpi.createSubmitFaxCommand(null));
    }

    @Test
    public void rejectsOptionLikeQueueTest() throws Exception {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.mac.print.queue.name", "-invalid");
        MacFaxClientSpi spi = (MacFaxClientSpi) TestUtil.createFaxClientSpi(MacFaxClientSpi.class.getName(),
                configuration);
        FaxJob job = new FaxJobImpl();
        job.setTargetAddress("123");
        job.setFilePath(Files.writeString(this.temporaryDirectory.resolve("test.pdf"), "test").toString());
        assertThrows(FaxException.class, () -> spi.createSubmitFaxCommand(job));
    }

    @Test
    public void rejectsMultiArgumentParameterTest() {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.mac.print.queue.name", "fax");
        configuration.setProperty("org.fax4j.spi.mac.general.parameters", "-o -E");
        assertThrows(FaxException.class, () -> TestUtil.createFaxClientSpi(MacFaxClientSpi.class.getName(),
                configuration));
    }

    @Test
    public void processStartFailureTest() throws Exception {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.mac.submit.command",
                this.temporaryDirectory.resolve("missing-command").toString());
        configuration.setProperty("org.fax4j.spi.mac.print.queue.name", "fax");
        MacFaxClientSpi spi = (MacFaxClientSpi) TestUtil.createFaxClientSpi(MacFaxClientSpi.class.getName(),
                configuration);
        FaxJob job = new FaxJobImpl();
        job.setTargetAddress("123");
        job.setFilePath(Files.writeString(this.temporaryDirectory.resolve("test.pdf"), "test").toString());
        FaxException error = assertThrows(FaxException.class, () -> spi.submitFaxJobImpl(job));
        Assertions.assertTrue(error.getMessage().contains("Unable to start"));
    }

    @Test
    public void processExitStatusTest() {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        String java = Path.of(System.getProperty("java.home"), "bin", executable).toString();
        Assertions.assertEquals(0, this.faxClientSpi
                .executeProcess(List.of(java, "-version"), FaxActionType.SUBMIT_FAX_JOB).getExitCode());
        FaxException error = assertThrows(FaxException.class, () -> this.faxClientSpi.executeProcess(
                List.of(java, "-invalid-fax4j-option"), FaxActionType.SUBMIT_FAX_JOB));
        Assertions.assertTrue(error.getMessage().contains("exit code"));
    }
}
