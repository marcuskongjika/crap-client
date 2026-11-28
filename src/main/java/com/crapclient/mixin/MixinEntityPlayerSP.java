package com.crapclient.mixin;

import com.crapclient.Modules.ModuleManager;
import com.crapclient.Modules.NoSlowModule;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Constant;

/**
 * NoSlow. {@code EntityPlayerSP.onLivingUpdate} multiplies your movement input by
 * 0.2 while you are using an item (eating, drinking, blocking, drawing a bow).
 * There is no event between that multiply and where the value is used, so a mixin
 * is the only clean way to cancel it. We rewrite the 0.2 constant to 1.0 while the
 * NoSlow module is on.
 */
@Mixin(EntityPlayerSP.class)
public class MixinEntityPlayerSP {

    @ModifyConstant(method = "onLivingUpdate", constant = @Constant(floatValue = 0.2F))
    private float crapclient$noSlow(float original) {
        NoSlowModule m = ModuleManager.get(NoSlowModule.class);
        return (m != null && m.isEnabled()) ? 1.0F : original;
    }
}
