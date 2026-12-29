package org.fax4j.util;

import org.fax4j.FaxException;
import org.fax4j.spi.FaxClientSpi;
import org.fax4j.test.TestUtil;
import org.fax4j.test.TestUtil.EmptyFaxClientSpi;
import org.fax4j.test.TestUtil.TestConnectionFactory;
import org.fax4j.test.TestUtil.TestResource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class AbstractConnectionFactoryTest {
    /** The connection factory to test */
    private AbstractConnectionFactory<TestResource> connectionFactory;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.connectionFactory = new TestConnectionFactory();
        FaxClientSpi faxClientSpi = TestUtil.createFaxClientSpi(EmptyFaxClientSpi.class.getName(), null);
        this.connectionFactory.initialize(faxClientSpi);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeAgainErrorTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FaxClientSpi faxClientSpi = TestUtil.createFaxClientSpi(EmptyFaxClientSpi.class.getName(), null);
            this.connectionFactory.initialize(faxClientSpi);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createConnectionTest() throws Exception {
        Connection<TestResource> connection = this.connectionFactory.createConnection();
        Assertions.assertNotNull(connection);
        TestResource resource = connection.getResource();
        Assertions.assertNotNull(resource);
        Assertions.assertTrue(resource.isOpen());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void releaseConnectionTest() throws Exception {
        Connection<TestResource> connection = this.connectionFactory.createConnection();
        Assertions.assertNotNull(connection);
        TestResource resource = connection.getResource();
        Assertions.assertNotNull(resource);
        Assertions.assertTrue(resource.isOpen());
        this.connectionFactory.releaseConnection(connection);
        Assertions.assertFalse(resource.isOpen());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createConnectionForResourceNullResourceTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.connectionFactory.createConnectionForResource(null));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createConnectionForResourceValidResourceTest() throws Exception {
        Connection<TestResource> connection = this.connectionFactory.createConnectionForResource(new TestResource());
        Assertions.assertNotNull(connection);
        TestResource resource = connection.getResource();
        Assertions.assertNotNull(resource);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void releaseResourceNullResourceTest() throws Exception {
        this.connectionFactory.releaseResource(null);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void releaseResourceValidResourceTest() throws Exception {
        TestResource resource = new TestResource();
        Assertions.assertTrue(resource.isOpen());
        this.connectionFactory.releaseResource(resource);
        Assertions.assertFalse(resource.isOpen());
    }
}