package com.idklabs.blight.master.rest.websocket.master;

import com.idklabs.blight.master.Master;
import io.dropwizard.setup.Environment;
import org.eclipse.jetty.websocket.servlet.ServletUpgradeRequest;
import org.eclipse.jetty.websocket.servlet.ServletUpgradeResponse;
import org.eclipse.jetty.websocket.servlet.WebSocketCreator;
import org.eclipse.jetty.websocket.servlet.WebSocketServlet;
import org.eclipse.jetty.websocket.servlet.WebSocketServletFactory;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class MasterServlet extends WebSocketServlet implements WebSocketCreator {

    private final Master master;
    private final Environment environment;

    public MasterServlet(Master master, Environment environment) {
        this.master = master;
        this.environment = environment;
    }

    @Override
    public void configure(WebSocketServletFactory webSocketServletFactory) {
        webSocketServletFactory.setCreator(this);
    }

    @Override
    public Object createWebSocket(ServletUpgradeRequest servletUpgradeRequest,
                                  ServletUpgradeResponse servletUpgradeResponse) {
        return new MasterEndpoint(master, environment.getObjectMapper());
    }

}
