package com.idklabs.blight.master.rest.websocket.master;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.eventbus.Subscribe;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.model.event.NodeConnection;
import com.idklabs.blight.master.websocket.AbstractEndpoint;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketClose;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketConnect;
import org.eclipse.jetty.websocket.api.annotations.WebSocket;

import java.io.IOException;

/**
 * @author nick.caballero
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
    }

    @OnWebSocketClose
    public void onClose(int code, String reason) {
        master.getMasterEventBus().unregister(this);
    }
}
