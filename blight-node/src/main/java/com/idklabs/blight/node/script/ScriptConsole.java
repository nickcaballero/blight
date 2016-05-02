package com.idklabs.blight.node.script;

import com.google.common.base.Joiner;
import com.idklabs.blight.node.client.Client;
import com.idklabs.blight.shared.proto.Script;
import com.idklabs.blight.shared.proto.Script.ScriptLogLevel.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * @author nick.caballero
 */
public class ScriptConsole {

    private static final Logger LOGGER = LoggerFactory.getLogger(ScriptConsole.class);
    private static final Joiner JOINER = Joiner.on(" ");
    private final Client client;
    private Level level;

    public ScriptConsole(Client client) {
        this.client = client;
    }

    public void level(Level level) {
        this.level = level;
    }

    public Level level() {
        return Optional.ofNullable(level).orElse(Level.INFO);
    }

    public void log(String... parts) {
        String log = JOINER.join(parts);
        LOGGER.info(log);
        tryRemote(log, Level.INFO);
    }

    public void debug(String... parts) {
        String log = JOINER.join(parts);
        LOGGER.debug(log);
        tryRemote(log, Level.DEBUG);
    }

    public void error(String... parts) {
        String log = JOINER.join(parts);
        LOGGER.error(log);
        tryRemote(log, Level.ERROR);
    }

    private void tryRemote(String log, Level level) {
        if (level().getNumber() <= level.getNumber()) {
            try {
                client.write(Script.ScriptLog.newBuilder().setLevel(level).setLog(log).build());
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }
}
