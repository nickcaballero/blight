package com.idklabs.blight.node;

import java.io.IOException;

import com.idklabs.blight.node.client.impl.Client;
import com.idklabs.blight.node.client.NodeClient;
import com.idklabs.blight.node.gyro.AttitudeConsumer;
import com.idklabs.blight.node.gyro.AttitudeController;
import com.idklabs.blight.shared.proto.Led;
import com.idklabs.blight.shared.proto.Sensor;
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

    public Node(Client client, LedController ledController, AttitudeController attitudeController) throws IOException {
        this.gpio = GpioFactory.getInstance();
        this.ledController = ledController;
        this.attitudeController = attitudeController;
        this.client = client;

        this.client.addConsumer(Led.Change.class, (ioSession, message) -> {
            this.ledController.setPwm(message.getColor(), message.getValue());
        });

        configureGyroConsumer();
    }

    private void configureGyroConsumer() {
        AttitudeConsumer attitudeConsumer = new AttitudeConsumer(attitudeController, client);
        Thread gyroConsumerThread = new Thread(attitudeConsumer, "Gyro Consumer");
        gyroConsumerThread.setDaemon(true);
        gyroConsumerThread.start();
        client.addConsumer(Sensor.Consume.class, attitudeConsumer::handleMessage);
    }

    public GpioController getGpio() {
        return gpio;
    }

    public NodeClient getClient() {
        return client;
    }
}
