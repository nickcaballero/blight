package com.idklabs.blight.shared;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import com.google.protobuf.Message;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.SocketAddress;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Created by nick.caballero on 8/21/15.
 */
public abstract class MessageHandler<P> extends SimpleChannelInboundHandler<Message> {

    protected Logger logger = LoggerFactory.getLogger(getClass());
    protected ChannelHandlerContext ctx;
    protected Map<Predicate<Message>, BiConsumer<P, Message>> consumers;
    protected P peer;

    public MessageHandler() {
        this.consumers = Maps.newHashMap();
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        this.ctx = ctx;
        this.peer = makePeer(ctx);
    }

    protected abstract P makePeer(ChannelHandlerContext ctx);

    @Override
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, Message message) throws Exception {
        consumers.forEach((predicate, consumer) -> {
            if (predicate.apply(message)) {
                consumer.accept(peer, message);
            }
        });
    }

    public void write(Message message) throws InterruptedException {
        ctx.writeAndFlush(message).sync();
    }

    public void addConsumer(Predicate<Message> predicate, BiConsumer<P, Message> consumer) {
        consumers.put(predicate, consumer);
    }

    public SocketAddress getAddress() {
        return ctx.channel().remoteAddress();
    }
}
