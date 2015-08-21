package com.idklabs.blight.integration;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicBoolean;

import com.idklabs.blight.shared.proto.Infra;
import org.junit.Assert;
import org.junit.Test;

import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.MasterConfiguration;
import com.idklabs.blight.node.AbstractNodeTest;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class BasicConnectionTest extends AbstractNodeTest {
    @Test
    public void testName() throws Exception {
        final AtomicBoolean test = new AtomicBoolean(false);

        InetSocketAddress serverAddress = new MasterConfiguration().getServerAddress();
        Master master = new Master(serverAddress);
        master.start();
        master.getServer().addConsumer(Infra.Hello.class, (ioSession, hello) -> {
            synchronized (test) {
                test.set(true);
                test.notifyAll();
            }
        });

        node.getClient().connect(serverAddress);
        synchronized (test) {
            test.wait(2000);
            Assert.assertTrue(test.get());
        }
    }
}
