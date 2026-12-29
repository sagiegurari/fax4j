package org.fax4j.spi.email;

import java.util.Iterator;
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
public class AbstractMailConnectionFactoryTest {
    /** The connection factory to test */
    private AbstractMailConnectionFactory connectionFactory;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.connectionFactory = new AbstractMailConnectionFactory() {
            @Override
            protected MailResourcesHolder createResourceImpl() {
                return new MailResourcesHolder(null, null);
            }

            @Override
            protected void releaseResourceImpl(MailResourcesHolder resource) {
                // empty
            }
        };

        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.mail.address.template", "abc");
        configuration.setProperty("org.fax4j.spi.mail.subject.template", "abc");
        configuration.setProperty("org.fax4j.spi.mail.user.name", "TEST_USER");
        configuration.setProperty("org.fax4j.spi.mail.password", "TEST_PASSWORD");
        configuration.setProperty("mail.transport.protocol", "TEST_TRANSPORT_PROTOCOL");
        configuration.setProperty("mail.smtp.host", "TEST_TRANSPORT_HOST");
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
    public void initializeValidTest() throws Exception {
        Assertions.assertNotNull(this.connectionFactory.mailConnectionProperties);
        Assertions.assertNotSame(Integer.valueOf(0),
                Integer.valueOf(this.connectionFactory.mailConnectionProperties.size()));
        Assertions.assertEquals("TEST_USER", this.connectionFactory.userName);
        Assertions.assertEquals("TEST_PASSWORD", this.connectionFactory.password);
        Assertions.assertEquals("TEST_TRANSPORT_PROTOCOL", this.connectionFactory.transportProtocol);
        Assertions.assertEquals("TEST_TRANSPORT_HOST", this.connectionFactory.transportHost);
        Assertions.assertEquals(Integer.valueOf(123), Integer.valueOf(this.connectionFactory.transportPort));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeNoTransportProtocolTest() throws Exception {
        AbstractMailConnectionFactory factory = new AbstractMailConnectionFactory() {
            @Override
            protected MailResourcesHolder createResourceImpl() {
                return new MailResourcesHolder(null, null);
            }

            @Override
            protected void releaseResourceImpl(MailResourcesHolder resource) {
                // empty
            }
        };

        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.mail.address.template", "abc");
        configuration.setProperty("org.fax4j.spi.mail.subject.template", "abc");
        configuration.setProperty("org.fax4j.spi.mail.user.name", "TEST_USER");
        configuration.setProperty("org.fax4j.spi.mail.password", "TEST_PASSWORD");
        configuration.setProperty("mail.transport.protocol", "");
        configuration.setProperty("mail.smtp.host", "TEST_TRANSPORT_HOST");
        configuration.setProperty("mail.smtp.port", "123");
        MailFaxClientSpi faxClientSpi = (MailFaxClientSpi) TestUtil.createFaxClientSpi(MailFaxClientSpi.class.getName(),
                configuration);
        factory.initialize(faxClientSpi);

        Assertions.assertEquals("smtp", factory.transportProtocol);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeMailConfigurationTest() throws Exception {
        Properties properties = this.connectionFactory.mailConnectionProperties;
        Assertions.assertNotNull(properties);
        Assertions.assertNotSame(Integer.valueOf(0), Integer.valueOf(properties.size()));
        Iterator<Object> iterator = properties.keySet().iterator();
        String key = null;
        while (iterator.hasNext()) {
            key = (String) iterator.next();
            Assertions.assertEquals(-1, key.indexOf("org.fax4j."));
        }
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