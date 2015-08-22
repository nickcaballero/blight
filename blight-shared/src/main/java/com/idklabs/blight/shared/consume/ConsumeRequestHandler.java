package com.idklabs.blight.shared.consume;

import java.util.Set;

import com.google.common.collect.Sets;

/**
 * Created by nick.caballero on 8/22/15.
 */
public abstract class ConsumeRequestHandler<T extends ConsumeRequest> {

    protected final Set<T> requests;

    protected ConsumeRequestHandler() {
        requests = Sets.newConcurrentHashSet();
    }

    public void removeRequest(T request) {
        if (requests.remove(request)) {
            handleRequestUpdate();
        }
    }

    public void addRequest(T request) {
        if (requests.add(request)) {
            handleRequestUpdate();
        }
    }

    protected abstract void handleRequestUpdate();

    protected long getLowestRequestRate() {
        if (requests.isEmpty()) {
            return 0;
        } else {
            return requests.stream().mapToLong(ConsumeRequest::getRate).min().getAsLong();
        }
    }
}
