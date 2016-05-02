package com.idklabs.blight.node.gyro;

import com.google.common.base.Throwables;
import com.idklabs.blight.node.NodeConfiguration;
import com.idklabs.blight.node.ahrs.Ahrs;
import com.idklabs.blight.shared.consume.AbstractCoalescingConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Constructor;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @author nick.caballero
 */
public class AhrsConsumer extends AbstractCoalescingConsumer implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(AhrsConsumer.class);

    private final DeviceController controller;
    private final NodeConfiguration configuration;
    private final AtomicLong consumptionRate;
    private final AtomicReference<Ahrs> ahrs;

    public AhrsConsumer(DeviceController controller, NodeConfiguration configuration) {
        this.controller = controller;
        this.configuration = configuration;
        this.consumptionRate = new AtomicLong(0);
        this.ahrs = new AtomicReference<>();
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                long rate = getSynchronizedRate();
                Ahrs localAhrs = initializeAhrs(rate);

                controller.readValues();
                localAhrs.update(
                        controller.getGyroX(), controller.getGyroY(), controller.getGyroZ(),
                        controller.getAccX(), controller.getAccY(), controller.getAccZ(),
                        controller.getMagX(), controller.getMagY(), controller.getMagZ());

                Thread.sleep(rate);
            } catch (InterruptedException e) {
                //
            } catch (Exception e) {
                LOGGER.error("Encountered error while consuming gyro readings", e);
            }
        }
    }

    public Thread start() {
        Thread thread = new Thread(this, "Attitude Consumer");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private Ahrs initializeAhrs(long rate) {
        Ahrs currentAhrs = ahrs.get();
        if (currentAhrs == null || currentAhrs.getSamplePeriod() != rate) {
            synchronized (ahrs) {
                currentAhrs = createAhrs(rate);
                currentAhrs.reset();
                ahrs.set(currentAhrs);
            }
        }
        return currentAhrs;
    }

    private Ahrs createAhrs(long rate) {
        Class<? extends Ahrs> ahrsClass = configuration.getAhrsClass();
        try {
            Constructor<? extends Ahrs> constructor = ahrsClass.getConstructor(Long.TYPE);
            return constructor.newInstance(rate);
        } catch (Exception e) {
            throw Throwables.propagate(e);
        }
    }

    private long getSynchronizedRate() throws InterruptedException {
        long rate = consumptionRate.get();
        if (rate == 0) {
            synchronized (consumptionRate) {
                while ((rate = consumptionRate.get()) == 0) {
                    consumptionRate.wait();
                }
            }
        }
        return rate;
    }

    @Override
    protected void handleRequestUpdate() {
        long rate = getLowestRequestRate();
        synchronized (consumptionRate) {
            consumptionRate.set(rate);
            consumptionRate.notifyAll();
        }
    }

    public boolean isConsuming() {
        synchronized (consumptionRate) {
            return consumptionRate.get() > 0;
        }
    }

    public void stopConsuming() {
        requests.clear();
        handleRequestUpdate();
        synchronized (ahrs) {
            ahrs.set(null);
        }
    }

    /**
     * Get the current AHRS in use. Waits until it is initialized if consuming.
     *
     * @return ahrs
     * @throws InterruptedException
     */
    public Ahrs getAhrs() throws InterruptedException {
        synchronized (ahrs) {
            Ahrs currentAhrs = null;
            if (isConsuming()) {
                while ((currentAhrs = ahrs.get()) == null) {
                    ahrs.wait();
                }
            }
            return currentAhrs;
        }
    }

    public DeviceController getController() {
        return controller;
    }
}
