package com.idklabs.blight.node;

import org.junit.Test;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class NodeRunnerTest extends AbstractTest {

    @Test
    public void testMain() throws Exception {
        NodeRunner.main(new String[0]);

        // synchronized (this) {
        // this.wait();
        // }
    }
}
