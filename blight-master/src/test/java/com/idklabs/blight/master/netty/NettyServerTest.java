package com.idklabs.blight.master.netty;

import com.idklabs.blight.master.Master;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetSocketAddress;

/**
 * @author nick.caballero
 */
public class NettyServerTest {

    @Test
    public void testMain() throws Exception {
        Master master = Mockito.mock(Master.class);
        NettyServer server = new NettyServer(new InetSocketAddress("localhost", 8023), master);
        server.accept();
    }
}
