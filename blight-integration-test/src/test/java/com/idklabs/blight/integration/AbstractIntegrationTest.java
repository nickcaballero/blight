package com.idklabs.blight.integration;

import com.google.common.collect.Iterables;
import com.google.common.util.concurrent.AbstractFuture;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.model.Node;
import com.idklabs.blight.node.AbstractNodeTest;
import com.idklabs.blight.node.client.Client;
import com.idklabs.blight.shared.TestUtil;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Created by nick.caballero on 8/24/15.
 */
@Ignore
public class AbstractIntegrationTest extends AbstractNodeTest {

    protected Master master;
    protected InetSocketAddress serverAddress;

    @Override
    @Before
    public void setUp() throws Exception {
        super.setUp();

        ServerSocket tempSocket = new ServerSocket(0);
        serverAddress = new InetSocketAddress(InetAddress.getLocalHost(),
                tempSocket.getLocalPort());
        tempSocket.close();

        master = new Master(serverAddress);
    }

    @After
    public void tearDown() throws Exception {
        if (master != null) {
            master.stop();
        }
    }

    protected void startServer() throws Exception {
        master.start();
    }

    protected void startClient() throws Exception {
        node.getClient().connect(serverAddress);
    }

    protected void start() throws Exception {
        startServer();
        startClient();
        Thread.sleep(100);
        Assert.assertFalse(master.getNodes().isEmpty());
    }

    @Override
    protected Client mockClient() throws Exception {
        return Mockito.spy(Client.class);
    }

    protected Node getConnectedNode() {
        return Iterables.getOnlyElement(master.getNodes());
    }

}
