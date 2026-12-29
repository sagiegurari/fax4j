package org.fax4j.spi.email;

import java.util.Properties;
import org.fax4j.test.TestUtil;
import org.fax4j.util.Connection;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class MailConnectionFactoryImplTest {
    /** The connection factory to test */
    private MailConnectionFactoryImpl connectionFactory;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.connectionFactory = new TestUtil.TestMailConnectionFactory();

        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.mail.address.template", "abc");
        configuration.setProperty("org.fax4j.spi.mail.subject.template", "abc");
        configuration.setProperty("org.fax4j.spi.mail.user.name", "test@test.com");
        configuration.setProperty("org.fax4j.spi.mail.password", "test_password");
        configuration.setProperty("mail.transport.protocol", "smtp");
        configuration.setProperty("mail.smtp.host", "localhost");
        configuration.setProperty("mail.smtp.port", "123");
        MailFaxClientSpi faxClientSpi = (MailFaxClientSpi) TestUtil.createFaxClientSpi(MailFaxClientSpi.class.getName(),
                configuration);
        this.connectionFactory.initialize(faxClientSpi);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createConnectionTest() throws Exception {
        Connection<MailResourcesHolder> connection = this.connectionFactory.createConnection();
        Assertions.assertNotNull(connection);
        MailResourcesHolder holder = connection.getResource();
        Assertions.assertNotNull(holder);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void releaseConnectionTest() throws Exception {
        Connection<MailResourcesHolder> connection = this.connectionFactory.createConnection();
        Assertions.assertNotNull(connection);
        MailResourcesHolder holder = connection.getResource();
        Assertions.assertNotNull(holder);
        this.connectionFactory.releaseConnection(connection);
    }
}