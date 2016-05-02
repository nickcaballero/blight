package com.idklabs.blight.node.gyro;

import com.google.common.collect.ImmutableSet;
import com.idklabs.blight.node.ahrs.Ahrs;
import com.idklabs.blight.shared.proto.Consume;
import com.idklabs.blight.shared.proto.Consume.Request.Type;
import com.idklabs.blight.shared.proto.Sensor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.Set;

/**
 * @author nick.caballero
 */
public abstract class AbstractLastHonoredConsumer implements Runnable {

    private final Logger LOGGER = LoggerFactory.getLogger(getClass());

    private final AhrsConsumer ahrsConsumer;
    private final Object lock;

    private volatile Set<Type> consumptionTypes;
    private volatile Consume.Request request;

    private boolean consume;

    public AbstractLastHonoredConsumer(AhrsConsumer ahrsConsumer) {
        this.ahrsConsumer = ahrsConsumer;
        this.lock = new Object();
    }

    @Override
    public void run() {
        while (!Thread.interrupted()) {
            try {
                synchronized (lock) {
                    while (!consume) {
                        lock.wait();
                    }
                }

                if (!consumptionTypes.isEmpty()) {
                    handleResponse(makeResponse());
                }

                if (request != null) {
                    Thread.sleep(request.getRate());
                }
            } catch (InterruptedException e) {
                interrupted(e);
            } catch (Exception e) {
                LOGGER.error("Encountered error while consuming gyro readings", e);
            }
        }
    }

    protected void interrupted(InterruptedException e) {
        syncStopConsuming();
    }

    protected abstract void handleResponse(Consume.Response response) throws Exception;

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

    private void makeAttitudeResponse(Consume.Response.Builder response) throws InterruptedException {
        Sensor.AttitudeReading.Builder builder = Sensor.AttitudeReading.newBuilder();
        Ahrs ahrs = getAhrs();
        builder.setPitch(ahrs.getPitch());
        builder.setRoll(ahrs.getRoll());
        builder.setYaw(ahrs.getYaw());
        response.setAttitude(builder.build());
    }

    private Sensor.Barometer getBarometer() {
        Sensor.Barometer.Builder builder = Sensor.Barometer.newBuilder();
        builder.setAltitude(getController().getAltitude());
        builder.setTemperature(getController().getTemperature());
        return builder.build();
    }

    private Sensor.Magnetometer getMagnetometer() {
        Sensor.ThreeAxisReading magReading = makeReading(getController().getMagX(), getController().getMagY(),
                getController().getMagZ());
        return Sensor.Magnetometer.newBuilder().setReading(magReading).build();
    }

    private Sensor.Gyro getGyro() {
        Sensor.ThreeAxisReading gyroReading = makeReading(getController().getGyroX(),
                getController().getGyroY(), getController().getGyroZ());
        return Sensor.Gyro.newBuilder().setReading(gyroReading).build();
    }

    private Sensor.Accelerometer getAccelerometer() {
        Sensor.ThreeAxisReading accReading = makeReading(getController().getAccX(), getController().getAccY(),
                getController().getAccZ());
        return Sensor.Accelerometer.newBuilder().setReading(accReading).build();
    }

    private Sensor.ThreeAxisReading makeReading(double x, double y, double z) {
        return Sensor.ThreeAxisReading.newBuilder().setX(x).setY(y).setZ(z).build();
    }

    public boolean isConsuming() {
        synchronized (lock) {
            return consume;
        }
    }

    public void stopConsuming() {
        synchronized (lock) {
            syncStopConsuming();
        }
    }

    protected void syncStopConsuming() {
        consume = false;
        consumptionTypes = Collections.emptySet();
        if (request != null) {
            ahrsConsumer.removeRequest(request);
            request = null;
        }
        lock.notifyAll();
    }

    private void syncStartConsuming(Consume.Request message) {
        consume = true;
        consumptionTypes = ImmutableSet.copyOf(message.getTypesList());
        if (request == null || request.getRate() != message.getRate()) {
            request = message;
            ahrsConsumer.addRequest(message);
        }
        lock.notifyAll();
    }

    public void handleMessage(Consume.Request message) {
        synchronized (lock) {
            if (message.getRate() == 0 || message.getTypesCount() == 0) {
                if (consume) {
                    syncStopConsuming();
                }
            } else if (isNewRequest(message)) {
                syncStartConsuming(message);
            }
        }
    }

    private boolean isNewRequest(Consume.Request message) {
        return !consume || request == null || request.getRate() != message.getRate()
                || !consumptionTypes.equals(ImmutableSet.copyOf(message.getTypesList()));
    }

    public DeviceController getController() {
        return ahrsConsumer.getController();
    }

    /**
     * @see AhrsConsumer#getAhrs()
     * @return ahrs
     * @throws InterruptedException
     */
    public Ahrs getAhrs() throws InterruptedException {
        return ahrsConsumer.getAhrs();
    }
}
