package com.idklabs.blight.shared;

import com.google.common.base.Throwables;
import com.google.common.util.concurrent.AbstractFuture;
import org.junit.Assert;
import org.mockito.stubbing.Answer;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * @author nick.caballero
 */
public class TestUtil {

    public static <T> Answer<T> unlockAnswer(Consumer<Boolean> consumer) {
        return invocation -> {
            consumer.accept(true);
            return null;
        };
    }

    public static Answer unlockRealAnswer(Consumer<Boolean> consumer) {
        return invocation -> {
            boolean result = true;
            try {
                return invocation.callRealMethod();
            } catch (Exception e) {
                result = false;
                throw e;
            } finally {
                consumer.accept(result);
            }
        };
    }

    public static AssertAtomicFuture lockingTest(UncheckedConsumer<Consumer<Boolean>> setup) {
        final AtomicReference<Boolean> test = new AtomicReference<>();
        try {
            setup.accept(result -> {
                if (test.get() != null) {
                    throw new IllegalStateException();
                }
                synchronized (test) {
                    test.set(result);
                    test.notifyAll();
                }
            });
        } catch (Exception e) {
            throw Throwables.propagate(e);
        }

        return new AssertAtomicFuture(test);
    }

    @FunctionalInterface
    public interface UncheckedConsumer<T> {
        void accept(T value) throws Exception;
    }

    public static class AssertAtomicFuture extends AbstractFuture<Boolean> {

        private final AtomicReference<Boolean> test;

        public AssertAtomicFuture(AtomicReference<Boolean> test) {
            this.test = test;
        }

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
                return get(5, TimeUnit.SECONDS);
            } catch (TimeoutException e) {
                throw new ExecutionException(e);
            }
        }

        public void assertTrue() throws Exception {
            Assert.assertTrue(get());
        }

        public void assertFalse() throws Exception {
            Assert.assertFalse(get());
        }
    }
}
