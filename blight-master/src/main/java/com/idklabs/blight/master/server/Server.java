package com.idklabs.blight.master.server;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Collection;
import java.util.Map;

import org.apache.mina.core.session.IoSession;
import org.apache.mina.transport.socket.DatagramSessionConfig;
import org.apache.mina.transport.socket.nio.NioDatagramAcceptor;

import com.google.common.collect.Maps;
import com.idklabs.blight.shared.MessageHandler;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class Server extends MessageHandler {

    private final InetSocketAddress socketAddress;
    private final NioDatagramAcceptor acceptor;
    private final Map<SocketAddress, Client> clients;

    public Server(InetSocketAddress socketAddress) throws IOException {
        this.clients = Maps.newConcurrentMap();
        this.socketAddress = socketAddress;
        this.acceptor = new NioDatagramAcceptor();
        basicConfiguration(acceptor);

        DatagramSessionConfig sessionConfig = acceptor.getSessionConfig();
        sessionConfig.setReuseAddress(true);
    }

    public void accept() throws IOException {
        acceptor.bind(socketAddress);
    }

    @Override
    public void sessionCreated(IoSession session) throws Exception {
        SocketAddress remoteAddress = session.getRemoteAddress();
        addClient(remoteAddress, session);
    }

    @Override
    public void sessionClosed(IoSession session) throws Exception {
        SocketAddress remoteAddress = session.getRemoteAddress();
        removeClient(remoteAddress);
    }

    private void addClient(SocketAddress remoteAddress, IoSession session) {
        logger.info("Hello client: {}", remoteAddress);
        clients.put(remoteAddress, new Client(session));
    }

    private void removeClient(SocketAddress remoteAddress) {
        logger.info("Goodbye client: {}", remoteAddress);
        clients.remove(remoteAddress);
    }

    public Collection<Client> getClients() {
        return clients.values();
    }
}
