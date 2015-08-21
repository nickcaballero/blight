package com.idklabs.blight.node.client;

import java.net.InetSocketAddress;

import org.apache.mina.core.future.ConnectFuture;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.transport.socket.nio.NioDatagramConnector;

import com.google.protobuf.Message;
import com.idklabs.blight.shared.MessageHandler;
import com.idklabs.blight.shared.proto.Infra;


/**
 * Created by nick.caballero on 8/20/15.
 */
public class Client extends MessageHandler {

    private final NioDatagramConnector connector;
    private final Object connectionLock;
    private boolean connecting;
    private IoSession session;

    public Client() {
        connectionLock = new Object();
        connector = new NioDatagramConnector();
        basicConfiguration(connector);
    }

    public void connect(InetSocketAddress serverAddress) throws InterruptedException {
        synchronized (connectionLock) {
            if (connecting || isConnected()) {
                throw new IllegalStateException("Already connected");
            }
            connecting = true;
        }

        ConnectFuture connFuture = connector.connect(serverAddress);
        connFuture.addListener((future) -> {
            if (connFuture.isConnected()) {
                session = future.getSession();
                hello(session);
            } else {
                handleDisconnect(connFuture.getException());
            }
        });
    }

    private void hello(IoSession session) {
        session.write(Infra.Hello.newBuilder().build());
    }

    public void sessionClosed(IoSession session) throws Exception {
        logger.info("Session closed");
        handleDisconnect(null);
    }

    public void exceptionCaught(IoSession session, Throwable cause) throws Exception {
        handleDisconnect(cause);
    }

    public void inputClosed(IoSession session) throws Exception {
        logger.info("Input close");
        handleDisconnect(null);
    }

    private void handleDisconnect(Throwable exception) {
        if (exception != null) {
            logger.error("Client disconnected", exception);
        }
        synchronized (connectionLock) {
            connecting = false;
            connectionLock.notifyAll();
        }
    }

    public boolean isConnected() {
        return session != null && session.isConnected();
    }

    public boolean isConnecting() {
        return connecting;
    }

    protected Object getConnectionLock() {
        return connectionLock;
    }

    public void send(Message message) {
        if (!isConnected()) {
            throw new IllegalStateException("Not connected");
        }
        session.write(message);
    }
}
