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
    private final Axis earthAxis;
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
                    AccelerometerDevice accelerometerDevice, MagnetometerDevice magnetometerDevice,
                    Axis earthAxis) throws IOException {
        this.gyroDevice = gyroDevice;
        this.barometerDevice = barometerDevice;
        this.accelerometerDevice = accelerometerDevice;
        this.magnetometerDevice = magnetometerDevice;
        this.earthAxis = earthAxis;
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

        calculateMagnetometer();

        temperature = barometerDevice.readTemperature();
        altitude = barometerDevice.readAltitude(getSeaLevel());

        calculateAttitude();
    }

    private void calculateMagnetometer() throws IOException {
        magnetometerDevice.read();
        magX = magnetometerDevice.getX();
        magY = magnetometerDevice.getY();
        magZ = magnetometerDevice.getZ();

        double _accX, _accY, _accZ, _magX, _magY, _magZ;
        switch (earthAxis) {
            case X:
                _accX = accY;
                _accY = accZ;
                _accZ = accX;
                _magX = magY;
                _magY = magZ;
                _magZ = magX;
                break;
            case Y:
                _accX = accZ;
                _accY = accX;
                _accZ = accY;
                _magX = magZ;
                _magY = magX;
                _magZ = magY;
                break;
            default:
                _accX = accX;
                _accY = accY;
                _accZ = accZ;
                _magX = magX;
                _magY = magY;
                _magZ = magZ;
                break;
        }

        double roll = lateralAxis(_accY, _accX, _accY);
        double pitch = lateralAxis(_accX, _accY, _accZ);

        double cosRoll = cos(roll);
        double sinRoll = sin(roll);
        double cosPitch = cos(-1 * pitch);
        double sinPitch = sin(-1 * pitch);
        _magX = _magX * cosPitch + _magZ * sinPitch;
        _magY = _magX * sinRoll * sinPitch + _magY * cosRoll - _magZ * sinRoll * cosPitch;

        switch (earthAxis) {
            case X:
                magY = _magX;
                magZ = _magY;
                break;
            case Y:
                magZ = _magX;
                magX = _magY;
                break;
            default:
                magX = _magX;
                magY = _magY;
                break;
        }
    }

    /**
     * Based on https://github.com/adafruit/Adafruit_10DOF/blob/master/Adafruit_10DOF.cpp
     */
    private void calculateAttitude() {
        double roll = lateralAxis(accY, accX, accZ);
        double pitch = lateralAxis(accX, accY, accZ, accZ >= 0 ? 1 : -1);


        double yaw;
        switch (earthAxis) {
            case X:
                yaw = atan2(magZ, magY);
                break;
            case Y:
                yaw = atan2(magX, magZ);
                break;
            default:
                yaw = atan2(magY, magX);
                break;
        }

        this.roll = toDegrees(roll);
        this.pitch = toDegrees(pitch);
        this.yaw = toDegrees(yaw);
    }

    private double lateralAxis(double a, double b, double c) {
        return lateralAxis(a, b, c, 1);
    }

    private double lateralAxis(double a, double b, double c, double d) {
        return atan2(a, d * sqrt(pow(b, 2) + pow(c, 2)));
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
