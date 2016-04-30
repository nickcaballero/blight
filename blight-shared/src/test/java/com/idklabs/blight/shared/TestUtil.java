package com.idklabs.blight.shared;

import com.google.common.util.concurrent.AbstractFuture;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * @author nick.caballero
 */
public class TestUtil {
    public static Future<Boolean> lockingTest(Consumer<Consumer<Boolean>> setup) {
        final AtomicReference<Boolean> test = new AtomicReference<>();
        setup.accept(result -> {
            if (test.get() != null) {
                throw new IllegalStateException();
            }
            synchronized (test) {
                test.set(result);
                test.notifyAll();
            }
        });

        return new AbstractFuture<Boolean>() {
            @Override
            public Boolean get(long timeout, TimeUnit unit)
                    throws InterruptedException, TimeoutException, ExecutionException {
                synchronized (test) {
                    test.wait(unit.toMillis(timeout));
                }
                return Boolean.TRUE.equals(test.get());
            }

            @Override
            public Boolean get() throws InterruptedException, ExecutionException {
                try {
                    return get(1, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    throw new ExecutionException(e);
                }
            }
        };
    }
}
