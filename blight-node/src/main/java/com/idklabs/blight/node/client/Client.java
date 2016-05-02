package com.idklabs.blight.node.client;

import com.google.common.base.Throwables;
import com.google.common.eventbus.EventBus;
import com.google.common.eventbus.Subscribe;
import com.idklabs.blight.shared.PipelineUtil;
import com.idklabs.blight.shared.netty.MessageHandler;
import com.idklabs.blight.shared.proto.Infra;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.udt.nio.NioUdtProvider;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.util.concurrent.DefaultThreadFactory;

import java.net.InetSocketAddress;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;


/**
 * @author nick.caballero
 */
@ChannelHandler.Sharable
public class Client extends MessageHandler<Client> {

    private boolean connecting;
    private final AtomicBoolean connectionState;
    private final EventBus eventBus;

    private final Bootstrap boot;

    public Client() throws Exception {
        final ThreadFactory connectFactory = new DefaultThreadFactory("client-connect");

        NioEventLoopGroup connectGroup = new NioEventLoopGroup(1, connectFactory, NioUdtProvider.BYTE_PROVIDER);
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
        pipeline.addLast(this);
    }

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
            Throwables.propagate(e);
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

    public boolean isConnected() {
        synchronized (connectionState) {
            return connectionState.get();
        }
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        write(Infra.Hello.getDefaultInstance());
    }

    public void subscribe(Consumer<ConnectionState> consumer) {
        eventBus.register(new Object() {
            @Subscribe
            public void consume(ConnectionState state) {
                try {
                    consumer.accept(state);
                } catch (Exception e) {
                    logger.error("Error while handling state", e);
                }
            }
        });
    }
}
