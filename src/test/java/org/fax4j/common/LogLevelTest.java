package org.fax4j.common;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class LogLevelTest {
    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void logLevelTest() throws Exception {
        Assertions.assertTrue(LogLevel.NONE.getValue() > LogLevel.ERROR.getValue());
        Assertions.assertTrue(LogLevel.ERROR.getValue() > LogLevel.INFO.getValue());
        Assertions.assertTrue(LogLevel.INFO.getValue() > LogLevel.DEBUG.getValue());
    }
}