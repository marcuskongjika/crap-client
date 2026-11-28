package com.crapclient.Modules;

import net.minecraft.client.Minecraft;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Keeps sprint and speed after hitting something. Vanilla slows you to 60% and
 * stops sprinting when a sprint-hit lands; we snapshot motion when the attack
 * starts and put it back before the player moves that tick. Singleplayer only.
 */
public class KeepSprintModule extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();

    private boolean pending = false;
    private double savedX, savedZ;
    private boolean savedSprint;

    public KeepSprintModule() {
        super("KeepSprint", Category.COMBAT);
        setDescription("Don't lose sprint or speed when hitting.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onAttack(AttackEntityEvent event) {
        if (!isEnabled() || event.entityPlayer != mc.thePlayer) return;
        savedX = mc.thePlayer.motionX;
        savedZ = mc.thePlayer.motionZ;
        savedSprint = mc.thePlayer.isSprinting();
        pending = true;
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (!pending || event.phase != TickEvent.Phase.START || event.player != mc.thePlayer) return;
        pending = false;
        if (!isEnabled()) return;
        mc.thePlayer.motionX = savedX;
        mc.thePlayer.motionZ = savedZ;
        if (savedSprint) mc.thePlayer.setSprinting(true);
    }
}
