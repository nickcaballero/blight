package com.idklabs.blight.master;

import com.google.common.collect.Maps;
import com.google.common.eventbus.EventBus;
import com.idklabs.blight.master.consume.NodeConsumeResponse;
import com.idklabs.blight.master.server.Client;
import com.idklabs.blight.master.server.Server;
import com.idklabs.blight.master.server.event.NodeConnection;
import com.idklabs.blight.shared.proto.Consume;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.Map;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class Master {

    private static final Logger LOGGER = LoggerFactory.getLogger(Master.class);

    private final Server server;
    private final EventBus sensorReadingEventBus;
    private final EventBus masterEventBus;
    private final Map<Client, Node> nodes;

    public Master(InetSocketAddress socketAddress) throws Exception {
        this.server = new Server(socketAddress, this);
        this.sensorReadingEventBus = new EventBus("sensor-readings");
        this.masterEventBus = new EventBus("master");
        this.nodes = Maps.newConcurrentMap();

        server.addConsumer(Consume.Response.class, (client, reading) -> {
            Node node = nodes.get(client);
            if (node == null) {
                LOGGER.warn("Orphan reading for client {}", client.getAddress());
                return;
            }
            sensorReadingEventBus.post(new NodeConsumeResponse(node, reading));
        });
    }

    public void start() throws Exception {
        server.accept();
    }

    public Collection<Node> getNodes() {
        return nodes.values();
    }

    public EventBus getSensorReadingEventBus() {
        return sensorReadingEventBus;
    }

    public EventBus getMasterEventBus() {
        return masterEventBus;
    }

    public Node asNode(Client client) {
        return new Node(client);
    }

    public Server getServer() {
        return server;
    }

    public void addClient(Client client) {
        Node node = asNode(client);
        nodes.put(client, node);
        postConnectionState(node, NodeConnection.State.CONNECTED);
    }


    public void removeClient(Client client) {
        Node node = nodes.remove(client);
        postConnectionState(node, NodeConnection.State.DISCONNECTED);
    }

    private void postConnectionState(Node node, NodeConnection.State state) {
        NodeConnection event = new NodeConnection(node, state);
        getMasterEventBus().post(event);
    }

    public Node getNodeById(String id) {
        return nodes.values().stream().filter(node -> id.equals(node.getId())).findFirst()
                        .orElse(null);
    }

    public Node getNodeByClient(Client client) {
        return nodes.values().stream().filter(node -> client == node.getClient()).findFirst()
                        .orElse(null);
    }

    public void stop() throws InterruptedException {
        server.stop();
    }
}
