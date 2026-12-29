package org.fax4j.util;

import org.fax4j.spi.FaxClientSpi;
import org.fax4j.test.TestUtil.EmptyFaxClientSpi;
import org.fax4j.util.ProcessExecutorHelper.ProcessOutput;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test Class
 *
 * @author Sagie Gur-Ari
 */
public class ProcessExecutorHelperTest {
    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void executeProcessTest() throws Exception {
        final String command = "echo";
        FaxClientSpi faxClientSpi = EmptyFaxClientSpi.createInitialized();
        ProcessOutput processOutput = ProcessExecutorHelper.executeProcess(faxClientSpi, command);
        Assertions.assertNotNull(processOutput);
        Assertions.assertEquals(0, processOutput.getExitCode());
        Assertions.assertNotNull(processOutput.getOutputText());
    }
}
