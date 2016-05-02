package com.idklabs.blight.master.rest;

import com.hazelcast.core.ICountDownLatch;
import com.idklabs.blight.master.Master;
import org.apache.commons.lang3.RandomStringUtils;

import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;

/**
 * @author nick.caballero
 */
@Path("master")
public class MasterResource {

    private final Master master;

    public MasterResource(Master master) {
        this.master = master;
    }

    @GET
    @Path("latch")
    public String handleLatchCreate() {
        String id = RandomStringUtils.randomAlphanumeric(10);
        ICountDownLatch latch = master.getHazelcastInstance().getCountDownLatch(id);
        latch.trySetCount(1);
        return id;
    }

    @DELETE
    @Path("latch/{id}")
    public void handleLatchRelease(@PathParam("id") String id) {
        ICountDownLatch latch = master.getHazelcastInstance().getCountDownLatch(id);
        latch.countDown();
        latch.destroy();
    }
}
