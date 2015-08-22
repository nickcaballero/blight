package com.idklabs.blight.master;

import java.io.IOException;

import javax.servlet.ServletRegistration.Dynamic;

import com.hubspot.jackson.datatype.protobuf.ProtobufModule;
import com.idklabs.blight.master.rest.NodeResource;
import com.idklabs.blight.master.consume.websocket.NodeSocketServlet;
import com.idklabs.blight.master.server.HeartBeatHandler;

import io.dropwizard.Application;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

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
        setupRest(environment, configuration, master);
        setupNodeSocket(configuration, environment);
        startHeartBeat(configuration);

        environment.getObjectMapper().registerModule(new ProtobufModule());
    }

    private void setupRest(Environment environment, MasterConfiguration configuration,
                    Master server) {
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

    void setupNodeSocket(MasterConfiguration configuration, Environment environment) {
        Dynamic socket = environment.servlets().addServlet("nodeReading",
                        new NodeSocketServlet(master, environment));
        socket.setAsyncSupported(true);
        socket.addMapping("/node/socket/*");
    }

    @Override
    public String getName() {
        return "master";
    }

    @Override
    public void initialize(Bootstrap<MasterConfiguration> bootstrap) {
        bootstrap.addBundle(new AssetsBundle("/assets", "/web", "index.html"));
    }
}
