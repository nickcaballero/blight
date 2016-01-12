package com.idklabs.blight.master;

import com.idklabs.blight.master.model.Client;
import com.idklabs.blight.master.model.Node;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

/**
 * @author nick.caballero
 */
@RunWith(MockitoJUnitRunner.class)
public class NodeTestBase {

    private Node node;
    private Client client;

    @Before
    public void setUp() throws Exception {
        client = Mockito.mock(Client.class);
        node = Mockito.spy(new Node(client));
    }

    protected Client getClient() {
        return client;
    }

    protected Node getNode() {
        return node;
    }
}
