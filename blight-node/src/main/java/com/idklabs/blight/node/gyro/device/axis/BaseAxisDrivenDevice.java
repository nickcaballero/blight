package com.idklabs.blight.node.gyro.device.axis;

import java.io.IOException;

import com.idklabs.blight.node.gyro.device.BaseI2CDevice;
import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
 *
 * Based on https://github.com/adafruit/Adafruit_LSM303DLHC/blob/master/Adafruit_LSM303_U.cpp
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

    protected long readLoHiFromBuffer(int offset) {
        return 0xFF & buffer[offset] | buffer[offset + 1] << 8;
    }

    protected long readHiLoFromBuffer(int offset) {
        return buffer[offset] << 8 | 0xFF & buffer[offset + 1];
    }
}
