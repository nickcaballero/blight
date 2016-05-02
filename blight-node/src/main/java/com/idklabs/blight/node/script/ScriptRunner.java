package com.idklabs.blight.node.script;

import com.google.common.base.Preconditions;
import com.google.common.base.Throwables;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.ICountDownLatch;
import com.hazelcast.core.ILock;
import com.idklabs.blight.shared.proto.Script;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.script.ScriptEngine;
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

    private final ScriptController controller;
    private final ScriptConsole console;
    private final String script;
    private String latchId;
    private ScheduledExecutorService executorService;

    ScriptRunner(ScriptController controller, String script, ScriptConsole console) {
        this.controller = controller;
        this.script = script;
        this.console = console;
    }

    @Override
    public void run() {
        Preconditions.checkNotNull(latchId);

        executorService = Executors.newScheduledThreadPool(2);
        ScriptEngine engine = controller.getEngineManager().getEngineByName("nashorn");
        HazelcastInstance hazelcastInstance = controller.getHazelcastProvider().getHazelcastInstance();

        engine.put("console", console);
        engine.put("setTimeout", (AsyncHandler) this::setTimeout);
        engine.put("setInterval", (AsyncHandler) this::setInterval);
        engine.put("clearTimeout", (Consumer<Runnable>) Runnable::run);
        engine.put("clearInterval", (Consumer<Runnable>) Runnable::run);
        engine.put("synchronize", (Consumer<Number>) (delay) -> {

            // Update the count of threads to synchronize
            String syncLock = "syncLock-" + latchId;
            ILock lock = hazelcastInstance.getLock(syncLock);
            ICountDownLatch latch = hazelcastInstance.getCountDownLatch(latchId);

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
            ICountDownLatch latch = hazelcastInstance.getCountDownLatch(latchId);
            latch.await(30, TimeUnit.SECONDS);
            engine.eval(script);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
            shutdown();
        }
    }

    private Runnable setInterval(Runnable fn, Number delay) {
        ScheduledFuture<?> future = executorService.scheduleWithFixedDelay(fn, delay.longValue(), delay.longValue(), TimeUnit.MILLISECONDS);
        return () -> future.cancel(true);
    }

    private Runnable setTimeout(Runnable fn, Number delay) {
        ScheduledFuture<?> future = executorService.schedule(fn, delay.longValue(), TimeUnit.MILLISECONDS);
        return () -> future.cancel(true);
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

    public void setLogLevel(Script.ScriptLogLevel.Level level) {
        console.level(level);
    }

    @FunctionalInterface
    public interface AsyncHandler {
        Runnable handle(Runnable fn, Number delay);
    }
}
