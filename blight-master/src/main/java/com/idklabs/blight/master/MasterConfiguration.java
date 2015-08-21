package com.idklabs.blight.master;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;

import com.idklabs.blight.shared.Configuration;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class MasterConfiguration extends Configuration {

    public MasterConfiguration(String[] args) throws Exception {
        super(args);
    }

    public InetSocketAddress getServerAddress() throws UnknownHostException {
        InetAddress localHost = InetAddress.getLocalHost();
        return new InetSocketAddress(localHost, 8043);
    }
}
