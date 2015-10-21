package com.idklabs.blight.shared.consume;

import java.util.Collections;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.common.collect.ImmutableSet;
import com.idklabs.blight.shared.proto.Consume;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class TypedConsumeRequest extends ConsumeRequest {

    private final Set<Consume.Request.Type> types;

    @JsonCreator
    public TypedConsumeRequest(@JsonProperty("rate") long rate,
                    @JsonProperty("types") Set<Consume.Request.Type> types) {
        super(rate);
        if (types == null) {
            this.types = Collections.<Consume.Request.Type>emptySet();
        } else {
            this.types = ImmutableSet.copyOf(types);
        }
    }

    public TypedConsumeRequest(long rate, Consume.Request.Type... types) {
        this(rate, ImmutableSet.copyOf(types));
    }

    public Set<Consume.Request.Type> getTypes() {
        return types;
    }
}
