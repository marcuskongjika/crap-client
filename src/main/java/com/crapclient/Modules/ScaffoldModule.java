package com.crapclient.Modules;

import com.crapclient.settings.BooleanSetting;
import com.crapclient.util.MoveUtil;
import com.crapclient.util.Rotations;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Vec3;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Places blocks from your hotbar under your feet as you walk. Singleplayer only. */
public class ScaffoldModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final BooleanSetting swing = addSetting(new BooleanSetting("Swing", true));
    private final BooleanSetting tower = addSetting(new BooleanSetting("Tower", true));
    private final BooleanSetting rotations = addSetting(new BooleanSetting("Rotations", true));

    public ScaffoldModule() {
        super("Scaffold", Category.WORLD);
        setDescription("Places blocks under you as you walk. Tower: hold jump to rise.");
        setSingleplayerOnly(true);
    }

    @Override
    public String getSuffix() {
        return tower.getValue() ? "Tower" : null;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) return;

        BlockPos below = new BlockPos(mc.thePlayer.posX, mc.thePlayer.getEntityBoundingBox().minY - 1, mc.thePlayer.posZ);
        boolean needBlock = isReplaceable(below);

        // Tower: holding jump lifts you a block at a time so a new block can go underneath.
        if (tower.getValue() && mc.gameSettings.keyBindJump.isKeyDown()) {
            if (mc.thePlayer.onGround) {
                mc.thePlayer.motionY = 0.42; // one-block hop
            } else if (mc.thePlayer.motionY > 0.1 && needBlock) {
                mc.thePlayer.motionY = 0.1; // slow near the apex so the block lands under us
            }
        }

        if (!needBlock) return;

        int slot = findBlockSlot();
        if (slot < 0) return;

        // Look down at the placement so it reads naturally in third person.
        if (rotations.getValue()) {
            float yaw = (float) (MoveUtil.isMoving() ? Math.toDegrees(MoveUtil.direction()) : mc.thePlayer.rotationYaw);
            Rotations.set(yaw, 82f);
        }

        // find a solid neighbour to place against (below first, then sides)
        EnumFacing[] order = {EnumFacing.DOWN, EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.WEST, EnumFacing.EAST};
        for (EnumFacing dir : order) {
            BlockPos neighbour = below.offset(dir);
            if (isReplaceable(neighbour)) continue;
            EnumFacing face = dir.getOpposite();
            Vec3 hit = new Vec3(neighbour).addVector(0.5, 0.5, 0.5)
                    .addVector(face.getFrontOffsetX() * 0.5, face.getFrontOffsetY() * 0.5, face.getFrontOffsetZ() * 0.5);

            int prev = mc.thePlayer.inventory.currentItem;
            mc.thePlayer.inventory.currentItem = slot;
            ItemStack stack = mc.thePlayer.inventory.getCurrentItem();
            if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, stack, neighbour, face, hit)) {
                if (swing.getValue()) mc.thePlayer.swingItem();
            }
            mc.thePlayer.inventory.currentItem = prev;
            return;
        }
    }

    private boolean isReplaceable(BlockPos pos) {
        Block b = mc.theWorld.getBlockState(pos).getBlock();
        return b.getMaterial().isReplaceable();
    }

    private int findBlockSlot() {
        int current = mc.thePlayer.inventory.currentItem;
        if (isPlaceable(mc.thePlayer.inventory.mainInventory[current])) return current;
        for (int i = 0; i < 9; i++) {
            if (isPlaceable(mc.thePlayer.inventory.mainInventory[i])) return i;
        }
        return -1;
    }

    private static boolean isPlaceable(ItemStack s) {
        if (s == null || s.stackSize <= 0 || !(s.getItem() instanceof ItemBlock)) return false;
        Block b = ((ItemBlock) s.getItem()).getBlock();
        return b.isFullCube() && !b.hasTileEntity(b.getDefaultState());
    }
}
