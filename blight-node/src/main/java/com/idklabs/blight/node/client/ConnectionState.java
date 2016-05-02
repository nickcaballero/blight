package com.idklabs.blight.node.client;

/**
 * @author nick.caballero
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
