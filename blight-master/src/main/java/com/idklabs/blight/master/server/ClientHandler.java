package com.idklabs.blight.master.server;

import java.net.SocketAddress;

import com.idklabs.blight.shared.MessageHandler;
import io.netty.channel.ChannelHandlerContext;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class ClientHandler extends MessageHandler<Client> {

    private final Server server;
    private final SocketAddress remoteAddress;

    public ClientHandler(Server server, SocketAddress remoteAddress) {
        this.server = server;
        this.remoteAddress = remoteAddress;
    }

    @Override
    public void channelActive(ChannelHandlerContext ctx) throws Exception {
        super.channelActive(ctx);
        server.addClient(peer);
    }

    @Override
    protected Client makePeer(ChannelHandlerContext ctx) {
        return new Client(remoteAddress, this);
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        super.channelInactive(ctx);
        server.removeClient(remoteAddress);
    }
}
