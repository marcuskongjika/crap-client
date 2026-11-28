package com.crapclient.Modules;

import com.crapclient.SafeMode;
import com.crapclient.settings.BooleanSetting;
import com.crapclient.settings.Setting;
import com.crapclient.util.ChatUtil;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.List;

/**
 * Base class for all client modules.
 *
 * Every module is registered on the Forge event bus exactly once at startup
 * (see CrapClient) and its handlers check {@link #isEnabled()} themselves.
 * Enabling/disabling only flips state and fires {@link #onEnable()} /
 * {@link #onDisable()}, so there is a single code path for keybinds, the
 * ClickGUI, commands, config loading and the multiplayer guard.
 */
public abstract class Module {
    private final String name;
    private int keyBind = Keyboard.KEY_NONE;
    // read from the netty and integrated-server threads, so keep it visible across threads
    private volatile boolean enabled = false;
    private Category category = Category.MISC;
    private String description = "";
    private boolean singleplayerOnly = false;
    private boolean hidden = false;
    private final List<Setting> settings = new ArrayList<>();

    /** Chat message when toggled. Added first so it appears at the bottom of every module's options. */
    private final BooleanSetting notify;
    /** Whether this module shows up in the on-screen ArrayList while enabled. */
    private final BooleanSetting drawn;

    public Module(String name) {
        this.name = name;
        this.notify = addSetting(new BooleanSetting("Notify", true));
        this.drawn = addSetting(new BooleanSetting("Drawn", true));
    }

    public Module(String name, Category category) {
        this(name);
        if (category != null) this.category = category;
    }

    public String getName() {
        return name;
    }

    public int getKeyBind() {
        return keyBind;
    }

    public void setKeyBind(int keyBind) {
        this.keyBind = keyBind;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Change the enabled state. Singleplayer-only modules refuse to turn on unless
     * {@link SafeMode#isCombatAllowed()} says no other real player can be affected.
     */
    public void setEnabled(boolean flag) {
        if (flag == enabled) return;
        if (flag && singleplayerOnly && !SafeMode.isCombatAllowed()) {
            ChatUtil.info("§c" + name + " is singleplayer only.");
            return;
        }
        enabled = flag;
        try {
            if (flag) onEnable();
            else onDisable();
        } catch (RuntimeException e) {
            e.printStackTrace();
        }
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    /** Called when this module's keybind is pressed. Default: toggle with a chat notice. */
    public void onKeyPressed() {
        boolean before = enabled;
        toggle();
        if (enabled != before && notify.getValue()) {
            ChatUtil.info("§f" + name + (enabled ? " §aEnabled" : " §cDisabled"));
        }
    }

    /**
     * Optional short text shown after the name in the ArrayList, e.g. the active mode
     * or main value ("Speed §72.0"). Null hides it. Override per module.
     */
    public String getSuffix() {
        return null;
    }

    /** False hides this module from the on-screen ArrayList even while enabled. */
    public boolean isDrawn() {
        return drawn.getValue();
    }

    protected void onEnable() {}

    protected void onDisable() {}

    public Category getCategory() {
        return category;
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public String getDescription() {
        return description;
    }

    public boolean isSingleplayerOnly() {
        return singleplayerOnly;
    }

    protected void setSingleplayerOnly(boolean singleplayerOnly) {
        this.singleplayerOnly = singleplayerOnly;
    }

    /** Hidden modules (HUD elements, theme, GUI) are not listed in the ArrayList. */
    public boolean isHidden() {
        return hidden;
    }

    protected void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    protected <T extends Setting> T addSetting(T setting) {
        settings.add(setting);
        return setting;
    }

    public List<Setting> getSettings() {
        return settings;
    }
}
