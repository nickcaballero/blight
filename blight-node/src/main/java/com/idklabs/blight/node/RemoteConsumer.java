package com.idklabs.blight.node;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.idklabs.blight.node.client.NodeClient;
import com.idklabs.blight.node.client.NodeServer;
import com.idklabs.blight.node.gyro.AttitudeConsumer;
import com.idklabs.blight.node.gyro.AttitudeController;
import com.idklabs.blight.shared.consume.ConsumeRequest;
import com.idklabs.blight.shared.proto.Consume;
import com.idklabs.blight.shared.proto.Consume.Request.Type;
import com.idklabs.blight.shared.proto.Sensor;

/**
 * Created by nick.caballero on 8/22/15.
 */
public class RemoteConsumer implements Runnable {

    private static final Logger LOGGER = LoggerFactory.getLogger(RemoteConsumer.class);

    private final AttitudeController controller;

    private final AttitudeConsumer attitudeConsumer;
    private final NodeClient client;
    private final Object lock;
    private ConsumeRequest request;
    private boolean consume;
    private List<Type> consumptionTypes;

    public RemoteConsumer(AttitudeController controller, AttitudeConsumer attitudeConsumer,
                    NodeClient client) {
        this.controller = controller;
        this.attitudeConsumer = attitudeConsumer;
        this.client = client;
        this.lock = new Object();
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                waitForClient();
                sendResponse();
                Thread.sleep(request.getRate());
            } catch (InterruptedException e) {
                //
            } catch (Exception e) {
                LOGGER.error("Encountered error while consuming gyro readings", e);
            }
        }
    }

    private void sendResponse() throws Exception {
        if(!consumptionTypes.isEmpty()) {
            Consume.Response reading = makeResponse();
            client.send(reading);
        }
    }

    private Consume.Response makeResponse() throws Exception {
        Consume.Response.Builder responseBuilder = Consume.Response.newBuilder();

        if (consumptionTypes.contains(Type.ATTITUDE)) {
            makeAttitudeResponse(responseBuilder);
        }

        if (consumptionTypes.size() > 1 || !responseBuilder.hasAttitude()) {
            makeRawReadingResponse(responseBuilder);
        }

        return responseBuilder.build();
    }

    private void makeRawReadingResponse(Consume.Response.Builder response) {
        Sensor.RawSensorReading.Builder builder = Sensor.RawSensorReading.newBuilder();
        for (Type sensorType : consumptionTypes) {
            switch (sensorType) {
                case ACCELEROMETER:
                    builder.setAccelerometer(getAccelerometer());
                    break;
                case MAGNETOMETER:
                    builder.setMagnetometer(getMagnetometer());
                    break;
                case GYRO:
                    builder.setGyro(getGyro());
                    break;
                case BAROMETER:
                    builder.setBarometer(getBarometer());
                    break;
                case ATTITUDE:
                    break;
            }
        }
        response.setRaw(builder.build());
    }

    private void makeAttitudeResponse(Consume.Response.Builder response) {
        Sensor.AttitudeReading.Builder builder = Sensor.AttitudeReading.newBuilder();
        builder.setPitch(controller.getPitch());
        builder.setRoll(controller.getRoll());
        builder.setYaw(controller.getYaw());
        response.setAttitude(builder.build());
    }

    private Sensor.Barometer getBarometer() {
        Sensor.Barometer.Builder builder = Sensor.Barometer.newBuilder();
        builder.setAltitude(controller.getAltitude());
        builder.setTemperature(controller.getTemperature());
        return builder.build();
    }

    private Sensor.Magnetometer getMagnetometer() {
        Sensor.ThreeAxisReading magReading = makeReading(controller.getMagX(), controller.getMagY(),
                controller.getMagZ());
        return Sensor.Magnetometer.newBuilder().setReading(magReading).build();
    }

    private Sensor.Gyro getGyro() {
        Sensor.ThreeAxisReading gyroReading = makeReading(controller.getGyroX(),
                        controller.getGyroY(), controller.getGyroZ());
        return Sensor.Gyro.newBuilder().setReading(gyroReading).build();
    }

    private Sensor.Accelerometer getAccelerometer() {
        Sensor.ThreeAxisReading accReading = makeReading(controller.getAccX(), controller.getAccY(),
                        controller.getAccZ());
        return Sensor.Accelerometer.newBuilder().setReading(accReading).build();
    }

    private Sensor.ThreeAxisReading makeReading(double x, double y, double z) {
        return Sensor.ThreeAxisReading.newBuilder().setX(x).setY(y).setZ(z).build();
    }

    private void waitForClient() throws Exception {
        synchronized (lock) {
            if (!consume || !client.isConnected()) {
                lock.wait();
            }
        }
    }

    public boolean isConsuming() {
        synchronized (lock) {
            return consume && client.isConnected();
        }
    }

    public void handleMessage(NodeServer server, Consume.Request message) {
        synchronized (lock) {
            if ((message.getRate() == 0 || message.getTypesCount() == 0) && consume) {
                consume = false;
                consumptionTypes = null;
                if(request != null) {
                    attitudeConsumer.removeRequest(request);
                    request = null;
                }
                lock.notifyAll();
            } else if (isNewRequest(message)) {
                consume = true;
                consumptionTypes = message.getTypesList();
                if (request == null || request.getRate() != message.getRate()) {
                    request = new ConsumeRequest(message.getRate());
                    attitudeConsumer.addRequest(request);
                }
                lock.notifyAll();
            }
        }
    }

    private boolean isNewRequest(Consume.Request message) {
        return !consume || request == null || request.getRate() != message.getRate()
                        || consumptionTypes.containsAll(message.getTypesList());
    }
}
