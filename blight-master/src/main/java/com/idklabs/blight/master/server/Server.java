package com.idklabs.blight.master.server;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.protobuf.Message;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.shared.MessageConsumer;
import com.idklabs.blight.shared.PipelineUtil;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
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
    private final Set<Client> clients;
    private final ServerBootstrap boot;
    private final Map<Predicate<Message>, BiConsumer<Client, Message>> consumers;
    private final Master master;
    private final NioEventLoopGroup acceptGroup;
    private final NioEventLoopGroup connectGroup;

    private final AtomicBoolean bindState;
    private ChannelFuture bindFuture;

    public Server(InetSocketAddress socketAddress, Master master) throws Exception {
        this.master = master;
        this.clients = Sets.newConcurrentHashSet();
        this.consumers = Maps.newHashMap();
        this.socketAddress = socketAddress;

        final ThreadFactory connectFactory = new DefaultThreadFactory("server-connect");
        final ThreadFactory acceptFactory = new DefaultThreadFactory("server-accept");

        acceptGroup = new NioEventLoopGroup(1, acceptFactory, NioUdtProvider.BYTE_PROVIDER);
        connectGroup = new NioEventLoopGroup(1, connectFactory, NioUdtProvider.BYTE_PROVIDER);
        boot = new ServerBootstrap();
        bindState = new AtomicBoolean();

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
        synchronized (bindState) {
            if (bindState.get()) {
                throw new IllegalStateException("Already started");
            }

            bindState.set(true);
            try {
                bindFuture = boot.bind(socketAddress.getPort()).sync();
            } catch (Exception e) {
                bindState.set(false);
            } finally {
                bindState.notifyAll();
            }
        }
    }

    public void stop() throws InterruptedException {
        synchronized (bindState) {
            if (bindState.get()) {
                LOGGER.info("Starting shutdown of server");

                if (bindFuture == null) {
                    LOGGER.info("Waiting for server to settle");
                    bindState.wait();
                }

                bindFuture.channel().close().awaitUninterruptibly();
                acceptGroup.shutdownGracefully();
                connectGroup.shutdownGracefully();

                bindFuture.channel().closeFuture().sync();

                // Wait for UDT native to stop
                Thread.sleep(TimeUnit.SECONDS.toMillis(5));
            }
        }
    }

    protected void addClient(Client client) {
        master.addClient(client);
        clients.add(client);
    }

    protected void removeClient(Client client) {
        master.removeClient(client);
        clients.remove(client);
    }

    @Override
    public void addConsumer(Predicate<Message> predicate, BiConsumer<Client, Message> consumer) {
        consumers.put(predicate, consumer);
        clients.stream().map(Client::getHandler)
                        .forEach(clientHandler -> clientHandler.addConsumer(predicate, consumer));
    }
}
