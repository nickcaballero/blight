package com.idklabs.blight.master;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import com.idklabs.blight.shared.DefaultConfiguration;
import org.hibernate.validator.constraints.NotEmpty;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.dropwizard.Configuration;


/**
 * Created by nick.caballero on 8/21/15.
 */
public class MasterConfiguration extends Configuration {
    @Min(1)
    private int port;
    @Min(1)
    private int restPort;
    @Min(1)
    private int groupPort;
    @NotEmpty
    private String phrase;
    @NotNull
    private InetAddress groupAddress;

    public MasterConfiguration() throws UnknownHostException {
        this.groupAddress = DefaultConfiguration.getGroupAddress();
        this.groupPort = DefaultConfiguration.getGroupPort();
        this.phrase = DefaultConfiguration.getPhrase();
        this.port = 8023;
        this.restPort = 8024;
    }

    @JsonIgnore
    public InetSocketAddress getServerAddress() throws UnknownHostException {
        InetAddress localHost = InetAddress.getLocalHost();
        port = 8043;
        return new InetSocketAddress(localHost, port);
    }

    @JsonProperty
    public InetAddress getGroupAddress() {
        return groupAddress;
    }

    public void setGroupAddress(InetAddress groupAddress) {
        this.groupAddress = groupAddress;
    }

    @JsonProperty
    public int getGroupPort() {
        return groupPort;
    }

    public void setGroupPort(int groupPort) {
        this.groupPort = groupPort;
    }

    @JsonProperty
    public String getPhrase() {
        return phrase;
    }

    public void setPhrase(String phrase) {
        this.phrase = phrase;
    }

    @JsonProperty
    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    @JsonProperty
    public int getRestPort() {
        return restPort;
    }

    public void setRestPort(int restPort) {
        this.restPort = restPort;
    }
}
