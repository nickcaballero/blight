package com.idklabs.blight.master;

import com.idklabs.blight.master.server.Client;

import java.net.SocketAddress;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class Node {

    private final Client client;

    public Node(Client client) {
        this.client = client;
    }

    public SocketAddress getAddress() {
        return client.getSession().getRemoteAddress();
    }
}
