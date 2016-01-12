package com.idklabs.blight.master.rest;

import java.util.Collection;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;

import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.model.Node;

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
    @Produces("application/json")
    public Collection<Node> getNodes() {
        return master.getNodes();
    }
}
