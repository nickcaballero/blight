package com.idklabs.blight.node.script;

import com.google.common.base.Preconditions;
import com.idklabs.blight.node.client.HazelcastProvider;
import com.idklabs.blight.shared.proto.Script;
import com.idklabs.blight.shared.proto.Script.ScriptState;
import com.idklabs.blight.shared.proto.Script.ScriptState.State;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.script.ScriptEngineManager;

/**
 * @author nick.caballero
 */
public class ScriptController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScriptController.class);

    private final ScriptEngineManager engineManager;
    private final HazelcastProvider hazelcastProvider;
    private final ScriptApi api;
    private ScriptRunner runner;
    private Thread thread;

    public ScriptController(ScriptApi api, HazelcastProvider hazelcastProvider) {
        this.hazelcastProvider = hazelcastProvider;
        this.engineManager = new ScriptEngineManager();
        this.api = api;
        engineManager.put("box", this.api);
    }

    public void executeScript(Script.ScriptExec exec) {
        if (thread != null) {
            stopCurrentThread();
        }
        if (runner != null) {
            runner.shutdown();
        }
        runner = new ScriptRunner(engineManager, hazelcastProvider.getHazelcastInstance(), exec.getScript());
        updateState(ScriptState.newBuilder().setState(State.RUN).setLatch(exec.getLatch()).build());
    }

    private void stopCurrentThread() {
        try {
            thread.interrupt();
            api.stop();
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        } finally {
            thread = null;
        }
    }

    public void updateState(ScriptState state) {
        switch (state.getState()) {
            case RUN:
                Preconditions.checkState(thread == null);
                Preconditions.checkState(runner != null);
                runner.setLatchId(state.getLatch());
                thread = new Thread(runner, "Script runner");
                thread.start();
                break;
            case STOP:
                stopCurrentThread();
                break;
        }
    }

    public void updateLog(Script.ScriptLog scriptLog) {

    }

}
