package com.idklabs.blight.node;

import com.google.common.collect.Maps;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.core.ICountDownLatch;
import com.idklabs.blight.node.client.Client;
import com.idklabs.blight.node.client.HazelcastProvider;
import com.idklabs.blight.node.gyro.AhrsConsumer;
import com.idklabs.blight.node.gyro.Axis;
import com.idklabs.blight.node.gyro.DeviceController;
import com.idklabs.blight.node.i2c.BarometerDevice;
import com.idklabs.blight.node.i2c.axis.AccelerometerDevice;
import com.idklabs.blight.node.i2c.axis.GyroDevice;
import com.idklabs.blight.node.i2c.axis.MagnetometerDevice;
import com.idklabs.blight.node.script.NodeScriptApi;
import com.idklabs.blight.node.script.ScriptController;
import com.pi4j.io.i2c.I2CBus;
import com.pi4j.io.i2c.I2CDevice;
import com.pi4j.jni.I2C;
import com.pi4j.util.NativeLibraryLoader;
import com.pi4j.wiringpi.Gpio;
import com.pi4j.wiringpi.SoftPwm;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Map;

import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyInt;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

/**
 * @author nick.caballero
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
    protected DeviceController deviceController;
    protected AhrsConsumer ahrsConsumer;
    protected NodeScriptApi nodeScriptApi;
    protected ScriptController scriptController;
    protected HazelcastProvider hazelcastProvider;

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

        NodeConfiguration configuration = mockNodeConfiguration();
        doReturn(earthAxis).when(configuration).getAxis();

        NodeFactory nodeFactory = spy(new NodeFactory(bus, configuration));
        doReturn(barometerDevice).when(nodeFactory).getBarometerDevice();
        doReturn(accelerometerDevice).when(nodeFactory).getAccelerometerDevice();
        doReturn(gyroDevice).when(nodeFactory).getGyroDevice();
        doReturn(magnetometerDevice).when(nodeFactory).getMagnetometerDevice();

        ledController = mockLedController();
        doReturn(ledController).when(nodeFactory).getLedController();

        deviceController = mockDeviceController();
        doReturn(deviceController).when(nodeFactory).getAttitudeController();

        ahrsConsumer = spy(new AhrsConsumer(deviceController, configuration));
        doReturn(ahrsConsumer).when(nodeFactory).getAhrsConsumer(deviceController);

        nodeScriptApi = mockBoxScriptApi();
        doReturn(nodeScriptApi).when(nodeFactory).getScriptApi(ahrsConsumer, ledController);

        hazelcastProvider = mockHazelcastProvider();
        doReturn(hazelcastProvider).when(nodeFactory).getHazelcastProvider(client);

        client = mockClient();
        doReturn(client).when(nodeFactory).getClient();

        scriptController = spy(new ScriptController(nodeScriptApi, hazelcastProvider, client));
        doReturn(scriptController).when(nodeFactory).getScriptController(nodeScriptApi, hazelcastProvider, client);

        node = nodeFactory.getNode();
    }

    protected NodeScriptApi mockBoxScriptApi() {
        return spy(new NodeScriptApi(ahrsConsumer, ledController));
    }

    private HazelcastProvider mockHazelcastProvider() {
        HazelcastInstance hazelcastInstance = mock(HazelcastInstance.class);
        Map<String, ICountDownLatch> latchMap = Maps.newHashMap();
        doAnswer(invocation -> {
            String latchId = invocation.getArgumentAt(0, String.class);
            ICountDownLatch latch = latchMap.get(latchId);
            if (latch == null) {
                latch = mockLatch();
                latchMap.put(latchId, latch);
            }
            return latch;
        }).when(hazelcastInstance).getCountDownLatch(anyString());

        HazelcastProvider provider = mock(HazelcastProvider.class);
        doReturn(hazelcastInstance).when(provider).getHazelcastInstance();
        return provider;
    }

    private ICountDownLatch mockLatch() {
        return mock(ICountDownLatch.class);
    }

    private NodeConfiguration mockNodeConfiguration() throws Exception {
        return spy(new NodeConfiguration(new String[]{}));
    }

    protected BarometerDevice mockBarometerDevice(I2CBus bus) throws Exception {
        return spy(new BarometerDevice(bus, BarometerDevice.Mode.ULTRA_LOW_POWER));
    }

    protected Client mockClient() throws Exception {
        return mock(Client.class);
    }

    protected LedController mockLedController() {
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

    public DeviceController mockDeviceController() throws IOException {
        DeviceController deviceController = new DeviceController(gyroDevice, barometerDevice,
                accelerometerDevice, magnetometerDevice);
        return spy(deviceController);
    }
}
