package com.idklabs.blight.master.rest.websocket.node;

import java.io.IOException;
import java.util.List;

import com.idklabs.blight.master.websocket.AbstractEndpoint;
import com.idklabs.blight.shared.proto.Led;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketClose;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketConnect;
import org.eclipse.jetty.websocket.api.annotations.WebSocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.eventbus.Subscribe;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.model.Node;
import com.idklabs.blight.master.consume.NodeConsumeResponse;
import com.idklabs.blight.shared.consume.TypedConsumeRequest;

/**
 * Created by nick.caballero on 8/22/15.
 */
@WebSocket
public class NodeEndpoint extends AbstractEndpoint {

    private final Master master;
    private final Node node;

    private TypedConsumeRequest request;

    public NodeEndpoint(Master master, ObjectMapper objectMapper, Node node) {
        super(objectMapper);
        this.master = master;
        this.node = node;
    }

    @Subscribe
    public void handleReadingEvent(NodeConsumeResponse nodeConsumeResponse) throws IOException {
        if (node == nodeConsumeResponse.getNode()) {
            sendMessage(nodeConsumeResponse.getResponse());
        }
    }

    @OnWebSocketConnect
    public void onConnect(Session session) {
        setSession(session);
        master.getSensorReadingEventBus().register(this);
    }

    @OnWebSocketClose
    public void onClose(int code, String reason) {
        master.getSensorReadingEventBus().unregister(this);

        if (request != null) {
            node.getConsumeController().removeRequest(request);
        }
    }

    @Handler("consume")
    public void handleConsumeRequest(TypedConsumeRequest newRequest) {
        if (request != null) {
            node.getConsumeController().removeRequest(request);
        }
        node.getConsumeController().addRequest(newRequest);
        request = newRequest;
    }

    @Handler("color")
    public void handleColorRequest(List<Led.Change> changes) throws Exception {
        Led.BatchChange batchChange = Led.BatchChange.newBuilder().addAllChanges(changes).build();
        node.getClient().write(batchChange);
    }
}
