package com.crapclient.core;

import net.minecraft.launchwrapper.ITweaker;
import net.minecraft.launchwrapper.LaunchClassLoader;
import org.spongepowered.asm.launch.MixinBootstrap;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.Mixins;

import java.io.File;
import java.util.List;

/**
 * Loads SpongePowered Mixin as a LaunchWrapper tweaker (not an FML coremod).
 *
 * A coremod makes FML treat its classpath location as "coremod only" and skip it
 * when scanning for @Mod classes, which stops the mod from initialising in the dev
 * run. A tweaker bootstraps Mixin just as early but leaves @Mod discovery alone.
 *
 * Referenced in dev via the runClient --tweakClass argument (build.gradle) and in
 * the built jar via the TweakClass manifest attribute.
 */
public class CrapMixinLoader implements ITweaker {

    @Override
    public void acceptOptions(List<String> args, File gameDir, File assetsDir, String profile) {
    }

    @Override
    public void injectIntoClassLoader(LaunchClassLoader classLoader) {
        MixinBootstrap.init();
        Mixins.addConfiguration("mixins.crapclient.json");
        MixinEnvironment.getDefaultEnvironment().setSide(MixinEnvironment.Side.CLIENT);
    }

    @Override
    public String getLaunchTarget() {
        return null; // FML's tweaker is the primary one and provides the target
    }

    @Override
    public String[] getLaunchArguments() {
        return new String[0];
    }
}
