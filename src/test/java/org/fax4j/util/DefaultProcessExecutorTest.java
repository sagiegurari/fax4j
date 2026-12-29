package org.fax4j.util;

import java.util.List;
import org.fax4j.FaxException;
import org.fax4j.spi.FaxClientSpi;
import org.fax4j.test.TestUtil.EmptyFaxClientSpi;
import org.fax4j.util.ProcessExecutorHelper.ProcessOutput;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 *
 * @author Sagie Gur-Ari
 */
public class DefaultProcessExecutorTest {
    /** The process executer to test */
    private DefaultProcessExecutor processExecutor;

    /**
     * Sets up the test objects.
     *
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.processExecutor = new DefaultProcessExecutor();
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void executeProcessValidTest() throws Exception {
        final String command = "echo";
        FaxClientSpi faxClientSpi = EmptyFaxClientSpi.createInitialized();
        ProcessOutput processOutput = this.processExecutor.executeProcess(faxClientSpi, command);
        Assertions.assertNotNull(processOutput);
        Assertions.assertEquals(0, processOutput.getExitCode());
        Assertions.assertNotNull(processOutput.getOutputText());
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void executeProcessNullFaxClientSPITest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.processExecutor.executeProcess(null, "123"));
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void executeProcessNullCommandTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FaxClientSpi faxClientSpi = EmptyFaxClientSpi.createInitialized();
            this.processExecutor.executeProcess(faxClientSpi, null);
        });
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void executeProcessEmptyCommandTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FaxClientSpi faxClientSpi = EmptyFaxClientSpi.createInitialized();
            this.processExecutor.executeProcess(faxClientSpi, null);
        });
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void parseCommandTest() throws Exception {
        String command = "\"a b c\"   \"1 2 3\" A   B   C \"D\"  \" abc def  \"  ";
        List<String> commandList = this.processExecutor.parseCommand(null, command);
        Assertions.assertNotNull(commandList);
        Assertions.assertEquals("a b c", commandList.get(0));
        Assertions.assertEquals("1 2 3", commandList.get(1));
        Assertions.assertEquals("A", commandList.get(2));
        Assertions.assertEquals("B", commandList.get(3));
        Assertions.assertEquals("C", commandList.get(4));
        Assertions.assertEquals("D", commandList.get(5));
        Assertions.assertEquals(" abc def  ", commandList.get(6));
    }
}
