package com.crapclient.Modules;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Switches to the fastest tool for the block you are breaking. Singleplayer only. */
public class AutoToolModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public AutoToolModule() {
        super("AutoTool", Category.UTILITY);
        setDescription("Picks the best tool for the block you mine.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (!isEnabled() || event.phase != TickEvent.Phase.START || mc.thePlayer == null) return;
        if (!mc.gameSettings.keyBindAttack.isKeyDown() || mc.currentScreen != null) return;
        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        BlockPos pos = mop.getBlockPos();
        IBlockState state = mc.theWorld.getBlockState(pos);
        Block block = state.getBlock();

        int best = mc.thePlayer.inventory.currentItem;
        float bestSpeed = speed(mc.thePlayer.inventory.getStackInSlot(best), state);
        for (int i = 0; i < 9; i++) {
            float sp = speed(mc.thePlayer.inventory.getStackInSlot(i), state);
            if (sp > bestSpeed) {
                bestSpeed = sp;
                best = i;
            }
        }
        mc.thePlayer.inventory.currentItem = best;
    }

    private float speed(ItemStack stack, IBlockState state) {
        if (stack == null) return 1f;
        return stack.getStrVsBlock(state.getBlock());
    }
}
