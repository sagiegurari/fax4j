package org.fax4j.bridge.process;

import java.io.File;
import java.util.HashMap;
import org.fax4j.FaxException;
import org.fax4j.FaxJob;
import org.fax4j.FaxJob.FaxJobPriority;
import org.fax4j.bridge.FileInfo;
import org.fax4j.spi.FaxJobImpl;
import org.fax4j.util.IOHelper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class DefaultCommandLineArgumentsParserTest {
    /** The parser to test */
    private DefaultCommandLineArgumentsParser parser;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.parser = new DefaultCommandLineArgumentsParser();
        this.parser.initialize(new HashMap<String, String>());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromInputDataValidTest() throws Exception {
        File file = File.createTempFile("temp_", ".txt");
        file.deleteOnExit();
        IOHelper.writeTextFile("abc", file);

        FileInfo fileInfo = this.parser
                .getFileInfoFromInputData(new String[] { "-abc", "abc", "-file", file.getPath() });
        Assertions.assertNotNull(fileInfo);
        Assertions.assertTrue(fileInfo.getName().startsWith("temp_"));
        Assertions.assertTrue(fileInfo.getName().endsWith(".txt"));
        Assertions.assertEquals(file, fileInfo.getFile());

        file.delete();
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromInputDataOddInputTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.parser.getFileInfoFromInputData(new String[]{"-abc", "abc", "123"}));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void updateFaxJobFromInputDataValidTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        this.parser.updateFaxJobFromInputData(new String[] { "-priority", FaxJobPriority.LOW_PRIORITY.name(),
                "-target_address", "12345", "-target_name", "tname", "-sender_name", "sname", "-sender_fax_number",
                "sfax", "-sender_email", "smail", "-property:p1", "v1", "-property:p2", "v2", "-property:", "v3" },
                faxJob);
        Assertions.assertEquals(FaxJobPriority.LOW_PRIORITY, faxJob.getPriority());
        Assertions.assertEquals("12345", faxJob.getTargetAddress());
        Assertions.assertEquals("tname", faxJob.getTargetName());
        Assertions.assertEquals("sname", faxJob.getSenderName());
        Assertions.assertEquals("sfax", faxJob.getSenderFaxNumber());
        Assertions.assertEquals("smail", faxJob.getSenderEmail());
        Assertions.assertEquals("v1", faxJob.getProperty("p1", "bad"));
        Assertions.assertEquals("v2", faxJob.getProperty("p2", "bad"));
        Assertions.assertEquals("empty", faxJob.getProperty("", "empty"));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void updateFaxJobFromInputDataUnsupportedArgumentTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.parser.updateFaxJobFromInputData(new String[]{"-abc", "abc"}, new FaxJobImpl()));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void updateFaxJobFromInputDataOddInputTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.parser.updateFaxJobFromInputData(new String[]{"-target_address", "abc", "-sender_name"},
                    new FaxJobImpl()));
    }
}