package com.idklabs.blight.master.server;

import java.net.SocketAddress;

import com.idklabs.blight.shared.MessageHandler;
import io.netty.channel.ChannelHandlerContext;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class ClientHandler extends MessageHandler<Client> {

    private final Server server;

    public ClientHandler(Server server) {
        this.server = server;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        server.addClient(peer);
    }

    @Override
    protected Client makePeer(ChannelHandlerContext ctx) {
        return new Client(this);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);
        server.removeClient(peer);
    }
}
