package com.quzr.client;

import java.util.List;
/** Small base for features that are being ported to the standalone client. */
public abstract class ClientModule {
    private final String name;
    private final String category;
    private boolean enabled;
    private int keybind = -1;

    protected ClientModule(String name, String category) {
        this.name = name;
        this.category = category;
    }

    public String name() { return name; }
    public String category() { return category; }
    public String description() { return "Settings and behavior for this feature."; }
    public String source() { return "Quzr"; }
    /** True only for behavior implemented directly by Quzr, without either upstream client runtime. */
    public boolean standalonePort() { return false; }
    public String conflictKey() { return ClientModules.normalizeKey(name); }
    public boolean enabled() { return enabled; }
    public int keybind() { return keybind; }
    void setKeybind(int keybind) { this.keybind = keybind; }
    public List<DashboardSetting> settings() { return List.of(); }

    public void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;
        this.enabled = enabled;
        if (enabled) onEnable(); else onDisable();
    }

    public void onEnable() { }
    public void onDisable() { }
    public void onTick() { }
}
