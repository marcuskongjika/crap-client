package com.crapclient.Modules;

import net.minecraft.client.Minecraft;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

import java.lang.reflect.Method;
import java.util.Random;

public class AutoClickerModule extends Module {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final Random random = new Random();

    private Method clickMouseMethod;

    private long lastClickTime = 0L;
    private long nextDelay = 0L;

    // Minimum and maximum delay to achieve ~15–10 CPS:
    //   1000ms / 15 ≈ 66ms  → (15 CPS)
    //   1000ms / 10 = 100ms → (10 CPS)
    private static final int MIN_DELAY = 1000 / 15; // ≈ 66 ms
    private static final int MAX_DELAY = 1000 / 10; // 100 ms

    public AutoClickerModule() {
        super("AutoClicker");
        try {
            clickMouseMethod = Minecraft.class.getDeclaredMethod("clickMouse");
            clickMouseMethod.setAccessible(true);
        } catch (NoSuchMethodException e) {
            e.printStackTrace();
            clickMouseMethod = null;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled()) return;

        if (mc.currentScreen != null) return;

        if (Mouse.isButtonDown(0)) {
            long now = System.currentTimeMillis();

            if (lastClickTime == 0L || now - lastClickTime >= nextDelay) {
                doClick();
                lastClickTime = now;
                nextDelay = MIN_DELAY + random.nextInt(MAX_DELAY - MIN_DELAY + 1);
            }
        } else {
            lastClickTime = 0L;
        }
    }


    private void doClick() {
        if (clickMouseMethod != null) {
            try {
                clickMouseMethod.invoke(mc);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (mc.thePlayer != null) {
            mc.thePlayer.swingItem();
        }
    }
}
