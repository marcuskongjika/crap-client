package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.Reflect;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

import java.util.Random;

/** Clicks for you while left click is held, at a randomized CPS. Singleplayer only. */
public class AutoClickerModule extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Random random = new Random();
    private final NumberSetting minCps = addSetting(new NumberSetting("MinCPS", 9, 1, 20, 1));
    private final NumberSetting maxCps = addSetting(new NumberSetting("MaxCPS", 13, 1, 20, 1));

    private long nextClick = 0L;

    public AutoClickerModule() {
        super("AutoClicker", Category.COMBAT);
        setDescription("Clicks automatically while holding left click.");
        setSingleplayerOnly(true);
    }

    // Per frame so click timing is not quantized to 50 ms ticks.
    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;

        if (!Mouse.isButtonDown(0)) {
            nextClick = 0L;
            return;
        }
        // don't interrupt mining
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) return;

        long now = System.currentTimeMillis();
        if (nextClick == 0L) {
            nextClick = now + delay(); // the real press already clicked once
            return;
        }
        if (now < nextClick) return;
        nextClick = now + delay();

        ReachModule.extend();
        mop = mc.objectMouseOver;
        if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
            CriticalsModule.beforeAttack(mop.entityHit);
        }
        Reflect.clickMouse(); // vanilla click: swings and attacks exactly once
    }

    private long delay() {
        int lo = Math.min(minCps.getInt(), maxCps.getInt());
        int hi = Math.max(minCps.getInt(), maxCps.getInt());
        double cps = lo + random.nextDouble() * (hi - lo);
        return (long) (1000.0 / Math.max(1.0, cps));
    }
}
