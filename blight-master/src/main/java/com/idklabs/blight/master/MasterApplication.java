package com.idklabs.blight.master;

import com.hubspot.jackson.datatype.protobuf.ProtobufModule;
import com.idklabs.blight.master.rest.NodeResource;
import com.idklabs.blight.master.rest.websocket.master.MasterServlet;
import com.idklabs.blight.master.rest.websocket.node.NodeServlet;
import com.idklabs.blight.master.server.HeartBeatHandler;
import io.dropwizard.Application;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

import javax.servlet.ServletRegistration.Dynamic;
import java.io.IOException;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class MasterApplication extends Application<MasterConfiguration> {

    private Master master;

    public static void main(String[] args) throws Exception {
        new MasterApplication().run(args);
    }

    @Override
    public void run(MasterConfiguration configuration, Environment environment) throws Exception {
        this.master = startMaster(configuration);
        setupRest(environment, master);
        setupNodeSocket(environment);
        setupMasterSocket(environment);
        startHeartBeat(configuration);

        environment.getObjectMapper().registerModule(new ProtobufModule());
    }

    private void setupRest(Environment environment, Master server) {
        NodeResource nodeResource = new NodeResource(server);
        environment.jersey().setUrlPattern("/api/*");
        environment.jersey().register(nodeResource);
    }

    private Master startMaster(MasterConfiguration configuration) throws Exception {
        Master master = new Master(configuration.getServerAddress());
        master.start();
        return master;
    }

    private void startHeartBeat(MasterConfiguration configuration) throws IOException {
        HeartBeatHandler handler = new HeartBeatHandler(configuration.getPhrase(),
                configuration.getGroupAddress(), configuration.getGroupPort(),
                configuration.getServerAddress());
        Thread thread = new Thread(handler, "Heart Beat Handler");
        thread.setDaemon(true);
        thread.start();
    }

    void setupNodeSocket(Environment environment) {
        Dynamic socket = environment.servlets().addServlet("nodeReading",
                new NodeServlet(master, environment));
        socket.setAsyncSupported(true);
        socket.addMapping("/node/socket/*");
    }

    void setupMasterSocket(Environment environment) {
        Dynamic socket = environment.servlets().addServlet("masterReading",
                new MasterServlet(master, environment));
        socket.setAsyncSupported(true);
        socket.addMapping("/master/socket/*");
    }

    @Override
    public String getName() {
        return "master";
    }

    @Override
    public void initialize(Bootstrap<MasterConfiguration> bootstrap) {
        bootstrap.addBundle(new AssetsBundle("/web", "/web", "index.html", "web"));
        bootstrap.addBundle(new AssetsBundle("/js", "/web/app/js", null, "app_js"));
    }
}
