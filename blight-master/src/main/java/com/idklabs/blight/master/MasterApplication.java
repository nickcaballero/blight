package com.idklabs.blight.master;

import java.io.IOException;

import com.idklabs.blight.master.rest.NodeResource;
import com.idklabs.blight.master.server.HeartBeatHandler;

import io.dropwizard.Application;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class MasterApplication extends Application<MasterConfiguration> {

    public static void main(String[] args) throws Exception {
        new MasterApplication().run(args);
    }

    @Override
    public void run(MasterConfiguration configuration, Environment environment) throws Exception {
        Master master = startMaster(configuration);
        startRest(environment, configuration, master);
        startHeartBeat(configuration);
    }

    private void startRest(Environment environment, MasterConfiguration configuration, Master server) {
        NodeResource nodeResource = new NodeResource(server);
        environment.jersey().register(nodeResource);
    }

    private Master startMaster(MasterConfiguration configuration) throws IOException {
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

    @Override
    public String getName() {
        return "master";
    }

    @Override
    public void initialize(Bootstrap<MasterConfiguration> bootstrap) {
        super.initialize(bootstrap);
    }
}
