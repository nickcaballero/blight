package com.idklabs.blight.node.i2c;

import com.pi4j.io.i2c.I2CBus;
import com.pi4j.io.i2c.I2CDevice;

import java.io.IOException;

/**
 * Basic I2C class
 *
 * @author nick.caballero
 */
public abstract class BaseI2CDevice {

    protected final I2CDevice device;

    public BaseI2CDevice(I2CBus bus, int address) throws IOException {
        this.device = bus.getDevice(address);
    }

    protected short readSignedFromBytes(byte msb, byte lsb) {
        return (short) ((msb << 8) | (lsb & 0xff));
    }

    protected int readUnsignedFromBytes(byte msb, byte lsb) {
        int value = readSignedFromBytes(msb, lsb);
        return value >= 0 ? value : 0x10000 + value;
    }

    protected byte[] readToBuffer(int address, int bytes) throws IOException {
        byte[] buffer = new byte[bytes];
        device.read(address, buffer, 0, bytes);
        return buffer;
    }
}
