package com.idklabs.blight.master.rest.websocket.master;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.eventbus.Subscribe;
import com.hazelcast.core.ICountDownLatch;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.model.Node;
import com.idklabs.blight.master.model.event.NodeConnection;
import com.idklabs.blight.master.websocket.AbstractEndpoint;
import com.idklabs.blight.master.websocket.Rpc;
import org.apache.commons.lang3.RandomStringUtils;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketClose;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketConnect;
import org.eclipse.jetty.websocket.api.annotations.WebSocket;

import java.io.IOException;

/**
 * Created by nick.caballero on 8/22/15.
 */
@WebSocket
public class MasterEndpoint extends AbstractEndpoint {

    private final Master master;

    public MasterEndpoint(Master master, ObjectMapper objectMapper) {
        super(objectMapper);
        this.master = master;
    }

    @Subscribe
    public void handleReadingEvent(NodeConnection nodeConnection) throws IOException {
        sendMessage(nodeConnection);
    }

    @OnWebSocketConnect
    public void onConnect(Session session) throws IOException {
        setSession(session);
        master.getMasterEventBus().register(this);

        // Inform client of current nodes
        handleNodeRequest();
    }

    @OnWebSocketClose
    public void onClose(int code, String reason) {
        master.getMasterEventBus().unregister(this);
    }

    @Handler("nodes")
    public void handleNodeRequest() throws IOException {
        for (Node node : master.getNodes()) {
            sendMessage(new NodeConnection(node, NodeConnection.State.CONNECTED));
        }
    }

    @Handler("latch/create")
    public LatchRpc handleLatchCreate(LatchRpc rpc) {
        String id = RandomStringUtils.randomAlphanumeric(10);
        ICountDownLatch latch = master.getHazelcast().getCountDownLatch(id);
        latch.trySetCount(1);
        rpc.setPayload(id);
        return rpc;
    }

    @Handler("latch/release")
    public void handleLatchRelease(String id) {
        ICountDownLatch latch = master.getHazelcast().getCountDownLatch(id);
        latch.countDown();
        latch.destroy();
    }

    public static class LatchRpc extends Rpc<String> {
    }
}
