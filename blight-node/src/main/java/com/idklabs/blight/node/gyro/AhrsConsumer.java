package com.idklabs.blight.node.gyro;

import com.google.common.base.Throwables;
import com.idklabs.blight.node.Node;
import com.idklabs.blight.node.NodeConfiguration;
import com.idklabs.blight.node.ahrs.Ahrs;
import com.idklabs.blight.shared.consume.ConsumeRequest;
import com.idklabs.blight.shared.consume.ConsumeRequestHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Constructor;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class AhrsConsumer extends ConsumeRequestHandler<ConsumeRequest> implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(AhrsConsumer.class);

    private final DeviceController controller;
    private final NodeConfiguration configuration;
    private final AtomicLong consumptionRate;
    private Ahrs ahrs;

    public AhrsConsumer(DeviceController controller, NodeConfiguration configuration) {
        this.controller = controller;
        this.configuration = configuration;
        this.consumptionRate = new AtomicLong(0);
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                long rate = getSynchronizedRate();
                initializeAhrs(rate);

                controller.readValues();
                ahrs.update(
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

    private void initializeAhrs(long rate) {
        if (ahrs == null || ahrs.getSamplePeriod() != rate) {
            ahrs = createAhrs(rate);
            ahrs.reset();
        }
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
    }

    public Ahrs getAhrs() {
        return ahrs;
    }

    public DeviceController getController() {
        return controller;
    }
}
