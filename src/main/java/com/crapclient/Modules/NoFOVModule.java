package com.crapclient.Modules;

import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Stops sprinting/speed from stretching your field of view. Client-side only. */
public class NoFOVModule extends Module {

    public NoFOVModule() {
        super("NoFOV", Category.RENDER);
        setDescription("Keeps your FOV steady while sprinting or using speed.");
    }

    @SubscribeEvent
    public void onFov(FOVUpdateEvent event) {
        if (isEnabled()) event.newfov = 1.0f;
    }
}
