package com.idklabs.blight.master.model;

import com.google.protobuf.Message;
import com.idklabs.blight.shared.MessageConsumer;

import java.net.InetSocketAddress;
import java.net.SocketAddress;

/**
 * @author nick.caballero
 */
public interface Client<T extends Client> extends MessageConsumer<T> {
    void write(Message message) throws Exception;

    SocketAddress getAddress();
}
