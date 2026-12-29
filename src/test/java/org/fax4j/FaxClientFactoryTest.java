package org.fax4j;

import java.util.Properties;
import org.fax4j.spi.FaxClientSpi;
import org.fax4j.test.TestUtil;
import org.fax4j.test.TestUtil.EmptyFaxClientSpi;
import org.fax4j.test.TestUtil.FaxClient2;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test Class
 *
 * @author Sagie Gur-Ari
 */
public class FaxClientFactoryTest {
    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createFaxClientWithSimpleParametersTest() throws Exception {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.type.map.test", EmptyFaxClientSpi.class.getName());
        configuration.setProperty("org.fax4j.proxy.enabled", "false");
        FaxClient faxClient = FaxClientFactory.createFaxClient("test", configuration);
        Assertions.assertNotNull(faxClient);
        FaxClientSpi faxClientSpi = faxClient.getFaxClientSpi();
        Assertions.assertNotNull(faxClientSpi);
        Assertions.assertEquals(EmptyFaxClientSpi.class, faxClientSpi.getClass());
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createFaxClientWithExtendedFaxClientTest() throws Exception {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.type.map.test", EmptyFaxClientSpi.class.getName());
        configuration.setProperty("org.fax4j.client.class.name", FaxClient2.class.getName());
        FaxClient faxClient = FaxClientFactory.createFaxClient("test", configuration);
        Assertions.assertNotNull(faxClient);
        FaxClientSpi faxClientSpi = faxClient.getFaxClientSpi();
        Assertions.assertNotNull(faxClientSpi);
        Assertions.assertEquals(FaxClient2.class, faxClient.getClass());
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createFaxClientWithNoFaxClientTest() throws Exception {
        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.type.map.test", EmptyFaxClientSpi.class.getName());
        configuration.setProperty("org.fax4j.client.class.name", "");
        FaxClient faxClient = FaxClientFactory.createFaxClient("test", configuration);
        Assertions.assertNotNull(faxClient);
        FaxClientSpi faxClientSpi = faxClient.getFaxClientSpi();
        Assertions.assertNotNull(faxClientSpi);
        Assertions.assertEquals(FaxClient.class, faxClient.getClass());
    }

    /**
     * Test
     *
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createFaxClientWithNoParametersTest() throws Exception {
        if (!TestUtil.isWindowsOS()) {
            return;
        }

        FaxClient faxClient = FaxClientFactory.createFaxClient();
        Assertions.assertNotNull(faxClient);
        FaxClientSpi faxClientSpi = faxClient.getFaxClientSpi();
        Assertions.assertNotNull(faxClientSpi);
        Assertions.assertEquals(FaxClient.class, faxClient.getClass());
    }
}
