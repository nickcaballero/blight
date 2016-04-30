package com.idklabs.blight.integration;

import java.util.Arrays;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import com.idklabs.blight.shared.TestUtil;
import org.junit.Assert;
import org.junit.Test;

import com.idklabs.blight.shared.proto.Consume;

/**
 * Created by nick.caballero on 8/24/15.
 */
public class ReadingConsumerTest extends AbstractIntegrationTest {

    @Test
    public void testServerReceivesResponse() throws Exception {
        start();

        Future<Boolean> future = TestUtil.lockingTest(test -> {
            master.addConsumer(Consume.Response.class, (client, response) -> {
                Assert.assertTrue(response.hasAttitude());
                test.accept(true);
            });
        });

        sendConsumeRequest(10, Consume.Request.Type.ATTITUDE);
        Assert.assertTrue(future.get(100, TimeUnit.MILLISECONDS));
    }

    @Test
    public void testConsumerLifecycle() throws Exception {
        start();

        sendConsumeRequest(10, Consume.Request.Type.ATTITUDE);
        Thread.sleep(20);
        Assert.assertTrue(node.isConsumingAttitude());
        Assert.assertTrue(node.hasRemoteConsumer());

        sendConsumeRequest(0, Consume.Request.Type.ATTITUDE);
        Thread.sleep(20);
        Assert.assertTrue(!node.isConsumingAttitude());
        Assert.assertTrue(!node.hasRemoteConsumer());
    }

    protected void sendConsumeRequest(int rate, Consume.Request.Type... types) throws Exception {
        Consume.Request.Builder builder = Consume.Request.newBuilder();
        builder.addAllTypes(Arrays.asList(types));
        builder.setRate(rate);
        getConnectedNode().getClient().write(builder.build());
    }
}
