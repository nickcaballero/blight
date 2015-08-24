package com.idklabs.blight.node.gyro.device.axis;

import java.io.IOException;

import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class MagnetometerDevice extends BaseAxisDrivenDevice {

    public static final byte ADDRESS = 0x3C >> 1;

    private static final byte GAIN = 0x20;
    private static final int LSB_XY = 1100;
    private static final int LSB_Z = 980;
    private static final int GAUSS_TO_MICRO_TESLA = 100;

    public MagnetometerDevice(I2CBus bus) throws IOException {
        super(bus, ADDRESS, (byte) 0x05);
        device.write(0x02, (byte) 0x00);
        device.write(0x01, (byte) ((GAIN & 0x07) << 2));
    }

    @Override
    public void read() throws IOException {
        int value = device.read(0x09);
        if ((value & 0x1) == 0) {
            return;
        }

        super.read();
        x = x / LSB_XY * GAUSS_TO_MICRO_TESLA;
        y = y / LSB_XY * GAUSS_TO_MICRO_TESLA;
        z = z / LSB_Z * GAUSS_TO_MICRO_TESLA;
    }

    @Override
    protected long readIntFromBuffer(int offset) {
        return buffer[offset] | buffer[offset + 1] << 8;
    }
}
