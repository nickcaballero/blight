package com.idklabs.blight.node.i2c;

import com.pi4j.io.i2c.I2CBus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.runners.MockitoJUnitRunner;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/**
 * Created by nick.caballero on 8/27/15.
 */
@RunWith(MockitoJUnitRunner.class)
public class BaseI2CDeviceTest {

    private BaseI2CDevice baseI2CDevice;

    @Before
    public void setUp() throws Exception {
        baseI2CDevice = new BaseI2CDevice(Mockito.mock(I2CBus.class), 0) {
        };
    }

    @Test
    public void testSignedEndianness() throws Exception {
        short test = 32767;
        byte[] bytes = new byte[2];
        ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).putShort(test);

        int result = baseI2CDevice.readSignedFromBytes(bytes[0], bytes[1]);
        assertEquals(test, result);
    }

    @Test
    public void testUnsignedEndianness() throws Exception {
        int test = 65535;
        byte lsb = (byte) (test & 0xFF);
        byte msb = (byte) ((test & 0xFF00) >> 8);

        int unsignedResult = baseI2CDevice.readUnsignedFromBytes(msb, lsb);
        short signedResult = baseI2CDevice.readSignedFromBytes(msb, lsb);
        assertNotEquals(signedResult, unsignedResult);
        assertEquals(test, unsignedResult);
    }
}