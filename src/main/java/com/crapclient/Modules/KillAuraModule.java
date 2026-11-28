package com.crapclient.Modules;

import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.NumberSetting;
import com.crapclient.util.AimUtil;
import com.crapclient.util.TargetUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Attacks the nearest valid target in range at a configurable rate. Singleplayer only. */
public class KillAuraModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting range = addSetting(new NumberSetting("Range", 3.8, 2.0, 6.0, 0.1));
    private final NumberSetting cps = addSetting(new NumberSetting("CPS", 10, 1, 20, 1));
    private final BooleanSetting rotate = addSetting(new BooleanSetting("Rotate", true));
    private final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", true));
    private final BooleanSetting animals = addSetting(new BooleanSetting("Animals", false));
    private final BooleanSetting players = addSetting(new BooleanSetting("Players", true));

    private long lastAttack = 0L;

    public KillAuraModule() {
        super("KillAura", Category.COMBAT);
        setDescription("Attacks nearby targets automatically.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;

        EntityLivingBase target = TargetUtil.find(range.getValue(), 360,
                players.getValue(), mobs.getValue(), animals.getValue());
        if (target == null) return;

        if (rotate.getValue()) AimUtil.aimAt(target, 180f);

        long now = System.currentTimeMillis();
        if (now - lastAttack < 1000L / Math.max(1, cps.getInt())) return;
        lastAttack = now;

        CriticalsModule.beforeAttack(target);
        mc.thePlayer.swingItem();
        mc.playerController.attackEntity(mc.thePlayer, target);
    }
}
