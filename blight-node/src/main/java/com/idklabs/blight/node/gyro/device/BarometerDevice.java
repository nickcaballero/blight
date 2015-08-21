package com.idklabs.blight.node.gyro.device;

import java.io.IOException;

import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
 *
 * Based on https://github.com/adafruit/Adafruit_BMP085_Unified/blob/master/Adafruit_BMP085_U.cpp
 */
public class BarometerDevice extends BaseI2CDevice {

    private static final int ADDRESS = 0x77;
    private static final int REGISTER_CONTROL = 0xF4;
    private static final int REGISTER_DATA = 0xF6;
    private static final int MODE = 3;

    private final long CAL_AC1;
    private final long CAL_AC2;
    private final long CAL_AC3;
    private final long CAL_AC4;
    private final long CAL_AC5;
    private final long CAL_AC6;
    private final long CAL_B1;
    private final long CAL_B2;
    private final long CAL_MB;
    private final long CAL_MC;
    private final long CAL_MD;

    public BarometerDevice(I2CBus bus) throws IOException {
        super(bus, ADDRESS);

        if (device.read(0xD0) != 0x55) {
            throw new IllegalStateException("Unable to identify barometer chip");
        }

        int register = 0xA8;
        CAL_AC1 = readInt((register += 2));
        CAL_AC2 = readInt((register += 2));
        CAL_AC3 = readInt((register += 2));
        CAL_AC4 = readInt((register += 2));
        CAL_AC5 = readInt((register += 2));
        CAL_AC6 = readInt((register += 2));
        CAL_B1 = readInt((register += 2));
        CAL_B2 = readInt((register += 2));
        CAL_MB = readInt((register += 2));
        CAL_MC = readInt((register += 2));
        CAL_MD = readInt(register);
    }

    public double readAltitude(double seaLevel) throws IOException, InterruptedException {
        long atmospheric = readPressure();
        return 44330.0 * (1.0 - Math.pow(atmospheric / seaLevel, 0.1903));
    }

    public long readPressure() throws IOException, InterruptedException {
        long pressure = readRawPressure();

        long temperature = compensateTemperature(readRawTemperature());

        long b6 = temperature - 4000;
        long b6SquS12 = (b6 * b6) >> 12;

        long a1 = (CAL_B2 * b6SquS12) >> 11;
        long a2 = (CAL_AC2 * b6) >> 11;
        long a3 = (((CAL_AC1 * 4 + a1 + a2) << MODE) + 2) >> 2;
        long a = (pressure - a3) * (50000 >> MODE);

        long b1 = (CAL_AC3 * b6) >> 13;
        long b2 = (CAL_B1 * b6SquS12) >> 16;
        long b3 = (b1 + b2 + 2) >> 2;
        long b = (CAL_AC4 * (b3 + 32768)) >> 15;

        long c1;
        if (a < 0x80000000) {
            c1 = (a << 1) / b;
        } else {
            c1 = (a / b) << 1;
        }

        long c2 = c1 >> 8;
        long c3 = (c2 * c2 * 3038) >> 16;
        long c4 = (-7357 * c1) >> 16;
        return c1 + ((c3 + c4 + 3791) >> 4);
    }

    public long readTemperature() throws IOException, InterruptedException {
        long temperature = compensateTemperature(readRawTemperature());
        return ((temperature + 8) >> 4) / 10;
    }

    private long compensateTemperature(long temperature) {
        long x1 = (temperature - CAL_AC6) * (CAL_AC5) >> 15;
        return x1 + (CAL_MC << 11) / (x1 + CAL_MD);
    }

    private long readRawTemperature() throws IOException, InterruptedException {
        device.write(REGISTER_CONTROL, (byte) 0x2E);
        Thread.sleep(5);
        return readInt(REGISTER_DATA);
    }

    private long readRawPressure() throws IOException, InterruptedException {
        device.write(REGISTER_CONTROL, (byte) (0x34 + (MODE << 6)));
        Thread.sleep(26);

        long value = readInt(REGISTER_DATA) << 8;
        value += device.read(REGISTER_DATA + 2);
        value >>= (8 - MODE);
        return value;
    }

    private long readInt(int address) throws IOException {
        long byte1 = device.read(address);
        return byte1 << 8 | (long) device.read(address);
    }
}
