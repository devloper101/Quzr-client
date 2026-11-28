package com.quzr.client;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;
import java.util.function.Consumer;

/** Read/write view of a module setting for the Quzr dashboard. */
public record DashboardSetting(String group, String title, Supplier<String> value,
                               Runnable activate, DoubleSupplier progress, DoubleConsumer setProgress,
                               Consumer<String> setText) {
    public DashboardSetting(String group, String title, Supplier<String> value,
                            Runnable activate, DoubleSupplier progress, DoubleConsumer setProgress) {
        this(group, title, value, activate, progress, setProgress, null);
    }
    public String currentValue() { return value.get(); }
    public boolean isSlider() { return progress != null && setProgress != null; }
    public boolean isTextInput() { return setText != null; }
    public double currentProgress() { return progress == null ? 0 : progress.getAsDouble(); }
    public void click() { if (activate != null) activate.run(); }
    public void setProgress(double value) { if (setProgress != null) setProgress.accept(Math.max(0, Math.min(1, value))); }
    public void setText(String value) { if (setText != null) setText.accept(value); }
}
