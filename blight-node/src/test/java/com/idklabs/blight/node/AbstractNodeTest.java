package com.idklabs.blight.node;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.junit.Before;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.idklabs.blight.node.client.impl.Client;
import com.idklabs.blight.node.gyro.AttitudeController;
import com.idklabs.blight.node.gyro.Axis;
import com.idklabs.blight.node.gyro.device.BarometerDevice;
import com.idklabs.blight.node.gyro.device.axis.AccelerometerDevice;
import com.idklabs.blight.node.gyro.device.axis.GyroDevice;
import com.idklabs.blight.node.gyro.device.axis.MagnetometerDevice;
import com.pi4j.io.i2c.I2CBus;
import com.pi4j.io.i2c.I2CDevice;
import com.pi4j.jni.I2C;
import com.pi4j.util.NativeLibraryLoader;
import com.pi4j.wiringpi.Gpio;
import com.pi4j.wiringpi.SoftPwm;

/**
 * Created by nick.caballero on 8/20/15.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({NativeLibraryLoader.class, SoftPwm.class, Gpio.class, I2C.class})
public abstract class AbstractNodeTest {

    private final Axis earthAxis = Axis.Z;

    protected Logger logger;
    protected Node node;
    protected BarometerDevice barometerDevice;
    protected MagnetometerDevice magnetometerDevice;
    protected GyroDevice gyroDevice;
    protected AccelerometerDevice accelerometerDevice;
    protected LedController ledController;
    protected Client client;
    protected AttitudeController attitudeController;

    @Before
    public void setUp() throws Exception {
        logger = LoggerFactory.getLogger(getClass());

        PowerMockito.mockStatic(NativeLibraryLoader.class);
        PowerMockito.mockStatic(SoftPwm.class);
        PowerMockito.mockStatic(Gpio.class);
        PowerMockito.mockStatic(I2C.class);

        I2CBus bus = mockI2CBus();
        barometerDevice = mockBarometerDevice(bus);
        accelerometerDevice = spy(new AccelerometerDevice(bus));
        gyroDevice = spy(new GyroDevice(bus));
        magnetometerDevice = spy(new MagnetometerDevice(bus));

        NodeFactory nodeFactory = spy(new NodeFactory(bus, earthAxis));
        doReturn(barometerDevice).when(nodeFactory).getBarometerDevice();
        doReturn(accelerometerDevice).when(nodeFactory).getAccelerometerDevice();
        doReturn(gyroDevice).when(nodeFactory).getGyroDevice();
        doReturn(magnetometerDevice).when(nodeFactory).getMagnetometerDevice();

        ledController = getLedController();
        doReturn(ledController).when(nodeFactory).getLedController();

        attitudeController = getAttitudeController();
        doReturn(attitudeController).when(nodeFactory).getAttitudeController();

        client = getClient();
        doReturn(client).when(nodeFactory).getClient();

        node = nodeFactory.getNode();
    }

    protected BarometerDevice mockBarometerDevice(I2CBus bus) throws Exception {
        return spy(new BarometerDevice(bus, BarometerDevice.Mode.ULTRA_LOW_POWER));
    }

    protected Client getClient() throws Exception {
        return mock(Client.class);
    }

    protected LedController getLedController() {
        return spy(new LedController(NodeRunner.DEFAULT_LED_PINS, 100));
    }

    private I2CBus mockI2CBus() throws IOException {
        I2CBus bus = mock(I2CBus.class);
        when(bus.getDevice(anyInt())).thenAnswer(invocation -> mockDevice());
        return bus;
    }

    private I2CDevice mockDevice() throws IOException {
        I2CDevice device = mock(I2CDevice.class);
        int defaultValue = 100;
        doReturn(defaultValue).when(device).read();
        doReturn(defaultValue).when(device).read(anyInt());
        doReturn(defaultValue).when(device).read(any(byte[].class), anyInt(), anyInt());
        doReturn(defaultValue).when(device).read(anyInt(), any(byte[].class), anyInt(), anyInt());
        return device;
    }

    public AttitudeController getAttitudeController() throws IOException {
        AttitudeController attitudeController = new AttitudeController(gyroDevice, barometerDevice,
                        accelerometerDevice, magnetometerDevice, earthAxis);
        return spy(attitudeController);
    }
}
