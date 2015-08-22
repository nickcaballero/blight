package com.idklabs.blight.master.server;

import com.google.protobuf.Message;

import java.net.SocketAddress;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class Client {

    private final SocketAddress remoteAddress;
    private final ClientHandler handler;

    public Client(SocketAddress remoteAddress, ClientHandler handler) {
        this.remoteAddress = remoteAddress;
        this.handler = handler;
    }

    public SocketAddress getRemoteAddress() {
        return remoteAddress;
    }

    public void write(Message message) {
        try {
            handler.write(message);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
