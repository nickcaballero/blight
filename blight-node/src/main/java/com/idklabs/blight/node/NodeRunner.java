package com.idklabs.blight.node;

import java.net.InetAddress;
import java.util.Map;

import com.google.common.collect.ImmutableMap;
import com.idklabs.blight.node.client.ClientHeartBeat;
import com.idklabs.blight.shared.proto.Led.Color;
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

        Node node = new Node(DEFAULT_LED_PINS);

        String phrase = configuration.getPhrase();
        InetAddress groupAddress = configuration.getGroupAddress();
        int groupPort = configuration.getGroupPort();

        ClientHeartBeat heartBeat =
                        new ClientHeartBeat(node.getClient(), phrase, groupAddress, groupPort);
        Thread thread = new Thread(heartBeat, "Heart Beat");
        thread.start();
    }
}
