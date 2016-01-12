package com.idklabs.blight.shared;

import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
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

    class DefaultMessageConsumer<P> implements MessageConsumer<P> {

        private final Multimap<Predicate<Message>, BiConsumer<P, Message>> consumers;
        private final P target;

        public DefaultMessageConsumer(P target) {
            this.target = target;
            this.consumers = ArrayListMultimap.create();
        }

        @Override
        public void addConsumer(Predicate<Message> predicate, BiConsumer<P, Message> consumer) {
            consumers.put(predicate, consumer);
        }

        public void consume(Message message) {
            consumers.entries().stream()
                    .parallel()
                    .filter(entry -> entry.getKey().apply(message))
                    .forEach(entry -> entry.getValue().accept(target, message));
        }
    }
}