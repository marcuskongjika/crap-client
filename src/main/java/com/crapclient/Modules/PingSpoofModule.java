package com.crapclient.Modules;

/**
 * Not implemented. Faking latency only matters to a remote server, and this client
 * keeps advantage modules to private singleplayer worlds, where it would do
 * nothing. Kept so saved binds/configs don't break.
 */
public class PingSpoofModule extends Module {

    public PingSpoofModule() {
        super("PingSpoof", Category.MISC);
        setDescription("Not implemented (no effect in singleplayer).");
        setSingleplayerOnly(true);
    }
}
