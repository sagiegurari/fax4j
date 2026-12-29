package org.fax4j.util;

import java.lang.reflect.Field;
import org.fax4j.FaxException;
import org.fax4j.test.TestUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class ReflectionHelperTest {
    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getThreadContextClassLoaderTest() throws Exception {
        ClassLoader classLoader = ReflectionHelper.getThreadContextClassLoader();
        Assertions.assertNotNull(classLoader);
        Assertions.assertEquals(Thread.currentThread().getContextClassLoader(), classLoader);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getTypeValidTest() throws Exception {
        String className = String.class.getName();
        Class<?> type = ReflectionHelper.getType(className);
        Assertions.assertEquals(String.class, type);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getTypeInvalidTest() throws Exception {
        assertThrows(FaxException.class, () ->
            ReflectionHelper.getType("abc"));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createInstanceViaTypeValidTest() throws Exception {
        Object instance = ReflectionHelper.createInstance(String.class);
        Assertions.assertEquals("", instance);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createInstanceViaTypeInvalidTest() throws Exception {
        assertThrows(FaxException.class, () ->
            ReflectionHelper.createInstance(System.class));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createInstanceViaClassNameValidTest() throws Exception {
        Object instance = ReflectionHelper.createInstance(String.class.getName());
        Assertions.assertEquals("", instance);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void createInstanceViaClassNameInvalidTest() throws Exception {
        assertThrows(FaxException.class, () ->
            ReflectionHelper.createInstance("abc"));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void invokeMethodValidTest() throws Exception {
        Object output = ReflectionHelper.invokeMethod(String.class, "123", "substring",
                new Class<?>[] { int.class, int.class }, new Object[] { Integer.valueOf(1), Integer.valueOf(2) });
        Assertions.assertEquals("2", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void invokeMethodNoSuchMethodTest() throws Exception {
        assertThrows(FaxException.class, () ->
            ReflectionHelper.invokeMethod(String.class, "123", "not_found", new Class<?>[]{int.class, int.class},
                    new Object[]{Integer.valueOf(1), Integer.valueOf(2)}));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void invokeMethodErrorInMethodTest() throws Exception {
        assertThrows(FaxException.class, () ->
            ReflectionHelper.invokeMethod(String.class, null, "substring", new Class<?>[]{int.class, int.class},
                    new Object[]{Integer.valueOf(1), Integer.valueOf(2)}));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFieldValidTest() throws Exception {
        Field field = ReflectionHelper.getField(TestUtil.PrivateObject.class, "counter");
        Assertions.assertNotNull(field);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFieldInvalidTest() throws Exception {
        assertThrows(FaxException.class, () ->
            ReflectionHelper.getField(String.class, "not_found"));
    }
}