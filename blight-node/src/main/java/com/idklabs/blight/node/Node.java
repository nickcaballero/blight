package com.idklabs.blight.node;

import java.io.IOException;

import com.idklabs.blight.node.client.NodeClient;
import com.idklabs.blight.node.client.impl.Client;
import com.idklabs.blight.node.gyro.AttitudeConsumer;
import com.idklabs.blight.node.gyro.AttitudeController;
import com.idklabs.blight.shared.proto.Consume;
import com.idklabs.blight.shared.proto.Led;
import com.pi4j.io.gpio.GpioController;
import com.pi4j.io.gpio.GpioFactory;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class Node {

    private final GpioController gpio;
    private final LedController ledController;
    private final AttitudeController attitudeController;
    private final NodeClient client;

    public Node(Client client, LedController ledController, AttitudeController attitudeController)
                    throws IOException {
        this.gpio = GpioFactory.getInstance();
        this.ledController = ledController;
        this.attitudeController = attitudeController;
        this.client = client;

        this.client.addConsumer(Led.Change.class, (ioSession, message) -> {
            this.ledController.setPwm(message.getColor(), message.getValue());
        });

        AttitudeConsumer attitudeConsumer = configureAttitudeConsumer();
        configureRemoteConsumer(attitudeConsumer);
    }

    private void configureRemoteConsumer(AttitudeConsumer attitudeConsumer) {
        RemoteConsumer remoteConsumer =
                        new RemoteConsumer(attitudeController, attitudeConsumer, client);
        Thread remoteConsumerThread = new Thread(remoteConsumer, "Remote Consumer");
        remoteConsumerThread.setDaemon(true);
        remoteConsumerThread.start();
        client.addConsumer(Consume.Request.class, remoteConsumer::handleMessage);
    }

    private AttitudeConsumer configureAttitudeConsumer() {
        AttitudeConsumer attitudeConsumer = new AttitudeConsumer(attitudeController);
        Thread gyroConsumerThread = new Thread(attitudeConsumer, "Attitude Consumer");
        gyroConsumerThread.setDaemon(true);
        gyroConsumerThread.start();
        return attitudeConsumer;
    }

    public GpioController getGpio() {
        return gpio;
    }

    public NodeClient getClient() {
        return client;
    }
}
