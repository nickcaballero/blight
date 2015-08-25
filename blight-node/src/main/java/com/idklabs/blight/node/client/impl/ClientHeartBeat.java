package com.idklabs.blight.node.client.impl;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class ClientHeartBeat implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClientHeartBeat.class);
    private static final int SO_TIMEOUT = 1000;
    private static final int HEART_BEAT_INTERVAL = 500;

    private final AtomicBoolean active;
    private final InetAddress groupAddress;
    private final int groupPort;
    private final byte[] phrase;
    private final DatagramSocket datagramSocket;
    private final Consumer<InetSocketAddress> consumer;

    public ClientHeartBeat(String phrase, InetAddress groupAddress, int groupPort,
                    Consumer<InetSocketAddress> consumer) throws Exception {
        this.consumer = consumer;
        this.active = new AtomicBoolean(true);
        this.groupAddress = groupAddress;
        this.groupPort = groupPort;
        this.phrase = phrase.getBytes("UTF-8");
        this.datagramSocket = new DatagramSocket();

        datagramSocket.setSoTimeout(SO_TIMEOUT);
    }

    @Override
    public void run() {
        LOGGER.info("Starting heart beat thread");
        while (!Thread.interrupted()) {
            try {
                synchronized (active) {
                    while (!active.get()) {
                        active.wait();
                    }
                }

                sendBroadcast();
                waitForServer();
                Thread.sleep(HEART_BEAT_INTERVAL);
            } catch (InterruptedException e) {
                LOGGER.warn("Heart beat interrupted");
            } catch (Exception e) {
                LOGGER.error("Failed to send heart bean", e);
            }
        }
    }

    private void sendBroadcast() throws IOException {
        DatagramPacket packet = new DatagramPacket(phrase, phrase.length, groupAddress, groupPort);
        datagramSocket.send(packet);
    }

    private void waitForServer() throws Exception {
        try {
            byte[] buffer = new byte[datagramSocket.getReceiveBufferSize()];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            datagramSocket.receive(packet);

            String[] parts = new String(buffer, 0, packet.getLength(), "UTF-8").split(":");
            InetSocketAddress address = new InetSocketAddress(parts[0], Integer.parseInt(parts[1]));

            try {
                consumer.accept(address);
                active.set(false);
            } catch (Exception e) {
                LOGGER.error("Failed to handle address", e);
            }
        } catch (SocketTimeoutException e) {
            // This is OK - we'll broadcast again
        }
    }

    public void start() {
        synchronized (active) {
            active.set(true);
            active.notifyAll();
        }
    }
}
