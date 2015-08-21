package com.idklabs.blight.node;

import java.io.IOException;
import java.util.Map;

import com.idklabs.blight.node.client.Client;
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
    private final Client client;

    public Node(Map<Led.Color, Integer> ledPins) throws IOException {
        this.gpio = GpioFactory.getInstance();
        this.ledController = new LedController(ledPins, 100);
        this.attitudeController = new AttitudeController();
        this.client = new Client();

        client.addConsumer(Led.Change.class, (ioSession, message) -> {
            ledController.setPwm(message.getColor(), message.getValue());
        });

        configureGyroConsumer();
        attitudeController.start();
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

    public Client getClient() {
        return client;
    }
}
