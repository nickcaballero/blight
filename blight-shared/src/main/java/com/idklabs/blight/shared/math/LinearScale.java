package com.idklabs.blight.shared.math;

/**
 * Created by nick.caballero on 8/26/15.
 */
public class LinearScale {
    private double domainMin;
    private double domainMax;
    private double rangeMin;
    private double rangeMax;

    public LinearScale(double domainMin, double domainMax, double rangeMin, double rangeMax) {
        this.domainMin = domainMin;
        this.domainMax = domainMax;
        this.rangeMin = rangeMin;
        this.rangeMax = rangeMax;
    }

    public double scale(double value) {
        return (((value - domainMin) * (rangeMax - rangeMin)) / (domainMax - domainMin)) + rangeMin;
    }
}
