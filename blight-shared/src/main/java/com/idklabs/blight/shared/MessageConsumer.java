package com.idklabs.blight.shared;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.protobuf.Message;

import java.util.function.BiConsumer;

/**
 * Created by nick.caballero on 8/22/15.
 */
public interface MessageConsumer<P> {
    void addConsumer(Predicate<Message> predicate, BiConsumer<P, Message> consumer);

    @SuppressWarnings("unchecked")
    default <T extends Message> void addConsumer(Class<T> type, BiConsumer<P, T> consumer) {
        Predicate predicate = Predicates.instanceOf(type);
        addConsumer(predicate, (BiConsumer<P, Message>) consumer);
    }
}