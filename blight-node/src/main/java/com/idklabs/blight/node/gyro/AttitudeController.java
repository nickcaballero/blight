package com.idklabs.blight.node.gyro;

import static java.lang.Math.*;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.idklabs.blight.node.gyro.device.BarometerDevice;
import com.idklabs.blight.node.gyro.device.axis.AccelerometerDevice;
import com.idklabs.blight.node.gyro.device.axis.GyroDevice;
import com.idklabs.blight.node.gyro.device.axis.MagnetometerDevice;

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
    private double roll;
    private double pitch;
    private double yaw;

    public AttitudeController(GyroDevice gyroDevice, BarometerDevice barometerDevice,
                    AccelerometerDevice accelerometerDevice, MagnetometerDevice magnetometerDevice)
                                    throws IOException {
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

        calculateAttitude();
    }

    /**
     * Based on https://github.com/adafruit/Adafruit_10DOF/blob/master/Adafruit_10DOF.cpp
     */
    private void calculateAttitude() {
        double roll = atan2(accY, accZ);

        double pitch;
        if (accY * sin(roll) + accY * cos(roll) == 0) {
            pitch = accX > 0 ? (PI / 2) : (-PI / 2);
        } else {
            pitch = Math.atan(-accX / (accY * sin(roll) //
                            + accZ * cos(roll)));
        }

        double yaw = atan2(magZ * sin(roll) - magY * cos(roll),
                        magX * cos(pitch) //
                                        + magY * sin(pitch) * sin(roll) //
                                        + magZ * sin(pitch) * cos(roll));

        this.roll = toDegrees(roll);
        this.pitch = toDegrees(pitch);
        this.yaw = toDegrees(yaw);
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

    public double getRoll() {
        return roll;
    }

    public double getPitch() {
        return pitch;
    }

    public double getYaw() {
        return yaw;
    }
}
