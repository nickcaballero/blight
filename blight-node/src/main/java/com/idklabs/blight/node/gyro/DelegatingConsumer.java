package com.idklabs.blight.node.gyro;

import com.idklabs.blight.shared.proto.Consume;

import java.util.Collection;
import java.util.concurrent.ConcurrentLinkedDeque;
import java.util.function.Consumer;

/**
 * @author nick.caballero
 */
public class DelegatingConsumer extends AbstractLastHonoredConsumer {

    private Collection<Consumer<Consume.Response>> consumers = new ConcurrentLinkedDeque<>();

    public DelegatingConsumer(AhrsConsumer ahrsConsumer) {
        super(ahrsConsumer);
    }

    @Override
    protected void handleResponse(Consume.Response response) throws Exception {
        for (Consumer<Consume.Response> consumer : consumers) {
            consumer.accept(response);
        }
    }

    @Override
    protected void interrupted(InterruptedException e) {
        super.interrupted(e);
        consumers.clear();
    }

    public void addListener(Consumer<Consume.Response> consumer) {
        consumers.add(consumer);
    }

    public void removeListener(Consumer<Consume.Response> consumer) {
        consumers.remove(consumer);
        if (consumers.isEmpty()) {
            stopConsuming();
        }
    }
}
