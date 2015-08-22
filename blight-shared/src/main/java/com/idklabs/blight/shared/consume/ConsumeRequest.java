package com.idklabs.blight.shared.consume;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class ConsumeRequest {
    private final long rate;

    public ConsumeRequest(long rate) {
        this.rate = rate;
    }

    public long getRate() {
        return rate;
    }
}
