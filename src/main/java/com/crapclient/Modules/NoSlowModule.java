package com.crapclient.Modules;

/**
 * Removes the movement slowdown while using items. The actual effect is applied by
 * {@code com.crapclient.mixin.MixinEntityPlayerSP}, which reads this module's
 * enabled state. Singleplayer only.
 */
public class NoSlowModule extends Module {

    public NoSlowModule() {
        super("NoSlow", Category.MOVEMENT);
        setDescription("No slowdown while eating, drinking, blocking or bowing.");
        setSingleplayerOnly(true);
    }
}
