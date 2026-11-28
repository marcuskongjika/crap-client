package com.crapclient.Modules;

import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Walk on top of water (Jesus). Singleplayer only. */
public class LiquidWalkModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public LiquidWalkModule() {
        super("LiquidWalk", Category.MOVEMENT);
        setDescription("Walk on top of water.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || event.player != mc.thePlayer) return;
        if (mc.thePlayer.isSneaking() || mc.thePlayer.isInWater()) return;
        if (mc.thePlayer.motionY >= 0) return;
        // only float when water is just below us and there is no air gap
        AxisAlignedBB feet = mc.thePlayer.getEntityBoundingBox().offset(0, -0.05, 0);
        if (isLiquid(feet) && !isLiquid(mc.thePlayer.getEntityBoundingBox())) {
            mc.thePlayer.motionY = 0;
            mc.thePlayer.onGround = true;
            mc.thePlayer.fallDistance = 0;
        }
    }

    private boolean isLiquid(AxisAlignedBB box) {
        return mc.theWorld.isMaterialInBB(box, Material.water);
    }
}
