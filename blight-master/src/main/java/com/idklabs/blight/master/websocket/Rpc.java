package com.idklabs.blight.master.websocket;

/**
 * @author nick.caballero
 */
public abstract class Rpc<T> {

    private String id;
    private T payload;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public T getPayload() {
        return payload;
    }

    public void setPayload(T payload) {
        this.payload = payload;
    }
}
