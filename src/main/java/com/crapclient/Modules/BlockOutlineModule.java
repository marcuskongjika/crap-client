package com.crapclient.Modules;

import com.crapclient.Theme;
import com.crapclient.Visuals.Render3D;
import com.crapclient.settings.ModeSetting;
import com.crapclient.settings.NumberSetting;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Recolors and thickens the block selection outline. Client-side only. */
public class BlockOutlineModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();
    private final NumberSetting width = addSetting(new NumberSetting("Width", 2.0, 0.5, 5.0, 0.5));
    private final ModeSetting color = addSetting(new ModeSetting("Color", "Accent", "Accent", "Rainbow", "White"));

    public BlockOutlineModule() {
        super("BlockOutline", Category.RENDER);
        setDescription("Custom color and thickness for the block outline.");
    }

    @SubscribeEvent
    public void onHighlight(DrawBlockHighlightEvent event) {
        if (!isEnabled() || event.target == null
                || event.target.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        BlockPos pos = event.target.getBlockPos();
        if (pos == null || mc.theWorld == null) return;
        IBlockState state = mc.theWorld.getBlockState(pos);
        Block block = state.getBlock();
        if (block.getMaterial() == net.minecraft.block.material.Material.air) return;

        event.setCanceled(true); // replace vanilla outline
        block.setBlockBoundsBasedOnState(mc.theWorld, pos);
        AxisAlignedBB box = block.getSelectedBoundingBox(mc.theWorld, pos).expand(0.002, 0.002, 0.002);
        int c = color.is("Rainbow") ? Theme.rainbow(0) : color.is("White") ? 0xFFFFFFFF : Theme.getAccent();
        Render3D.begin();
        Render3D.boxOutline(box, Theme.withAlpha(c, 0xDD), (float) width.getValue());
        Render3D.end();
    }
}
