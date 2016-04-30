package com.idklabs.blight.node.script;

import com.google.common.base.Preconditions;
import com.google.common.base.Throwables;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.ICountDownLatch;
import com.hazelcast.core.ILock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * @author nick.caballero
 */
class ScriptRunner implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScriptRunner.class);
    private static final int SYNCHRONIZATION_MARGIN = 10;

    private final ScriptEngineManager engineManager;
    private final HazelcastInstance hazelcastClient;
    private final String script;
    private String latchId;
    private ScheduledExecutorService executorService;

    ScriptRunner(ScriptEngineManager engineManager, HazelcastInstance hazelcastClient, String script) {
        this.engineManager = engineManager;
        this.hazelcastClient = hazelcastClient;
        this.script = script;
    }

    @Override
    public void run() {
        Preconditions.checkNotNull(latchId);

        executorService = Executors.newScheduledThreadPool(2);
        ScriptEngine engine = engineManager.getEngineByName("nashorn");

        engine.put("setTimeout", (AsyncHandler) (fn, delay) -> {
            ScheduledFuture<?> future = executorService.schedule(fn, delay.longValue(), TimeUnit.MILLISECONDS);
            return () -> future.cancel(true);
        });
        engine.put("setInterval", (AsyncHandler) (fn, delay) -> {
            ScheduledFuture<?> future = executorService.scheduleWithFixedDelay(fn, delay.longValue(), delay.longValue(), TimeUnit.MILLISECONDS);
            return () -> future.cancel(true);
        });
        engine.put("clearTimeout", (Consumer<Runnable>) Runnable::run);
        engine.put("clearInterval", (Consumer<Runnable>) Runnable::run);
        engine.put("synchronize", (Consumer<Number>) (delay) -> {

            // Update the count of threads to synchronize
            String syncLock = "syncLock-" + latchId;
            ILock lock = hazelcastClient.getLock(syncLock);
            ICountDownLatch latch = hazelcastClient.getCountDownLatch(latchId);

            lock.lock();
            try {
                int currentCount = latch.getCount();
                while (latch.getCount() > 0) {
                    latch.countDown();
                }
                latch.trySetCount(currentCount + 1);
            } finally {
                lock.unlock();
            }

            // Wait for another thread before moving on
            while (latch.getCount() < 2 && !Thread.interrupted()) {
                sleep(SYNCHRONIZATION_MARGIN);
            }

            // Give time for other threads to latch
            sleep(delay.longValue());

            // Wait for latch and reset at the end
            try {
                latch.countDown();
                latch.await(delay.longValue(), TimeUnit.MILLISECONDS);
            } catch (InterruptedException e) {
                throw Throwables.propagate(e);
            } finally {
                latch.trySetCount(0);
            }
        });

        try {
            ICountDownLatch latch = hazelcastClient.getCountDownLatch(latchId);
            latch.await(30, TimeUnit.SECONDS);
            engine.eval(script);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            shutdown();
        }
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw Throwables.propagate(e);
        }
    }

    public void shutdown() {
        executorService.shutdownNow();
    }

    public void setLatchId(String latchId) {
        this.latchId = latchId;
    }

    @FunctionalInterface
    public interface AsyncHandler {
        Runnable handle(Runnable fn, Number delay);
    }
}
