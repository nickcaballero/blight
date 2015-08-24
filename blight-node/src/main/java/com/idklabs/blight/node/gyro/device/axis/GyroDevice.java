package com.idklabs.blight.node.gyro.device.axis;

import java.io.IOException;

import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
 *
 * Based on https://github.com/adafruit/Adafruit_L3GD20_U/blob/master/Adafruit_L3GD20_U.cpp
 */
public class GyroDevice extends BaseAxisDrivenDevice {

    public static final byte ADDRESS = 0x6B;

    private static final float SENSITIVITY = 0.070F;
    private static final float DPS_TO_RADS = 0.017453293F;
    private static final float SENSITIVITY_DPS_TO_RADS = SENSITIVITY * DPS_TO_RADS;

    public GyroDevice(I2CBus bus) throws IOException {
        super(bus, ADDRESS, (byte) (0x28 | 0x80));
        device.write(0x20, (byte) 0x00);
        device.write(0x20, (byte) 0x0F);
        device.write(0x23, (byte) 0x20);
    }

    @Override
    public void read() throws IOException {
        super.read();
        x *= SENSITIVITY_DPS_TO_RADS;
        y *= SENSITIVITY_DPS_TO_RADS;
        z *= SENSITIVITY_DPS_TO_RADS;
    }

    @Override
    protected long readIntFromBuffer(int offset) {
        return buffer[offset] | (buffer[offset + 1] << 8);
    }
}
