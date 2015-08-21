package com.idklabs.blight.node.gyro.device.axis;

import java.io.IOException;

import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class AccelerometerDevice extends BaseAxisDrivenDevice {

    private static final float GRAVITY = 9.80665F;
    private static final double LSB = 0.001;
    private static final double GRAVITY_LSB_CONSTANT = LSB * GRAVITY;

    private static final byte ADDRESS = 0x32 >> 1;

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
}
