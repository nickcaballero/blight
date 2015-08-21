package com.idklabs.blight.master;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Collection;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.idklabs.blight.master.server.Client;
import com.idklabs.blight.master.server.Server;
import com.idklabs.blight.shared.proto.Infra;
import com.idklabs.blight.shared.proto.Sensor;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class Master {

    private static final Logger LOGGER = LoggerFactory.getLogger(Master.class);

    private Server server;

    public Master(InetSocketAddress socketAddress) throws IOException {
        this.server = new Server(socketAddress);

        server.addConsumer(Infra.Hello.class, (ioSession, hello) -> {
            ioSession.write(Sensor.Consume.newBuilder().setRate(50).build());
        });

        server.addConsumer(Sensor.Reading.class, (ioSession, reading) -> {
            LOGGER.info("Received reading: {}", reading.toString());
        });
    }

    public void start() throws IOException {
        server.accept();
    }

    public Collection<Node> getNodes() {
        return server.getClients().stream().map(this::asNode).collect(Collectors.toList());
    }

    public Node asNode(Client client) {
        return new Node(client);
    }

    public Server getServer() {
        return server;
    }
}
