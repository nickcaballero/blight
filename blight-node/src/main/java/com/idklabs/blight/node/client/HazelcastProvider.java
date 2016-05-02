package com.idklabs.blight.node.client;

import static com.google.common.base.Preconditions.checkState;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.client.config.ClientConfig;
import com.hazelcast.core.HazelcastInstance;

import java.net.InetSocketAddress;

/**
 * @author nick.caballero
 */
public class HazelcastProvider {

    private final Client client;
    private HazelcastInstance hazelcastInstance;

    public HazelcastProvider(Client client) {
        this.client = client;

        client.subscribe(state -> {
            switch (state.getState()) {
                case DISCONNECTED:
                    if (this.hazelcastInstance != null) {
                        this.hazelcastInstance.shutdown();
                        this.hazelcastInstance = null;
                    }
                    break;
            }
        });
    }

    public HazelcastInstance getHazelcastInstance() {
        if (hazelcastInstance == null) {
            configureHazelcast();
        }
        return hazelcastInstance;
    }

    protected void configureHazelcast() {
        checkState(client.isConnected());
        ClientConfig config = new ClientConfig();
        String address = ((InetSocketAddress) client.getAddress()).getAddress().getHostAddress();
        config.getNetworkConfig().addAddress(address);
        this.hazelcastInstance = HazelcastClient.newHazelcastClient(config);
    }
}
