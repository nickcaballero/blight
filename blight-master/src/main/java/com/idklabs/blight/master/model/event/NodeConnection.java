package com.idklabs.blight.master.model.event;

import com.idklabs.blight.master.model.Node;

/**
 * @author nick.caballero
 */
public class NodeConnection {

    public enum State {
        CONNECTED, DISCONNECTED;
    }

    private final Node node;
    private final State state;

    public NodeConnection(Node node, State state) {
        this.node = node;
        this.state = state;
    }

    public Node getNode() {
        return node;
    }

    public State getState() {
        return state;
    }
}