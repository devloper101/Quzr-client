package com.quzr.client;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import meteordevelopment.meteorclient.systems.modules.Module;

/** One Quzr-facing registry for Meteor, Wurst, and Quzr modules. */
public final class ClientModules {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private static final Set<Object> IMPORTED_WURST_HACKS = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
    private static boolean wurstImportFailureLogged;

    private ClientModules() { }

    public static void register(ClientModule module) {
        if (MODULES.stream().noneMatch(existing -> existing == module)) MODULES.add(module);
    }

    /** Bridges the existing Meteor addon modules into the unified Quzr dashboard. */
    public static void registerMeteorModules(Iterable<Module> modules) {
        for (Module module : modules) {
            if (module == null || isSeparateMeteorUi(module.name)) continue;
            register(new MeteorModuleEntry(module));
        }
    }

    /** Finds Wurst's live hack registry once its own client initializer has completed. */
    public static void discoverWurstModules() {
        try {
            Class<?> clientType = Class.forName("net.wurstclient.WurstClient");
            Object client = clientType.getField("INSTANCE").get(null);
            Object hackList = clientType.getMethod("getHax").invoke(client);
            if (hackList == null) return;
            Collection<?> hacks = (Collection<?>) hackList.getClass().getMethod("getAllHax").invoke(hackList);
            for (Object hack : hacks) {
                Object rawCategory = hack.getClass().getMethod("getCategory").invoke(hack);
                String name = String.valueOf(hack.getClass().getMethod("getName").invoke(hack));
                if (rawCategory == null || isSeparateWurstUi(name) || IMPORTED_WURST_HACKS.contains(hack)) continue;
                IMPORTED_WURST_HACKS.add(hack);
                register(new WurstModuleEntry(hack));
            }
        } catch (ClassNotFoundException ignored) {
            // Wurst is a nested client mod in release builds.
        } catch (ReflectiveOperationException | ClassCastException error) {
            if (!wurstImportFailureLogged) {
                wurstImportFailureLogged = true;
                System.err.println("Quzr could not connect to Wurst's module registry: " + error.getMessage());
            }
        }
    }

    private static boolean isSeparateWurstUi(String name) {
        return name.equalsIgnoreCase("ClickGUI") || name.equalsIgnoreCase("Navigator")
            || name.equalsIgnoreCase("WurstOptions");
    }

    private static boolean isSeparateMeteorUi(String name) {
        return name.equalsIgnoreCase("ClickGUI") || name.equalsIgnoreCase("Open GUI");
    }

    /**
     * Normalizes common naming variants so equivalent features share one dashboard entry.
     * Quzr's own addon implementation wins over the upstream duplicates.
     */
    static String normalizeKey(String name) {
        String key = Normalizer.normalize(name == null ? "" : name, Normalizer.Form.NFKD)
            .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
        key = key.replaceFirst("^(advanced|legit)", "");
        key = key.replaceFirst("(module|hack)+$", "");
        return switch (key) {
            case "fly", "flight" -> "flight";
            case "nofall", "nofalldamage" -> "nofall";
            case "fullbright", "brightness" -> "fullbright";
            case "killaura", "killauralegit", "clickaura", "aura" -> "killaura";
            case "scaffoldwalk", "scaffold" -> "scaffold";
            case "keepsprint", "autosprint" -> "sprint";
            case "macedmg", "macedamage" -> "macedamage";
            default -> key;
        };
    }

    private static int priority(ClientModule module) {
        return switch (module.source()) {
            case "Quzr" -> 3;
            case "Meteor" -> 2;
            default -> 1;
        };
    }

    private static boolean outranks(ClientModule candidate, ClientModule current) {
        int candidatePriority = priority(candidate), currentPriority = priority(current);
        return candidatePriority > currentPriority || (candidatePriority == currentPriority
            && candidate.standalonePort() && !current.standalonePort());
    }

    private static List<ClientModule> winners() {
        Map<String, ClientModule> selected = new LinkedHashMap<>();
        for (ClientModule module : MODULES) {
            String key = module.conflictKey();
            ClientModule previous = selected.get(key);
            if (previous == null || outranks(module, previous)) selected.put(key, module);
        }
        return selected.values().stream()
            .sorted(Comparator.comparing(ClientModule::category, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(ClientModule::name, String.CASE_INSENSITIVE_ORDER))
            .toList();
    }

    public static List<ClientModule> all() { return winners(); }

    /** Disables shadowed implementations so persisted/keybind state cannot double-run duplicates. */
    public static void resolveConflicts() {
        Map<String, ClientModule> preferred = new LinkedHashMap<>();
        for (ClientModule module : MODULES) {
            ClientModule previous = preferred.get(module.conflictKey());
            if (previous == null || outranks(module, previous)) preferred.put(module.conflictKey(), module);
        }
        for (ClientModule module : MODULES) {
            if (module.enabled() && preferred.get(module.conflictKey()) != module) module.setEnabled(false);
        }
    }

    public static void setEnabled(ClientModule module, boolean enabled) {
        if (enabled) {
            for (ClientModule other : MODULES) {
                if (other != module && other.enabled() && other.conflictKey().equals(module.conflictKey())) {
                    other.setEnabled(false);
                }
            }
        }
        module.setEnabled(enabled);
    }

    /** Assigns a unique SDL/GLFW key to a Quzr-owned port. Negative values clear the binding. */
    public static void bindKey(ClientModule module, int keyCode) {
        if (!module.standalonePort()) return;
        if (keyCode >= 0) {
            for (ClientModule other : MODULES) {
                if (other != module && other.standalonePort() && other.keybind() == keyCode) other.setKeybind(-1);
            }
        }
        module.setKeybind(keyCode);
    }

    /** Toggles one Quzr-owned port and consumes the event before legacy clients can also act on it. */
    public static boolean handleKeyPress(int keyCode) {
        for (ClientModule module : winners()) {
            if (!module.standalonePort() || keyCode < 0 || module.keybind() != keyCode) continue;
            setEnabled(module, !module.enabled());
            return true;
        }
        return false;
    }

    public static void tick(Minecraft client) {
        resolveConflicts();
        for (ClientModule module : winners()) if (module.enabled()) module.onTick();
    }
}
