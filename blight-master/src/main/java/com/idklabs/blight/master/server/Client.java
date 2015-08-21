package com.idklabs.blight.master.server;

import org.apache.mina.core.session.IoSession;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class Client {

    private final IoSession session;

    public Client(IoSession session) {
        this.session = session;
    }

    public IoSession getSession() {
        return session;
    }
}
