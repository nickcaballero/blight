package com.idklabs.blight.node;

import com.idklabs.blight.node.gyro.device.BarometerDevice;
import com.idklabs.blight.node.gyro.device.axis.AccelerometerDevice;
import com.idklabs.blight.node.gyro.device.axis.GyroDevice;
import com.idklabs.blight.node.gyro.device.axis.MagnetometerDevice;
import com.pi4j.device.Device;
import com.pi4j.io.i2c.I2CBus;
import com.pi4j.io.i2c.I2CDevice;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.Matchers;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import com.pi4j.jni.I2C;
import com.pi4j.util.NativeLibraryLoader;
import com.pi4j.wiringpi.Gpio;
import com.pi4j.wiringpi.SoftPwm;

import java.io.IOException;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyByte;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.*;

/**
 * Created by nick.caballero on 8/20/15.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({NativeLibraryLoader.class, SoftPwm.class, Gpio.class, I2C.class})
public abstract class AbstractTest {

    protected Node node;
    protected BarometerDevice barometerDevice;
    protected MagnetometerDevice magnetometerDevice;
    protected GyroDevice gyroDevice;
    protected AccelerometerDevice accelerometerDevice;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(NativeLibraryLoader.class);
        PowerMockito.mockStatic(SoftPwm.class);
        PowerMockito.mockStatic(Gpio.class);
        PowerMockito.mockStatic(I2C.class);

        I2CBus bus = mockI2CBus();
        barometerDevice = spy(new BarometerDevice(bus));
        accelerometerDevice = spy(new AccelerometerDevice(bus));
        gyroDevice = spy(new GyroDevice(bus));
        magnetometerDevice = spy(new MagnetometerDevice(bus));

        NodeFactory nodeFactory = spy(new NodeFactory(bus));
        doReturn(barometerDevice).when(nodeFactory).getBarometerDevice();
        doReturn(accelerometerDevice).when(nodeFactory).getAccelerometerDevice();
        doReturn(gyroDevice).when(nodeFactory).getGyroDevice();
        doReturn(magnetometerDevice).when(nodeFactory).getMagnetometerDevice();

        node = nodeFactory.getNode();
    }

    private I2CBus mockI2CBus() throws IOException {
        I2CBus bus = mock(I2CBus.class);
        when(bus.getDevice(anyInt())).thenAnswer(invocation -> {
            I2CDevice device = mock(I2CDevice.class);
            int defaultValue = 100;
            doReturn(defaultValue).when(device).read();
            doReturn(defaultValue).when(device).read(anyInt());
            doReturn(defaultValue).when(device).read(any(byte[].class), anyInt(), anyInt());
            doReturn(defaultValue).when(device).read(anyInt(), any(byte[].class), anyInt(), anyInt());
            return device;
        });
        return bus;
    }
}
