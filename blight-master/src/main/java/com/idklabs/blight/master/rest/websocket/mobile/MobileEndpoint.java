package com.idklabs.blight.master.rest.websocket.mobile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.base.Predicate;
import com.google.common.base.Throwables;
import com.google.protobuf.Message;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.model.Client;
import com.idklabs.blight.master.websocket.AbstractEndpoint;
import com.idklabs.blight.shared.MessageConsumer;
import com.idklabs.blight.shared.proto.Consume;
import org.eclipse.jetty.websocket.api.Session;
import org.eclipse.jetty.websocket.api.annotations.OnWebSocketConnect;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.function.BiConsumer;

/**
 * @author nick.caballero
 */
public class MobileEndpoint extends AbstractEndpoint implements Client<MobileEndpoint>, MessageConsumer<MobileEndpoint> {

    private final Master master;
    private final DefaultMessageConsumer<MobileEndpoint> messageConsumer;

    public MobileEndpoint(Master master, ObjectMapper objectMapper) {
        super(objectMapper);
        this.master = master;
        this.messageConsumer = new DefaultMessageConsumer<>(this);
    }

    @OnWebSocketConnect
    public void onConnect(Session session) {
        setSession(session);
        master.addClient(this);
    }

    @AbstractEndpoint.Handler("consumeResponse")
    public void handleConsumeResponse(Consume.Response response) {
        messageConsumer.consume(response);
    }

    @Override
    public void write(Message message) {
        try {
            sendMessage(message);
        } catch (IOException e) {
            Throwables.propagate(e);
        }
    }

    @Override
    public InetSocketAddress getAddress() {
        return getSession().getRemoteAddress();
    }

    @Override
    public void addConsumer(Predicate<Message> predicate, BiConsumer<MobileEndpoint, Message> consumer) {
        messageConsumer.addConsumer(predicate, consumer);
    }
}
