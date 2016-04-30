package com.idklabs.blight.node;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;
import com.idklabs.blight.node.client.Client;
import com.idklabs.blight.node.client.HazelcastProvider;
import com.idklabs.blight.node.gyro.AhrsConsumer;
import com.idklabs.blight.node.gyro.DeviceController;
import com.idklabs.blight.node.gyro.RemoteConsumer;
import com.idklabs.blight.node.script.ScriptController;
import com.idklabs.blight.shared.proto.Led;
import com.idklabs.blight.shared.proto.Script;
import com.pi4j.io.gpio.GpioController;
import com.pi4j.io.gpio.GpioFactory;

import java.io.IOException;
import java.net.InetSocketAddress;

import static com.google.common.base.Preconditions.checkState;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class Node {

    private final GpioController gpio;
    private final LedController ledController;
    private final DeviceController deviceController;
    private final ScriptController scriptController;
    private final Client client;

    private final AhrsConsumer ahrsConsumer;
    private Thread attitudeConsumerThread;

    private final RemoteConsumer remoteConsumer;

    private Thread remoteConsumerThread;

    public Node(Client client, LedController ledController, DeviceController deviceController, ScriptController scriptController, AhrsConsumer ahrsConsumer, RemoteConsumer remoteConsumer)
            throws IOException {
        this.gpio = GpioFactory.getInstance();
        this.ledController = ledController;
        this.deviceController = deviceController;
        this.scriptController = scriptController;
        this.client = client;

        this.client.addConsumer(Led.Change.class, (session, message) -> {
            this.ledController.setPwm(message.getColor(), message.getValue());
        });

        this.client.addConsumer(Led.BatchChange.class, (session, message) -> {
            for (Led.Change change : message.getChangesList()) {
                this.ledController.setPwm(change.getColor(), change.getValue());
            }
        });

        this.client.addConsumer(Script.ScriptExec.class, (session, scriptExec) -> {
            this.scriptController.executeScript(scriptExec);
        });

        this.client.addConsumer(Script.ScriptState.class, (session, scriptState) -> {
            this.scriptController.updateState(scriptState);
        });

        this.client.addConsumer(Script.ScriptLog.class, (client1, scriptLog) -> {
            this.scriptController.updateLog(scriptLog);
        });

        this.ahrsConsumer = ahrsConsumer;
        this.attitudeConsumerThread = this.ahrsConsumer.start();

        this.remoteConsumer = remoteConsumer;
        remoteConsumerThread = this.remoteConsumer.start(this.client);

        client.subscribe(state -> {
            switch (state.getState()) {
                case DISCONNECTED:
                    this.remoteConsumer.stopConsuming();
                    this.ahrsConsumer.stopConsuming();
                    break;
            }
        });
    }

    public boolean isConsumingAttitude() {
        return ahrsConsumer.isConsuming() && attitudeConsumerThread.isAlive();
    }

    public boolean hasRemoteConsumer() {
        return remoteConsumer.isConsuming() && remoteConsumerThread.isAlive();
    }

    public AhrsConsumer getAhrsConsumer() {
        return ahrsConsumer;
    }

    public LedController getLedController() {
        return ledController;
    }

    public DeviceController getDeviceController() {
        return deviceController;
    }

    public GpioController getGpio() {
        return gpio;
    }

    public Client getClient() {
        return client;
    }
}
