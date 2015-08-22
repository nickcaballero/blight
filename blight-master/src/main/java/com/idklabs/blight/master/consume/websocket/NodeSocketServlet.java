package com.idklabs.blight.master.consume.websocket;

import java.util.Map;

import io.dropwizard.setup.Environment;
import org.eclipse.jetty.websocket.servlet.ServletUpgradeRequest;
import org.eclipse.jetty.websocket.servlet.ServletUpgradeResponse;
import org.eclipse.jetty.websocket.servlet.WebSocketCreator;
import org.eclipse.jetty.websocket.servlet.WebSocketServlet;
import org.eclipse.jetty.websocket.servlet.WebSocketServletFactory;
import org.glassfish.jersey.uri.UriTemplate;

import com.google.common.collect.Maps;
import com.idklabs.blight.master.Master;
import com.idklabs.blight.master.Node;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class NodeSocketServlet extends WebSocketServlet implements WebSocketCreator {

    private final Master master;
    private final Environment environment;
    private final UriTemplate uriTemplate;

    public NodeSocketServlet(Master master, Environment environment) {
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
        Node node = master.getNodeById(id);
        if (node != null) {
            return new NodeConsumeEndpoint(master, environment.getObjectMapper(), node);
        } else {
            throw new IllegalArgumentException("Node not found: " + id);
        }
    }
}
