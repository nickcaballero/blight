package com.idklabs.blight.node;

import java.net.InetAddress;
import java.util.Map;

import com.google.common.collect.ImmutableMap;
import com.idklabs.blight.node.client.Client;
import com.idklabs.blight.node.client.ClientHeartBeat;
import com.idklabs.blight.node.gyro.AttitudeController;
import com.idklabs.blight.node.gyro.device.BarometerDevice;
import com.idklabs.blight.node.gyro.device.axis.AccelerometerDevice;
import com.idklabs.blight.node.gyro.device.axis.GyroDevice;
import com.idklabs.blight.node.gyro.device.axis.MagnetometerDevice;
import com.idklabs.blight.shared.DefaultConfiguration;
import com.idklabs.blight.shared.proto.Led.Color;
import com.pi4j.io.i2c.I2CBus;
import com.pi4j.io.i2c.I2CFactory;
import com.pi4j.jni.I2C;
import com.pi4j.wiringpi.Gpio;

/**
 * @author nick.caballero
 */
public class NodeRunner {

    public static final Map<Color, Integer> DEFAULT_LED_PINS =
                    ImmutableMap.<Color, Integer>builder().put(Color.RED, 0).put(Color.GREEN, 1)
                                    .put(Color.BLUE, 2).build();

    public static void main(String[] args) throws Exception {
        NodeConfiguration configuration = new NodeConfiguration(args);
        Gpio.wiringPiSetup();

        NodeFactory nodeFactory = new NodeFactory(I2CFactory.getInstance(I2CBus.BUS_1));
        Node node = nodeFactory.getNode();

        String phrase = DefaultConfiguration.getPhrase();
        InetAddress groupAddress = DefaultConfiguration.getGroupAddress();
        int groupPort = DefaultConfiguration.getGroupPort();

        ClientHeartBeat heartBeat =
                        new ClientHeartBeat(node.getClient(), phrase, groupAddress, groupPort);
        Thread thread = new Thread(heartBeat, "Heart Beat");
        thread.start();
    }
}
