package org.fax4j.bridge;

import java.io.File;
import java.util.Random;
import org.fax4j.FaxException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class FileInfoTest {
    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void nullFileTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FileInfo fileInfo = new FileInfo(null);
            Assertions.fail("Event should throw error: " + fileInfo);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void nullNameTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FileInfo fileInfo = new FileInfo(null, new byte[10]);
            Assertions.fail("Event should throw error: " + fileInfo);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void emptyNameTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FileInfo fileInfo = new FileInfo("", new byte[10]);
            Assertions.fail("Event should throw error: " + fileInfo);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void emptyWithSpacesNameTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FileInfo fileInfo = new FileInfo("   ", new byte[10]);
            Assertions.fail("Event should throw error: " + fileInfo);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void nullContentTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FileInfo fileInfo = new FileInfo("abc", null);
            Assertions.fail("Event should throw error: " + fileInfo);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void emptpyContentTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FileInfo fileInfo = new FileInfo("abc", new byte[0]);
            Assertions.fail("Event should throw error: " + fileInfo);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFileTest() throws Exception {
        File file = new File("./abc.txt");
        FileInfo fileInfo = new FileInfo(file);
        File output = fileInfo.getFile();
        Assertions.assertNotNull(output);
        Assertions.assertEquals(file, output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getNameTest() throws Exception {
        FileInfo fileInfo = new FileInfo("name", new byte[10]);
        String output = fileInfo.getName();
        Assertions.assertNotNull(output);
        Assertions.assertEquals("name", output);

        File file = new File("./abc.txt");
        fileInfo = new FileInfo(file);
        output = fileInfo.getName();
        Assertions.assertNotNull(output);
        Assertions.assertEquals("abc.txt", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getContentTest() throws Exception {
        Random random = new Random();
        byte[] content = new byte[50];
        random.nextBytes(content);
        FileInfo fileInfo = new FileInfo("name", content);
        byte[] output = fileInfo.getContent();
        Assertions.assertNotNull(output);
        Assertions.assertArrayEquals(content, output);
    }
}