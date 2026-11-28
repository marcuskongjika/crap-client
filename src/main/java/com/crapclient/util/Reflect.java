package com.crapclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Method;

/**
 * Reflection on vanilla internals. Every lookup lists both the MCP (dev) name and
 * the SRG (obfuscated, real game) name, so it works in the IDE and in a built jar.
 */
public final class Reflect {

    private Reflect() {}

    private static Method clickMouse;
    private static Method rightClickMouse;

    public static void clickMouse() {
        try {
            if (clickMouse == null) {
                clickMouse = ReflectionHelper.findMethod(Minecraft.class, Minecraft.getMinecraft(),
                        new String[]{"clickMouse", "func_147116_af"});
            }
            clickMouse.invoke(Minecraft.getMinecraft());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void rightClickMouse() {
        try {
            if (rightClickMouse == null) {
                rightClickMouse = ReflectionHelper.findMethod(Minecraft.class, Minecraft.getMinecraft(),
                        new String[]{"rightClickMouse", "func_147121_ag"});
            }
            rightClickMouse.invoke(Minecraft.getMinecraft());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static int getRightClickDelay() {
        return ReflectionHelper.getPrivateValue(Minecraft.class, Minecraft.getMinecraft(),
                "rightClickDelayTimer", "field_71467_ac");
    }

    public static void setRightClickDelay(int ticks) {
        ReflectionHelper.setPrivateValue(Minecraft.class, Minecraft.getMinecraft(), ticks,
                "rightClickDelayTimer", "field_71467_ac");
    }

    /** Game speed multiplier via Timer.timerSpeed (1.0 = normal). Used by the Timer module. */
    public static void setTimerSpeed(float speed) {
        Timer timer = ReflectionHelper.getPrivateValue(Minecraft.class, Minecraft.getMinecraft(),
                "timer", "field_71428_T");
        ReflectionHelper.setPrivateValue(Timer.class, timer, speed, "timerSpeed", "field_74278_d");
    }
}
