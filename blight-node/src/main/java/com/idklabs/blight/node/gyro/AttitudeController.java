package com.idklabs.blight.node.gyro;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.idklabs.blight.node.gyro.device.BarometerDevice;
import com.idklabs.blight.node.gyro.device.axis.AccelerometerDevice;
import com.idklabs.blight.node.gyro.device.axis.GyroDevice;
import com.idklabs.blight.node.gyro.device.axis.MagnetometerDevice;
import com.pi4j.io.i2c.I2CBus;
import com.pi4j.io.i2c.I2CFactory;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class AttitudeController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AttitudeController.class);

    private final Thread thread;
    private final double loopPeriod;

    private final GyroDevice gyroDevice;
    private final BarometerDevice barometerDevice;
    private final AccelerometerDevice accelerometerDevice;
    private final MagnetometerDevice magnetometerDevice;

    private double gyroX;
    private double gyroY;
    private double gyroZ;
    private double accX;
    private double accY;
    private double accZ;
    private double magX;
    private double magY;
    private double magZ;
    private double temperature;
    private double altitude;

    public AttitudeController() throws IOException {
        this.loopPeriod = 0.02;

        I2CBus bus = I2CFactory.getInstance(I2CBus.BUS_1);
        this.gyroDevice = new GyroDevice(bus);
        this.barometerDevice = new BarometerDevice(bus);
        this.accelerometerDevice = new AccelerometerDevice(bus);
        this.magnetometerDevice = new MagnetometerDevice(bus);

        this.thread = new Thread(() -> {
            while (!Thread.interrupted()) {
                try {
                    readValues();
                    Thread.sleep((long) (loopPeriod * 1000));
                } catch (Exception e) {
                    LOGGER.error("Encountered error while reading gyro", e);
                }
            }
        } , "Gyro Reader");
    }

    public void start() {
        if (thread.isAlive()) {
            throw new IllegalStateException("Already started");
        }
        thread.setDaemon(true);
        thread.start();
    }

    private double getSeaLevel() {
        return 1013.25F;
    }

    private void readValues() throws Exception {
        gyroDevice.read();
        gyroX = gyroDevice.getX();
        gyroY = gyroDevice.getY();
        gyroZ = gyroDevice.getZ();

        accelerometerDevice.read();
        accX = accelerometerDevice.getX();
        accY = accelerometerDevice.getY();
        accZ = accelerometerDevice.getZ();

        magnetometerDevice.read();
        magX = magnetometerDevice.getX();
        magY = magnetometerDevice.getY();
        magZ = magnetometerDevice.getZ();

        temperature = barometerDevice.readTemperature();
        altitude = barometerDevice.readAltitude(getSeaLevel());
    }

    public double getGyroX() {
        return gyroX;
    }

    public double getGyroY() {
        return gyroY;
    }

    public double getGyroZ() {
        return gyroZ;
    }

    public double getAccX() {
        return accX;
    }

    public double getAccY() {
        return accY;
    }

    public double getAccZ() {
        return accZ;
    }

    public double getMagX() {
        return magX;
    }

    public double getMagY() {
        return magY;
    }

    public double getMagZ() {
        return magZ;
    }

    public double getTemperature() {
        return temperature;
    }

    public double getAltitude() {
        return altitude;
    }
}
