package com.idklabs.blight.shared;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Created by nick.caballero on 8/20/15.
 */
public class DefaultConfiguration {

    public static InetAddress getGroupAddress() {
        try {
            return InetAddress.getByName("224.0.2.23");
        } catch (UnknownHostException e) {
            throw new RuntimeException(e);
        }
    }

    public static int getGroupPort() {
        return 8022;
    }

    public static String getPhrase() {
        return "is there anybody...out there?";
    }
}
