package com.idklabs.blight.master;

import java.net.InetAddress;
import java.net.InetSocketAddress;

import com.idklabs.blight.master.server.ClientHeartBeatHandler;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class MasterRunner {
    public static void main(String[] args) throws Exception {
        MasterConfiguration configuration = new MasterConfiguration(args);

        InetSocketAddress serverAddress = configuration.getServerAddress();
        Master master = new Master(serverAddress);
        master.start();

        InetAddress groupAddress = configuration.getGroupAddress();
        int groupPort = configuration.getGroupPort();
        String phrase = configuration.getPhrase();
        ClientHeartBeatHandler heartBeatHandler =
                        new ClientHeartBeatHandler(phrase, groupAddress, groupPort, serverAddress);
        Thread thread = new Thread(heartBeatHandler, "Heart Beat Handler");
        thread.setDaemon(true);
        thread.start();
    }
}
