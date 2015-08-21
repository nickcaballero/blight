package com.idklabs.blight.node.gyro.device.axis;

import java.io.IOException;

import com.idklabs.blight.node.gyro.device.BaseI2CDevice;
import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
 *
 * Based on https://github.com/adafruit/Adafruit_LSM303DLHC/blob/master/Adafruit_LSM303_U.cpp
 */
public class BaseAxisDrivenDevice extends BaseI2CDevice {

    protected final byte[] buffer;
    protected double x;
    protected double y;
    protected double z;
    private byte readCommand;

    public BaseAxisDrivenDevice(I2CBus bus, byte address, byte readCommand) throws IOException {
        super(bus, address);
        this.buffer = new byte[6];
        this.readCommand = readCommand;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getZ() {
        return z;
    }

    protected int readIntFromBuffer(int offset) {
        return (buffer[offset] & (0xFF << 8)) | (buffer[offset + 1] & 0xFF);
    }

    public void read() throws IOException {
        device.write(readCommand);
        device.read(buffer, 0, 6);

        x = readIntFromBuffer(0);
        y = readIntFromBuffer(2);
        z = readIntFromBuffer(4);
    }
}
