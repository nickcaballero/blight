package com.idklabs.blight.node.gyro;

import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.idklabs.blight.shared.consume.ConsumeRequest;
import com.idklabs.blight.shared.consume.ConsumeRequestHandler;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class AttitudeConsumer extends ConsumeRequestHandler<ConsumeRequest>implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(AttitudeConsumer.class);

    private final AttitudeController controller;
    private final AtomicLong consumptionRate;

    public AttitudeConsumer(AttitudeController controller) {
        this.controller = controller;
        this.consumptionRate = new AtomicLong(0);
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                long rate = getSynchronizedRate();
                controller.readValues();
                Thread.sleep(rate);
            } catch (InterruptedException e) {
                //
            } catch (Exception e) {
                LOGGER.error("Encountered error while consuming gyro readings", e);
            }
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
}
