package com.idklabs.blight.integration;

import static com.idklabs.blight.shared.TestUtil.lockingTest;
import static com.idklabs.blight.shared.TestUtil.unlockRealAnswer;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;

import com.idklabs.blight.node.i2c.BarometerDevice;
import com.idklabs.blight.shared.proto.Consume;
import com.pi4j.io.i2c.I2CBus;
import org.junit.Test;

import java.util.Arrays;

/**
 * @author nick.caballero
 */
public class ReadingConsumerTest extends AbstractIntegrationTest {

    @Test
    public void testServerReceivesResponse() throws Exception {
        start();

        lockingTest(test -> {
            master.addConsumer(Consume.Response.class, (client, response) -> {
                assertTrue(response.hasAttitude());
                test.accept(true);
            });
            sendConsumeRequest(10, Consume.Request.Type.ATTITUDE);
        }).assertTrue();
    }

    @Test
    public void testConsumerLifecycle() throws Exception {
        start();

        lockingTest(consumer -> {
            doAnswer(unlockRealAnswer(consumer)).when(ahrsConsumer).addRequest(any(Consume.Request.class));
            sendConsumeRequest(10, Consume.Request.Type.ATTITUDE);
        }).assertTrue();

        assertTrue(node.isConsumingAttitude());
        assertTrue(node.hasRemoteConsumer());

        lockingTest(consumer -> {
            doAnswer(unlockRealAnswer(consumer)).when(ahrsConsumer).removeRequest(any(Consume.Request.class));
            sendConsumeRequest(0, Consume.Request.Type.ATTITUDE);
        }).assertTrue();
        assertTrue(!node.isConsumingAttitude());
        assertTrue(!node.hasRemoteConsumer());
    }

    @Override
    protected BarometerDevice mockBarometerDevice(I2CBus bus) throws Exception {
        BarometerDevice barometerDevice = super.mockBarometerDevice(bus);
        doReturn(0L).when(barometerDevice).readPressure();
        doReturn(0L).when(barometerDevice).readTemperature();
        return barometerDevice;
    }

    protected void sendConsumeRequest(int rate, Consume.Request.Type... types) throws Exception {
        Consume.Request.Builder builder = Consume.Request.newBuilder();
        builder.addAllTypes(Arrays.asList(types));
        builder.setRate(rate);
        getConnectedNode().getClient().write(builder.build());
    }
}
