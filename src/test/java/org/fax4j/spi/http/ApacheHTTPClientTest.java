package org.fax4j.spi.http;

import java.io.File;
import java.util.Properties;
import org.apache.commons.httpclient.Header;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpMethodBase;
import org.apache.commons.httpclient.methods.ByteArrayRequestEntity;
import org.apache.commons.httpclient.methods.GetMethod;
import org.apache.commons.httpclient.methods.PostMethod;
import org.apache.commons.httpclient.methods.PutMethod;
import org.apache.commons.httpclient.methods.RequestEntity;
import org.apache.commons.httpclient.methods.StringRequestEntity;
import org.apache.commons.httpclient.methods.multipart.MultipartRequestEntity;
import org.fax4j.FaxException;
import org.fax4j.spi.http.HTTPClient.HTTPMethod;
import org.fax4j.spi.http.HTTPRequest.ContentPart;
import org.fax4j.spi.http.HTTPRequest.ContentPartType;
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
public class ApacheHTTPClientTest {
    /** The client to test */
    private ApacheHTTPClient client;

    /**
     * Sets up the SPI instance.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.client = new ApacheHTTPClient();
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHttpClientTest() throws Exception {
        HttpClient output = this.client.createHttpClient();
        Assertions.assertNotNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMethodGetTest() throws Exception {
        HttpMethodBase output = this.client.createMethod("http://fax4j.org/", HTTPMethod.GET);
        Assertions.assertNotNull(output);
        Assertions.assertEquals(GetMethod.class, output.getClass());
        Assertions.assertEquals("http://fax4j.org/", output.getURI().toString());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMethodPostTest() throws Exception {
        HttpMethodBase output = this.client.createMethod("http://fax4j.org/", HTTPMethod.POST);
        Assertions.assertNotNull(output);
        Assertions.assertEquals(PostMethod.class, output.getClass());
        Assertions.assertEquals("http://fax4j.org/", output.getURI().toString());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMethodPutTest() throws Exception {
        HttpMethodBase output = this.client.createMethod("http://fax4j.org/", HTTPMethod.PUT);
        Assertions.assertNotNull(output);
        Assertions.assertEquals(PutMethod.class, output.getClass());
        Assertions.assertEquals("http://fax4j.org/", output.getURI().toString());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMethodNullMethodTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.client.createMethod("http://fax4j.org/", null));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMethodNullURLTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.client.createMethod(null, HTTPMethod.PUT));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMethodEmptyURLTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.client.createMethod(null, HTTPMethod.PUT));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHTTPResponseWithValuesTest() throws Exception {
        HTTPResponse output = this.client.createHTTPResponse(150, "TEST\n123");
        Assertions.assertNotNull(output);
        Assertions.assertEquals(150, output.getStatusCode());
        Assertions.assertEquals("TEST\n123", output.getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHTTPResponseNullResponseContentTest() throws Exception {
        HTTPResponse output = this.client.createHTTPResponse(150, null);
        Assertions.assertNotNull(output);
        Assertions.assertEquals(150, output.getStatusCode());
        Assertions.assertNull(output.getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendBaseURLAllDataTest() throws Exception {
        StringBuilder buffer = new StringBuilder("PREFIX--");
        CommonHTTPClientConfiguration configuration = new CommonHTTPClientConfiguration();
        configuration.setSSL(false);
        configuration.setHostName("testhost");
        configuration.setPort(456);
        this.client.appendBaseURL(buffer, "/path1/path2", configuration);
        String output = buffer.toString();
        Assertions.assertEquals("PREFIX--http://testhost:456/path1/path2", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendBaseURLPartialDataTest() throws Exception {
        StringBuilder buffer = new StringBuilder("PREFIX--");
        CommonHTTPClientConfiguration configuration = new CommonHTTPClientConfiguration();
        configuration.setSSL(true);
        configuration.setHostName("testhost");
        configuration.setPort(-1000);
        this.client.appendBaseURL(buffer, "path1/path2", configuration);
        String output = buffer.toString();
        Assertions.assertEquals("PREFIX--https://testhost/path1/path2", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendBaseURLEmptyResourceTest() throws Exception {
        StringBuilder buffer = new StringBuilder();
        CommonHTTPClientConfiguration configuration = new CommonHTTPClientConfiguration();
        configuration.setSSL(false);
        configuration.setHostName("testhost");
        configuration.setPort(0);
        this.client.appendBaseURL(buffer, "", configuration);
        String output = buffer.toString();
        Assertions.assertEquals("http://testhost", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendBaseURLNullResourceTest() throws Exception {
        StringBuilder buffer = new StringBuilder();
        CommonHTTPClientConfiguration configuration = new CommonHTTPClientConfiguration();
        configuration.setSSL(false);
        configuration.setHostName("testhost");
        configuration.setPort(0);
        this.client.appendBaseURL(buffer, null, configuration);
        String output = buffer.toString();
        Assertions.assertEquals("http://testhost", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendParametersEmptyDataTest() throws Exception {
        StringBuilder buffer = new StringBuilder("PREFIX");
        this.client.appendParameters(buffer, "");
        String output = buffer.toString();
        Assertions.assertEquals("PREFIX", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendParametersNullDataTest() throws Exception {
        StringBuilder buffer = new StringBuilder("PREFIX");
        this.client.appendParameters(buffer, null);
        String output = buffer.toString();
        Assertions.assertEquals("PREFIX", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendParametersOnlySeparatorTest() throws Exception {
        StringBuilder buffer = new StringBuilder("PREFIX/");
        this.client.appendParameters(buffer, "?");
        String output = buffer.toString();
        Assertions.assertEquals("PREFIX/", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendParametersFullDataTest() throws Exception {
        StringBuilder buffer = new StringBuilder("PREFIX/");
        this.client.appendParameters(buffer, "param1=value1&param2=value2");
        String output = buffer.toString();
        Assertions.assertEquals("PREFIX?param1=value1&param2=value2", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendParametersFullDataWithPrefixAndEncodingTest() throws Exception {
        StringBuilder buffer = new StringBuilder("PREFIX/");
        this.client.appendParameters(buffer, "?param1=value1&param2=value2 and value3");
        String output = buffer.toString();
        Assertions.assertEquals("PREFIX?param1=value1&param2=value2+and+value3", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void appendParametersWithPartialParamsTest() throws Exception {
        StringBuilder buffer = new StringBuilder("PREFIX/");
        this.client.appendParameters(buffer, "param1=value1&param2=value2&param3=&param4=value4");
        String output = buffer.toString();
        Assertions.assertEquals("PREFIX?param1=value1&param2=value2&param4=value4", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createURLValidTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        httpRequest.setResource("/path1/path2/");
        httpRequest.setParametersText("param1=value1 and valueABC&param2=value2&param3=&param4=value4");
        CommonHTTPClientConfiguration configuration = new CommonHTTPClientConfiguration();
        configuration.setSSL(false);
        configuration.setHostName("testhost");
        configuration.setPort(456);
        String output = this.client.createURL(httpRequest, configuration);
        Assertions.assertEquals("http://testhost:456/path1/path2?param1=value1+and+valueABC&param2=value2&param4=value4",
                output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void setupHTTPRequestHeaderPropertiesWithDataTest() throws Exception {
        Properties headerProperties = new Properties();
        headerProperties.setProperty("key1", "value1");
        headerProperties.setProperty("key2", "value2");
        headerProperties.setProperty("key3", "value3");
        HTTPRequest httpRequest = new HTTPRequest();
        httpRequest.setHeaderProperties(headerProperties);
        HttpMethodBase method = this.client.createMethod("http://fax4j.org", HTTPMethod.GET);
        this.client.setupHTTPRequestHeaderProperties(httpRequest, method);
        Header[] headers = method.getRequestHeaders();
        Assertions.assertEquals(3, headers.length);
        Assertions.assertEquals("value1", method.getRequestHeader("key1").getValue());
        Assertions.assertEquals("value2", method.getRequestHeader("key2").getValue());
        Assertions.assertEquals("value3", method.getRequestHeader("key3").getValue());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void setupHTTPRequestHeaderPropertiesNullDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        HttpMethodBase method = this.client.createMethod("http://fax4j.org", HTTPMethod.GET);
        this.client.setupHTTPRequestHeaderProperties(httpRequest, method);
        Header[] headers = method.getRequestHeaders();
        Assertions.assertEquals(0, headers.length);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createStringRequestContentWithDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        httpRequest.setContent("TEST_DATA");
        RequestEntity output = this.client.createStringRequestContent(httpRequest);
        Assertions.assertNotNull(output);
        Assertions.assertEquals(StringRequestEntity.class, output.getClass());
        Assertions.assertEquals("TEST_DATA", ((StringRequestEntity) output).getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createStringRequestContentNullDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        RequestEntity output = this.client.createStringRequestContent(httpRequest);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createBinaryRequestContentWithDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        byte[] data = IOHelper.convertStringToBinary("TEST_DATA", null);
        httpRequest.setContent(data);
        RequestEntity output = this.client.createBinaryRequestContent(httpRequest);
        Assertions.assertNotNull(output);
        Assertions.assertEquals(ByteArrayRequestEntity.class, output.getClass());
        Assertions.assertArrayEquals(data, ((ByteArrayRequestEntity) output).getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createBinaryRequestContentNullDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        httpRequest.setContent((byte[]) null);
        RequestEntity output = this.client.createBinaryRequestContent(httpRequest);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMultiPartRequestContentWithDataTest() throws Exception {
        String string = "FILE_DATA";
        File file = File.createTempFile("temp_", ".txt");
        file.deleteOnExit();
        byte[] input = string.getBytes(IOHelper.getDefaultEncoding());
        IOHelper.writeFile(input, file);

        HTTPRequest httpRequest = new HTTPRequest();
        ContentPart<?>[] parts = new ContentPart[5]; // make array bigger to simulate null parts
        parts[0] = new ContentPart<String>("string_part", "TEST_DATA", ContentPartType.STRING);
        parts[1] = new ContentPart<String>("string_part2", "TEST_DATA2", ContentPartType.STRING);
        parts[2] = new ContentPart<File>("file_part", file, ContentPartType.FILE);
        httpRequest.setContent(parts);
        HttpMethodBase method = this.client.createMethod("http://fax4j.org", HTTPMethod.POST);
        RequestEntity output = this.client.createMultiPartRequestContent(httpRequest, method);

        file.delete();

        Assertions.assertNotNull(output);
        Assertions.assertEquals(MultipartRequestEntity.class, output.getClass());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMultiPartRequestContentNullDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        httpRequest.setContent((ContentPart<?>[]) null);
        HttpMethodBase method = this.client.createMethod("http://fax4j.org", HTTPMethod.POST);
        RequestEntity output = this.client.createMultiPartRequestContent(httpRequest, method);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void setRequestContentStringDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        httpRequest.setContent("TEST_DATA");
        PostMethod method = (PostMethod) this.client.createMethod("http://fax4j.org", HTTPMethod.POST);
        this.client.setRequestContent(httpRequest, method);
        RequestEntity output = method.getRequestEntity();
        Assertions.assertNotNull(output);
        Assertions.assertEquals(StringRequestEntity.class, output.getClass());
        Assertions.assertEquals("TEST_DATA", ((StringRequestEntity) output).getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void setRequestContentBinaryDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        byte[] data = IOHelper.convertStringToBinary("TEST_DATA", null);
        httpRequest.setContent(data);
        PostMethod method = (PostMethod) this.client.createMethod("http://fax4j.org", HTTPMethod.POST);
        this.client.setRequestContent(httpRequest, method);
        RequestEntity output = method.getRequestEntity();
        Assertions.assertNotNull(output);
        Assertions.assertEquals(ByteArrayRequestEntity.class, output.getClass());
        Assertions.assertArrayEquals(data, ((ByteArrayRequestEntity) output).getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void setRequestContentMultiPartDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        ContentPart<?>[] parts = new ContentPart[3]; // make array bigger to simulate null parts
        parts[0] = new ContentPart<String>("string_part", "TEST_DATA", ContentPartType.STRING);
        httpRequest.setContent(parts);
        PostMethod method = (PostMethod) this.client.createMethod("http://fax4j.org", HTTPMethod.POST);
        this.client.setRequestContent(httpRequest, method);
        RequestEntity output = method.getRequestEntity();
        Assertions.assertNotNull(output);
        Assertions.assertEquals(MultipartRequestEntity.class, output.getClass());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void setRequestContentNullDataTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        PostMethod method = (PostMethod) this.client.createMethod("http://fax4j.org", HTTPMethod.POST);
        this.client.setRequestContent(httpRequest, method);
        RequestEntity output = method.getRequestEntity();
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void setRequestContentGetMethodTest() throws Exception {
        HTTPRequest httpRequest = new HTTPRequest();
        GetMethod method = (GetMethod) this.client.createMethod("http://fax4j.org", HTTPMethod.GET);
        this.client.setRequestContent(httpRequest, method);
    }
}