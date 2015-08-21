package com.idklabs.blight.master.server;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.SocketAddress;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class ClientHeartBeatHandler implements Runnable {

    private final static Logger LOGGER = LoggerFactory.getLogger(ClientHeartBeatHandler.class);

    private final MulticastSocket socket;
    private final InetAddress groupAddress;
    private final int groupPort;
    private final byte[] serverAddressBytes;
    private final String phrase;

    public ClientHeartBeatHandler(String phrase, InetAddress groupAddress, int groupPort,
                    InetSocketAddress serverAddress) throws IOException {
        this.phrase = phrase;
        this.groupAddress = groupAddress;
        this.groupPort = groupPort;
        this.socket = new MulticastSocket(groupPort);

        InetAddress address = serverAddress.getAddress();
        this.serverAddressBytes = (address.getHostAddress() + ":" + serverAddress.getPort())
                        .getBytes("UTF-8");
    }

    @Override
    public void run() {
        try {
            LOGGER.info("Joining multicast group {}:{}", groupAddress, groupPort);
            socket.joinGroup(groupAddress);
        } catch (IOException e) {
            throw new RuntimeException("Unable to join multicast group", e);
        }

        while (!Thread.interrupted()) {
            try {
                handleHeartBeat();
            } catch (Exception e) {
                LOGGER.error("Encountered error while handling client heart beat", e);
            }
        }
    }

    private void handleHeartBeat() throws IOException {
        byte[] receive = new byte[socket.getReceiveBufferSize()];
        DatagramPacket phrasePacket = new DatagramPacket(receive, receive.length);
        socket.receive(phrasePacket);
        String clientPhrase = new String(receive, 0, phrasePacket.getLength(), "UTF-8");
        SocketAddress clientAddress = phrasePacket.getSocketAddress();
        if (clientPhrase.equals(phrase)) {
            LOGGER.info("Received valid heartbeat from client at {}", clientAddress);
            DatagramPacket addressPacket = new DatagramPacket(serverAddressBytes,
                            serverAddressBytes.length, clientAddress);
            socket.send(addressPacket);
        } else {
            LOGGER.warn("Received invalid heartbeat from client at {}", clientAddress);
        }
    }
}
