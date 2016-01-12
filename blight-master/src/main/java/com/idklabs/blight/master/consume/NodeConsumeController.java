package com.idklabs.blight.master.consume;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import com.google.common.base.Throwables;
import com.idklabs.blight.master.model.Node;
import com.idklabs.blight.shared.consume.ConsumeRequestHandler;
import com.idklabs.blight.shared.consume.TypedConsumeRequest;
import com.idklabs.blight.shared.proto.Consume;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class NodeConsumeController extends ConsumeRequestHandler<TypedConsumeRequest> {

    private static final Logger LOGGER = LoggerFactory.getLogger(NodeConsumeController.class);

    private final Node node;
    private long rate;
    private Set<Consume.Request.Type> types;

    public NodeConsumeController(Node node) {
        this.node = node;
    }

    @Override
    protected void handleRequestUpdate() {
        long rate = getLowestRequestRate();
        Set<Consume.Request.Type> types = requests.stream().map(TypedConsumeRequest::getTypes)
                        .flatMap(Collection::stream).collect(Collectors.toSet());

        if(rate != this.rate || !types.equals(this.types)) {
            this.rate = rate;
            this.types = types;

            Consume.Request.Builder builder = Consume.Request.newBuilder();
            builder.setRate(rate);
            builder.addAllTypes(types);
            Consume.Request request = builder.build();

            LOGGER.debug("Sending consume request for node {}: {}", getNode(), request);
            try {
                getNode().getClient().write(request);
            } catch (Exception e) {
                Throwables.propagate(e);
            }
        }
    }

    protected Node getNode() {
        return node;
    }

}
