package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/** Removes the slowdown from cobwebs. Singleplayer only. */
public class NoWebModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public NoWebModule() {
        super("NoWeb", Category.MOVEMENT);
        setDescription("Move normally through cobwebs.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.END || event.player != mc.thePlayer) return;
        // Entity.isInWeb is set during the movement update; clear it before it slows us
        ReflectionHelper.setPrivateValue(net.minecraft.entity.Entity.class, mc.thePlayer, false,
                "isInWeb", "field_70134_J");
    }
}
