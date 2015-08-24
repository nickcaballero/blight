package com.idklabs.blight.node.gyro.device.axis;

import java.io.IOException;

import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class AccelerometerDevice extends BaseAxisDrivenDevice {

    public static final byte ADDRESS = 0x32 >> 1;

    private static final float GRAVITY = 9.80665F;
    private static final float LSB = 0.001F;
    private static final float GRAVITY_LSB_CONSTANT = LSB * GRAVITY;

    public AccelerometerDevice(I2CBus bus) throws IOException {
        super(bus, ADDRESS, (byte) (0x28 | 0x80));
        device.write(0x20, (byte) 0x57);
    }

    @Override
    public void read() throws IOException {
        super.read();
        x *= GRAVITY_LSB_CONSTANT;
        y *= GRAVITY_LSB_CONSTANT;
        z *= GRAVITY_LSB_CONSTANT;
    }

    @Override
    protected long readIntFromBuffer(int offset) {
        return (buffer[offset] | (buffer[offset + 1] << 8)) >> 4;
    }
}
