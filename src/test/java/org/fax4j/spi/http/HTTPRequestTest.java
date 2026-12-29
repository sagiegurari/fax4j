package org.fax4j.spi.http;

import java.util.Properties;
import org.fax4j.FaxException;
import org.fax4j.spi.http.HTTPRequest.ContentPart;
import org.fax4j.spi.http.HTTPRequest.ContentType;
import org.fax4j.util.IOHelper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class HTTPRequestTest {
    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getResourceWithDataTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setResource("abc");
        String output = request.getResource();
        Assertions.assertEquals("abc", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getResourceNullDataTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setResource(null);
        String output = request.getResource();
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getParametersTextWithDataTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setParametersText("abc");
        String output = request.getParametersText();
        Assertions.assertEquals("abc", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getParametersTextNullDataTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setParametersText(null);
        String output = request.getParametersText();
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getHeaderPropertiesWithDataTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        Properties properties = new Properties();
        properties.setProperty("key", "value");
        request.setHeaderProperties(properties);
        Properties output = request.getHeaderProperties();
        Assertions.assertEquals(properties.size(), output.size());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getHeaderPropertiesNullDataTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setHeaderProperties(null);
        Properties output = request.getHeaderProperties();
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentTypeInitTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        ContentType output = request.getContentType();
        Assertions.assertEquals(ContentType.STRING, output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentTypeBinaryDataTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setContent(new byte[0]);
        ContentType output = request.getContentType();
        Assertions.assertEquals(ContentType.BINARY, output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentTypeStringDataTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setContent("");
        ContentType output = request.getContentType();
        Assertions.assertEquals(ContentType.STRING, output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentTypeMultiPartDataTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setContent(new ContentPart<?>[0]);
        ContentType output = request.getContentType();
        Assertions.assertEquals(ContentType.MULTI_PART, output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentBinaryDataValidTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setContent("123".getBytes(IOHelper.getDefaultEncoding()));
        byte[] output = request.getContentAsBinary();
        Assertions.assertArrayEquals("123".getBytes(IOHelper.getDefaultEncoding()), output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentBinaryDataNullTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setContent((byte[]) null);
        byte[] output = request.getContentAsBinary();
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentBinaryDataViaStringTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            HTTPRequest request = new HTTPRequest();
            request.setContent((byte[]) null);
            request.getContentAsString();
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentBinaryDataViaPartsTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            HTTPRequest request = new HTTPRequest();
            request.setContent((byte[]) null);
            request.getContentAsParts();
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentStringDataValidTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setContent("123");
        String output = request.getContentAsString();
        Assertions.assertEquals("123", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentStringDataNullTest() throws Exception {
        HTTPRequest request = new HTTPRequest();
        request.setContent((String) null);
        String output = request.getContentAsString();
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentStringDataViaBinaryTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            HTTPRequest request = new HTTPRequest();
            request.setContent((String) null);
            request.getContentAsBinary();
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentStringDataViaPartsTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            HTTPRequest request = new HTTPRequest();
            request.setContent((String) null);
            request.getContentAsParts();
        });
    }
}