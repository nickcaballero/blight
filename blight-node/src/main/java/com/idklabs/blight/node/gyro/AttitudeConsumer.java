package com.idklabs.blight.node.gyro;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.idklabs.blight.node.client.NodeClient;
import com.idklabs.blight.node.client.NodeServer;
import com.idklabs.blight.shared.proto.Sensor;
import com.idklabs.blight.shared.proto.Sensor.Accelerometer;
import com.idklabs.blight.shared.proto.Sensor.Gyro;
import com.idklabs.blight.shared.proto.Sensor.Magnetometer;
import com.idklabs.blight.shared.proto.Sensor.ThreeAxisReading;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class AttitudeConsumer implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(AttitudeConsumer.class);

    private final AttitudeController controller;
    private final NodeClient client;
    private final Object lock;
    private long consumptionRate;
    private boolean consume;

    public AttitudeConsumer(AttitudeController controller, NodeClient client) {
        this.controller = controller;
        this.client = client;
        this.lock = new Object();
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                waitForClient();
                Sensor.Reading reading = makeSensorReading();
                client.send(reading);
                Thread.sleep(consumptionRate);
            } catch (InterruptedException e) {
                //
            } catch (Exception e) {
                LOGGER.error("Encountered error while consuming gyro readings", e);
            }
        }
    }

    private void waitForClient() throws Exception {
        synchronized (lock) {
            if (!consume || !client.isConnected()) {
                lock.wait();
            }
        }
    }

    private Sensor.Reading makeSensorReading() throws Exception {
        controller.readValues();

        Sensor.Reading.Builder builder = Sensor.Reading.newBuilder();
        builder.setAccelerometer(getAccelerometer());
        builder.setGyro(getGyro());
        builder.setMagnetometer(getMagnetometer());
        builder.setBarometer(getBarometer());
        return builder.build();
    }

    private Sensor.Barometer getBarometer() {
        Sensor.Barometer.Builder builder = Sensor.Barometer.newBuilder();
        builder.setAltitude(controller.getAltitude());
        builder.setTemperature(controller.getTemperature());
        return builder.build();
    }

    private Magnetometer getMagnetometer() {
        ThreeAxisReading magReading = makeReading(controller.getMagX(), controller.getMagY(),
                        controller.getMagZ());
        return Magnetometer.newBuilder().setReading(magReading).build();
    }

    private Gyro getGyro() {
        ThreeAxisReading gyroReading = makeReading(controller.getGyroX(), controller.getGyroY(),
                        controller.getGyroZ());
        return Gyro.newBuilder().setReading(gyroReading).build();
    }

    private Accelerometer getAccelerometer() {
        ThreeAxisReading accReading = makeReading(controller.getAccX(), controller.getAccY(),
                        controller.getAccZ());
        return Accelerometer.newBuilder().setReading(accReading).build();
    }

    private ThreeAxisReading makeReading(double x, double y, double z) {
        return ThreeAxisReading.newBuilder().setX(x).setY(y).setZ(z).build();
    }

    public void handleMessage(NodeServer server, Sensor.Consume message) {
        synchronized (lock) {
            if (message.getRate() == 0 && consume) {
                consume = false;
                lock.notifyAll();
            } else if (!consume || consumptionRate != message.getRate()) {
                consume = true;
                consumptionRate = message.getRate();
                lock.notifyAll();
            }
        }
    }
}
