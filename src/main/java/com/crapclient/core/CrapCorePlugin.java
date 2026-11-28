package com.crapclient.core;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.Mixins;

import java.util.Map;

/**
 * FML coremod whose only job is to bootstrap SpongePowered Mixin and register our
 * mixin config before Minecraft classes are loaded. Loaded in production via the
 * jar manifest ({@code FMLCorePlugin}) and in the dev runClient via the
 * {@code fml.coreMods.load} system property set in build.gradle.
 *
 * SortingIndex > 1000 ensures this runs after FML's deobfuscation transformer in
 * the dev environment, so mixins see the right (MCP) names.
 */
@IFMLLoadingPlugin.MCVersion("1.8.9")
@IFMLLoadingPlugin.Name("CrapClientCore")
@IFMLLoadingPlugin.SortingIndex(1001)
@IFMLLoadingPlugin.TransformerExclusions({"com.crapclient.core", "com.crapclient.mixin"})
public class CrapCorePlugin implements IFMLLoadingPlugin {

    public CrapCorePlugin() {
        MixinBootstrap.init();
        Mixins.addConfiguration("mixins.crapclient.json");
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[0];
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
