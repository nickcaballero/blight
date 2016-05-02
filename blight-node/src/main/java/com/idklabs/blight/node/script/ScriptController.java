package com.idklabs.blight.node.script;

import com.google.common.base.Preconditions;
import com.idklabs.blight.node.client.Client;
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
    private static final String NODE_API_NAME = "node";

    private final ScriptEngineManager engineManager;
    private final HazelcastProvider hazelcastProvider;
    private final Client client;
    private final NodeScriptApi api;
    private ScriptRunner runner;
    private Thread thread;

    public ScriptController(NodeScriptApi api, HazelcastProvider hazelcastProvider, Client client) {
        this.hazelcastProvider = hazelcastProvider;
        this.client = client;
        this.api = api;
        this.engineManager = new ScriptEngineManager();
        engineManager.put(NODE_API_NAME, this.api);
    }

    public ScriptEngineManager getEngineManager() {
        return engineManager;
    }

    public HazelcastProvider getHazelcastProvider() {
        return hazelcastProvider;
    }

    public Client getClient() {
        return client;
    }

    public void executeScript(Script.ScriptExec exec) {
        if (thread != null) {
            stopCurrentThread();
        }
        if (runner != null) {
            runner.shutdown();
        }
        runner = buildRunner(exec);
        updateState(ScriptState.newBuilder().setState(State.RUN).setLatch(exec.getLatch()).build());
    }

    protected ScriptRunner buildRunner(Script.ScriptExec exec) {
        return new ScriptRunner(this, exec.getScript(), new ScriptConsole(client));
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

    public void updateLog(Script.ScriptLogLevel level) {
        if (runner != null) {
            runner.setLogLevel(level.getLevel());
        }
    }

}
