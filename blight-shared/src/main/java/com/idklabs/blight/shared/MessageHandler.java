package com.idklabs.blight.shared;

import java.util.Map;
import java.util.function.BiConsumer;

import org.apache.mina.core.service.IoHandlerAdapter;
import org.apache.mina.core.service.IoService;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolCodecFilter;
import org.apache.mina.filter.logging.LogLevel;
import org.apache.mina.filter.logging.LoggingFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.Maps;
import com.google.protobuf.Message;

/**
 * Created by nick.caballero on 8/20/15.
 */
public abstract class MessageHandler extends IoHandlerAdapter {

    private final Map<Predicate<? super Message>, BiConsumer<? super IoSession, ? super Message>> consumers =
                    Maps.newHashMap();
    protected final Logger logger;

    public MessageHandler() {
        this.logger = LoggerFactory.getLogger(getClass());
    }

    public void handleMessage(Message message, IoSession session) {
        consumers.forEach((predicate, consumer) -> {
            if (predicate.apply(message)) {
                consumer.accept(session, message);
            }
        });
    }

    public void addConsumer(Predicate<Message> predicate, BiConsumer<IoSession, Message> consumer) {
        consumers.put(predicate, consumer);
    }

    @SuppressWarnings("unchecked")
    public <T extends Message> void addConsumer(Class<T> messageType,
                    BiConsumer<IoSession, T> consumer) {
        Predicate predicate = Predicates.instanceOf(messageType);
        consumers.put(predicate, (BiConsumer<IoSession, Message>) consumer);
    }

    @Override
    public void messageReceived(IoSession session, Object message) throws Exception {
        if (message instanceof Message) {
            handleMessage((Message) message, session);
        } else {
            throw new UnsupportedOperationException("Unsupported message");
        }
    }

    protected void basicConfiguration(IoService connector) {
        connector.setHandler(this);
        if (logger.isDebugEnabled()) {
            LoggingFilter filter = new LoggingFilter();
            filter.setMessageReceivedLogLevel(LogLevel.TRACE);
            filter.setMessageSentLogLevel(LogLevel.TRACE);
            connector.getFilterChain().addLast("logging", filter);
        }
        connector.getFilterChain().addLast("codec",
                        new ProtocolCodecFilter(new ProtocolBufferCodecFactory()));
    }

}
