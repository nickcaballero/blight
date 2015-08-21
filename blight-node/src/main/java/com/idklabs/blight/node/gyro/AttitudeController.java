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

    public AttitudeController(GyroDevice gyroDevice, BarometerDevice barometerDevice, AccelerometerDevice accelerometerDevice, MagnetometerDevice magnetometerDevice) throws IOException {
        this.gyroDevice = gyroDevice;
        this.barometerDevice = barometerDevice;
        this.accelerometerDevice = accelerometerDevice;
        this.magnetometerDevice = magnetometerDevice;
    }

    private double getSeaLevel() {
        return 1013.25F;
    }

    protected void readValues() throws Exception {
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
