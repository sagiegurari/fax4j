package org.fax4j.bridge.email;

import java.io.File;
import java.util.HashMap;
import jakarta.activation.DataHandler;
import jakarta.activation.DataSource;
import jakarta.activation.FileDataSource;
import jakarta.mail.Address;
import jakarta.mail.BodyPart;
import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.fax4j.bridge.FileInfo;
import org.fax4j.util.IOHelper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class DefaultMailMessageParserTest {
    /** The parser to test */
    private DefaultMailMessageParser parser;
    /** The message */
    private Message message;
    /** The file name */
    private String fileName;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.parser = new DefaultMailMessageParser();
        this.parser.initialize(new HashMap<String, String>());
        this.message = new MimeMessage((Session) null);
        this.message.setSubject("fax:123456789");
        this.message.setFrom(new InternetAddress("test@test.test"));

        File file = File.createTempFile("temp_", ".txt");
        file.deleteOnExit();
        this.fileName = file.getName();
        IOHelper.writeTextFile("abc", file);
        DataSource source = new FileDataSource(file);
        BodyPart messageFileAttachmentBodyPart = new MimeBodyPart();
        messageFileAttachmentBodyPart.setDataHandler(new DataHandler(source));
        messageFileAttachmentBodyPart.setFileName(file.getName());
        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(messageFileAttachmentBodyPart);
        this.message.setContent(multipart);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getTargetAddressValidTest() throws Exception {
        String output = this.parser.getTargetAddress(this.message);
        Assertions.assertNotNull(output);
        Assertions.assertEquals("123456789", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getTargetAddressEmptyAddressTest() throws Exception {
        this.message.setSubject("fax:");
        String output = this.parser.getTargetAddress(this.message);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getTargetAddressInvalidAddressTest() throws Exception {
        this.message.setSubject("123");
        String output = this.parser.getTargetAddress(this.message);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getTargetAddressNullAddressTest() throws Exception {
        this.message.setSubject(null);
        String output = this.parser.getTargetAddress(this.message);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getTargetAddressEmptyStringAddressTest() throws Exception {
        this.message.setSubject("");
        String output = this.parser.getTargetAddress(this.message);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getSenderEmailValidTest() throws Exception {
        String output = this.parser.getSenderEmail(this.message);
        Assertions.assertNotNull(output);
        Assertions.assertEquals("test@test.test", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getSenderEmailMultipleFromTest() throws Exception {
        this.message.addFrom(new InternetAddress[] { new InternetAddress("test1@test.test"),
                new InternetAddress("test2@test.test") });
        String output = this.parser.getSenderEmail(this.message);
        Assertions.assertNotNull(output);
        Assertions.assertEquals("test@test.test", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getSenderEmailNullFromTest() throws Exception {
        this.message.setFrom(null);
        String output = this.parser.getSenderEmail(this.message);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getSenderEmailEmptyArrayFromTest() throws Exception {
        this.message.setFrom(null);
        this.message.addFrom(new Address[0]);
        String output = this.parser.getSenderEmail(this.message);
        Assertions.assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileInfoValidTest() throws Exception {
        FileInfo output = this.parser.getFileInfo(this.message);
        Assertions.assertNotNull(output);
        Assertions.assertEquals(this.fileName, output.getName());
        Assertions.assertArrayEquals("abc".getBytes(IOHelper.getDefaultEncoding()), output.getContent());
    }
}