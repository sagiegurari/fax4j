package org.fax4j.bridge.email;

import java.io.File;
import java.util.Properties;
import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.fax4j.FaxException;
import org.fax4j.FaxJob;
import org.fax4j.test.TestUtil.EmptyFaxClientSpi;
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
public class EMail2FaxBridgeTest {
    /** The fax bridge to test */
    private EMail2FaxBridge faxBridge;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.faxBridge = new EMail2FaxBridge();

        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.proxy.enabled", "false");
        configuration.setProperty("org.fax4j.spi.type.map.test", EmptyFaxClientSpi.class.getName());
        this.faxBridge.initialize("test", configuration, new Object());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeInvalidParserClassNameTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            this.faxBridge = new EMail2FaxBridge();

            Properties configuration = new Properties();
            configuration.setProperty(EMail2FaxBridge.MAIL_MESSAGE_PARSER_CLASS_NAME_PROPERTY_KEY, "123");
            configuration.setProperty("org.fax4j.proxy.enabled", "false");
            configuration.setProperty("org.fax4j.spi.type.map.test", EmptyFaxClientSpi.class.getName());
            this.faxBridge.initialize("test", configuration, new Object());
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void submitFaxJobValidTest() throws Exception {
        Message message = new MimeMessage((Session) null);
        message.setSubject("fax:123456789");
        message.setFrom(new InternetAddress("test@test.test"));

        File file = File.createTempFile("temp_", ".txt");
        file.deleteOnExit();
        IOHelper.writeTextFile("abc", file);
        DataSource source = new FileDataSource(file);
        BodyPart messageFileAttachmentBodyPart = new MimeBodyPart();
        messageFileAttachmentBodyPart.setDataHandler(new DataHandler(source));
        messageFileAttachmentBodyPart.setFileName(file.getName());
        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(messageFileAttachmentBodyPart);
        message.setContent(multipart);

        FaxJob faxJob = this.faxBridge.submitFaxJob(message);
        Assertions.assertNotNull(faxJob);
        Assertions.assertNotNull(faxJob.getFile());

        file.delete();
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void submitFaxJobNullRequestTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.faxBridge.submitFaxJob(null));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void submitFaxJobNullFileInfoTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            Message message = new MimeMessage((Session) null);
            message.setSubject("fax:123456789");
            message.setFrom(new InternetAddress("test@test.test"));
            this.faxBridge.submitFaxJob(message);
        });
    }
}