package com.idklabs.blight.master;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.eventbus.EventBus;
import com.google.protobuf.Message;
import com.hazelcast.core.HazelcastInstance;
import com.idklabs.blight.master.consume.NodeConsumeResponse;
import com.idklabs.blight.master.model.Client;
import com.idklabs.blight.master.model.Node;
import com.idklabs.blight.master.model.event.NodeConnection;
import com.idklabs.blight.master.netty.NettyClient;
import com.idklabs.blight.master.netty.NettyServer;
import com.idklabs.blight.shared.MessageConsumer;
import com.idklabs.blight.shared.proto.Consume;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/**
 * @author nick.caballero
 */
public class Master implements MessageConsumer<Client> {

    private static final Logger LOGGER = LoggerFactory.getLogger(Master.class);

    private final NettyServer server;
    private final EventBus sensorReadingEventBus;
    private final EventBus masterEventBus;
    private final Map<Client, Node> nodes;
    private final Multimap<Predicate<Message>, BiConsumer<Client, Message>> consumers;
    private final HazelcastInstance hazelcastInstance;

    public Master(InetSocketAddress socketAddress, HazelcastInstance hazelcastInstance) throws Exception {
        this.server = new NettyServer(socketAddress, this);
        this.sensorReadingEventBus = new EventBus("sensor-readings");
        this.masterEventBus = new EventBus("master");
        this.nodes = Maps.newConcurrentMap();
        this.consumers = ArrayListMultimap.create();
        this.hazelcastInstance = hazelcastInstance;

        this.addConsumer(Consume.Response.class, (client, reading) -> {
            Node node = nodes.get(client);
            if (node == null) {
                LOGGER.warn("Orphan reading for client {}", client.getAddress());
                return;
            }
            sensorReadingEventBus.post(new NodeConsumeResponse(node, reading));
        });
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addConsumer(Predicate<Message> predicate, BiConsumer<Client, Message> consumer) {
        synchronized (consumers) {
            consumers.put(predicate, consumer);
        }
        synchronized (nodes) {
            nodes.values().stream().map(Node::getClient).forEach(client -> client.addConsumer(predicate, consumer));
        }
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

    public NettyServer getServer() {
        return server;
    }

    public HazelcastInstance getHazelcastInstance() {
        return hazelcastInstance;
    }

    @SuppressWarnings("unchecked")
    public void addClient(Client client) {
        Node node = asNode(client);
        synchronized (nodes) {
            nodes.put(client, node);
            postConnectionState(node, NodeConnection.State.CONNECTED);
        }
        synchronized (consumers) {
            consumers.entries().forEach(entry -> client.addConsumer(entry.getKey(), entry.getValue()));
        }
    }

    public void removeClient(NettyClient client) {
        synchronized (nodes) {
            Node node = nodes.remove(client);
            postConnectionState(node, NodeConnection.State.DISCONNECTED);
        }
    }

    private void postConnectionState(Node node, NodeConnection.State state) {
        NodeConnection event = new NodeConnection(node, state);
        getMasterEventBus().post(event);
    }

    public Optional<Node> getNodeById(String id) {
        synchronized (nodes) {
            return nodes.values().stream().filter(node -> id.equals(node.getId())).findFirst();
        }
    }

    public void stop() throws InterruptedException {
        server.stop();
    }
}
