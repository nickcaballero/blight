package com.idklabs.blight.shared.consume;

import org.junit.Assert;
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
    private ConsumeRequestHandler<ConsumeRequest> requestHandler;

    @Test
    public void testGetLowestRequestRate() throws Exception {
        ConsumeRequest highRequest = new ConsumeRequest(2);
        ConsumeRequest lowRequest = new ConsumeRequest(1);

        requestHandler.addRequest(highRequest);
        requestHandler.addRequest(lowRequest);
        assertEquals(1, requestHandler.getLowestRequestRate());

        requestHandler.removeRequest(lowRequest);
        assertEquals(2, requestHandler.getLowestRequestRate());
    }
}