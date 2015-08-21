package com.idklabs.blight.node;

import java.net.InetAddress;

import org.junit.Test;

import com.idklabs.blight.node.client.ClientHeartBeat;
import com.idklabs.blight.shared.DefaultConfiguration;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class NodeRunnerTest extends AbstractTest {

    @Test
    public void testMain() throws Exception {
        String phrase = DefaultConfiguration.getPhrase();
        InetAddress groupAddress = DefaultConfiguration.getGroupAddress();
        int groupPort = DefaultConfiguration.getGroupPort();

        ClientHeartBeat heartBeat =
                        new ClientHeartBeat(node.getClient(), phrase, groupAddress, groupPort);
        Thread thread = new Thread(heartBeat, "Heart Beat");
        thread.start();

        synchronized (this) {
            this.wait();
        }
    }

}
