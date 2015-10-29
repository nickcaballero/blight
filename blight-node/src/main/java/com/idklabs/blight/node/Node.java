package com.idklabs.blight.node;

import com.idklabs.blight.node.client.NodeClient;
import com.idklabs.blight.node.client.impl.Client;
import com.idklabs.blight.node.gyro.AttitudeConsumer;
import com.idklabs.blight.node.gyro.AttitudeController;
import com.idklabs.blight.shared.proto.Consume;
import com.idklabs.blight.shared.proto.Led;
import com.pi4j.io.gpio.GpioController;
import com.pi4j.io.gpio.GpioFactory;

import java.io.IOException;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class Node {

    private final GpioController gpio;
    private final LedController ledController;
    private final AttitudeController attitudeController;
    private final NodeClient client;

    private final AttitudeConsumer attitudeConsumer;
    private Thread attitudeConsumerThread;

    private final RemoteConsumer remoteConsumer;
    private Thread remoteConsumerThread;

    public Node(Client client, LedController ledController, AttitudeController attitudeController)
            throws IOException {
        this.gpio = GpioFactory.getInstance();
        this.ledController = ledController;
        this.attitudeController = attitudeController;
        this.client = client;

        this.client.addConsumer(Led.Change.class, (ioSession, message) -> {
            this.ledController.setPwm(message.getColor(), message.getValue());
        });

        this.client.addConsumer(Led.BatchChange.class, (ioSession, message) -> {
            for (Led.Change change : message.getChangesList()) {
                this.ledController.setPwm(change.getColor(), change.getValue());
            }
        });

        this.attitudeConsumer = configureAttitudeConsumer();
        this.remoteConsumer = configureRemoteConsumer(attitudeConsumer);

        client.subscribe(state -> {
            switch (state.getState()) {
                case DISCONNECTED:
                    remoteConsumer.stopConsuming();
                    attitudeConsumer.stopConsuming();
                    break;
            }
        });
    }

    private RemoteConsumer configureRemoteConsumer(AttitudeConsumer attitudeConsumer) {
        RemoteConsumer remoteConsumer =
                new RemoteConsumer(attitudeController, attitudeConsumer, client::send);
        remoteConsumerThread = new Thread(remoteConsumer, "Remote Consumer");
        remoteConsumerThread.setDaemon(true);
        remoteConsumerThread.start();

        client.addConsumer(Consume.Request.class, (nodeServer, request) -> {
            remoteConsumer.handleMessage(request);
        });
        return remoteConsumer;
    }

    private AttitudeConsumer configureAttitudeConsumer() {
        AttitudeConsumer attitudeConsumer = new AttitudeConsumer(attitudeController);
        attitudeConsumerThread = new Thread(attitudeConsumer, "Attitude Consumer");
        attitudeConsumerThread.setDaemon(true);
        attitudeConsumerThread.start();
        return attitudeConsumer;
    }

    public boolean isConsumingAttitude() {
        return attitudeConsumer.isConsuming() && attitudeConsumerThread.isAlive();
    }

    public boolean hasRemoteConsumer() {
        return remoteConsumer.isConsuming() && remoteConsumerThread.isAlive();
    }

    public AttitudeConsumer getAttitudeConsumer() {
        return attitudeConsumer;
    }

    public LedController getLedController() {
        return ledController;
    }

    public AttitudeController getAttitudeController() {
        return attitudeController;
    }

    public GpioController getGpio() {
        return gpio;
    }

    public NodeClient getClient() {
        return client;
    }
}
