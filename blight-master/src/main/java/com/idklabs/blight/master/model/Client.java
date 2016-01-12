package com.idklabs.blight.master.model;

import com.google.protobuf.Message;
import com.idklabs.blight.shared.MessageConsumer;

/**
 * @author nick.caballero
 */
public interface Client<T extends Client> extends MessageConsumer<T> {
    void write(Message message) throws Exception;

    Object getAddress();
}
