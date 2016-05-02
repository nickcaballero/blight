package com.idklabs.blight.node.gyro;

import com.idklabs.blight.node.client.Client;
import com.idklabs.blight.shared.proto.Consume;

/**
 * @author nick.caballero
 */
public class RemoteConsumer extends AbstractLastHonoredConsumer {

    private final Client client;

    public RemoteConsumer(AhrsConsumer ahrsConsumer, Client client) {
        super(ahrsConsumer);
        this.client = client;
    }

    @Override
    protected void handleResponse(Consume.Response reading) throws Exception {
        client.write(reading);
    }

    public Thread start(Client client) {
        Thread thread = new Thread(this, "Remote Consumer");
        thread.setDaemon(true);
        thread.start();

        client.addConsumer(Consume.Request.class, (nodeServer, request) -> {
            this.handleMessage(request);
        });
        return thread;
    }
}
