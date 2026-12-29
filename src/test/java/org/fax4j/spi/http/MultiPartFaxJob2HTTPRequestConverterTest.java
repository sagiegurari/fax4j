package org.fax4j.spi.http;

import java.io.File;
import java.util.Properties;
import org.fax4j.FaxJob;
import org.fax4j.common.FaxActionType;
import org.fax4j.spi.FaxJobImpl;
import org.fax4j.spi.http.HTTPRequest.ContentPart;
import org.fax4j.test.TestUtil;
import org.fax4j.test.TestUtil.TestHTTPClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class MultiPartFaxJob2HTTPRequestConverterTest {
    /** The fax client SPI */
    private HTTPFaxClientSpi faxClientSpi;
    /** The converter */
    private MultiPartFaxJob2HTTPRequestConverter converter;
    /** The configuration */
    private Properties configuration;

    /**
     * Sets up the SPI instance.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.configuration = new Properties();
        this.configuration.setProperty("org.fax4j.spi.http.client.class.name", TestHTTPClient.class.getName());
        this.configuration.setProperty("org.fax4j.spi.http.faxjob2request.converter.class.name",
                MultiPartFaxJob2HTTPRequestConverter.class.getName());
        this.configuration.setProperty("org.fax4j.spi.http.host.name", "localhost");
        this.configuration.setProperty("org.fax4j.spi.http.port", "80");
        this.configuration.setProperty("org.fax4j.spi.http.ssl", "false");
        this.configuration.setProperty("org.fax4j.spi.http.submit.resource", "resource1");
        this.configuration.setProperty("org.fax4j.spi.http.suspend.resource", "resource2");
        this.configuration.setProperty("org.fax4j.spi.http.resume.resource", "resource3");
        this.configuration.setProperty("org.fax4j.spi.http.cancel.resource", "resource4");
        this.configuration.setProperty("org.fax4j.spi.http.get.status.resource", "resource5");
        this.configuration.setProperty("org.fax4j.spi.http.url.parameters", "param1=value1&param2=value2");

        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.file.content.parameter", "test_file");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.file.name.parameter", "test_filename");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.target.address.parameter",
                "test_targetaddress");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.target.name.parameter", "test_targetname");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.sender.name.parameter", "test_sendername");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.sender.fax.number.parameter",
                "test_senderfaxnumber");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.sender.email.parameter",
                "test_senderemail");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.suspend.fax.job.id.parameter",
                "test_suspend_faxjobid");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.resume.fax.job.id.parameter",
                "test_resume_faxjobid");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.cancel.fax.job.id.parameter",
                "test_cancel_faxjobid");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.get.status.fax.job.id.parameter",
                "test_getstatus_faxjobid");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.parameter.key.KEY1", "VALUE1");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.parameter.key.KEY2", "VALUE2");

        this.faxClientSpi = (HTTPFaxClientSpi) TestUtil.createFaxClientSpi(HTTPFaxClientSpi.class.getName(),
                this.configuration);
        this.converter = (MultiPartFaxJob2HTTPRequestConverter) this.faxClientSpi.getFaxJob2HTTPRequestConverter();
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeImplConfiguredValuesTest() throws Exception {
        Assertions.assertEquals("test_file", this.converter.submitFileContentParameter);
        Assertions.assertEquals("test_filename", this.converter.submitFileNameParameter);
        Assertions.assertEquals("test_targetaddress", this.converter.submitTargetAddressParameter);
        Assertions.assertEquals("test_targetname", this.converter.submitTargetNameParameter);
        Assertions.assertEquals("test_sendername", this.converter.submitSenderNameParameter);
        Assertions.assertEquals("test_senderfaxnumber", this.converter.submitSenderFaxNumberParameter);
        Assertions.assertEquals("test_senderemail", this.converter.submitSenderEMailParameter);
        Assertions.assertEquals("test_suspend_faxjobid", this.converter.suspendFaxJobIDParameter);
        Assertions.assertEquals("test_resume_faxjobid", this.converter.resumeFaxJobIDParameter);
        Assertions.assertEquals("test_cancel_faxjobid", this.converter.cancelFaxJobIDParameter);
        Assertions.assertEquals("test_getstatus_faxjobid", this.converter.getStatusFaxJobIDParameter);
        Assertions.assertEquals(2, this.converter.additionalParameters.size());
        Assertions.assertEquals("VALUE1", this.converter.additionalParameters.get("KEY1"));
        Assertions.assertEquals("VALUE2", this.converter.additionalParameters.get("KEY2"));
        Assertions.assertTrue(this.converter.addFileNamePart);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeImplEmptyValuesTest() throws Exception {
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.file.content.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.file.name.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.target.address.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.target.name.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.sender.name.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.sender.fax.number.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.submit.sender.email.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.suspend.fax.job.id.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.resume.fax.job.id.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.cancel.fax.job.id.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.get.status.fax.job.id.parameter", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.parameter.key.KEY1", "");
        this.configuration.setProperty("org.fax4j.spi.http.multi.part.parameter.key.KEY2", "");

        this.faxClientSpi = (HTTPFaxClientSpi) TestUtil.createFaxClientSpi(HTTPFaxClientSpi.class.getName(),
                this.configuration);
        this.converter = (MultiPartFaxJob2HTTPRequestConverter) this.faxClientSpi.getFaxJob2HTTPRequestConverter();

        Assertions.assertEquals("file", this.converter.submitFileContentParameter);
        Assertions.assertEquals("filename", this.converter.submitFileNameParameter);
        Assertions.assertEquals("targetaddress", this.converter.submitTargetAddressParameter);
        Assertions.assertEquals("targetname", this.converter.submitTargetNameParameter);
        Assertions.assertEquals("sendername", this.converter.submitSenderNameParameter);
        Assertions.assertEquals("senderfaxnumber", this.converter.submitSenderFaxNumberParameter);
        Assertions.assertEquals("senderemail", this.converter.submitSenderEMailParameter);
        Assertions.assertEquals("faxjobid", this.converter.suspendFaxJobIDParameter);
        Assertions.assertEquals("faxjobid", this.converter.resumeFaxJobIDParameter);
        Assertions.assertEquals("faxjobid", this.converter.cancelFaxJobIDParameter);
        Assertions.assertEquals("faxjobid", this.converter.getStatusFaxJobIDParameter);
        Assertions.assertEquals(0, this.converter.additionalParameters.size());
        Assertions.assertTrue(this.converter.addFileNamePart);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeImplNoValuesTest() throws Exception {
        this.configuration.remove("org.fax4j.spi.http.multi.part.submit.file.content.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.submit.file.name.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.submit.target.address.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.submit.target.name.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.submit.sender.name.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.submit.sender.fax.number.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.submit.sender.email.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.suspend.fax.job.id.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.resume.fax.job.id.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.cancel.fax.job.id.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.get.status.fax.job.id.parameter");
        this.configuration.remove("org.fax4j.spi.http.multi.part.parameter.key.KEY1");
        this.configuration.remove("org.fax4j.spi.http.multi.part.parameter.key.KEY2");

        this.faxClientSpi = (HTTPFaxClientSpi) TestUtil.createFaxClientSpi(HTTPFaxClientSpi.class.getName(),
                this.configuration);
        this.converter = (MultiPartFaxJob2HTTPRequestConverter) this.faxClientSpi.getFaxJob2HTTPRequestConverter();

        Assertions.assertEquals("file", this.converter.submitFileContentParameter);
        Assertions.assertEquals("filename", this.converter.submitFileNameParameter);
        Assertions.assertEquals("targetaddress", this.converter.submitTargetAddressParameter);
        Assertions.assertEquals("targetname", this.converter.submitTargetNameParameter);
        Assertions.assertEquals("sendername", this.converter.submitSenderNameParameter);
        Assertions.assertEquals("senderfaxnumber", this.converter.submitSenderFaxNumberParameter);
        Assertions.assertEquals("senderemail", this.converter.submitSenderEMailParameter);
        Assertions.assertEquals("faxjobid", this.converter.suspendFaxJobIDParameter);
        Assertions.assertEquals("faxjobid", this.converter.resumeFaxJobIDParameter);
        Assertions.assertEquals("faxjobid", this.converter.cancelFaxJobIDParameter);
        Assertions.assertEquals("faxjobid", this.converter.getStatusFaxJobIDParameter);
        Assertions.assertEquals(0, this.converter.additionalParameters.size());
        Assertions.assertTrue(this.converter.addFileNamePart);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createCommonHTTPRequestTest() throws Exception {
        HTTPRequest output = this.converter.createCommonHTTPRequest(this.faxClientSpi, FaxActionType.SUBMIT_FAX_JOB);
        Assertions.assertNotNull(output);
        Assertions.assertEquals("param1=value1&param2=value2", output.getParametersText());
        Assertions.assertEquals("resource1", output.getResource());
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
        faxJob.setTargetName("TEST_TARGET_NAME");
        faxJob.setSenderName("TEST_SENDER_NAME");
        faxJob.setSenderFaxNumber("TEST_SENDER_FAX_NUMBER");
        faxJob.setSenderEmail("TEST_SENDER_EMAIL");
        HTTPRequest output = this.converter.createHTTPRequest(this.faxClientSpi, FaxActionType.SUBMIT_FAX_JOB, faxJob);

        Assertions.assertNotNull(output);
        Assertions.assertEquals("param1=value1&param2=value2", output.getParametersText());
        Assertions.assertEquals("resource1", output.getResource());
        ContentPart<?>[] parts = output.getContentAsParts();
        Assertions.assertNotNull(parts);
        int foundPartsAmount = 0;
        for (int index = 0; index < parts.length; index++) {
            ContentPart<?> part = parts[index];
            if (part.getName().equals(this.converter.submitFileContentParameter)) {
                Assertions.assertEquals("myfile.txt", ((File) part.getContent()).getName());
                foundPartsAmount++;
            } else if (part.getName().equals(this.converter.submitFileNameParameter)) {
                Assertions.assertEquals("myfile.txt", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals(this.converter.submitTargetAddressParameter)) {
                Assertions.assertEquals("TEST_TARGET_ADDRESS", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals(this.converter.submitTargetNameParameter)) {
                Assertions.assertEquals("TEST_TARGET_NAME", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals(this.converter.submitSenderNameParameter)) {
                Assertions.assertEquals("TEST_SENDER_NAME", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals(this.converter.submitSenderFaxNumberParameter)) {
                Assertions.assertEquals("TEST_SENDER_FAX_NUMBER", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals(this.converter.submitSenderEMailParameter)) {
                Assertions.assertEquals("TEST_SENDER_EMAIL", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals("KEY1")) {
                Assertions.assertEquals("VALUE1", part.getContent());
                foundPartsAmount++;
            } else if (part.getName().equals("KEY2")) {
                Assertions.assertEquals("VALUE2", part.getContent());
                foundPartsAmount++;
            }
        }
        Assertions.assertEquals(9, foundPartsAmount);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHTTPRequestSuspendTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setID("12345");
        HTTPRequest output = this.converter.createHTTPRequest(this.faxClientSpi, FaxActionType.SUSPEND_FAX_JOB, faxJob);

        Assertions.assertNotNull(output);
        Assertions.assertEquals("param1=value1&param2=value2", output.getParametersText());
        Assertions.assertEquals("resource2", output.getResource());
        ContentPart<?>[] parts = output.getContentAsParts();
        Assertions.assertNotNull(parts);
        Assertions.assertEquals(3, parts.length);
        Assertions.assertEquals("12345", parts[0].getContent());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createHTTPRequestResumeTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setID("12345");
        HTTPRequest output = this.converter.createHTTPRequest(this.faxClientSpi, FaxActionType.RESUME_FAX_JOB, faxJob);

        Assertions.assertNotNull(output);
        Assertions.assertEquals("param1=value1&param2=value2", output.getParametersText());
        Assertions.assertEquals("resource3", output.getResource());
        ContentPart<?>[] parts = output.getContentAsParts();
        Assertions.assertNotNull(parts);
        Assertions.assertEquals(3, parts.length);
        Assertions.assertEquals("12345", parts[0].getContent());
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
        Assertions.assertEquals("param1=value1&param2=value2", output.getParametersText());
        Assertions.assertEquals("resource4", output.getResource());
        ContentPart<?>[] parts = output.getContentAsParts();
        Assertions.assertNotNull(parts);
        Assertions.assertEquals(3, parts.length);
        Assertions.assertEquals("12345", parts[0].getContent());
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
        Assertions.assertEquals("param1=value1&param2=value2", output.getParametersText());
        Assertions.assertEquals("resource5", output.getResource());
        ContentPart<?>[] parts = output.getContentAsParts();
        Assertions.assertNotNull(parts);
        Assertions.assertEquals(3, parts.length);
        Assertions.assertEquals("12345", parts[0].getContent());
    }
}