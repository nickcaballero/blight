package com.idklabs.blight.node.gyro.device;

import java.io.IOException;

import com.pi4j.io.i2c.I2CBus;
import com.pi4j.io.i2c.I2CDevice;

/**
 * Created by nick.caballero on 8/21/15.
 */
public abstract class BaseI2CDevice {

    protected final I2CDevice device;

    public BaseI2CDevice(I2CBus bus, int address) throws IOException {
        this.device = bus.getDevice(address);
    }

    protected short readSignedFromBytes(byte msb, byte lsb) {
        return (short) (msb & 0xFF | lsb << 8);
    }

    protected int readUnsignedFromBytes(byte msb, byte lsb) {
        int value = readSignedFromBytes(msb, lsb);
        return value >= 0 ? value : 0x10000 + value;
    }
}
