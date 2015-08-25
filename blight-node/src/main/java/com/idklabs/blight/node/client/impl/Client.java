package com.idklabs.blight.node.client.impl;

import java.net.InetSocketAddress;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import com.google.common.base.Predicate;
import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import com.google.protobuf.Message;
import com.idklabs.blight.node.client.ConnectionState;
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

    private boolean connecting;
    private final AtomicBoolean connectionState;
    private final EventBus eventBus;

    private final Bootstrap boot;
    private final Handler handler;
    private final NioEventLoopGroup connectGroup;

    public Client() throws Exception {
        final ThreadFactory connectFactory = new DefaultThreadFactory("client-connect");

        connectGroup = new NioEventLoopGroup(1, connectFactory, NioUdtProvider.BYTE_PROVIDER);
        handler = new Handler();
        boot = new Bootstrap();
        connectionState = new AtomicBoolean(false);
        eventBus = new EventBus("client");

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
    public void connect(InetSocketAddress serverAddress) {
        synchronized (connectionState) {
            if (connecting || isConnected()) {
                throw new IllegalStateException("Already connected");
            }
            connecting = true;
            eventBus.post(new ConnectionState(ConnectionState.State.CONNECTING));
        }

        ChannelFuture channelFuture = boot.connect(serverAddress);
        channelFuture.addListener(f -> {
            synchronized (connectionState) {
                connecting = false;
                connectionState.set(channelFuture.isSuccess());
                connectionState.notifyAll();
                eventBus.post(new ConnectionState(ConnectionState.State.CONNECTED));
            }
        });

        try {
            channelFuture.sync();
        } catch (Exception e) {
            throw new RuntimeException("Failed to connect", e);
        }

        ChannelFuture closeFuture = channelFuture.channel().closeFuture();
        closeFuture.addListener(f -> {
            synchronized (connectionState) {
                connecting = false;
                connectionState.set(false);
                connectionState.notifyAll();
                eventBus.post(new ConnectionState(ConnectionState.State.DISCONNECTED));
            }
        });
    }

    @Override
    public boolean isConnected() {
        synchronized (connectionState) {
            return connectionState.get();
        }
    }

    @Override
    public void send(Message message) {
        if (!isConnected()) {
            throw new IllegalStateException("Not connected");
        }

        try {
            handler.write(message);
        } catch (Exception e) {
            throw new RuntimeException("Failed to write message", e);
        }
    }

    @Override
    public void addConsumer(Predicate<Message> predicate,
                    BiConsumer<NodeServer, Message> consumer) {
        handler.addConsumer(predicate, consumer);
    }

    @Override
    public void subscribe(Consumer<ConnectionState> consumer) {
        eventBus.register(new Object() {
            @Subscribe
            public void consume(ConnectionState state) {
                consumer.accept(state);
            }
        });
    }
}
