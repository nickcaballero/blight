package com.idklabs.blight.master.server;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Map;
import java.util.concurrent.ThreadFactory;
import java.util.function.BiConsumer;

import com.idklabs.blight.master.Master;
import io.netty.channel.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import com.google.protobuf.Message;
import com.idklabs.blight.shared.MessageConsumer;
import com.idklabs.blight.shared.PipelineUtil;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.udt.nio.NioUdtProvider;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.util.concurrent.DefaultThreadFactory;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class Server implements MessageConsumer<Client> {

    private static final Logger LOGGER = LoggerFactory.getLogger(Server.class);

    private final InetSocketAddress socketAddress;
    private final Map<SocketAddress, Client> clients;
    private final ServerBootstrap boot;
    private final Map<Predicate<Message>, BiConsumer<Client, Message>> consumers;
    private final Master master;
    private final NioEventLoopGroup acceptGroup;
    private final NioEventLoopGroup connectGroup;

    private ChannelFuture closeFuture;

    public Server(InetSocketAddress socketAddress, Master master) throws Exception {
        this.master = master;
        this.clients = Maps.newConcurrentMap();
        this.consumers = Maps.newHashMap();
        this.socketAddress = socketAddress;

        final ThreadFactory connectFactory = new DefaultThreadFactory("server-connect");
        final ThreadFactory acceptFactory = new DefaultThreadFactory("server-accept");

        acceptGroup = new NioEventLoopGroup(1, acceptFactory, NioUdtProvider.BYTE_PROVIDER);
        connectGroup = new NioEventLoopGroup(1, connectFactory, NioUdtProvider.BYTE_PROVIDER);
        boot = new ServerBootstrap();

        boot.group(acceptGroup, connectGroup).channelFactory(NioUdtProvider.BYTE_ACCEPTOR)
                        .option(ChannelOption.SO_BACKLOG, 10)
                        .handler(new LoggingHandler(LogLevel.TRACE))
                        .childHandler(new ChannelInitializer<Channel>() {
                            @Override
                            public void initChannel(final Channel ch) throws Exception {
                                initializeChannel(ch);
                            }
                        });
    }

    private void initializeChannel(Channel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        PipelineUtil.configureProtocolBufferHandler(pipeline);
        pipeline.addLast(new LoggingHandler(LogLevel.TRACE));

        ClientHandler clientHandler = new ClientHandler(this);
        consumers.forEach(clientHandler::addConsumer);
        pipeline.addLast(clientHandler);
    }

    public void accept() throws Exception {
        if (closeFuture != null && !closeFuture.isDone()) {
            throw new IllegalStateException("Already started");
        }
        final ChannelFuture future = boot.bind(socketAddress.getPort()).sync();
        closeFuture = future.channel().closeFuture();
    }

    protected void addClient(Client client) {
        master.addClient(client);
    }

    protected void removeClient(Client client) {
        master.removeClient(client);
    }

    @Override
    public void addConsumer(Predicate<Message> predicate, BiConsumer<Client, Message> consumer) {
        consumers.put(predicate, consumer);
    }
}
