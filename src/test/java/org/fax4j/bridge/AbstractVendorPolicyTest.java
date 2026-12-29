package org.fax4j.bridge;

import org.fax4j.FaxException;
import org.fax4j.FaxJob;
import org.fax4j.Provider;
import org.fax4j.common.Fax4JProvider;
import org.fax4j.spi.FaxJobImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test Class
 * 
 * @author Sagie Gur-Ari
 */
public class AbstractVendorPolicyTest {
    /** The vendor policy to test */
    private AbstractVendorPolicy policy;

    /**
     * Sets up the test objects.
     * 
     * @throws Exception
     *             Any exception
     */
    @BeforeEach
    public void setUp() throws Exception {
        this.policy = new AbstractVendorPolicy(Fax4JProvider.FAX4J_PROVIDER) {
            @Override
            protected void initializeImpl() {
                // empty
            }

            @Override
            protected boolean invokePolicyForRequestImpl(Object requestDataHolder) {
                return true;
            }

            @Override
            protected boolean invokePolicyForResponseImpl(Object requestDataHolder, FaxJob faxJob) {
                return true;
            }
        };
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void nullProviderTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            this.policy = new AbstractVendorPolicy(null) {
                @Override
                protected void initializeImpl() {
                    // empty
                }

                @Override
                protected boolean invokePolicyForRequestImpl(Object requestDataHolder) {
                    return true;
                }

                @Override
                protected boolean invokePolicyForResponseImpl(Object requestDataHolder, FaxJob faxJob) {
                    return true;
                }
            };
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeAgainTest() throws Exception {
        assertThrows(FaxException.class, () -> {
            this.policy.initialize(new Object());
            this.policy.initialize(new Object());
        });
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void initializeNullFlowOwnerTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.policy.initialize(null));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getProviderTest() throws Exception {
        Provider output = this.policy.getProvider();
        Assertions.assertEquals(Fax4JProvider.FAX4J_PROVIDER, output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void getFlowOwnerTest() throws Exception {
        Object output = this.policy.getFlowOwner();
        Assertions.assertNull(output);
        Object owner = new Object();
        this.policy.initialize(owner);
        output = this.policy.getFlowOwner();
        Assertions.assertNotNull(output);
        Assertions.assertEquals(owner, output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void invokePolicyForRequestNullRequestDataHolderTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.policy.invokePolicyForRequest(null));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void invokePolicyForRequestValidTest() throws Exception {
        boolean output = this.policy.invokePolicyForRequest(new Object());
        Assertions.assertTrue(output);
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void invokePolicyForResponseNullRequestDataHolderTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.policy.invokePolicyForResponse(null, new FaxJobImpl()));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void invokePolicyForResponseNullFaxJobTest() throws Exception {
        assertThrows(FaxException.class, () ->
            this.policy.invokePolicyForResponse(new Object(), null));
    }

    /**
     * Test
     * 
     * @throws Exception
     *             Any exception
     */
    @Test
    public void invokePolicyForResponseValidTest() throws Exception {
        boolean output = this.policy.invokePolicyForResponse(new Object(), new FaxJobImpl());
        Assertions.assertTrue(output);
    }
}