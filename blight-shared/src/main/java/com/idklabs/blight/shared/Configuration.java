package com.idklabs.blight.shared;

import java.net.InetAddress;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class Configuration {
    private InetAddress groupAddress;
    private int groupPort = 8024;
    private String phrase = "is there anybody...out there?";

    public Configuration(String[] args) throws Exception {
        this.groupAddress = InetAddress.getByName("224.0.2.23");
    }

    public InetAddress getGroupAddress() {
        return groupAddress;
    }

    public int getGroupPort() {
        return groupPort;
    }

    public String getPhrase() {
        return phrase;
    }
}
