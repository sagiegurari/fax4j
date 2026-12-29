package org.fax4j;

import org.fax4j.FaxClientActionEvent.FaxClientActionEventID;
import org.fax4j.spi.FaxJobImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class FaxClientActionEventTest {
    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void nullIDTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            FaxClientActionEvent event = new FaxClientActionEvent(null, new FaxJobImpl());
            Assertions.fail("Event should throw error: " + event);
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getIDSubmitTest() throws Exception {
        FaxClientActionEvent event = new FaxClientActionEvent(FaxClientActionEventID.SUBMIT_FAX_JOB, new FaxJobImpl());
        Assertions.assertEquals(FaxClientActionEventID.SUBMIT_FAX_JOB, event.getID());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getIDSuspendTest() throws Exception {
        FaxClientActionEvent event = new FaxClientActionEvent(FaxClientActionEventID.SUSPEND_FAX_JOB, new FaxJobImpl());
        Assertions.assertEquals(FaxClientActionEventID.SUSPEND_FAX_JOB, event.getID());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getIDResumeTest() throws Exception {
        FaxClientActionEvent event = new FaxClientActionEvent(FaxClientActionEventID.RESUME_FAX_JOB, new FaxJobImpl());
        Assertions.assertEquals(FaxClientActionEventID.RESUME_FAX_JOB, event.getID());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getIDCancelTest() throws Exception {
        FaxClientActionEvent event = new FaxClientActionEvent(FaxClientActionEventID.CANCEL_FAX_JOB, new FaxJobImpl());
        Assertions.assertEquals(FaxClientActionEventID.CANCEL_FAX_JOB, event.getID());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFaxJobTest() throws Exception {
        FaxJob faxJob = new FaxJobImpl();
        FaxClientActionEvent event = new FaxClientActionEvent(FaxClientActionEventID.SUBMIT_FAX_JOB, faxJob);
        Assertions.assertEquals(faxJob, event.getFaxJob());
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void toStringTest() throws Exception {
        FaxClientActionEvent event = new FaxClientActionEvent(FaxClientActionEventID.SUBMIT_FAX_JOB, new FaxJobImpl());
        String output = event.toString();
        Assertions.assertNotNull(output);
        Assertions.assertNotSame(Integer.valueOf(0), Integer.valueOf(output.length()));
    }
}