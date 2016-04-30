package com.idklabs.blight.master.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.idklabs.blight.master.consume.NodeConsumeController;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class Node {

    private final Client client;
    private final String id;

    private final NodeConsumeController consumeController;
    private final String asString;

    public Node(Client client) {
        this.id = UUID.randomUUID().toString();
        this.client = client;
        this.asString = "[" + id + "|" + client + "]";
        this.consumeController = new NodeConsumeController(this);
    }

    @JsonProperty
    public String getId() {
        return id;
    }

    @JsonProperty
    public SocketAddress getAddress() {
        return client.getAddress();
    }

    @JsonIgnore
    public Client getClient() {
        return client;
    }

    @JsonIgnore
    public NodeConsumeController getConsumeController() {
        return consumeController;
    }

    @Override
    public String toString() {
        return asString;
    }
}
