package com.idklabs.blight.node.gyro.device;

import java.io.IOException;

import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
 *
 * Based on:
 * <ul>
 * <li>https://github.com/adafruit/Adafruit_BMP085_Unified/blob/master/Adafruit_BMP085_U.cpp</li>
 * <li>https://github.com/adafruit/Adafruit_Python_BMP/blob/master/Adafruit_BMP/BMP085.py</li>
 * </ul>
 */
public class BarometerDevice extends BaseI2CDevice {

    public enum Mode {
        ULTRA_LOW_POWER(0), NORMAL(3);

        private final int value;

        Mode(int value) {
            this.value = value;
        }
    }

    public static final int ADDRESS = 0x77;

    private static final int REGISTER_CONTROL = 0xF4;
    private static final int REGISTER_DATA = 0xF6;
    protected static final int CALIBRATION_DATA_ADDRESS = 0xAA;

    private int mode = 3;

    private short CAL_AC1;
    private short CAL_AC2;
    private short CAL_AC3;
    private int CAL_AC4;
    private int CAL_AC5;
    private int CAL_AC6;
    private short CAL_B1;
    private short CAL_B2;
    private short CAL_MB;
    private short CAL_MC;
    private short CAL_MD;

    public BarometerDevice(I2CBus bus, Mode mode) throws IOException {
        super(bus, ADDRESS);
        this.mode = mode.value;
        readCalibration();
    }

    protected void readCalibration() throws IOException {
        int register = CALIBRATION_DATA_ADDRESS;
        CAL_AC1 = readSignedShort(register);
        CAL_AC2 = readSignedShort((register += 2));
        CAL_AC3 = readSignedShort((register += 2));
        CAL_AC4 = readUnsignedShort((register += 2));
        CAL_AC5 = readUnsignedShort((register += 2));
        CAL_AC6 = readUnsignedShort((register += 2));
        CAL_B1 = readSignedShort((register += 2));
        CAL_B2 = readSignedShort((register += 2));
        CAL_MB = readSignedShort((register += 2));
        CAL_MC = readSignedShort((register += 2));
        CAL_MD = readSignedShort(register + 2);
    }

    public double readAltitude(double seaLevel) throws IOException, InterruptedException {
        long atmospheric = readPressure();
        return 44330.0 * (1.0 - Math.pow(atmospheric / seaLevel, 0.1903));
    }

    public long readPressure() throws IOException, InterruptedException {
        long pressure = readRawPressure();

        long temperature = compensateTemperature(readRawTemperature());

        long b6 = temperature - 4000;

        long b56_s1_s12 = (b6 * b6) >> 12;
        long x1 = (CAL_B2 * b56_s1_s12) >> 11;
        long x2 = (CAL_AC2 * b6) >> 11;
        long x3 = x1 + x2;
        long b3 = (((CAL_AC1 * 4 + x3) << mode) + 2) / 4;

        x1 = (CAL_AC3 * b6) >> 13;
        x2 = (CAL_B1 * b56_s1_s12) >> 16;
        x3 = (x1 + x2 + 2) >> 2;
        long b4 = (CAL_AC4 * (x3 + 32768)) >> 15;

        long b7 = (pressure - b3) * (50000 >> mode);
        long p;
        if (b7 < 0x80000000) {
            p = (b7 * 2) / b4;
        } else {
            p = (b7 / b4) * 2;
        }

        x1 = (p >> 8) * (p >> 8);
        x1 = (x1 * 3038) >> 16;
        x2 = (-7357 * p) >> 16;
        return p + ((x1 + x2 + 3791) >> 4);
    }

    public long readTemperature() throws IOException, InterruptedException {
        long temperature = compensateTemperature(readRawTemperature());
        return ((temperature + 8) >> 4) / 10;
    }

    private long compensateTemperature(long temperature) {
        long x1 = (temperature - CAL_AC6) * (CAL_AC5) >> 15;
        long x2 = (CAL_MC << 11) / (x1 + CAL_MD);
        return x1 + x2;
    }

    protected long readRawTemperature() throws IOException, InterruptedException {
        device.write(REGISTER_CONTROL, (byte) 0x2E);
        Thread.sleep(5);
        return readUnsignedShort(REGISTER_DATA);
    }

    protected long readRawPressure() throws IOException, InterruptedException {
        device.write(REGISTER_CONTROL, (byte) (0x34 + (mode << 6)));
        Thread.sleep(26);

        int msb = device.read(REGISTER_DATA);
        int lsb = device.read(REGISTER_DATA + 1);
        int xlsb = device.read(REGISTER_DATA + 2);
        return ((msb << 16) + (lsb << 8) + xlsb) >> (8 - 3);
    }

    protected short readSignedShort(int address) throws IOException {
        byte lsb = (byte) device.read(address);
        byte msb = (byte) device.read(address);
        return readSignedFromBytes(msb, lsb);
    }

    protected int readUnsignedShort(int address) throws IOException {
        byte lsb = (byte) device.read(address);
        byte msb = (byte) device.read(address);
        return readUnsignedFromBytes(msb, lsb);
    }
}
