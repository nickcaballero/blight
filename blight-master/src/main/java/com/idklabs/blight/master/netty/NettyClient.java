package com.idklabs.blight.master.netty;

import com.idklabs.blight.master.model.Client;
import com.idklabs.blight.shared.netty.MessageHandler;
import io.netty.channel.ChannelHandlerContext;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class NettyClient extends MessageHandler<NettyClient> implements Client<NettyClient> {

    private final NettyServer server;

    public NettyClient(NettyServer server) {
        this.server = server;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        server.addClient(this);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);
        server.removeClient(this);
    }

}
