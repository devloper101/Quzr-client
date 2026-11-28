package com.quzr.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;

/** Unified Quzr dashboard for every imported module. */
public final class ClientMenuScreen extends Screen {
    private static final String[] CATEGORIES = {
        "All", "Combat", "Movement", "Player", "Render", "Blocks", "Chat", "Items", "Fun", "Other"
    };
    private static final String[] SOURCES = {"All", "Quzr", "Wurst", "Meteor"};
    private static final int RAIL_WIDTH = 158;
    private static final int HEADER_HEIGHT = 66;
    private static final int CARD_HEIGHT = 54;
    private static final int CARD_GAP = 8;
    private static final int TEXT = 0xFFF2F0F8;

    private final List<ClientModule> visibleModules = new ArrayList<>();
    private EditBox search;
    private ClientModule settingsModule;
    private DashboardSetting editingText;
    private String textBuffer = "";
    private String category = "All";
    private String source = "All";
    private boolean enabledOnly;
    private boolean clientOptions;
    private boolean waitingForKeybind;
    private int scroll;
    private int detailScroll;
    private int panelX, panelY, panelWidth, panelHeight;
    private int contentX, contentWidth, bodyTop, bodyBottom, columns, cardWidth;
    private int lastMouseX, lastMouseY;

    public ClientMenuScreen() { this(false); }

    public ClientMenuScreen(boolean openOptions) {
        super(Component.literal(QuzrClient.NAME));
        clientOptions = openOptions;
    }

    @Override
    public void init() {
        updateLayout();
        search = new EditBox(font, panelX + RAIL_WIDTH + 20, panelY + 21,
            Math.max(120, Math.min(300, panelWidth - RAIL_WIDTH - 190)), 26, Component.literal(""));
        search.setMaxLength(64);
        search.setBordered(false);
        search.setTextColor(TEXT);
        addWidget(search);
        setFocused(search);
        search.setFocused(true);
        updateModules();
    }

    private void updateLayout() {
        panelX = 0; panelY = 0; panelWidth = width; panelHeight = height;
        contentX = panelX + RAIL_WIDTH + 24;
        contentWidth = Math.max(120, panelWidth - RAIL_WIDTH - 48);
        columns = Math.max(1, Math.min(5, contentWidth / 220));
        cardWidth = Math.max(120, (contentWidth - (columns - 1) * CARD_GAP) / columns);
        bodyTop = panelY + 154;
        bodyBottom = panelY + panelHeight - 46;
        if (search != null) {
            search.setX(panelX + RAIL_WIDTH + 44);
            search.setY(panelY + 20);
            search.setWidth(Math.max(90, Math.min(280, panelWidth - RAIL_WIDTH - 208)));
        }
    }

    private void updateModules() {
        visibleModules.clear();
        String query = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
        for (ClientModule module : ClientModules.all()) {
            boolean inCategory = category.equals("All") || category.equalsIgnoreCase(module.category());
            boolean inSource = source.equals("All") || source.equalsIgnoreCase(module.source());
            String searchText = (module.name() + " " + module.category() + " " + module.description())
                .toLowerCase(Locale.ROOT);
            if (inCategory && inSource && (query.isEmpty() || searchText.contains(query))
                && (!enabledOnly || module.enabled())) visibleModules.add(module);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        // Glass mode intentionally keeps the world visible and unblurred.
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        updateLayout();
        updateModules();
        // Quzr renders its own rasterized dashboard in QuzrRasterRenderer. This
        // Screen only owns keyboard, mouse, and text input behavior.
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (search != null && search.mouseClicked(event, doubleClick)) {
            setFocused(search);
            return true;
        }
        setFocused(null);
        double x = event.x(), y = event.y();

        if (clientOptions) {
            if (event.button() != 0) return true;
            int w = Math.min(520, contentWidth - 28), h = Math.min(360, panelHeight - 112);
            int bx = contentX + (contentWidth - w) / 2, by = panelY + (panelHeight - h) / 2;
            if (y >= by + 132 && y <= by + 166 && x >= bx + 22 && x <= bx + 328) {
                boolean wantAppMode = x < bx + 179;
                if (QuzrClient.isWebMode() != wantAppMode) QuzrClient.toggleUiMode();
                return true;
            }
            return true;
        }

        if (settingsModule != null) {
            if (event.button() != 0) return true;
            int bw = Math.min(520, contentWidth - 28), bh = Math.min(520, panelHeight - 112);
            int bx = contentX + (contentWidth - bw) / 2, by = panelY + (panelHeight - bh) / 2;
            if (x >= bx + bw - 48 && x <= bx + bw - 12 && y >= by + 10 && y <= by + 47) {
                settingsModule = null; detailScroll = 0; waitingForKeybind = false; return true;
            }
            if (settingsModule.standalonePort() && x >= bx + 12 && x <= bx + bw - 12
                && y >= by + 65 && y <= by + 100) {
                waitingForKeybind = true;
                return true;
            }
            int sy = by + 116 - detailScroll;
            String group = "";
            for (DashboardSetting setting : settingsModule.settings()) {
                if (!setting.group().equals(group)) { group = setting.group(); sy += 20; }
                if (y >= sy && y <= sy + 39 && x >= bx + 12 && x <= bx + bw - 12) {
                    if (setting.isTextInput()) {
                        editingText = setting;
                        textBuffer = setting.currentValue();
                    } else if (setting.isSlider()) {
                        double ratio = (x - (bx + 20)) / (bw - 40.0);
                        setting.setProgress(ratio);
                    } else setting.click();
                    return true;
                }
                sy += 45;
            }
            return true;
        }

        if (event.button() == 1) {
            int stepY = CARD_HEIGHT + CARD_GAP;
            for (int i = 0; i < visibleModules.size(); i++) {
                int cx = contentX + (i % columns) * (cardWidth + CARD_GAP);
                int cy = bodyTop + (i / columns) * stepY - scroll;
                if (x >= cx && x <= cx + cardWidth && y >= cy && y <= cy + CARD_HEIGHT) {
                    settingsModule = visibleModules.get(i);
                    detailScroll = 0;
                    return true;
                }
            }
            return super.mouseClicked(event, doubleClick);
        }
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);

        int sourceX = contentX;
        for (String item : SOURCES) {
            int chipWidth = switch (item) { case "Wurst" -> 76; case "Meteor" -> 80; default -> 68; };
            if (x >= sourceX && x <= sourceX + chipWidth && y >= panelY + 119 && y < panelY + 143) {
                source = item; scroll = 0; updateModules(); return true;
            }
            sourceX += chipWidth + 8;
        }

        int modeX = panelX + panelWidth - 120;
        if (x >= modeX && x <= modeX + 102 && y >= panelY + 20 && y <= panelY + 46) {
            QuzrClient.toggleUiMode();
            updateLayout();
            return true;
        }
        if (x >= panelX + 12 && x <= panelX + RAIL_WIDTH - 12
            && y >= panelY + panelHeight - 73 && y <= panelY + panelHeight - 45) {
            enabledOnly = !enabledOnly; scroll = 0; updateModules(); return true;
        }
        int navY = panelY + 102;
        for (String item : CATEGORIES) {
            if (x >= panelX + 8 && x <= panelX + RAIL_WIDTH - 8 && y >= navY - 5 && y <= navY + 20) {
                category = item; scroll = 0; updateModules(); return true;
            }
            navY += 25;
        }

        int stepY = CARD_HEIGHT + CARD_GAP;
        for (int i = 0; i < visibleModules.size(); i++) {
            int cx = contentX + (i % columns) * (cardWidth + CARD_GAP);
            int cy = bodyTop + (i / columns) * stepY - scroll;
            if (x < cx || x > cx + cardWidth || y < cy || y > cy + CARD_HEIGHT) continue;
            ClientModule module = visibleModules.get(i);
            if (x >= cx + cardWidth - 90 && x <= cx + cardWidth - 56) {
                settingsModule = module; detailScroll = 0; return true;
            }
            ClientModules.setEnabled(module, !module.enabled());
            updateModules(); return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (settingsModule != null) {
            detailScroll = Math.max(0, detailScroll - (int) (verticalAmount * 28));
            return true;
        }
        int rows = (visibleModules.size() + columns - 1) / columns;
        int maxScroll = Math.max(0, rows * (CARD_HEIGHT + CARD_GAP) - (bodyBottom - bodyTop));
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (verticalAmount * 38)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waitingForKeybind) {
            waitingForKeybind = false;
            if (event.key() == InputConstants.KEY_ESCAPE || event.key() == InputConstants.KEY_BACKSPACE) {
                ClientModules.bindKey(settingsModule, -1);
            } else if (event.key() != InputConstants.KEY_F8 && settingsModule != null) {
                ClientModules.bindKey(settingsModule, event.key());
            }
            return true;
        }
        if (editingText != null) {
            if (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER) {
                editingText.setText(textBuffer);
                editingText = null;
                return true;
            }
            if (event.key() == InputConstants.KEY_ESCAPE) {
                editingText = null;
                return true;
            }
            if (event.key() == InputConstants.KEY_BACKSPACE && !textBuffer.isEmpty()) {
                textBuffer = textBuffer.substring(0, textBuffer.length() - 1);
                return true;
            }
            return true;
        }
        if (event.key() == InputConstants.KEY_ESCAPE) {
            if (settingsModule != null) { settingsModule = null; detailScroll = 0; waitingForKeybind = false; return true; }
            if (clientOptions) { onClose(); return true; }
            clientOptions = true;
            return true;
        }
        if (event.key() == InputConstants.KEY_SLASH && search != null) {
            setFocused(search); search.setFocused(true); return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (editingText != null) {
            if (textBuffer.length() < 64 && !Character.isISOControl(event.codepoint())) {
                textBuffer += event.codepointAsString();
            }
            return true;
        }
        return super.charTyped(event);
    }

    @Override public boolean isPauseScreen() { return false; }

    int panelX() { return panelX; }
    int panelY() { return panelY; }
    int panelWidth() { return panelWidth; }
    int panelHeight() { return panelHeight; }
    int contentX() { return contentX; }
    int contentWidth() { return contentWidth; }
    int bodyTop() { return bodyTop; }
    int bodyBottom() { return bodyBottom; }
    int columns() { return columns; }
    int cardWidth() { return cardWidth; }
    int cardHeight() { return CARD_HEIGHT; }
    int scrollOffset() { return scroll; }
    String categoryFilter() { return category; }
    String sourceFilter() { return source; }
    String searchValue() { return search == null ? "" : search.getValue(); }
    int searchX() { return search == null ? contentX : search.getX(); }
    int searchY() { return search == null ? panelY + 20 : search.getY(); }
    int searchWidth() { return search == null ? 0 : search.getWidth(); }
    boolean searchFocused() { return search != null && search.isFocused(); }
    boolean enabledFilter() { return enabledOnly; }
    ClientModule settingsTarget() { return settingsModule; }
    List<ClientModule> visibleModules() { return visibleModules; }
    int detailScrollOffset() { return detailScroll; }
    int lastMouseX() { return lastMouseX; }
    int lastMouseY() { return lastMouseY; }
    boolean clientOptionsOpen() { return clientOptions; }
    boolean waitingForKeybind() { return waitingForKeybind; }
}
