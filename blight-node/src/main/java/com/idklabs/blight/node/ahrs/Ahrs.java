package com.idklabs.blight.node.ahrs;

/**
 * @author nick.caballero
 */
public interface Ahrs {
    double getPitch();

    double getRoll();

    double getYaw();

    void update(double gx, double gy, double gz, double ax, double ay, double az, double mx, double my, double mz);

    void reset();

    long getSamplePeriod();
}
