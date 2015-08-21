package com.idklabs.blight.node.gyro.device;

import java.io.IOException;

import com.pi4j.io.i2c.I2CBus;
import com.pi4j.io.i2c.I2CDevice;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class BaseI2CDevice {

    protected final I2CDevice device;

    public BaseI2CDevice(I2CBus bus, int address) throws IOException {
        this.device = bus.getDevice(address);
    }
}
