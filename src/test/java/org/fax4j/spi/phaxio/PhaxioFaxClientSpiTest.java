package org.fax4j.spi.phaxio;

import java.io.File;
import java.util.Properties;
import org.fax4j.FaxException;
import org.fax4j.FaxJob;
import org.fax4j.FaxJobStatus;
import org.fax4j.common.FaxActionType;
import org.fax4j.spi.FaxJobImpl;
import org.fax4j.spi.http.AbstractMappingHTTPResponseHandler;
import org.fax4j.spi.http.FaxJob2HTTPRequestConverter;
import org.fax4j.spi.http.HTTPClientConfiguration;
import org.fax4j.spi.http.HTTPClient.HTTPMethod;
import org.fax4j.spi.http.HTTPRequest.ContentPart;
import org.fax4j.spi.http.HTTPFaxClientSpi;
import org.fax4j.spi.http.HTTPRequest;
import org.fax4j.spi.http.HTTPResponseHandler;
import org.fax4j.spi.http.JSONHTTPResponseHandler;
import org.fax4j.spi.http.MultiPartFaxJob2HTTPRequestConverter;
import org.fax4j.test.TestUtil;
import org.fax4j.util.ReflectionHelper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class PhaxioFaxClientSpiTest {
    /** The fax client SPI */
    private PhaxioFaxClientSpi faxClientSpi;
    /** The converter */
    private MultiPartFaxJob2HTTPRequestConverter converter;

    /**
     * Sets up the SPI instance.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.phaxio.api.key", "testkey");
        configuration.setProperty("org.fax4j.spi.phaxio.api.secret", "testsecret");
        this.faxClientSpi = (PhaxioFaxClientSpi) TestUtil.createFaxClientSpi(PhaxioFaxClientSpi.class.getName(),
                configuration);
        this.converter = (MultiPartFaxJob2HTTPRequestConverter) ReflectionHelper
                .getField(HTTPFaxClientSpi.class, "faxJob2HTTPRequestConverter").get(this.faxClientSpi);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeImplMissingAPIKeyTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            Properties configuration = new Properties();
            configuration.setProperty("org.fax4j.spi.phaxio.api.key", "testkey");
            TestUtil.createFaxClientSpi(PhaxioFaxClientSpi.class.getName(), configuration);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeImplMissingAPISecretTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            Properties configuration = new Properties();
            configuration.setProperty("org.fax4j.spi.phaxio.api.secret", "testsecret");
            TestUtil.createFaxClientSpi(PhaxioFaxClientSpi.class.getName(), configuration);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHTTPClientConfigurationTest() throws Exception {
        HTTPClientConfiguration output = this.faxClientSpi.createHTTPClientConfiguration();
        Assertions.assertEquals("api.phaxio.com", output.getHostName());
        Assertions.assertTrue(output.isSSL());
        Assertions.assertEquals(HTTPMethod.POST, output.getMethod(FaxActionType.SUBMIT_FAX_JOB));
        Assertions.assertEquals(HTTPMethod.POST, output.getMethod(FaxActionType.CANCEL_FAX_JOB));
        Assertions.assertEquals(HTTPMethod.POST, output.getMethod(FaxActionType.GET_FAX_JOB_STATUS));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createFaxJob2HTTPRequestConverterTest() throws Exception {
        FaxJob2HTTPRequestConverter output = (FaxJob2HTTPRequestConverter) ReflectionHelper.invokeMethod(
                HTTPFaxClientSpi.class, this.faxClientSpi, "createFaxJob2HTTPRequestConverter", null, null);
        Assertions.assertEquals(MultiPartFaxJob2HTTPRequestConverter.class, output.getClass());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHTTPResponseHandlerTest() throws Exception {
        HTTPResponseHandler output = (HTTPResponseHandler) ReflectionHelper.invokeMethod(HTTPFaxClientSpi.class,
                this.faxClientSpi, "createHTTPResponseHandler", null, null);
        Assertions.assertEquals(JSONHTTPResponseHandler.class, output.getClass());
        Assertions.assertEquals("faxId",
                ReflectionHelper.invokeMethod(AbstractMappingHTTPResponseHandler.class, output, "getPathToResponseData",
                        new Class<?>[] { FaxActionType.class }, new Object[] { FaxActionType.SUBMIT_FAX_JOB }));
        Assertions.assertEquals("success",
                ReflectionHelper.getField(AbstractMappingHTTPResponseHandler.class, "errorDetectionPath").get(output));
        Assertions.assertEquals("false",
                ReflectionHelper.getField(AbstractMappingHTTPResponseHandler.class, "errorDetectionValue").get(output));
        Assertions.assertEquals("message",
                ReflectionHelper.getField(AbstractMappingHTTPResponseHandler.class, "errorMessagePath").get(output));
        Assertions.assertEquals("data;status",
                ReflectionHelper.invokeMethod(AbstractMappingHTTPResponseHandler.class, output, "getPathToResponseData",
                        new Class<?>[] { FaxActionType.class }, new Object[] { FaxActionType.GET_FAX_JOB_STATUS }));
        Assertions.assertEquals(FaxJobStatus.PENDING,
                ReflectionHelper.invokeMethod(AbstractMappingHTTPResponseHandler.class, output,
                        "getFaxJobStatusFromStatusString", new Class<?>[] { String.class }, new Object[] { "queued" }));
        Assertions.assertEquals(FaxJobStatus.PENDING,
                ReflectionHelper.invokeMethod(AbstractMappingHTTPResponseHandler.class, output,
                        "getFaxJobStatusFromStatusString", new Class<?>[] { String.class },
                        new Object[] { "pendingbatch" }));
        Assertions.assertEquals(FaxJobStatus.IN_PROGRESS,
                ReflectionHelper.invokeMethod(AbstractMappingHTTPResponseHandler.class, output,
                        "getFaxJobStatusFromStatusString", new Class<?>[] { String.class },
                        new Object[] { "inprogress" }));
        Assertions.assertEquals(FaxJobStatus.ERROR, ReflectionHelper.invokeMethod(AbstractMappingHTTPResponseHandler.class,
                output, "getFaxJobStatusFromStatusString", new Class<?>[] { String.class }, new Object[] { "failure" }));
        Assertions.assertEquals(FaxJobStatus.ERROR,
                ReflectionHelper.invokeMethod(AbstractMappingHTTPResponseHandler.class, output,
                        "getFaxJobStatusFromStatusString", new Class<?>[] { String.class },
                        new Object[] { "partialsuccess" }));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void suspendFaxJobImplTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FaxJob faxJob = new FaxJobImpl();
            faxJob.setID("123");
            this.faxClientSpi.suspendFaxJobImpl(faxJob);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void resumeFaxJobImplTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FaxJob faxJob = new FaxJobImpl();
            faxJob.setID("123");
            this.faxClientSpi.resumeFaxJobImpl(faxJob);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeImplConfiguredValuesTest() throws Exception {
        Assertions.assertEquals("filename",
                ReflectionHelper.getField(MultiPartFaxJob2HTTPRequestConverter.class, "submitFileContentParameter")
                        .get(this.converter));
        Assertions.assertEquals("to",
                ReflectionHelper.getField(MultiPartFaxJob2HTTPRequestConverter.class, "submitTargetAddressParameter")
                        .get(this.converter));
        Assertions.assertEquals("caller_id",
                ReflectionHelper.getField(MultiPartFaxJob2HTTPRequestConverter.class, "submitSenderFaxNumberParameter")
                        .get(this.converter));
        Assertions.assertEquals("id", ReflectionHelper
                .getField(MultiPartFaxJob2HTTPRequestConverter.class, "cancelFaxJobIDParameter").get(this.converter));
        Assertions.assertEquals("id",
                ReflectionHelper.getField(MultiPartFaxJob2HTTPRequestConverter.class, "getStatusFaxJobIDParameter")
                        .get(this.converter));
        Assertions.assertFalse(
                ((Boolean) ReflectionHelper.getField(MultiPartFaxJob2HTTPRequestConverter.class, "addFileNamePart")
                        .get(this.converter)).booleanValue());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHTTPRequestSubmitTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setFilePath("myfile.txt");
        faxJob.setTargetAddress("TEST_TARGET_ADDRESS");
        faxJob.setSenderFaxNumber("TEST_SENDER_FAX_NUMBER");
        faxJob.setTargetName("SOME NAME");// this should not be in the output request
        HTTPRequest output = this.converter.createHTTPRequest(this.faxClientSpi, FaxActionType.SUBMIT_FAX_JOB, faxJob);

        Assertions.assertNotNull(output);
        Assertions.assertNull(output.getParametersText());
        Assertions.assertEquals("/v1/send", output.getResource());
        ContentPart<?>[] parts = output.getContentAsParts();
        Assertions.assertNotNull(parts);
        int foundPartsAmount = 0;
        for (int index = 0; index < parts.length; index++) {
            ContentPart<?> part = parts[index];
            if (part.getName().equals("filename")) {
                Assertions.assertEquals("myfile.txt", ((File) part.getContent()).getName());
                foundPartsAmount++;
            } else if (part.getName().equals("to")) {
                Assertions.assertEquals("TEST_TARGET_ADDRESS", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals("caller_id")) {
                Assertions.assertEquals("TEST_SENDER_FAX_NUMBER", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals("api_key")) {
                Assertions.assertEquals("testkey", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals("api_secret")) {
                Assertions.assertEquals("testsecret", part.getContent());
                foundPartsAmount++;
            }
        }
        Assertions.assertEquals(5, foundPartsAmount);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHTTPRequestCancelTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setID("12345");
        HTTPRequest output = this.converter.createHTTPRequest(this.faxClientSpi, FaxActionType.CANCEL_FAX_JOB, faxJob);

        Assertions.assertNotNull(output);
        Assertions.assertNull(output.getParametersText());
        Assertions.assertEquals("/v1/faxCancel", output.getResource());
        ContentPart<?>[] parts = output.getContentAsParts();
        Assertions.assertNotNull(parts);
        Assertions.assertEquals(3, parts.length);
        int foundPartsAmount = 0;
        for (int index = 0; index < parts.length; index++) {
            ContentPart<?> part = parts[index];
            if (part.getName().equals("id")) {
                Assertions.assertEquals("12345", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals("api_key")) {
                Assertions.assertEquals("testkey", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals("api_secret")) {
                Assertions.assertEquals("testsecret", part.getContent());
                foundPartsAmount++;
            }
        }
        Assertions.assertEquals(3, foundPartsAmount);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHTTPRequestGetStatusTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setID("12345");
        HTTPRequest output = this.converter.createHTTPRequest(this.faxClientSpi, FaxActionType.GET_FAX_JOB_STATUS,
                faxJob);

        Assertions.assertNotNull(output);
        Assertions.assertNull(output.getParametersText());
        Assertions.assertEquals("/v1/faxStatus", output.getResource());
        ContentPart<?>[] parts = output.getContentAsParts();
        Assertions.assertNotNull(parts);
        Assertions.assertEquals(3, parts.length);
        int foundPartsAmount = 0;
        for (int index = 0; index < parts.length; index++) {
            ContentPart<?> part = parts[index];
            if (part.getName().equals("id")) {
                Assertions.assertEquals("12345", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals("api_key")) {
                Assertions.assertEquals("testkey", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals("api_secret")) {
                Assertions.assertEquals("testsecret", part.getContent());
                foundPartsAmount++;
            }
        }
        Assertions.assertEquals(3, foundPartsAmount);
    }
}