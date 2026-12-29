package org.fax4j.spi.hylafax;

import gnu.hylafax.HylaFAXClient;
import java.util.Properties;
import org.fax4j.test.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class AbstractHylaFAXClientConnectionFactoryTest {
    /** The connection factory to test */
    private AbstractHylaFAXClientConnectionFactory connectionFactory;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.connectionFactory = new AbstractHylaFAXClientConnectionFactory() {
            /**
             * Creates and returns the resource.
             * 
             * @return The resource
             */
            @Override
            protected HylaFAXClient createResourceImpl() {
                return null;
            }

            /**
             * Releases the resource from the connection.
             * 
             * @param resource
             *            The resource
             */
            @Override
            protected void releaseResourceImpl(HylaFAXClient resource) {
                // empty
            }
        };

        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.hylafax.host", "TEST_HOST");
        configuration.setProperty("org.fax4j.spi.hylafax.port", "123");
        configuration.setProperty("org.fax4j.spi.hylafax.user", "TEST_USER");
        configuration.setProperty("org.fax4j.spi.hylafax.password", "TEST_PASSWORD");
        configuration.setProperty("org.fax4j.spi.hylafax.admin", "true");
        configuration.setProperty("org.fax4j.spi.hylafax.mode", "A");
        configuration.setProperty("org.fax4j.spi.hylafax.type", "B");

        HylaFaxClientSpi faxClientSpi = (HylaFaxClientSpi) TestUtil.createFaxClientSpi(HylaFaxClientSpi.class.getName(),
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
    public void initializeTest() throws Exception {
        Assertions.assertEquals("TEST_HOST", this.connectionFactory.host);
        Assertions.assertEquals(Integer.valueOf(123), Integer.valueOf(this.connectionFactory.port));
        Assertions.assertEquals("TEST_USER", this.connectionFactory.userName);
        Assertions.assertEquals("TEST_PASSWORD", this.connectionFactory.password);
        Assertions.assertEquals(Boolean.TRUE, Boolean.valueOf(this.connectionFactory.enableAdminOperations));
        Assertions.assertEquals(Character.valueOf('A'), Character.valueOf(this.connectionFactory.mode));
        Assertions.assertEquals(Character.valueOf('B'), Character.valueOf(this.connectionFactory.type));
    }
}