package com.idklabs.blight.node.ahrs;

import static java.lang.Math.PI;
import static java.lang.Math.atan;
import static java.lang.Math.atan2;
import static java.lang.Math.cos;
import static java.lang.Math.sin;
import static java.lang.Math.toDegrees;

/**
 * Implementation of AHRS based on filter fusion from https://github.com/adafruit/Adafruit_10DOF/blob/master/Adafruit_10DOF.cpp
 *
 * @author nick.caballero
 */
public class AdafruitAhrs implements Ahrs {

    private final long rate;
    private double roll;
    private double pitch;
    private double yaw;

    public AdafruitAhrs(long rate) {
        this.rate = rate;
    }

    @Override
    public double getPitch() {
        return pitch;
    }

    @Override
    public double getRoll() {
        return roll;
    }

    @Override
    public double getYaw() {
        return yaw;
    }

    @Override
    public void update(double gx, double gy, double gz, double ax, double ay, double az, double mx, double my, double mz) {
        roll = atan2(ay, az);

        double p1 = ay * sin(roll) + az * cos(roll);
        if (p1 == 0) {
            pitch = ax > 0 ? PI / 2 : -PI / 2;
        } else {
            pitch = atan(-ax / (p1));
        }

        yaw = atan2(mz * sin(roll) - my * cos(roll),
                mx * cos(pitch) +
                        my * sin(pitch) * sin(roll) +
                        mz * sin(pitch) * cos(roll));

        roll = toDegrees(roll);
        pitch = toDegrees(pitch);
        yaw = toDegrees(yaw);
    }

    @Override
    public void reset() {

    }

    @Override
    public long getSamplePeriod() {
        return rate;
    }
}
