package com.crapclient;

import com.crapclient.Modules.*;
import com.crapclient.Modules.ModuleManager;
import com.crapclient.Visuals.ArrayListRenderer;
import com.crapclient.Visuals.ClickGuiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = CrapClient.MODID, version = CrapClient.VERSION)
public class CrapClient {
    public static final String MODID = "CrapClient";
    public static final String VERSION = "0.01";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(this);
        // 1) create modules, give them a default key (or KEY_NONE):
        ClickAimModule    clickAim = new ClickAimModule();
        KillAuraModule   killAura = new KillAuraModule();
        SprintModule     sprint   = new SprintModule();
        CriticalsModule  crits    = new CriticalsModule();
        AutoClickerModule autoclick = new AutoClickerModule();
        KeepSprintModule keepsprint = new KeepSprintModule();
        VelocityModule velocity = new VelocityModule();
        ReachModule reach = new ReachModule();

        // 2) add them to ModuleManager
        ModuleManager.add(clickAim);
        ModuleManager.add(killAura);
        ModuleManager.add(sprint);
        ModuleManager.add(crits);
        ModuleManager.add(autoclick);
        ModuleManager.add(keepsprint);
        ModuleManager.add(velocity);
        ModuleManager.add(reach);

        // 3) register a ModuleToggleManager for each one
        // 4) register your BindCommandHandler so ".bind" will update keyBind on each module
        MinecraftForge.EVENT_BUS.register(new com.crapclient.commands.BindCommandHandler());
        MinecraftForge.EVENT_BUS.register(new ArrayListRenderer());
        MinecraftForge.EVENT_BUS.register(keepsprint);
        // Register the module itself (so onClientTick fires and our handler is injected)
        MinecraftForge.EVENT_BUS.register(velocity);
        MinecraftForge.EVENT_BUS.register(reach);

    }


    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        for (Module module : ModuleManager.getModules()) {
            if (Keyboard.isKeyDown(module.getKeyBind())) {
                // 1) flip the enabled flag
                module.toggle();
                String msg = "§6[CrapClient] §f" + module.getName()
                        + (module.isEnabled() ? " §aEnabled" : " §cDisabled");
                Minecraft.getMinecraft().thePlayer.addChatMessage(new ChatComponentText(msg));
                // 2) register or unregister immediately:
                if (module.isEnabled()) {
                    MinecraftForge.EVENT_BUS.register(module);
                } else {
                    MinecraftForge.EVENT_BUS.unregister(module);
                }
            }
        }

        // Open GUI with RSHIFT
        if (Keyboard.isKeyDown(Keyboard.KEY_RSHIFT)) {
            Minecraft.getMinecraft().displayGuiScreen(new ClickGuiScreen());
        }
    }



}
