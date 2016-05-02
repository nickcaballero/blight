package com.idklabs.blight.integration;

import static com.idklabs.blight.shared.TestUtil.lockingTest;
import static com.idklabs.blight.shared.TestUtil.unlockRealAnswer;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

import com.google.common.collect.Iterables;
import com.hazelcast.core.HazelcastInstance;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.model.Node;
import com.idklabs.blight.node.AbstractNodeTest;
import com.idklabs.blight.node.client.Client;
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.mockito.Mockito;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;

/**
 * @author nick.caballero
 */
@Ignore
public class AbstractIntegrationTest extends AbstractNodeTest {

    protected Master master;
    protected InetSocketAddress serverAddress;
    protected HazelcastInstance hazelcastInstance;

    @Override
    @Before
    public void setUp() throws Exception {
        super.setUp();

        ServerSocket tempSocket = new ServerSocket(0);
        serverAddress = new InetSocketAddress(InetAddress.getLocalHost(),
                tempSocket.getLocalPort());
        tempSocket.close();

        hazelcastInstance = mockHazelcastInstance();
        master = spy(new Master(serverAddress, hazelcastInstance));
        master.getServer().setMaster(master);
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
        lockingTest(value -> {
            doAnswer(unlockRealAnswer(value)).when(master).addClient(any(com.idklabs.blight.master.model.Client.class));
            startClient();
        }).assertTrue();
    }

    @Override
    protected Client mockClient() throws Exception {
        return Mockito.spy(Client.class);
    }

    protected HazelcastInstance mockHazelcastInstance() {
        return mock(HazelcastInstance.class);
    }

    protected Node getConnectedNode() {
        return Iterables.getOnlyElement(master.getNodes());
    }

}
