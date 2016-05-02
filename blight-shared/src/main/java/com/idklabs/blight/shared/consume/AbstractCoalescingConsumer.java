package com.idklabs.blight.shared.consume;

import com.google.common.collect.Sets;
import com.idklabs.blight.shared.proto.Consume;

import java.util.Set;

/**
 * @author nick.caballero
 */
public abstract class AbstractCoalescingConsumer {

    protected final Set<Consume.Request> requests;

    protected AbstractCoalescingConsumer() {
        requests = Sets.newConcurrentHashSet();
    }

    public void removeRequest(Consume.Request request) {
        if (requests.remove(request)) {
            handleRequestUpdate();
        }
    }

    public void addRequest(Consume.Request request) {
        if (requests.add(request)) {
            handleRequestUpdate();
        }
    }

    protected abstract void handleRequestUpdate();

    protected long getLowestRequestRate() {
        return requests.stream().mapToLong(Consume.Request::getRate).min().orElse(0);
    }
}
