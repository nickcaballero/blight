package com.idklabs.blight.integration;

import static com.idklabs.blight.shared.TestUtil.lockingTest;
import static com.idklabs.blight.shared.TestUtil.unlockAnswer;
import static org.mockito.Mockito.doAnswer;

import com.idklabs.blight.node.LedController;
import com.idklabs.blight.shared.proto.Led;
import org.junit.Test;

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

        lockingTest(consumer -> {
            doAnswer(unlockAnswer(consumer))
                    .when(ledController)
                    .setPwm(Led.Color.RED, limit);
            getConnectedNode().getClient().write(message.build());
        }).assertTrue();
    }

}
