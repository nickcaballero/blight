package com.idklabs.blight.master;

import java.net.InetSocketAddress;

import org.junit.Test;

import com.idklabs.blight.master.server.Server;
import org.mockito.Mockito;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class ServerTest {

    @Test
    public void testMain() throws Exception {
        Master master = Mockito.mock(Master.class);
        Server server = new Server(new InetSocketAddress("localhost", 8023), master);
        server.accept();
    }
}
