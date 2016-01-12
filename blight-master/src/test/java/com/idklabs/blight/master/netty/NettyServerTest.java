package com.idklabs.blight.master.netty;

import java.net.InetSocketAddress;

import com.idklabs.blight.master.Master;
import org.junit.Test;

import com.idklabs.blight.master.netty.NettyServer;
import org.mockito.Mockito;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class NettyServerTest {

    @Test
    public void testMain() throws Exception {
        Master master = Mockito.mock(Master.class);
        NettyServer server = new NettyServer(new InetSocketAddress("localhost", 8023), master);
        server.accept();
    }
}
