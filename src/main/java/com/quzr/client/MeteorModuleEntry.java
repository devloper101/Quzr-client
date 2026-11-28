package com.quzr.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.settings.DoubleSetting;
import meteordevelopment.meteorclient.settings.EnumSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.settings.StringSetting;

/** Dashboard adapter that keeps a Meteor module's original settings and lifecycle. */
final class MeteorModuleEntry extends ClientModule {
    private final Module module;
    private final String section;

    MeteorModuleEntry(Module module) {
        super(module.title, sectionFor(module));
        this.module = module;
        this.section = sectionFor(module);
    }

    @Override public String name() { return module.title; }
    @Override public String category() { return section; }
    @Override public String description() { return module.description; }
    @Override public String source() {
        return module.category == com.macekill.addon.MaceKillAddon.CATEGORY ? "Quzr" : "Meteor";
    }
    @Override public String conflictKey() { return ClientModules.normalizeKey(module.name); }
    @Override public boolean enabled() { return module.isActive(); }

    @Override
    public List<DashboardSetting> settings() {
        List<DashboardSetting> result = new ArrayList<>();
        for (SettingGroup group : module.settings) {
            for (Setting<?> setting : group) {
                if (!setting.isVisible()) continue;
                result.add(adaptSetting(group.name, setting));
            }
        }
        return result;
    }

    @Override
    public void setEnabled(boolean enabled) {
        if (module.isActive() != enabled) module.toggle();
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static DashboardSetting adaptSetting(String group, Setting<?> setting) {
        Setting raw = setting;
        if (setting.get() instanceof Boolean) {
            return new DashboardSetting(group, setting.title, () -> setting.get().toString(),
                () -> raw.set(!(Boolean) raw.get()), null, null);
        }
        if (setting instanceof DoubleSetting value) {
            double min = value.sliderMin, max = value.sliderMax;
            double scale = Math.pow(10, value.decimalPlaces);
            return new DashboardSetting(group, setting.title, () -> value.get().toString(), null,
                () -> max <= min ? 0 : (value.get() - min) / (max - min),
                ratio -> value.set(Math.round((min + ratio * (max - min)) * scale) / scale));
        }
        if (setting instanceof IntSetting value) {
            int min = value.sliderMin, max = value.sliderMax;
            return new DashboardSetting(group, setting.title, () -> value.get().toString(), null,
                () -> max <= min ? 0 : (double) (value.get() - min) / (max - min),
                ratio -> value.set((int) Math.round(min + ratio * (max - min))));
        }
        if (setting instanceof StringSetting value) {
            return new DashboardSetting(group, setting.title, value::get, null, null, null, value::set);
        }
        if (setting instanceof EnumSetting<?>) {
            List<String> options = new ArrayList<>();
            setting.getSuggestions().forEach(options::add);
            Runnable cycle = () -> {
                if (options.isEmpty()) return;
                int current = options.indexOf(setting.get().toString());
                raw.parse(options.get((current + 1 + options.size()) % options.size()));
            };
            return new DashboardSetting(group, setting.title, () -> setting.get().toString(), cycle, null, null);
        }
        return new DashboardSetting(group, setting.title, () -> String.valueOf(setting.get()), null, null, null);
    }

    private static String sectionFor(Module module) {
        String id = (module.name + " " + module.title).toLowerCase(Locale.ROOT);
        if (id.matches(".*(mace|aura|attack|breaker|kill|spear|arrow|hitback|reach|combat).*")) return "Combat";
        if (id.matches(".*(rise|speed|tp|freecam|movement|nofall|anti pop).*")) return "Movement";
        if (id.matches(".*(totem|shulker|mine|giver|potion|creeper|tpa|inventory).*")) return "Player";
        if (id.matches(".*(hud|render|esp|overlay).*")) return "Render";
        return "Misc";
    }
}
