package org.fax4j.spi.email;

import java.io.File;
import java.text.MessageFormat;
import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.Message;
import jakarta.mail.Message.RecipientType;
import jakarta.mail.Multipart;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.fax4j.FaxException;
import org.fax4j.FaxJob;
import org.fax4j.spi.FaxJobImpl;
import org.fax4j.test.TestUtil;
import org.fax4j.test.TestUtil.PredefinedMailFaxClientSpiTest;
import org.fax4j.util.Connection;
import org.fax4j.util.IOHelper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class MailFaxClientSpiTest extends PredefinedMailFaxClientSpiTest {
    /**
     * This is the class constructor.
     */
    public MailFaxClientSpiTest() {
        super(MailFaxClientSpi.class.getName(), "{0}@myprovider.com", "fax:{0}");
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void connectionFactoryClassNameMissingValueTest() throws Exception {
        Assertions.assertEquals(this.faxClientSpi.createMailConnectionFactoryImpl(null).getClass(),
                MailConnectionFactoryImpl.class);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void mailAddressTemplateMissingValueTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            this.configuration.setProperty("org.fax4j.spi.mail.address.template", "");
            TestUtil.createFaxClientSpi(MailFaxClientSpi.class.getName(), this.configuration);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void mailSubjectTemplateMissingValueTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            this.configuration.setProperty("org.fax4j.spi.mail.subject.template", "");
            TestUtil.createFaxClientSpi(MailFaxClientSpi.class.getName(), this.configuration);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createMailConnectionTest() throws Exception {
        Connection<MailResourcesHolder> connection = this.faxClientSpi.createMailConnection();
        Assertions.assertNotNull(connection);
        MailResourcesHolder holder = connection.getResource();
        Assertions.assertNotNull(holder);
        Assertions.assertNotNull(holder.getSession());
        Assertions.assertNotNull(holder.getTransport());
        Assertions.assertTrue(holder.getTransport().isConnected());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void closeMailConnectionTest() throws Exception {
        Connection<MailResourcesHolder> connection = this.faxClientSpi.createMailConnection();
        Assertions.assertNotNull(connection);
        MailResourcesHolder holder = connection.getResource();
        Assertions.assertNotNull(holder);
        Assertions.assertNotNull(holder.getSession());
        Assertions.assertNotNull(holder.getTransport());
        Assertions.assertTrue(holder.getTransport().isConnected());
        this.faxClientSpi.closeMailConnection(connection);
        Assertions.assertFalse(holder.getTransport().isConnected());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getMailConnectionTest() throws Exception {
        Connection<MailResourcesHolder> connection = this.faxClientSpi.getMailConnection();
        Assertions.assertNotNull(connection);
        MailResourcesHolder holder = connection.getResource();
        Assertions.assertNotNull(holder);
        Assertions.assertNotNull(holder.getSession());
        Assertions.assertNotNull(holder.getTransport());
        Assertions.assertTrue(holder.getTransport().isConnected());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void sendMailValidMessageTest() throws Exception {
        File file = File.createTempFile("temp_", ".txt");
        file.deleteOnExit();
        IOHelper.writeTextFile("abc", file);

        Connection<MailResourcesHolder> connection = this.faxClientSpi.getMailConnection();
        Assertions.assertNotNull(connection);
        Message message = new MimeMessage(connection.getResource().getSession());
        message.addRecipient(RecipientType.TO, new InternetAddress("aaa@aaa"));
        DataSource source = new FileDataSource(file);
        MimeBodyPart messageFileAttachmentBodyPart = new MimeBodyPart();
        messageFileAttachmentBodyPart.setDataHandler(new DataHandler(source));
        messageFileAttachmentBodyPart.setFileName(file.getName());
        MimeMultipart multipart = new MimeMultipart();
        multipart.addBodyPart(messageFileAttachmentBodyPart);
        message.setContent(multipart);
        this.faxClientSpi.sendMail(null, connection, message);

        file.delete();
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void sendMailNullMessageTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.faxClientSpi.sendMail(null, null, null));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createSubmitFaxJobMessageTest() throws Exception {
        File file = File.createTempFile("temp_", ".txt");
        file.deleteOnExit();
        IOHelper.writeTextFile("abc", file);
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setSenderName("mysender");
        faxJob.setTargetName("mytargetname");
        faxJob.setTargetAddress("123");
        faxJob.setSenderEmail("aaa@aaaaaa.com");
        faxJob.setFilePath(file.getPath());

        Connection<MailResourcesHolder> connection = this.faxClientSpi.getMailConnection();
        Assertions.assertNotNull(connection);
        MailResourcesHolder holder = connection.getResource();
        Message message = this.faxClientSpi.createSubmitFaxJobMessage(faxJob, holder);
        Assertions.assertNotNull(message);
        Assertions.assertEquals("aaa@aaaaaa.com", message.getFrom()[0].toString());
        String value = MessageFormat.format(this.faxClientSpi.mailAddressTemplate, new Object[] { "123" });
        Assertions.assertEquals(value, message.getRecipients(RecipientType.TO)[0].toString());
        value = MessageFormat.format(this.faxClientSpi.mailSubjectTemplate, new Object[] { "123" });
        Assertions.assertEquals(value, message.getSubject());
        Assertions.assertEquals(file,
                ((FileDataSource) ((Multipart) message.getContent()).getBodyPart(0).getDataHandler().getDataSource())
                        .getFile());

        file.delete();
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void submitFaxJobTest() throws Exception {
        File file = File.createTempFile("temp_", ".txt");
        file.deleteOnExit();
        IOHelper.writeTextFile("abc", file);
        FaxJob faxJob = new FaxJobImpl();
        faxJob.setSenderName("mysender");
        faxJob.setTargetName("mytargetname");
        faxJob.setTargetAddress("123");
        faxJob.setSenderEmail("aaa@aaaaaa.com");
        faxJob.setFilePath(file.getPath());

        this.faxClientSpi.submitFaxJob(faxJob);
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
    public void cancelFaxJobImplTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FaxJob faxJob = new FaxJobImpl();
            faxJob.setID("123");

            this.faxClientSpi.cancelFaxJobImpl(faxJob);
        });
    }
}