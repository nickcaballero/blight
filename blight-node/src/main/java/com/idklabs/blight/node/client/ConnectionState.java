package com.idklabs.blight.node.client;

/**
 * Created by nick.caballero on 8/24/15.
 */
public class ConnectionState {
    public enum State {
        CONNECTED, CONNECTING, DISCONNECTED
    }

    private State state;

    public ConnectionState(State state) {
        this.state = state;
    }

    public State getState() {
        return state;
    }
}
