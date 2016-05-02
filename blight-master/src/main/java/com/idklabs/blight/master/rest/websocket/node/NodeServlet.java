package com.idklabs.blight.master.rest.websocket.node;

import com.google.common.collect.Maps;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.model.Node;
import io.dropwizard.setup.Environment;
import org.eclipse.jetty.websocket.servlet.ServletUpgradeRequest;
import org.eclipse.jetty.websocket.servlet.ServletUpgradeResponse;
import org.eclipse.jetty.websocket.servlet.WebSocketCreator;
import org.eclipse.jetty.websocket.servlet.WebSocketServlet;
import org.eclipse.jetty.websocket.servlet.WebSocketServletFactory;
import org.glassfish.jersey.uri.UriTemplate;

import java.util.Map;
import java.util.Optional;

/**
 * @author nick.caballero
 */
public class NodeServlet extends WebSocketServlet implements WebSocketCreator {

    private final Master master;
    private final Environment environment;
    private final UriTemplate uriTemplate;

    public NodeServlet(Master master, Environment environment) {
        this.master = master;
        this.environment = environment;
        this.uriTemplate = new UriTemplate("/node/socket/{id}");
    }

    @Override
    public void configure(WebSocketServletFactory webSocketServletFactory) {
        webSocketServletFactory.setCreator(this);
    }

    @Override
    public Object createWebSocket(ServletUpgradeRequest servletUpgradeRequest,
                    ServletUpgradeResponse servletUpgradeResponse) {
        Map<String, String> parameters = Maps.newHashMapWithExpectedSize(1);
        String requestPath = servletUpgradeRequest.getRequestPath();
        if (uriTemplate.match(requestPath, parameters)) {
            return createSocketByNodeId(parameters.get("id"));
        } else {
            throw new IllegalArgumentException("Missing node ID");
        }
    }

    private Object createSocketByNodeId(String id) {
        Optional<Node> node = master.getNodeById(id);
        if (node.isPresent()) {
            return new NodeEndpoint(master, environment.getObjectMapper(), node.get());
        } else {
            throw new IllegalArgumentException("Node not found: " + id);
        }
    }
}
