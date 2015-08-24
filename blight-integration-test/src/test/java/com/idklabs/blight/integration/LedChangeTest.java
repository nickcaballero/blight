package com.idklabs.blight.integration;

import org.junit.Test;
import org.mockito.Mockito;

import com.idklabs.blight.node.NodeRunner;
import com.idklabs.blight.shared.proto.Led;

/**
 * Created by nick.caballero on 8/24/15.
 */
public class LedChangeTest extends AbstractIntegrationTest {
    @Test
    public void testLedChange() throws Exception {
        start();

        int value = NodeRunner.DEFAULT_LED_RANGE;
        Led.Change.Builder message = Led.Change.newBuilder();
        message.setColor(Led.Color.RED);
        message.setValue(value);
        getConnectedNode().getClient().write(message.build());

        Mockito.verify(ledController).setPwm(Led.Color.RED, value);
    }

}
