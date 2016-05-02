package com.idklabs.blight.integration;

import com.idklabs.blight.node.LedController;
import com.idklabs.blight.shared.proto.Led;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * @author nick.caballero
 */
public class LedChangeTest extends AbstractIntegrationTest {
    @Test
    public void testLedChange() throws Exception {
        start();

        LedController ledController = node.getLedController();
        int limit = ledController.getRange();

        Led.Change.Builder message = Led.Change.newBuilder();
        message.setColor(Led.Color.RED);
        message.setValue(limit);
        getConnectedNode().getClient().write(message.build());

        Mockito.verify(ledController).setPwm(Led.Color.RED, limit);
    }

}
