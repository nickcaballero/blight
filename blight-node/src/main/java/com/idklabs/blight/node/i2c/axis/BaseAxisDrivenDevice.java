package com.idklabs.blight.node.i2c.axis;

import com.idklabs.blight.node.i2c.BaseI2CDevice;
import com.pi4j.io.i2c.I2CBus;

import java.io.IOException;

/**
 * Basic I2C device with 3-axis interface
 * <p>
 * Based on https://github.com/adafruit/Adafruit_LSM303DLHC/blob/master/Adafruit_LSM303_U.cpp
 *
 * @author nick.caballero
 */
public abstract class BaseAxisDrivenDevice extends BaseI2CDevice {

    protected final byte[] buffer;
    protected float x;
    protected float y;
    protected float z;
    private byte readCommand;

    public BaseAxisDrivenDevice(I2CBus bus, byte address, byte readCommand) throws IOException {
        super(bus, address);
        this.buffer = new byte[6];
        this.readCommand = readCommand;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getZ() {
        return z;
    }

    public void read() throws IOException {
        device.write(readCommand);
        device.read(buffer, 0, 6);
    }

    protected long readBigEndianFromBuffer(int offset) {
        return readSignedFromBytes(buffer[offset], buffer[offset + 1]);
    }

    protected long readLittleEndianFromBuffer(int offset) {
        return readSignedFromBytes(buffer[offset + 1], buffer[offset]);
    }
}
