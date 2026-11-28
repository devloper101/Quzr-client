package com.quzr.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

/** CPU raster dashboard, uploaded and composited through RenderPearl (OpenGL or Vulkan). */
public final class QuzrRasterRenderer {
    private static TextureTarget textureTarget;
    private static BufferedImage image;
    private static boolean failed;
    private static boolean logged;

    private QuzrRasterRenderer() { }

    public static void render(ClientMenuScreen screen) {
        if (failed) return;
        try {
            Minecraft mc = Minecraft.getInstance();
            RenderTarget output = mc.gameRenderer.mainRenderTarget();
            int guiW = mc.getWindow().getGuiScaledWidth(), guiH = mc.getWindow().getGuiScaledHeight();
            int scale = Math.max(1, Math.min(2, output.width / Math.max(1, guiW)));
            int w = guiW * scale, h = guiH * scale;
            if (w <= 0 || h <= 0) return;
            if (textureTarget == null || textureTarget.width != w || textureTarget.height != h) {
                if (textureTarget != null) textureTarget.destroyBuffers();
                textureTarget = new TextureTarget("Quzr dashboard", w, h, GpuFormat.RGBA8_UNORM, GpuFormat.D32_FLOAT);
                image = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            }
            draw(screen, guiW, guiH, scale);
            int[] pixels = ((java.awt.image.DataBufferInt) image.getRaster().getDataBuffer()).getData();
            try (NativeImage nativeImage = new NativeImage(NativeImage.Format.RGBA, w, h, false)) {
                for (int y = 0, i = 0; y < h; y++) for (int x = 0; x < w; x++, i++) {
                    nativeImage.setPixel(x, y, pixels[i]);
                }
                CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
                encoder.writeToTexture(textureTarget.getColorTexture(), nativeImage);
                encoder.submit();
            }
            textureTarget.blitAndBlendToTexture(output.getColorTextureView(), output.getDepthTextureView());
        } catch (Throwable error) {
            failed = true;
            if (!logged) {
                logged = true;
                System.err.println("Quzr software dashboard renderer failed: " + error);
            }
        }
    }

    private static void draw(ClientMenuScreen s, int logicalW, int logicalH, int scale) {
        Graphics2D g = image.createGraphics();
        g.setComposite(AlphaComposite.Clear);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.setComposite(AlphaComposite.SrcOver);
        // NativeImage and RenderPearl preserve screen-space row order for this target.
        // Keep Java2D's top-left origin so labels are not vertically mirrored.
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int px = s.panelX(), py = s.panelY(), pw = s.panelWidth(), ph = s.panelHeight();
        int cx = s.contentX(), cw = s.contentWidth(), rail = 158;
        if (QuzrClient.isWebMode()) fill(g, 0, 0, logicalW, logicalH, 0xFF0C0912, 0);
        else fill(g, 0, 0, logicalW, logicalH, 0x2506040C, 0);
        fill(g, px, py, pw, ph, QuzrClient.isWebMode() ? 0xFF100D17 : 0x90100D17, 0);
        fill(g, px, py, pw, 66, QuzrClient.isWebMode() ? 0xFF191320 : 0xE5191320, 0);
        fill(g, px, py + 64, pw, 2, 0xFF352744, 0);
        fill(g, px, py + 66, rail, ph - 66, 0xB90F0C15, 0);
        fill(g, px + 18, py + 18, 28, 28, 0xFF483063, 9);
        text(g, "Q", px + 27, py + 38, 17, 0xFFF2E9FF, true);
        text(g, "QUZR CLIENT", px + 56, py + 29, 16, 0xFFF4F0FA, false);
        text(g, "CLIENT DASHBOARD", px + 56, py + 46, 9, 0xFF9C93A8, false);
        int searchX = s.searchX(), searchY = s.searchY(), sw = s.searchWidth();
        fill(g, searchX - 27, searchY - 1, sw + 28, 30, 0xFF2B2334, 8);
        border(g, searchX - 27, searchY - 1, sw + 28, 30, 0xFF59466F, 8);
        text(g, "⌕", searchX - 19, searchY + 18, 17, 0xFFC9AFFF, true);
        String query = s.searchValue();
        text(g, query.isEmpty() ? "Search modules and settings" : query, searchX + 3, searchY + 18, 12,
            query.isEmpty() ? 0xFF9D94A9 : 0xFFF4F0F8, false);
        if (s.searchFocused() && (System.currentTimeMillis() / 500) % 2 == 0)
            fill(g, searchX + 4 + Math.min(sw - 12, query.length() * 7), searchY + 6, 1, 16, 0xFFE9DFFF, 0);
        pill(g, px + pw - 124, py + 20, 106, 28, QuzrClient.isWebMode() ? "APP MODE" : "GLASS MODE", 0xFF38264D, 0xFFE6D9FF);
        text(g, "LIBRARY", px + 18, py + 87, 9, 0xFF8F879C, false);
        String[] categories = {"All", "Combat", "Movement", "Player", "Render", "Blocks", "Chat", "Items", "Fun", "Other"};
        int navY = py + 102;
        for (String category : categories) {
            boolean active = category.equals(s.categoryFilter());
            if (active) { fill(g, px + 8, navY - 5, rail - 16, 25, 0xFF30233E, 6); fill(g, px + 8, navY - 5, 3, 25, 0xFFAD83FF, 2); }
            text(g, category, px + 20, navY + 12, 11, active ? 0xFFF4EFFA : 0xFFC0B9C9, false);
            int count = (int) ClientModules.all().stream().filter(m -> category.equals("All") || category.equalsIgnoreCase(m.category())).count();
            textRight(g, Integer.toString(count), px + rail - 18, navY + 12, 10, active ? 0xFFCAB5FF : 0xFF80798A);
            navY += 25;
        }
        int fy = py + ph - 73;
        fill(g, px + 12, fy, rail - 24, 1, 0xFF342D3D, 0);
        text(g, s.enabledFilter() ? "●  Enabled only" : "○  Enabled only", px + 18, fy + 21, 10,
            s.enabledFilter() ? 0xFFDCCAFF : 0xFF9B93A5, false);
        text(g, s.categoryFilter().equals("All") ? "All modules" : s.categoryFilter(), cx, py + 88, 17, 0xFFF4F0F8, false);
        text(g, s.visibleModules().size() + " modules  ·  " + ClientModules.all().stream().filter(ClientModule::enabled).count() + " enabled", cx, py + 108, 10, 0xFF918A9D, false);
        pill(g, px + pw - 112, py + 78, 94, 25, s.enabledFilter() ? "ENABLED  ✓" : "ALL STATES", s.enabledFilter() ? 0xFF443055 : 0xFF241F2C, s.enabledFilter() ? 0xFFE5D6FF : 0xFFB7B0C1);
        int sourceX = cx;
        for (String source : new String[] {"All", "Quzr", "Wurst", "Meteor"}) {
            int chipWidth = switch (source) { case "Wurst" -> 76; case "Meteor" -> 80; default -> 68; };
            boolean selected = source.equals(s.sourceFilter());
            pill(g, sourceX, py + 119, chipWidth, 24, source.toUpperCase(Locale.ROOT),
                selected ? 0xFF52386C : 0xFF241F2C, selected ? 0xFFF0E6FF : 0xFFAFA7B9);
            sourceX += chipWidth + 8;
        }
        drawModules(g, s);
        drawSettings(g, s);
        fill(g, cx, py + ph - 34, pw - (cx - px) - 18, 1, 0xFF332C3B, 0);
        text(g, "F8 / Right Shift  dashboard     ESC  Quzr options", cx, py + ph - 18, 9, 0xFF8D8598, false);
        textRight(g, "QUZR CLIENT  /  " + ClientModules.all().size() + " MODULES", px + pw - 18, py + ph - 18, 9, 0xFF80758F);
        if (s.clientOptionsOpen()) drawClientOptions(g, s);
        g.dispose();
    }

    private static void drawModules(Graphics2D g, ClientMenuScreen s) {
        List<ClientModule> modules = s.visibleModules();
        int cols = s.columns(), cw = s.cardWidth(), ch = s.cardHeight(), step = ch + 8, cx = s.contentX();
        java.awt.Shape old = g.getClip();
        g.clipRect(cx, s.bodyTop(), s.contentWidth(), s.bodyBottom() - s.bodyTop());
        for (int i = 0; i < modules.size(); i++) {
            ClientModule m = modules.get(i);
            int x = cx + i % cols * (cw + 9), y = s.bodyTop() + i / cols * step - s.scrollOffset();
            fill(g, x, y, cw, ch, m.enabled() ? 0xFF241C31 : 0xFF19161F, 8);
            if (m.enabled()) fill(g, x, y, 3, ch, 0xFFAA7CFF, 2);
            text(g, m.name(), x + 12, y + 21, 12, 0xFFF1EDF7, false);
            String d = m.description() == null ? "" : m.description().replace('\n', ' ');
            int max = Math.max(14, (cw - 112) / 6);
            if (d.length() > max) d = d.substring(0, max - 1) + "…";
            text(g, d, x + 12, y + 41, 9, 0xFF8F889B, false);
            textRight(g, m.source().toUpperCase(Locale.ROOT), x + cw - 12, y + 41, 8, 0xFFB89CE1);
            pill(g, x + cw - 89, y + 14, 27, 26, "···", 0xFF342840, 0xFFD2BFFF);
            pill(g, x + cw - 54, y + 14, 44, 26, m.enabled() ? "ON" : "OFF", m.enabled() ? 0xFF704DA6 : 0xFF302B37, 0xFFF2ECF8);
        }
        g.setClip(old);
        if (modules.isEmpty()) {
            fill(g, cx, s.bodyTop() + 10, s.contentWidth(), 82, 0xFF19161F, 9);
            text(g, "No matching modules", cx + 16, s.bodyTop() + 42, 13, 0xFFF1EDF7, false);
            text(g, "Try a different search or section.", cx + 16, s.bodyTop() + 64, 10, 0xFF8F889B, false);
        }
    }

    private static void drawSettings(Graphics2D g, ClientMenuScreen s) {
        ClientModule m = s.settingsTarget();
        if (m == null) return;
        int boxW = Math.min(520, s.contentWidth() - 28), boxH = Math.min(520, s.panelHeight() - 112);
        int x = s.contentX() + (s.contentWidth() - boxW) / 2, y = s.panelY() + (s.panelHeight() - boxH) / 2;
        fill(g, s.panelX(), s.panelY(), s.panelWidth(), s.panelHeight(), 0xAE07050A, 0);
        fill(g, x - 1, y - 1, boxW + 2, boxH + 2, 0xFF7854A4, 13);
        fill(g, x, y, boxW, boxH, 0xFF19151F, 12);
        fill(g, x, y, boxW, 59, 0xFF241B2F, 12);
        text(g, m.name(), x + 18, y + 27, 15, 0xFFF3EEF8, false);
        text(g, m.category() + "  ·  MODULE SETTINGS", x + 18, y + 47, 9, 0xFF9A91A5, false);
        pill(g, x + boxW - 42, y + 15, 26, 26, "×", 0xFF3A2D49, 0xFFEDE5F4);
        fill(g, x + 12, y + 65, boxW - 24, 36,
            s.waitingForKeybind() ? 0xFF3E2C51 : 0xFF25202C, 7);
        text(g, "Toggle key", x + 20, y + 88, 10, 0xFFE8E2EE, false);
        String keyName = !m.standalonePort() ? "PORT REQUIRED"
            : s.waitingForKeybind() ? "PRESS KEY  ·  ESC CLEAR"
            : m.keybind() < 0 ? "UNBOUND" : "KEY " + m.keybind();
        textRight(g, keyName, x + boxW - 20, y + 88, 9, 0xFFC8BDCF);
        int yy = y + 112 - s.detailScrollOffset();
        for (DashboardSetting setting : m.settings()) {
            fill(g, x + 12, yy, boxW - 24, 40, 0xFF25202C, 7);
            text(g, setting.title(), x + 20, yy + 16, 10, 0xFFE8E2EE, false);
            String value = setting.currentValue(); if (value.length() > 28) value = value.substring(0, 27) + "…";
            textRight(g, value, x + boxW - 20, yy + 16, 9, 0xFFC8BDCF);
            yy += 46;
        }
    }

    private static void drawClientOptions(Graphics2D g, ClientMenuScreen s) {
        int w = Math.min(520, s.contentWidth() - 28), h = Math.min(360, s.panelHeight() - 112);
        int x = s.contentX() + (s.contentWidth() - w) / 2, y = s.panelY() + (s.panelHeight() - h) / 2;
        fill(g, s.panelX(), s.panelY(), s.panelWidth(), s.panelHeight(), 0xB907050A, 0);
        fill(g, x - 1, y - 1, w + 2, h + 2, 0xFF7854A4, 13);
        fill(g, x, y, w, h, 0xFF19151F, 12); fill(g, x, y, w, 58, 0xFF241B2F, 12);
        text(g, "Quzr Client options", x + 20, y + 26, 15, 0xFFF3EEF8, false);
        text(g, "CLIENT  ·  APPEARANCE", x + 20, y + 45, 9, 0xFF9A91A5, false);
        text(g, "Interface mode", x + 22, y + 88, 12, 0xFFE9E4EF, false);
        text(g, "Choose how the unified module library appears.", x + 22, y + 108, 10, 0xFF8F889B, false);
        pill(g, x + 22, y + 132, 148, 34, QuzrClient.isWebMode() ? "APP MODE  ✓" : "APP MODE", QuzrClient.isWebMode() ? 0xFF50356A : 0xFF29232F, 0xFFF1E8FF);
        pill(g, x + 180, y + 132, 148, 34, QuzrClient.isWebMode() ? "GLASS MODE" : "GLASS MODE  ✓", QuzrClient.isWebMode() ? 0xFF29232F : 0xFF50356A, 0xFFF1E8FF);
        text(g, "ESC  back to module library", x + 22, y + h - 26, 9, 0xFF8D8598, false);
    }

    private static void pill(Graphics2D g, int x, int y, int w, int h, String label, int bg, int fg) {
        fill(g, x, y, w, h, bg, 8); centered(g, label, x + w / 2, y + (h - 8) / 2 + 8, 10, fg);
    }
    private static void text(Graphics2D g, String s, int x, int y, int size, int color, boolean center) {
        g.setFont(new Font("SansSerif", Font.PLAIN, size)); g.setColor(new Color(color, true));
        if (center) g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2, y); else g.drawString(s, x, y);
    }
    private static void centered(Graphics2D g, String s, int x, int y, int size, int color) { text(g, s, x, y, size, color, true); }
    private static void textRight(Graphics2D g, String s, int x, int y, int size, int color) {
        g.setFont(new Font("SansSerif", Font.PLAIN, size)); text(g, s, x - g.getFontMetrics().stringWidth(s), y, size, color, false);
    }
    private static void fill(Graphics2D g, int x, int y, int w, int h, int color, int radius) {
        g.setColor(new Color(color, true)); if (radius == 0) g.fillRect(x, y, w, h); else g.fillRoundRect(x, y, w, h, radius * 2, radius * 2);
    }
    private static void border(Graphics2D g, int x, int y, int w, int h, int color, int radius) {
        g.setColor(new Color(color, true)); g.setStroke(new BasicStroke(1)); g.drawRoundRect(x, y, w, h, radius * 2, radius * 2);
    }
}
