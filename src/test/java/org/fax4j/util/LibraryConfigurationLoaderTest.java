package org.fax4j.util;

import java.util.Map;
import java.util.Properties;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class LibraryConfigurationLoaderTest {
    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void readInternalConfigurationTest() throws Exception {
        Properties output = LibraryConfigurationLoader.readInternalConfiguration();
        Assertions.assertNotNull(output);
        Assertions.assertNotSame(Integer.valueOf(0), Integer.valueOf(output.size()));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void readInternalAndExternalConfigurationTest() throws Exception {
        Properties output = LibraryConfigurationLoader.readInternalAndExternalConfiguration();
        Assertions.assertNotNull(output);
        Assertions.assertNotSame(Integer.valueOf(0), Integer.valueOf(output.size()));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getSystemConfigurationTest() throws Exception {
        Map<String, String> properties = LibraryConfigurationLoader.getSystemConfiguration();
        Assertions.assertNotNull(properties);
        Assertions.assertNotSame(Integer.valueOf(0), Integer.valueOf(properties.size()));
    }
}