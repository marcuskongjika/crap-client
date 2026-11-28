package com.crapclient.Modules;

import com.crapclient.Theme;
import com.crapclient.Visuals.Render3D;
import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.tileentity.TileEntityDispenser;
import net.minecraft.tileentity.TileEntityEnderChest;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.tileentity.TileEntityHopper;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Boxes around chests and other storage, through walls. Singleplayer only. */
public class StorageESPModule extends Module {

    private final Minecraft mc = Minecraft.getMinecraft();

    public StorageESPModule() {
        super("StorageESP", Category.RENDER);
        setDescription("Highlights chests and storage blocks.");
        setSingleplayerOnly(true);
    }

    @SubscribeEvent
    public void onRender(RenderWorldLastEvent event) {
        if (!isEnabled() || mc.theWorld == null) return;
        Render3D.begin();
        for (TileEntity te : mc.theWorld.loadedTileEntityList) {
            int color = colorFor(te);
            if (color == 0) continue;
            BlockPos p = te.getPos();
            Render3D.boxOutline(new AxisAlignedBB(p.getX(), p.getY(), p.getZ(),
                    p.getX() + 1, p.getY() + 1, p.getZ() + 1), Theme.withAlpha(color, 0xE0), 1.4f);
        }
        Render3D.end();
    }

    private int colorFor(TileEntity te) {
        if (te instanceof TileEntityChest || te instanceof TileEntityEnderChest) return 0xFFFFC14E; // gold
        if (te instanceof TileEntityFurnace) return 0xFFBFBFBF;  // grey
        if (te instanceof TileEntityHopper || te instanceof TileEntityDispenser) return 0xFF9B6BFF;
        return 0;
    }
}
