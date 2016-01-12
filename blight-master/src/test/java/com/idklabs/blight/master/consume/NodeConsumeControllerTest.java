package com.idklabs.blight.master.consume;

import com.idklabs.blight.master.NodeTestBase;
import com.idklabs.blight.master.model.Client;
import com.idklabs.blight.shared.consume.TypedConsumeRequest;
import com.idklabs.blight.shared.proto.Consume;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

/**
 * @author nick.caballero
 */
public class NodeConsumeControllerTest extends NodeTestBase {

    private NodeConsumeController controller;

    @Before
    @Override
    public void setUp() throws Exception {
        super.setUp();
        controller = spy(new NodeConsumeController(getNode()));
    }

    @Test
    public void testHandleRequestUpdate() throws Exception {
        TypedConsumeRequest request = new TypedConsumeRequest(10, Collections.singleton(Consume.Request.Type.ATTITUDE));
        controller.addRequest(request);
        controller.handleRequestUpdate();

        Client client = getClient();
        ArgumentCaptor<Consume.Request> captor = ArgumentCaptor.forClass(Consume.Request.class);
        verify(client).write(captor.capture());

        Consume.Request message = captor.getValue();
        assertEquals(10, message.getRate());
        assertTrue(message.getTypesList().contains(Consume.Request.Type.ATTITUDE));
    }
}