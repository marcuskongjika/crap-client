package com.crapclient.Modules;

import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.ModeSetting;
import com.crapclient.settings.NumberSetting;
import com.crapclient.util.AimUtil;
import com.crapclient.util.KeyUtil;
import com.crapclient.util.Rotations;
import com.crapclient.util.TargetUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Attacks the nearest valid target at a configurable rate. Includes AutoBlock:
 * when a target gets within block range you hold a sword block, and when it comes
 * into attack range you hit through the block.
 *
 *  - "1.7": the old-school block-hit — the block pose is held and the arm swings
 *    on each hit, so it reads like 1.7 (block and hit at once).
 *  - "1.8": drops the block to swing, then re-blocks, like modern blocking.
 *
 * Singleplayer only.
 */
public class KillAuraModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting range = addSetting(new NumberSetting("Range", 3.8, 2.0, 6.0, 0.1));
    private final NumberSetting cps = addSetting(new NumberSetting("CPS", 10, 1, 20, 1));
    private final NumberSetting fov = addSetting(new NumberSetting("FOV", 360, 30, 360, 10));
    private final ModeSetting rotate =
            addSetting(new ModeSetting("Rotate", "Silent", "Silent", "Camera", "Off"));
    private final ModeSetting priority =
            addSetting(new ModeSetting("Priority", "Distance", "Distance", "Health"));
    private final ModeSetting autoBlock =
            addSetting(new ModeSetting("AutoBlock", "1.7", "Off", "1.7", "1.8"));
    private final NumberSetting blockRange = addSetting(new NumberSetting("BlockRange", 5.0, 2.0, 7.0, 0.5));
    private final BooleanSetting mobs = addSetting(new BooleanSetting("Mobs", true));
    private final BooleanSetting animals = addSetting(new BooleanSetting("Animals", false));
    private final BooleanSetting players = addSetting(new BooleanSetting("Players", true));
    private final BooleanSetting keepTarget = addSetting(new BooleanSetting("KeepTarget", true));

    private EntityLivingBase current;
    private long lastAttack = 0L;
    private boolean blocking = false;

    public KillAuraModule() {
        super("KillAura", Category.COMBAT);
        setDescription("Attacks nearby targets, with optional sword AutoBlock.");
        setSingleplayerOnly(true);
    }

    @Override
    public String getSuffix() {
        if (!autoBlock.is("Off")) return rotate.getMode() + " §8/§7 Block " + autoBlock.getMode();
        return rotate.getMode();
    }

    @Override
    protected void onDisable() {
        stopBlock();
        current = null;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            stopBlock();
            return;
        }

        // Attack target (within attack range), keeping the current one while it stays reachable.
        EntityLivingBase target = null;
        if (keepTarget.getValue() && current != null
                && TargetUtil.inReach(current, range.getValue(), fov.getValue(),
                        players.getValue(), mobs.getValue(), animals.getValue())) {
            target = current;
        }
        if (target == null) {
            target = TargetUtil.find(range.getValue(), fov.getValue(),
                    players.getValue(), mobs.getValue(), animals.getValue(), priority.is("Health"));
        }
        current = target;

        // Target to face / block against: may be further than attack range, so we start
        // blocking as an enemy approaches and keep facing it.
        ItemStack held = mc.thePlayer.getHeldItem();
        boolean canBlock = !autoBlock.is("Off") && held != null && held.getItem() instanceof ItemSword;
        EntityLivingBase blockTarget = target;
        if (canBlock && blockTarget == null) {
            blockTarget = TargetUtil.find(blockRange.getValue(), fov.getValue(),
                    players.getValue(), mobs.getValue(), animals.getValue(), priority.is("Health"));
        }

        EntityLivingBase faceTarget = target != null ? target : blockTarget;
        if (faceTarget == null) {
            stopBlock();
            return;
        }

        // Aim: Silent turns only the player model (F5), Camera turns the real view.
        if (rotate.is("Camera")) {
            AimUtil.aimAt(faceTarget, 180f);
        } else if (rotate.is("Silent")) {
            Rotations.lookAt(faceTarget);
        }

        long now = System.currentTimeMillis();
        boolean attack = target != null && now - lastAttack >= 1000L / Math.max(1, cps.getInt());

        if (attack) {
            // 1.8 blocking drops the block to hit; 1.7 blocks straight through the swing.
            if (canBlock && autoBlock.is("1.8")) stopBlock();
            lastAttack = now;
            CriticalsModule.beforeAttack(target);
            mc.thePlayer.swingItem();
            mc.playerController.attackEntity(mc.thePlayer, target);
        }

        // (Re-)apply the block. In 1.8 mode we skip the tick we just hit, so it visibly
        // re-raises; in 1.7 mode we keep it up the whole time.
        if (canBlock && blockTarget != null && !(autoBlock.is("1.8") && attack)) {
            startBlock(held);
        } else if (!canBlock) {
            stopBlock();
        }
    }

    private void startBlock(ItemStack sword) {
        if (!mc.thePlayer.isUsingItem()) {
            mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, sword);
        }
        KeyUtil.setHeld(mc.gameSettings.keyBindUseItem, true);
        blocking = true;
    }

    private void stopBlock() {
        if (!blocking) return;
        if (mc.thePlayer != null && mc.thePlayer.isUsingItem()) {
            mc.playerController.onStoppedUsingItem(mc.thePlayer);
        }
        KeyUtil.restore(mc.gameSettings.keyBindUseItem);
        blocking = false;
    }
}
