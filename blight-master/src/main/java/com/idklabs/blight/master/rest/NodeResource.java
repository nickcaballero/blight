package com.idklabs.blight.master.rest;

import java.util.Collection;

import javax.ws.rs.GET;
import javax.ws.rs.Path;

import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.Node;

/**
 * Created by nick.caballero on 8/21/15.
 */
@Path("/node")
public class NodeResource {

    private final Master master;

    public NodeResource(Master master) {
        this.master = master;
    }

    @GET
    public Collection<Node> getNodes() {
        return master.getNodes();
    }
}
