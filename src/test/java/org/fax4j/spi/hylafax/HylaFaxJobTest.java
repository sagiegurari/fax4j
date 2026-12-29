package org.fax4j.spi.hylafax;

import gnu.hylafax.Job;
import org.fax4j.FaxException;
import org.fax4j.FaxJob.FaxJobPriority;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mockStatic;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class HylaFaxJobTest {
    private MockedStatic<Integer> mockInteger3;
    private MockedStatic<Long> mockLong2;
    /** The fax job to test */
    private HylaFaxJob faxJob;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        Job job = Mockito.mock(Job.class);
        mockLong2 = mockStatic(Long.class);
        mockLong2.when(() -> Long.valueOf(job.getId())).thenReturn(Long.valueOf(123));
        mockInteger3 = mockStatic(Integer.class);
        mockInteger3.when(() -> Integer.valueOf(job.getPriority())).thenReturn(Integer.valueOf(Job.PRIORITY_HIGH));
        Mockito.when(job.getDialstring()).thenReturn("123456789");
        Mockito.when(job.getFromUser()).thenReturn("TEST_SENDER_NAME");
        this.faxJob = new HylaFaxJob(job);
    }

    @AfterEach
    public void tearDown() {
        mockLong2.close();
        mockInteger3.close();
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void setIDTest() throws Exception {
        assertThrows(FaxException.class, () ->
                this.faxJob.setID("123"));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getIDTest() throws Exception {
        String output = this.faxJob.getID();
        assertNotNull(output);
        assertEquals("123", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getPriorityTest() throws Exception {
        FaxJobPriority output = this.faxJob.getPriority();
        assertNotNull(output);
        assertEquals(FaxJobPriority.HIGH_PRIORITY, output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getTargetAddressTest() throws Exception {
        String output = this.faxJob.getTargetAddress();
        assertNotNull(output);
        assertEquals("123456789", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getTargetNameTest() throws Exception {
        String output = this.faxJob.getTargetName();
        assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getSenderNameTest() throws Exception {
        String output = this.faxJob.getSenderName();
        assertNotNull(output);
        assertEquals("TEST_SENDER_NAME", output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getSenderFaxNumberTest() throws Exception {
        String output = this.faxJob.getSenderFaxNumber();
        assertNull(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getSenderEmailTest() throws Exception {
        String output = this.faxJob.getSenderEmail();
        assertNull(output);
    }
}