package com.idklabs.blight.node;

import java.io.IOException;

import com.idklabs.blight.node.client.impl.Client;
import com.idklabs.blight.node.gyro.AttitudeController;
import com.idklabs.blight.node.gyro.Axis;
import com.idklabs.blight.node.gyro.device.BarometerDevice;
import com.idklabs.blight.node.gyro.device.axis.AccelerometerDevice;
import com.idklabs.blight.node.gyro.device.axis.GyroDevice;
import com.idklabs.blight.node.gyro.device.axis.MagnetometerDevice;
import com.pi4j.io.i2c.I2CBus;

/**
 * Created by nick.caballero on 8/21/15.
 */
public class NodeFactory {

    protected final I2CBus bus;
    private final Axis earthAxis;

    public NodeFactory(I2CBus bus, Axis earthAxis) throws Exception {
        this.bus = bus;
        this.earthAxis = earthAxis;
    }

    public Node getNode() throws Exception {
        Client client = getClient();
        LedController ledController = getLedController();
        AttitudeController attitudeController = getAttitudeController();
        return new Node(client, ledController, attitudeController);
    }

    protected LedController getLedController() {
        return new LedController(NodeRunner.DEFAULT_LED_PINS, NodeRunner.DEFAULT_LED_RANGE);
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

    protected AttitudeController getAttitudeController() throws IOException {
        GyroDevice gyroDevice = getGyroDevice();
        BarometerDevice barometerDevice = getBarometerDevice();
        AccelerometerDevice accelerometerDevice = getAccelerometerDevice();
        MagnetometerDevice magnetometerDevice = getMagnetometerDevice();
        return new AttitudeController(gyroDevice, barometerDevice, accelerometerDevice,
                        magnetometerDevice, getEarthAxis());
    }

    protected Axis getEarthAxis() {
        return earthAxis;
    }
}
