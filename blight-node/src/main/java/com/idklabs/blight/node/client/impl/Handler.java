package com.idklabs.blight.node.client.impl;

import com.idklabs.blight.node.client.NodeServer;
import com.idklabs.blight.shared.MessageHandler;
import com.idklabs.blight.shared.proto.Infra;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;

/**
 * Created by nick.caballero on 8/21/15.
 */
@ChannelHandler.Sharable
public class Handler extends MessageHandler<NodeServer> {

    @Override
    public boolean isSharable() {
        return super.isSharable();
    }

    @Override
    protected NodeServer makePeer(ChannelHandlerContext ctx) {
        return new NodeServer() {
        };
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        write(Infra.Hello.getDefaultInstance());
    }
}
