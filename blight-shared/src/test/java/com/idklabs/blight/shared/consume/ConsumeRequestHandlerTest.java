package com.idklabs.blight.shared.consume;

import com.idklabs.blight.shared.proto.Consume;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Spy;
import org.mockito.runners.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

/**
 * @author nick.caballero
 */
@RunWith(MockitoJUnitRunner.class)
public class ConsumeRequestHandlerTest {

    @Spy
    private AbstractCoalescingConsumer requestHandler;

    @Test
    public void testGetLowestRequestRate() throws Exception {
        Consume.Request highRequest = Consume.Request.newBuilder().setRate(2).build();
        Consume.Request lowRequest = Consume.Request.newBuilder().setRate(1).build();

        requestHandler.addRequest(highRequest);
        requestHandler.addRequest(lowRequest);
        assertEquals(1, requestHandler.getLowestRequestRate());

        requestHandler.removeRequest(lowRequest);
        assertEquals(2, requestHandler.getLowestRequestRate());
    }
}