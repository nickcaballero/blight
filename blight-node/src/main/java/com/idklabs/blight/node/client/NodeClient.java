package com.idklabs.blight.node.client;

import java.net.InetSocketAddress;
import java.util.function.Consumer;

import com.google.protobuf.Message;
import com.idklabs.blight.shared.MessageConsumer;

/**
 * Created by nick.caballero on 8/21/15.
 */
public interface NodeClient extends MessageConsumer<NodeServer> {
    void connect(InetSocketAddress serverAddress);

    boolean isConnected();

    void subscribe(Consumer<ConnectionState> consumer);

    void send(Message message);
}
