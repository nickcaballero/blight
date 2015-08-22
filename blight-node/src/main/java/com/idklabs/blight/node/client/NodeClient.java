package com.idklabs.blight.node.client;

import java.net.InetSocketAddress;
import java.util.concurrent.Future;

import com.google.protobuf.Message;
import com.idklabs.blight.shared.MessageConsumer;

/**
 * Created by nick.caballero on 8/21/15.
 */
public interface NodeClient extends MessageConsumer<NodeServer> {
    void connect(InetSocketAddress serverAddress) throws Exception;
    boolean isConnecting();
    boolean isConnected();
    Future<Boolean> disconnectFuture();
    void send(Message message) throws Exception;
}
