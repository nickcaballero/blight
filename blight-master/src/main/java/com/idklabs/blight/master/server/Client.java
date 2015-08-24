package com.idklabs.blight.master.server;

import com.google.protobuf.Message;

import java.net.SocketAddress;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class Client {

    private final ClientHandler handler;

    public Client(ClientHandler handler) {
        this.handler = handler;
    }

    public SocketAddress getAddress() {
        return handler.getAddress();
    }

    public void write(Message message) {
        try {
            handler.write(message);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public ClientHandler getHandler() {
        return handler;
    }

    @Override
    public String toString() {
        return getAddress().toString();
    }
}
