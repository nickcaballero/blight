package com.idklabs.blight.shared.netty;

import com.google.common.base.Predicate;
import com.google.protobuf.Message;
import com.idklabs.blight.shared.MessageConsumer;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.function.BiConsumer;

/**
 * Created by nick.caballero on 8/21/15.
 */
public abstract class MessageHandler<P extends MessageHandler> extends SimpleChannelInboundHandler<Message> implements MessageConsumer<P> {

    protected Logger logger = LoggerFactory.getLogger(getClass());
    protected ChannelHandlerContext ctx;
    protected DefaultMessageConsumer<P> messageConsumer;

    @SuppressWarnings("unchecked")
    public MessageHandler() {
        this.messageConsumer = new DefaultMessageConsumer<>((P) this);
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        this.ctx = ctx;
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void channelRead0(ChannelHandlerContext channelHandlerContext, Message message) throws Exception {
        messageConsumer.consume(message);
    }

    public void write(Message message) throws Exception {
        ctx.writeAndFlush(message).sync();
    }

    @Override
    public void addConsumer(Predicate<Message> predicate, BiConsumer<P, Message> consumer) {
        messageConsumer.addConsumer(predicate, consumer);
    }

    public SocketAddress getAddress() {
        return ctx.channel().remoteAddress();
    }
}
