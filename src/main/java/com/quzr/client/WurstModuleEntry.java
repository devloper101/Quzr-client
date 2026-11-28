package com.quzr.client;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/** Reflective adapter for Wurst's modules, keeping Wurst optional to the compile classpath. */
final class WurstModuleEntry extends ClientModule {
    private final Object hack;

    WurstModuleEntry(Object hack) {
        super(text(hack, "getName"), category(hack));
        this.hack = hack;
    }

    @Override public String name() { return text(hack, "getName"); }
    @Override public String category() { return category(hack); }
    @Override public String description() { return text(hack, "getDescription"); }
    @Override public String source() { return "Wurst"; }
    @Override public String conflictKey() { return ClientModules.normalizeKey(name()); }
    @Override public boolean enabled() { return Boolean.TRUE.equals(call(hack, "isEnabled")); }

    @Override
    public void setEnabled(boolean enabled) {
        invoke(hack, "setEnabled", new Class<?>[] {boolean.class}, enabled);
    }

    @Override
    public List<DashboardSetting> settings() {
        Object rawSettings = call(hack, "getSettings");
        if (!(rawSettings instanceof Map<?, ?> settings)) return List.of();
        List<DashboardSetting> result = new ArrayList<>();
        for (Object setting : settings.values()) {
            String type = setting.getClass().getSimpleName();
            String title = text(setting, "getName");
            if (type.equals("CheckboxSetting")) {
                Supplier<String> value = () -> String.valueOf(call(setting, "isChecked"));
                Runnable toggle = () -> invoke(setting, "setChecked", new Class<?>[] {boolean.class},
                    !Boolean.TRUE.equals(call(setting, "isChecked")));
                result.add(new DashboardSetting("General", title, value, toggle, null, null));
            } else if (type.equals("SliderSetting")) {
                DoubleSupplier current = () -> number(setting, "getPercentage");
                DoubleConsumer update = ratio -> {
                    double min = number(setting, "getMinimum");
                    double max = number(setting, "getMaximum");
                    invoke(setting, "setValue", new Class<?>[] {double.class}, min + ratio * (max - min));
                };
                result.add(new DashboardSetting("General", title,
                    () -> settingValue(setting), null, current, update));
            } else if (type.equals("EnumSetting")) {
                result.add(new DashboardSetting("General", title,
                    () -> text(setting, "getSelected"), () -> call(setting, "selectNext"), null, null));
            } else {
                result.add(new DashboardSetting("General", title,
                    () -> settingValue(setting), null, null, null));
            }
        }
        return result;
    }

    private static String category(Object hack) {
        Object value = call(hack, "getCategory");
        return value == null ? "Other" : text(value, "getName");
    }

    private static String settingValue(Object setting) {
        Object value = call(setting, "getValueString");
        return value == null ? String.valueOf(call(setting, "getValue")) : value.toString();
    }

    private static double number(Object target, String method) {
        Object value = call(target, method);
        return value instanceof Number number ? number.doubleValue() : 0;
    }

    private static String text(Object target, String method) {
        Object value = call(target, method);
        return value == null ? "" : value.toString();
    }

    private static Object call(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (ReflectiveOperationException error) {
            return null;
        }
    }

    private static void invoke(Object target, String method, Class<?>[] parameterTypes, Object... args) {
        try {
            Method targetMethod = target.getClass().getMethod(method, parameterTypes);
            targetMethod.invoke(target, args);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not update Wurst setting/action " + method, error);
        }
    }
}
