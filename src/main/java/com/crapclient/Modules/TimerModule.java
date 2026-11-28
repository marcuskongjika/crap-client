package com.crapclient.Modules;

import com.crapclient.settings.NumberSetting;
import com.crapclient.util.Reflect;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Speeds up or slows down the game clock. Singleplayer only. */
public class TimerModule extends Module {

    private final NumberSetting speed = addSetting(new NumberSetting("Speed", 1.5, 0.1, 5.0, 0.1));

    public TimerModule() {
        super("Timer", Category.PLAYER);
        setDescription("Changes game speed.");
        setSingleplayerOnly(true);
    }

    @Override
    public String getSuffix() {
        return speed.getValue() + "x";
    }

    @Override
    protected void onDisable() {
        Reflect.setTimerSpeed(1.0f); // vanilla default multiplier
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        Reflect.setTimerSpeed((float) speed.getValue());
    }
}
