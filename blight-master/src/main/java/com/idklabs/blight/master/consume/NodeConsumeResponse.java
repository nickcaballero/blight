package com.idklabs.blight.master.consume;

import com.idklabs.blight.master.model.Node;
import com.idklabs.blight.shared.proto.Consume;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class NodeConsumeResponse {

    private final Node node;
    private final Consume.Response response;

    public NodeConsumeResponse(Node node, Consume.Response response) {
        this.node = node;
        this.response = response;
    }

    public Node getNode() {
        return node;
    }

    public Consume.Response getResponse() {
        return response;
    }
}
