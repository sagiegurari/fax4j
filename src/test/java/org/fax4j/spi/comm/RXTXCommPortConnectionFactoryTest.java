package org.fax4j.spi.comm;

import gnu.io.CommPort;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Properties;
import org.fax4j.test.TestUtil;
import org.fax4j.test.TestUtil.TestFaxModemAdapter;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class RXTXCommPortConnectionFactoryTest {
    /** The connection factory to test */
    private RXTXCommPortConnectionFactory connectionFactory;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.connectionFactory = new RXTXCommPortConnectionFactory() {
            @Override
            protected CommPort openPort(String portName, String owner, int timeout) throws Exception {
                CommPort commPort = Mockito.mock(CommPort.class);
                Mockito.when(commPort.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0]));
                Mockito.when(commPort.getOutputStream()).thenReturn(new ByteArrayOutputStream());
                return commPort;
            }
        };

        Properties configuration = new Properties();
        configuration.setProperty("org.fax4j.spi.comm.port.name", "abc");
        configuration.setProperty("org.fax4j.spi.comm.connection.factory.class.name",
                RXTXCommPortConnectionFactory.class.getName());
        configuration.setProperty("org.fax4j.spi.comm.fax.modem.class.name", TestFaxModemAdapter.class.getName());
        configuration.setProperty("org.fax4j.spi.comm.connection.timeout", "123");
        CommFaxClientSpi faxClientSpi = (CommFaxClientSpi) TestUtil.createFaxClientSpi(CommFaxClientSpi.class.getName(),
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
    public void createResourceImplTest() throws Exception {
        CommPortAdapter adapter = this.connectionFactory.createResourceImpl();
        Assertions.assertNotNull(adapter);
        Assertions.assertTrue(adapter.isOpen());
        Assertions.assertNotNull(adapter.getInputStream());
        Assertions.assertNotNull(adapter.getOutputStream());
    }
}