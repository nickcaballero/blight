package com.idklabs.blight.node.client;

import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class ClientHeartBeat implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClientHeartBeat.class);
    private static final int SO_TIMEOUT = 1000;
    private static final int HEART_BEAT_INTERVAL = 500;

    private final Client client;
    private final InetAddress groupAddress;
    private final int groupPort;
    private final byte[] heartBeat;
    private final DatagramSocket datagramSocket;

    public ClientHeartBeat(Client client, String phrase, InetAddress groupAddress, int groupPort)
                    throws SocketException, UnsupportedEncodingException {
        this.client = client;
        this.groupAddress = groupAddress;
        this.groupPort = groupPort;
        this.heartBeat = phrase.getBytes("UTF-8");
        this.datagramSocket = new DatagramSocket();

        datagramSocket.setSoTimeout(SO_TIMEOUT);
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                checkClientConnection();
                datagramSocket.send(new DatagramPacket(heartBeat, heartBeat.length, groupAddress,
                                groupPort));
                waitForServer();
                Thread.sleep(HEART_BEAT_INTERVAL);
            } catch (InterruptedException e) {
                LOGGER.warn("Heart beat interrupted");
            } catch (Exception e) {
                LOGGER.error("Failed to send heart bean", e);
            }
        }
    }

    private void checkClientConnection() throws InterruptedException {
        synchronized (client.getConnectionLock()) {
            if (client.isConnected() || client.isConnecting()) {
                LOGGER.info("Client connected. Heart beat pausing until needed again");
                client.getConnectionLock().wait();
            }
        }
    }

    private void waitForServer() throws IOException, InterruptedException {
        try {
            byte[] buffer = new byte[datagramSocket.getReceiveBufferSize()];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            datagramSocket.receive(packet);

            String[] parts = new String(buffer, 0, packet.getLength(), "UTF-8").split(":");
            InetSocketAddress address = new InetSocketAddress(parts[0], Integer.parseInt(parts[1]));
            client.connect(address);
        } catch (SocketTimeoutException e) {
            // This is OK - we'll broadcast again
        }
    }
}
