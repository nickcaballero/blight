package com.idklabs.blight.master.netty;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Sets;
import com.idklabs.blight.master.Master;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.InetSocketAddress;
import java.util.Set;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author nick.caballero
 */
public class NettyServer {

    private static final Logger LOGGER = LoggerFactory.getLogger(NettyServer.class);

    private final InetSocketAddress socketAddress;
    private final Set<NettyClient> clients;
    private final ServerBootstrap boot;
    private final NioEventLoopGroup acceptGroup;
    private final NioEventLoopGroup connectGroup;

    private final AtomicBoolean bindState;
    private Master master;
    private ChannelFuture bindFuture;

    public NettyServer(InetSocketAddress socketAddress, Master master) throws Exception {
        this.master = master;
        this.clients = Sets.newConcurrentHashSet();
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

        NettyClient client = new NettyClient(this);
        pipeline.addLast(client);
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
                acceptGroup.shutdownGracefully().awaitUninterruptibly();
                connectGroup.shutdownGracefully().awaitUninterruptibly();
                bindFuture.channel().closeFuture().sync().awaitUninterruptibly();
            }
        }
    }

    @VisibleForTesting
    public void setMaster(Master master) {
        this.master = master;
    }

    protected void addClient(NettyClient client) {
        master.addClient(client);
        clients.add(client);
    }

    protected void removeClient(NettyClient client) {
        master.removeClient(client);
        clients.remove(client);
    }
}
