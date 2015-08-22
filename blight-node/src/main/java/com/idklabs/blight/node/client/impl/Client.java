package com.idklabs.blight.node.client.impl;

import java.net.InetSocketAddress;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.BiConsumer;

import com.google.common.base.Predicate;
import com.google.common.util.concurrent.AbstractFuture;
import com.google.common.util.concurrent.Futures;
import com.google.protobuf.Message;
import com.idklabs.blight.node.client.NodeClient;
import com.idklabs.blight.node.client.NodeServer;
import com.idklabs.blight.shared.PipelineUtil;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.udt.nio.NioUdtProvider;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.util.concurrent.DefaultThreadFactory;


/**
 * Created by nick.caballero on 8/20/15.
 */
public class Client implements NodeClient {

    private final Object connectionLock;
    private boolean connecting;
    private boolean connected;

    private final Bootstrap boot;
    private final Handler handler;
    private Future<Boolean> disconnectFuture;
    private final NioEventLoopGroup connectGroup;

    public Client() throws Exception {
        this.connectionLock = new Object();

        final ThreadFactory connectFactory = new DefaultThreadFactory("client-connect");

        connectGroup = new NioEventLoopGroup(1, connectFactory, NioUdtProvider.BYTE_PROVIDER);
        handler = new Handler();
        boot = new Bootstrap();

        boot.group(connectGroup).channelFactory(NioUdtProvider.BYTE_CONNECTOR);
        boot.handler(new ChannelInitializer<Channel>() {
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
        pipeline.addLast(handler);
    }

    @Override
    public void connect(InetSocketAddress serverAddress) throws Exception {
        synchronized (connectionLock) {
            if (connecting || isConnected()) {
                throw new IllegalStateException("Already connected");
            }
            connecting = true;
        }

        ChannelFuture channelFuture = boot.connect(serverAddress);
        channelFuture.addListener(f -> {
            synchronized (connectionLock) {
                connecting = false;
                connected = f.isSuccess();
                disconnectFuture = new DisconnectFuture();
                connectionLock.notifyAll();
            }
        });
        channelFuture.sync();

        ChannelFuture closeFuture = channelFuture.channel().closeFuture();
        closeFuture.addListener(f -> {
            synchronized (connectionLock) {
                connecting = false;
                connected = false;
                disconnectFuture = Futures.immediateFuture(true);
                connectionLock.notifyAll();
            }
        });
    }

    @Override
    public boolean isConnected() {
        return connected;
    }

    @Override
    public Future<Boolean> disconnectFuture() {
        return disconnectFuture;
    }

    @Override
    public boolean isConnecting() {
        return connecting;
    }

    @Override
    public void send(Message message) throws Exception {
        if (!isConnected()) {
            throw new IllegalStateException("Not connected");
        }
        handler.write(message);
    }

    @Override
    public void addConsumer(Predicate<Message> predicate,
                    BiConsumer<NodeServer, Message> consumer) {
        handler.addConsumer(predicate, consumer);
    }

    private class DisconnectFuture extends AbstractFuture<Boolean> {

        @Override
        public Boolean get() throws InterruptedException, ExecutionException {
            synchronized (connectionLock) {
                while (connected) {
                    connectionLock.wait();
                }
            }
            return true;
        }

        @Override
        public Boolean get(long timeout, TimeUnit unit)
                        throws InterruptedException, TimeoutException, ExecutionException {
            synchronized (connectionLock) {
                while (connected) {
                    connectionLock.wait(unit.toMillis(timeout));
                }
            }
            return true;
        }
    }
}
