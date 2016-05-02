package com.idklabs.blight.master.rest;

import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.model.Node;
import com.idklabs.blight.shared.proto.Script;

import javax.ws.rs.GET;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.Collection;
import java.util.Optional;

/**
 * @author nick.caballero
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

    @PUT
    @Path("{id}/script")
    public void handleScriptRequest(@PathParam("id") String id, Script.ScriptExec scriptExec) throws Exception {
        getNode(id).getClient().write(scriptExec);
    }

    private Node getNode(String id) {
        Optional<Node> node = master.getNodeById(id);
        if(!node.isPresent()) {
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
        return node.get();
    }
}
