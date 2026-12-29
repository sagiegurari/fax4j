package org.fax4j.bridge.http;

import java.util.HashMap;
import java.util.Map;
import org.fax4j.FaxException;
import org.fax4j.FaxJob;
import org.fax4j.FaxJob.FaxJobPriority;
import org.fax4j.bridge.FileInfo;
import org.fax4j.spi.FaxJobImpl;
import org.fax4j.spi.http.HTTPRequest;
import org.fax4j.spi.http.HTTPRequest.ContentPart;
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
public class SimpleHTTPRequestParserTest {
    /** The parser to test */
    private SimpleHTTPRequestParser parser;
    /** The HTTP request */
    private HTTPRequest httpRequest;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.parser = new SimpleHTTPRequestParser();
        this.parser.initialize(new HashMap<String, String>());
        this.httpRequest = new HTTPRequest();
        this.httpRequest.setParametersText("bad=bad&file=TEST_FILE&" + "priority=" + FaxJobPriority.LOW_PRIORITY.name()
                + "&target_address=TEST_TARGET_ADDRESS" + "&target_name=TEST_TARGET_NAME"
                + "&sender_name=TEST_SENDER_NAME" + "&sender_fax_number=TEST_SENDER_FAX_NUMBER"
                + "&sender_email=TEST_SENDER_EMAIL" + "&property:p1=v1" + "&property:p2=v2" + "&property:p3_novalue="
                + "&property:=nokey" + "&bad2=bad2&keynovalue=&=valuenokey");
        this.httpRequest.setContent("TEST123".getBytes(IOHelper.getDefaultEncoding()));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void convertParametersTextToMapValidTest() throws Exception {
        Map<String, String> properties = this.parser.convertParametersTextToMap(this.httpRequest);
        Assertions.assertNotNull(properties);
        Assertions.assertEquals("TEST_FILE", properties.get("file"));
        Assertions.assertEquals("LOW_PRIORITY", properties.get("priority"));
        Assertions.assertEquals("TEST_TARGET_ADDRESS", properties.get("target_address"));
        Assertions.assertEquals("TEST_TARGET_NAME", properties.get("target_name"));
        Assertions.assertEquals("TEST_SENDER_NAME", properties.get("sender_name"));
        Assertions.assertEquals("TEST_SENDER_FAX_NUMBER", properties.get("sender_fax_number"));
        Assertions.assertEquals("TEST_SENDER_EMAIL", properties.get("sender_email"));
        Assertions.assertEquals("v1", properties.get("property:p1"));
        Assertions.assertEquals("v2", properties.get("property:p2"));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void convertParametersTextToMapNullParametersTextTest() throws Exception {
        Map<String, String> properties = this.parser.convertParametersTextToMap(new HTTPRequest());
        Assertions.assertNotNull(properties);
        Assertions.assertEquals(0, properties.size());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromInputDataValidTest() throws Exception {
        FileInfo fileInfo = this.parser.getFileInfoFromInputData(this.httpRequest);
        Assertions.assertNotNull(fileInfo);
        Assertions.assertEquals("TEST_FILE", fileInfo.getName());
        Assertions.assertArrayEquals("TEST123".getBytes(IOHelper.getDefaultEncoding()), fileInfo.getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromInputDataNullFileNameTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            this.httpRequest.setParametersText("a=b");
            this.parser.getFileInfoFromInputData(this.httpRequest);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromInputDataEmptyFileNameTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            this.httpRequest.setParametersText("file=");
            this.parser.getFileInfoFromInputData(this.httpRequest);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromInputDataNullFileContentTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            this.httpRequest.setContent((byte[]) null);
            this.parser.getFileInfoFromInputData(this.httpRequest);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromInputDataEmptyFileContentTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            this.httpRequest.setContent(new byte[0]);
            this.parser.getFileInfoFromInputData(this.httpRequest);
        });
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
        this.parser.updateFaxJobFromInputData(this.httpRequest, faxJob);
        Assertions.assertEquals("LOW_PRIORITY", faxJob.getPriority().name());
        Assertions.assertEquals("TEST_TARGET_ADDRESS", faxJob.getTargetAddress());
        Assertions.assertEquals("TEST_TARGET_NAME", faxJob.getTargetName());
        Assertions.assertEquals("TEST_SENDER_NAME", faxJob.getSenderName());
        Assertions.assertEquals("TEST_SENDER_FAX_NUMBER", faxJob.getSenderFaxNumber());
        Assertions.assertEquals("TEST_SENDER_EMAIL", faxJob.getSenderEmail());
        Assertions.assertEquals("v1", faxJob.getProperty("p1", "bad"));
        Assertions.assertEquals("v2", faxJob.getProperty("p2", "bad"));
        Assertions.assertEquals("EMPTY", faxJob.getProperty("p3_novalue", "EMPTY"));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void updateFaxJobFromInputDataNoTargetAddressTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FaxJob faxJob = new FaxJobImpl();
            this.httpRequest.setParametersText(this.httpRequest.getParametersText().replace("target_address", "abc"));
            this.parser.updateFaxJobFromInputData(this.httpRequest, faxJob);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void updateFaxJobFromInputDataOnlyTargetAddressTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        this.httpRequest.setParametersText("target_address=TEST_TARGET_ADDRESS");
        this.parser.updateFaxJobFromInputData(this.httpRequest, faxJob);
        Assertions.assertNull(faxJob.getPriority());
        Assertions.assertEquals("TEST_TARGET_ADDRESS", faxJob.getTargetAddress());
        Assertions.assertNull(faxJob.getTargetName());
        Assertions.assertNull(faxJob.getSenderName());
        Assertions.assertNull(faxJob.getSenderFaxNumber());
        Assertions.assertNull(faxJob.getSenderEmail());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromRequestImplValidStringDataTest() throws Exception {
        Map<String, String> queryStringMap = new HashMap<String, String>();
        queryStringMap.put("file", "test_file");
        this.httpRequest.setContent("TEXT_VALUE");
        FileInfo output = this.parser.getFileInfoFromRequestImpl(this.httpRequest, queryStringMap);
        Assertions.assertNotNull(output);
        Assertions.assertArrayEquals("TEXT_VALUE".getBytes(), output.getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromRequestImplValidBinaryDataTest() throws Exception {
        Map<String, String> queryStringMap = new HashMap<String, String>();
        queryStringMap.put("file", "test_file");
        this.httpRequest.setContent("TEXT_VALUE".getBytes());
        FileInfo output = this.parser.getFileInfoFromRequestImpl(this.httpRequest, queryStringMap);
        Assertions.assertNotNull(output);
        Assertions.assertArrayEquals("TEXT_VALUE".getBytes(), output.getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoFromRequestImplUnsupportedTypeTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            Map<String, String> queryStringMap = new HashMap<String, String>();
            queryStringMap.put("file", "test_file");
            this.httpRequest.setContent(new ContentPart<?>[0]);
            this.parser.getFileInfoFromRequestImpl(this.httpRequest, queryStringMap);
        });
    }
}