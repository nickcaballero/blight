package com.idklabs.blight.node;

import com.idklabs.blight.node.client.Client;
import com.idklabs.blight.node.client.HazelcastProvider;
import com.idklabs.blight.node.gyro.AhrsConsumer;
import com.idklabs.blight.node.gyro.DeviceController;
import com.idklabs.blight.node.gyro.RemoteConsumer;
import com.idklabs.blight.node.i2c.BarometerDevice;
import com.idklabs.blight.node.i2c.axis.AccelerometerDevice;
import com.idklabs.blight.node.i2c.axis.GyroDevice;
import com.idklabs.blight.node.i2c.axis.MagnetometerDevice;
import com.idklabs.blight.node.script.NodeScriptApi;
import com.idklabs.blight.node.script.ScriptController;
import com.pi4j.io.i2c.I2CBus;

import java.io.IOException;

/**
 * @author nick.caballero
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
        NodeScriptApi api = getScriptApi(ahrsConsumer, ledController);
        HazelcastProvider hazelcastProvider = getHazelcastProvider(client);
        ScriptController scriptController = getScriptController(api, hazelcastProvider, client);
        return new Node(client, ledController, deviceController, scriptController, ahrsConsumer, new RemoteConsumer(ahrsConsumer, client));
    }

    protected HazelcastProvider getHazelcastProvider(Client client) {
        return new HazelcastProvider(client);
    }

    protected NodeScriptApi getScriptApi(AhrsConsumer ahrsConsumer, LedController ledController) {
        return new NodeScriptApi(ahrsConsumer, ledController);
    }

    protected AhrsConsumer getAhrsConsumer(DeviceController deviceController) {
        return new AhrsConsumer(deviceController, configuration);
    }

    protected ScriptController getScriptController(NodeScriptApi api, HazelcastProvider hazelcastProvider, Client client) {
        return new ScriptController(api, hazelcastProvider, client);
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
