package com.idklabs.blight.node;

import java.net.InetAddress;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.google.common.collect.ImmutableMap;
import com.idklabs.blight.node.client.ConnectionState;
import com.idklabs.blight.node.client.impl.ClientHeartBeat;
import com.idklabs.blight.node.gyro.AttitudeController;
import com.idklabs.blight.node.gyro.Axis;
import com.idklabs.blight.shared.DefaultConfiguration;
import com.idklabs.blight.shared.consume.ConsumeRequest;
import com.idklabs.blight.shared.math.LinearScale;
import com.idklabs.blight.shared.proto.Led.Color;
import com.pi4j.io.i2c.I2CBus;
import com.pi4j.io.i2c.I2CFactory;
import com.pi4j.wiringpi.Gpio;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author nick.caballero
 */
public class NodeRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(NodeRunner.class);

    public static final Map<Color, Integer> DEFAULT_LED_PINS =
                    ImmutableMap.<Color, Integer>builder().put(Color.RED, 0).put(Color.GREEN, 1)
                                    .put(Color.BLUE, 2).build();
    public static final int DEFAULT_LED_RANGE = 100;

    public static void main(String[] args) throws Exception {
        NodeConfiguration configuration = new NodeConfiguration(args);
        Gpio.wiringPiSetup();

        NodeFactory nodeFactory = new NodeFactory(I2CFactory.getInstance(I2CBus.BUS_1), Axis.Z);
        Node node = nodeFactory.getNode();

        String phrase = DefaultConfiguration.getPhrase();
        InetAddress groupAddress = DefaultConfiguration.getGroupAddress();
        int groupPort = DefaultConfiguration.getGroupPort();

        ClientHeartBeat heartBeat = new ClientHeartBeat(phrase, groupAddress, groupPort,
                        node.getClient()::connect);
        Thread thread = new Thread(heartBeat, "Heart Beat");
        thread.start();

        node.getClient().subscribe(state -> {
            if (state.getState() == ConnectionState.State.DISCONNECTED) {
                heartBeat.start();
            }
        });

        Thread.sleep(TimeUnit.SECONDS.toMillis(20));

        if(!node.getClient().isConnected()) {
            LOGGER.info("Starting demo");
            node.getAttitudeConsumer().addRequest(new ConsumeRequest(10));
            AttitudeController attitudeController = node.getAttitudeController();
            LedController ledController = node.getLedController();

            LinearScale squareScale = new LinearScale(0, 90, 0, 100);
            LinearScale fullScale = new LinearScale(0, 180, 0, 100);
//            LinearScale circleScale = new LinearScale(0, 360, 0, 100);
            while(!Thread.interrupted() && !node.getClient().isConnected()) {
                try {
                    double roll = Math.abs(attitudeController.getRoll());
                    ledController.setPwm(Color.RED, (int) squareScale.scale(roll));
                    double pitch = Math.abs(attitudeController.getPitch());
                    ledController.setPwm(Color.GREEN, (int) fullScale.scale(pitch));
//                    ledController.setPwm(Color.BLUE, (int) circleScale.scale(attitudeController.getYaw()));
                    Thread.sleep(10);
                } catch (Exception e) {
                    LOGGER.error("Encountered error while changing LED", e);
                }
            }
        }
    }
}
