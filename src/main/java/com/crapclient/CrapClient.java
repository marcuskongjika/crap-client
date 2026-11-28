package com.crapclient;

import com.crapclient.Modules.*;
import com.crapclient.Visuals.ArrayListModule;
import com.crapclient.Visuals.InfoHudModule;
import com.crapclient.Visuals.KeystrokesModule;
import com.crapclient.Visuals.ThemeModule;
import com.crapclient.Visuals.WatermarkModule;
import com.crapclient.commands.BindCommandHandler;
import com.crapclient.commands.CommandManager;
import com.crapclient.util.ItemUseController;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = CrapClient.MODID, version = CrapClient.VERSION)
public class CrapClient {
    public static final String MODID = "CrapClient";
    public static final String VERSION = "0.02";

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        // Combat
        ModuleManager.add(new KillAuraModule());
        ModuleManager.add(new ClickAimModule());
        ModuleManager.add(new AutoClickerModule());
        ModuleManager.add(new CriticalsModule());
        ModuleManager.add(new ReachModule());
        ModuleManager.add(new KeepSprintModule());
        ModuleManager.add(new VelocityModule());
        ModuleManager.add(new AntiKnockbackModule());
        ModuleManager.add(new TriggerBotModule());
        ModuleManager.add(new AutoWeaponModule());
        // Movement
        ModuleManager.add(new SprintModule());
        ModuleManager.add(new SpeedModule());
        ModuleManager.add(new BhopModule());
        ModuleManager.add(new FlightModule());
        ModuleManager.add(new NoFallModule());
        ModuleManager.add(new AirJumpModule());
        ModuleManager.add(new NoClipModule());
        ModuleManager.add(new StepModule());
        ModuleManager.add(new NoSlowModule());
        ModuleManager.add(new LiquidWalkModule());
        ModuleManager.add(new SpiderModule());
        ModuleManager.add(new HighJumpModule());
        ModuleManager.add(new NoWebModule());
        ModuleManager.add(new SafeWalkModule());
        ModuleManager.add(new StrafeModule());
        // Player
        ModuleManager.add(new AntiVoidModule());
        ModuleManager.add(new TimerModule());
        // World
        ModuleManager.add(new FastPlaceModule());
        ModuleManager.add(new ScaffoldModule());
        // Utility
        ModuleManager.add(new AutoArmorModule());
        ModuleManager.add(new AutoPotionModule());
        ModuleManager.add(new AutoEatModule());
        ModuleManager.add(new AutoRespawnModule());
        ModuleManager.add(new AutoWalkModule());
        ModuleManager.add(new AutoToolModule());
        ModuleManager.add(new ReplenishModule());
        ModuleManager.add(new InventoryCleanerModule());
        ModuleManager.add(new AntiAFKModule());
        // Render
        ModuleManager.add(new FullBrightModule());
        ModuleManager.add(new XRayModule());
        ModuleManager.add(new ZoomModule());
        ModuleManager.add(new NoFOVModule());
        ModuleManager.add(new NoBobModule());
        ModuleManager.add(new SmoothCameraModule());
        ModuleManager.add(new AntiBlindModule());
        ModuleManager.add(new CrosshairModule());
        ModuleManager.add(new BlockOutlineModule());
        ModuleManager.add(new BreadcrumbsModule());
        ModuleManager.add(new ESPModule());
        ModuleManager.add(new TracersModule());
        ModuleManager.add(new ItemESPModule());
        ModuleManager.add(new StorageESPModule());
        ModuleManager.add(new ArrayListModule());
        ModuleManager.add(new WatermarkModule());
        ModuleManager.add(new InfoHudModule());
        ModuleManager.add(new KeystrokesModule());
        // Misc / Client
        ModuleManager.add(new BetterChatModule());
        ModuleManager.add(new NameProtectModule());
        ModuleManager.add(new MacrosModule());
        ModuleManager.add(new PingSpoofModule());
        ModuleManager.add(new ThemeModule());
        ModuleManager.add(new ClickGuiModule());

        // Every module is registered once; handlers check isEnabled() themselves.
        for (Module m : ModuleManager.getModules()) {
            MinecraftForge.EVENT_BUS.register(m);
        }

        CommandManager.init();
        MinecraftForge.EVENT_BUS.register(new BindCommandHandler());
        MinecraftForge.EVENT_BUS.register(new MultiplayerGuard());
        MinecraftForge.EVENT_BUS.register(new RotationHandler());
        MinecraftForge.EVENT_BUS.register(this);

        ConfigStorage.loadAll();
        ThemeModule theme = ModuleManager.get(ThemeModule.class);
        if (theme != null) theme.apply();
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        // only react to the key that was just pressed, not every key currently held
        if (!Keyboard.getEventKeyState()) return;
        int key = Keyboard.getEventKey();
        if (key == Keyboard.KEY_NONE || Minecraft.getMinecraft().thePlayer == null) return;

        boolean any = false;
        for (Module module : ModuleManager.getModules()) {
            if (module.getKeyBind() == key) {
                module.onKeyPressed();
                any = true;
            }
        }
        if (any) ConfigStorage.saveAll();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            ItemUseController.tick();
        }
    }
}
