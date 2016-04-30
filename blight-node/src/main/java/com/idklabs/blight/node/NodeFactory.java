package com.idklabs.blight.node;

import com.hazelcast.client.HazelcastClient;
import com.hazelcast.core.HazelcastInstance;
import com.idklabs.blight.node.client.Client;
import com.idklabs.blight.node.client.HazelcastProvider;
import com.idklabs.blight.node.gyro.AhrsConsumer;
import com.idklabs.blight.node.gyro.DeviceController;
import com.idklabs.blight.node.gyro.RemoteConsumer;
import com.idklabs.blight.node.i2c.BarometerDevice;
import com.idklabs.blight.node.i2c.axis.AccelerometerDevice;
import com.idklabs.blight.node.i2c.axis.GyroDevice;
import com.idklabs.blight.node.i2c.axis.MagnetometerDevice;
import com.idklabs.blight.node.script.ScriptApi;
import com.idklabs.blight.node.script.ScriptController;
import com.pi4j.io.i2c.I2CBus;

import java.io.IOException;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class NodeFactory {

    protected final I2CBus bus;
    private final NodeConfiguration configuration;

    public NodeFactory(I2CBus bus, NodeConfiguration configuration) throws Exception {
        this.bus = bus;
        this.configuration = configuration;
    }

    public Node getNode() throws Exception {
        Client client = getClient();
        LedController ledController = getLedController();
        DeviceController deviceController = getAttitudeController();
        AhrsConsumer ahrsConsumer = getAhrsConsumer(deviceController);
        ScriptApi api = getScriptApi(ahrsConsumer, ledController);
        HazelcastProvider hazelcastProvider = getHazelcastProvider(client);
        ScriptController scriptController = getScriptController(api, hazelcastProvider);
        return new Node(client, ledController, deviceController, scriptController, ahrsConsumer, new RemoteConsumer(ahrsConsumer, client));
    }

    protected HazelcastProvider getHazelcastProvider(Client client) {
        return new HazelcastProvider(client);
    }

    protected ScriptApi getScriptApi(AhrsConsumer ahrsConsumer, LedController ledController) {
        return new ScriptApi(ahrsConsumer, ledController);
    }

    protected AhrsConsumer getAhrsConsumer(DeviceController deviceController) {
        return new AhrsConsumer(deviceController, configuration);
    }

    protected ScriptController getScriptController(ScriptApi api, HazelcastProvider hazelcastProvider) {
        return new ScriptController(api, hazelcastProvider);
    }

    protected LedController getLedController() {
        return new LedController(NodeRunner.DEFAULT_LED_PINS, configuration.getLedRange());
    }

    protected Client getClient() throws Exception {
        return new Client();
    }

    protected MagnetometerDevice getMagnetometerDevice() throws IOException {
        return new MagnetometerDevice(bus);
    }

    protected AccelerometerDevice getAccelerometerDevice() throws IOException {
        return new AccelerometerDevice(bus);
    }

    protected BarometerDevice getBarometerDevice() throws IOException {
        return new BarometerDevice(bus, BarometerDevice.Mode.NORMAL);
    }

    protected GyroDevice getGyroDevice() throws IOException {
        return new GyroDevice(bus);
    }

    protected DeviceController getAttitudeController() throws IOException {
        GyroDevice gyroDevice = getGyroDevice();
        BarometerDevice barometerDevice = getBarometerDevice();
        AccelerometerDevice accelerometerDevice = getAccelerometerDevice();
        MagnetometerDevice magnetometerDevice = getMagnetometerDevice();
        return new DeviceController(gyroDevice, barometerDevice, accelerometerDevice,
                magnetometerDevice);
    }

}
