package com.idklabs.blight.master.rest.websocket.master;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.eventbus.Subscribe;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.Node;
import com.idklabs.blight.master.server.event.NodeConnection;
import com.idklabs.blight.master.websocket.AbstractEndpoint;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketClose;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketConnect;
import org.eclipse.jetty.websocket.api.annotations.WebSocket;

import java.io.IOException;
import java.util.Collection;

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
    public void onConnect(Session session) {
        setSession(session);
        master.getMasterEventBus().register(this);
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
}
