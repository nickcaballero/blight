package com.idklabs.blight.shared.consume;

/**
 * @author nick.caballero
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
