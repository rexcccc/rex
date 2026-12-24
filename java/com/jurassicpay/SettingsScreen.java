package com.jurassicpay;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.math.BigDecimal;
import java.util.List;

/**
 * Multi-tab JurassicPay dashboard matching a streamer-utility layout:
 * Main (daily chart with pixel T-Rex tracker + live player skin panel),
 * Safety, Tracking, On Screen, Alerts, Logs, and Hotkeys.
 */
public class SettingsScreen extends Screen {
    public enum Tab {
        MAIN("Main"),
        SAFETY("Safety"),
        ANIMATIONS("Animations"),
        ALERTS("Alerts"),
        LOGS("Logs"),
        HOTKEYS("Hotkeys");

        public final String label;
        Tab(String label) { this.label = label; }
    }

    private final Screen parent;
    private Tab activeTab = Tab.MAIN;

    public SettingsScreen(Screen parent) {
        super(Component.literal("JurassicPay"));
        this.parent = parent;
    }

    private static String yn(boolean b) { return b ? "ON" : "OFF"; }

    @Override
    protected void init() {
        clearWidgets();
        JurassicPayConfig cfg = JurassicPayConfig.get();
        ProfitTracker pt = ProfitTracker.get();

        // Horizontal tab bar across top
        Tab[] tabs = Tab.values();
        int tabW = 58;
        int gap = 4;
        int totalTabW = tabs.length * tabW + (tabs.length - 1) * gap;
        int startX = (width - totalTabW) / 2;
        int tabY = 26;
        for (int i = 0; i < tabs.length; i++) {
            Tab t = tabs[i];
            Button btn = Button.builder(Component.literal(t.label), b -> {
                this.activeTab = t;
                rebuildWidgets();
            }).bounds(startX + i * (tabW + gap), tabY, tabW, 18).build();
            addRenderableWidget(btn);
        }

        int pad = 16;
        int mainW = width - pad * 3 - 110;
        int contentY = 54;

        switch (activeTab) {
            case MAIN -> {
                int bw = (mainW - 8) / 2;
                int by = height - 30;
                addRenderableWidget(Button.builder(
                        Component.literal(pt.tracking ? "PAUSE SESSION" : "START SESSION"),
                        b -> {
                            pt.toggleTracking();
                            b.setMessage(Component.literal(pt.tracking ? "PAUSE SESSION" : "START SESSION"));
                        }
                ).bounds(pad, by, bw, 20).build());

                addRenderableWidget(Button.builder(Component.literal("RESET TODAY"), b -> {
                    pt.resetDay();
                    BalanceHistory.get().points.clear();
                    BalanceHistory.get().save();
                    Notices.push("Park profit reset to $0", Theme.AMBER_GOLD);
                }).bounds(pad + bw + 8, by, bw, 20).build());

                // Right-panel top action button
                addRenderableWidget(Button.builder(Component.literal("HUD Editor"), b -> {
                    minecraft.setScreen(new HudEditorScreen(this));
                }).bounds(width - pad - 110, contentY, 110, 18).build());
            }
            case SAFETY -> {
                int y = contentY + 24;
                addRenderableWidget(Button.builder(Component.literal("High-Voltage /pay Confirm: " + yn(cfg.confirmPayEnabled)), b -> {
                    cfg.confirmPayEnabled = !cfg.confirmPayEnabled;
                    b.setMessage(Component.literal("High-Voltage /pay Confirm: " + yn(cfg.confirmPayEnabled)));
                    cfg.save();
                }).bounds(pad, y, 220, 20).build());
            }
            case ANIMATIONS -> {
                int y = contentY + 24;
                addRenderableWidget(Button.builder(Component.literal("Park Profit HUD: " + yn(cfg.showProfitHud)), b -> {
                    cfg.showProfitHud = !cfg.showProfitHud;
                    b.setMessage(Component.literal("Park Profit HUD: " + yn(cfg.showProfitHud)));
                    cfg.save();
                }).bounds(pad, y, 200, 20).build()); y += 24;
                addRenderableWidget(Button.builder(Component.literal("Hunt Streak HUD: " + yn(cfg.showStreakHud)), b -> {
                    cfg.showStreakHud = !cfg.showStreakHud;
                    b.setMessage(Component.literal("Hunt Streak HUD: " + yn(cfg.showStreakHud)));
                    cfg.save();
                }).bounds(pad, y, 200, 20).build()); y += 24;
                addRenderableWidget(Button.builder(Component.literal("Fence Tax HUD: " + yn(cfg.showTaxHud)), b -> {
                    cfg.showTaxHud = !cfg.showTaxHud;
                    b.setMessage(Component.literal("Fence Tax HUD: " + yn(cfg.showTaxHud)));
                    cfg.save();
                }).bounds(pad, y, 200, 20).build()); y += 28;
                addRenderableWidget(Button.builder(Component.literal("Open HUD Drag Editor"), b -> {
                    minecraft.setScreen(new HudEditorScreen(this));
                }).bounds(pad, y, 200, 20).build());
            }
            case ALERTS -> {
                int y = contentY + 24;
                addRenderableWidget(Button.builder(Component.literal("Apex Popups (5B+): " + yn(cfg.popupEnabled)), b -> {
                    cfg.popupEnabled = !cfg.popupEnabled;
                    b.setMessage(Component.literal("Apex Popups (5B+): " + yn(cfg.popupEnabled)));
                    cfg.save();
                }).bounds(pad, y, 200, 20).build()); y += 24;
                addRenderableWidget(Button.builder(Component.literal("Sound Effects: " + yn(cfg.soundEffects)), b -> {
                    cfg.soundEffects = !cfg.soundEffects;
                    b.setMessage(Component.literal("Sound Effects: " + yn(cfg.soundEffects)));
                    cfg.save();
                }).bounds(pad, y, 200, 20).build()); y += 28;
                addRenderableWidget(Button.builder(Component.literal("Test Apex Payout Popup"), b -> {
                    PaymentPopup.trigger(true, "RexHost", Money.parseCompact("5B"));
                    minecraft.setScreen(null);
                }).bounds(pad, y, 200, 20).build());
            }
            default -> {}
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        // Obsidian park dashboard backdrop
        g.fill(0, 0, width, height, 0xE8100E0C);
        g.fill(0, 0, width, 22, 0xFF1A1612);
        g.fill(0, 21, width, 22, Theme.AMBER_GOLD);
        g.blit(ResourceLocation.fromNamespaceAndPath(JurassicPayClient.MOD_ID, "icon.png"), 10, 3, 0, 0, 16, 16, 16, 16);
        g.drawString(font, "Jurassic Reborn", 30, 7, Theme.AMBER_GOLD, false);
        String credit = "Created by indominrex";
        g.pose().pushPose();
        float sc = 0.75f;
        g.pose().translate(width - 12 - font.width(credit) * sc, 9, 0);
        g.pose().scale(sc, sc, 1f);
        g.drawString(font, credit, 0, 0, Theme.MUTED_STONE, false);
        g.pose().popPose();

        int pad = 16;
        int sideW = 110;
        int mainW = width - pad * 3 - sideW;
        int contentY = 54;

        switch (activeTab) {
            case MAIN -> renderMainTab(g, pad, contentY, mainW, sideW, mouseX, mouseY);
            case SAFETY -> {
                g.drawString(font, "SAFETY / HIGH-VOLTAGE TRANSFER", pad, contentY, Theme.AMBER_GOLD, false);
                g.drawString(font, "Confirm Threshold: " + JurassicPayConfig.get().confirmPayThreshold + " (edit in config/jurassicpay.json)", pad, contentY + 52, Theme.MUTED_STONE, false);
            }
            case ANIMATIONS -> g.drawString(font, "ANIMATIONS & HUD", pad, contentY, Theme.AMBER_GOLD, false);
            case ALERTS -> {
                g.drawString(font, "APEX PAYOUT ALERTS", pad, contentY, Theme.AMBER_GOLD, false);
                g.drawString(font, "Popup Threshold: " + JurassicPayConfig.get().bigPopupThreshold + " (edit in config/jurassicpay.json)", pad, contentY + 104, Theme.MUTED_STONE, false);
            }
            case LOGS -> renderLogsTab(g, pad, contentY, mainW + sideW + pad);
            case HOTKEYS -> renderHotkeysTab(g, pad, contentY);
        }

        renderMosasaurusOcean(g);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderMainTab(GuiGraphics g, int x, int y, int mainW, int sideW, int mouseX, int mouseY) {
        ProfitTracker pt = ProfitTracker.get();
        BalanceHistory bh = BalanceHistory.get();

        // Header
        g.drawString(font, "MAIN MENU", x, y, Theme.CREAM_TEXT, false);

        // Today summary bar
        int sumY = y + 12;
        int sumH = 38;
        g.fill(x, sumY, x + mainW, sumY + sumH, Theme.PANEL_DARK);
        g.fill(x, sumY, x + mainW, sumY + 1, Theme.BORDER_DARK);
        g.fill(x, sumY + sumH - 1, x + mainW, sumY + sumH, Theme.BORDER_DARK);
        g.fill(x, sumY, x + 3, sumY + sumH, Theme.AMBER_GOLD);

        g.drawString(font, "TODAY", x + 10, sumY + 5, Theme.MUTED_STONE, false);
        BigDecimal net = pt.getNetProfit();
        int netCol = net.signum() > 0 ? Theme.JUNGLE_GREEN : (net.signum() < 0 ? Theme.INGEN_RED : Theme.CREAM_TEXT);
        g.drawString(font, Money.formatSigned(net), x + 10, sumY + 15, netCol, true);
        g.drawString(font, pt.tracking ? "TRACKING" : "PAUSED", x + 10, sumY + 26, pt.tracking ? Theme.JUNGLE_GREEN : Theme.AMBER_GOLD, false);

        // Chart card
        int chartLabelY = sumY + sumH + 8;
        g.drawString(font, "TODAY BALANCE", x, chartLabelY, Theme.CREAM_TEXT, false);
        String graphTag = "Daily graph";
        g.drawString(font, graphTag, x + mainW - font.width(graphTag), chartLabelY, Theme.MUTED_STONE, false);

        int chartX = x;
        int chartY = chartLabelY + 12;
        int chartW = mainW - 44;
        int chartH = Math.max(80, height - chartY - 68);

        g.fill(chartX, chartY, chartX + chartW, chartY + chartH, 0xFF0E0C0A);
        g.fill(chartX, chartY, chartX + chartW, chartY + 1, Theme.BORDER_DARK);
        g.fill(chartX, chartY + chartH - 1, chartX + chartW, chartY + chartH, Theme.BORDER_DARK);

        // Vertical time gridlines
        String[] times = {"00:00", "06:00", "12:00", "18:00", "24:00"};
        for (int i = 0; i < times.length; i++) {
            int gx = chartX + Math.round((chartW - 1) * (i / 4f));
            g.fill(gx, chartY, gx + 1, chartY + chartH, 0x443A3129);
            int tx = i == 4 ? gx - font.width(times[i]) : (i == 0 ? gx : gx - font.width(times[i]) / 2);
            g.drawString(font, times[i], tx, chartY + chartH + 3, Theme.MUTED_STONE, false);
        }

        // Compute Y range from history points
        List<BalanceHistory.Point> pts = bh.points;
        double minV = 0, maxV = 1;
        for (BalanceHistory.Point p : pts) {
            minV = Math.min(minV, p.value());
            maxV = Math.max(maxV, p.value());
        }
        double curV = net.doubleValue();
        minV = Math.min(minV, curV);
        maxV = Math.max(maxV, curV);
        if (Math.abs(maxV - minV) < 1.0) {
            minV -= 1000;
            maxV += 1000;
        }
        double padV = (maxV - minV) * 0.12;
        minV -= padV;
        maxV += padV;

        // Zero baseline in amber
        int zeroY = chartY + chartH - (int) Math.round(((0 - minV) / (maxV - minV)) * (chartH - 12)) - 6;
        if (zeroY >= chartY && zeroY <= chartY + chartH) {
            g.fill(chartX, zeroY, chartX + chartW, zeroY + 1, Theme.withAlpha(Theme.AMBER_GOLD, 0.35f));
        }

        // Y-axis labels
        g.drawString(font, Money.format(BigDecimal.valueOf(maxV)), chartX + chartW + 4, chartY + 2, Theme.MUTED_STONE, false);
        g.drawString(font, Money.format(BigDecimal.valueOf((maxV + minV) / 2)), chartX + chartW + 4, chartY + chartH / 2 - 4, Theme.MUTED_STONE, false);
        g.drawString(font, Money.format(BigDecimal.valueOf(minV)), chartX + chartW + 4, chartY + chartH - 10, Theme.MUTED_STONE, false);

        // Plot line segments & find current head position
        int lastPx = chartX + 4;
        int lastPy = zeroY;
        if (!pts.isEmpty()) {
            for (int i = 0; i < pts.size(); i++) {
                BalanceHistory.Point p = pts.get(i);
                int px = chartX + (int) Math.round((p.minuteOfDay() / 1440.0) * (chartW - 8)) + 4;
                int py = chartY + chartH - (int) Math.round(((p.value() - minV) / (maxV - minV)) * (chartH - 12)) - 6;
                if (i > 0) {
                    drawLine(g, lastPx, lastPy, px, py, Theme.AMBER_SOFT);
                }
                lastPx = px;
                lastPy = py;
            }
        }

        // Current balance highlighted pill on Y-axis
        int pillY = Math.max(chartY, Math.min(chartY + chartH - 11, lastPy - 5));
        g.fill(chartX + chartW + 2, pillY, chartX + mainW, pillY + 11, Theme.AMBER_GOLD);
        g.drawString(font, Money.formatSigned(net), chartX + chartW + 4, pillY + 2, Theme.OBSIDIAN_SOLID, false);

        // Draw pixel-art Dinosaur tracker right on the live head of the chart line!
        drawDinoTracker(g, lastPx, lastPy - 12, net.signum() >= 0);

        // Bottom 4-stat row
        int statsY = chartY + chartH + 15;
        int colW = mainW / 4;
        drawStat(g, x, statsY, "TOTAL NET", Money.formatSigned(net), netCol);
        drawStat(g, x + colW, statsY, "BEST DAY", Money.formatSigned(bh.getBestDay()), Theme.JUNGLE_GREEN);
        drawStat(g, x + colW * 2, statsY, "WORST DAY", Money.formatSigned(bh.getWorstDay()), Theme.INGEN_RED);
        drawStat(g, x + colW * 3, statsY, "AVG / DAY", Money.formatSigned(bh.getAverageDay()), Theme.AMBER_GOLD);

        // Right-side live Player Skin card
        int rx = width - x - sideW;
        int ry = y + 24;
        int rh = height - ry - 30;
        g.fill(rx, ry, rx + sideW, ry + rh, Theme.PANEL_DARK);
        g.fill(rx, ry, rx + sideW, ry + 1, Theme.BORDER_DARK);
        g.fill(rx, ry + rh - 1, rx + sideW, ry + rh, Theme.BORDER_DARK);
        g.fill(rx, ry, rx + 2, ry + rh, Theme.AMBER_GOLD);

        if (minecraft != null && minecraft.player != null) {
            int cx = rx + sideW / 2;
            int cy = ry + rh / 2 + 24;
            int scale = Math.min(48, Math.max(28, rh / 3));
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    g, rx + 4, ry + 4, rx + sideW - 4, ry + rh - 20,
                    scale, 0.0625f, mouseX, mouseY, minecraft.player
            );
            String name = minecraft.player.getName().getString();
            g.drawCenteredString(font, name, cx, ry + rh - 14, Theme.CREAM_TEXT);
        }
    }

    private void renderLogsTab(GuiGraphics g, int x, int y, int w) {
        g.drawString(font, "RECENT PARK LOGS", x, y, Theme.AMBER_GOLD, false);
        List<BalanceHistory.LogEntry> logs = BalanceHistory.get().logs;
        int ly = y + 18;
        if (logs.isEmpty()) {
            g.drawString(font, "No payments or market events logged yet.", x, ly, Theme.MUTED_STONE, false);
            return;
        }
        for (BalanceHistory.LogEntry e : logs) {
            if (ly > height - 24) break;
            g.fill(x, ly - 2, x + w, ly + 11, Theme.PANEL_DARK);
            g.fill(x, ly - 2, x + 2, ly + 11, e.incoming() ? Theme.JUNGLE_GREEN : Theme.INGEN_RED);
            g.drawString(font, e.time() + "  " + e.text(), x + 8, ly, Theme.CREAM_TEXT, false);
            ly += 15;
        }
    }

    private void renderHotkeysTab(GuiGraphics g, int x, int y) {
        g.drawString(font, "DEFAULT HOTKEYS", x, y, Theme.AMBER_GOLD, false);
        String[] rows = {
            "J  -  Open JurassicPay Dashboard",
            "H  -  Open HUD Drag Editor",
            "P  -  Start / Pause Profit Tracking",
            "R  -  Reset Today's Profit",
            "Up Arrow  -  Hunt Streak +1",
            "Down Arrow  -  Reset Hunt Streak",
        };
        int ry = y + 20;
        for (String r : rows) {
            g.drawString(font, r, x, ry, Theme.CREAM_TEXT, false);
            ry += 15;
        }
        g.drawString(font, "Change any key under Options -> Controls -> Key Binds -> JurassicPay.", x, ry + 10, Theme.MUTED_STONE, false);
    }

    private void drawStat(GuiGraphics g, int x, int y, String label, String value, int col) {
        g.drawString(font, label, x, y, Theme.MUTED_STONE, false);
        g.drawString(font, value, x, y + 10, col, false);
    }

    /**
     * Dynamic pixel-art dinosaur tracker on the chart head:
     * T-Rex when you're up money (>= $0), Triceratops when you're down (< $0).
     */
    private void drawDinoTracker(GuiGraphics g, int x, int y, boolean up) {
        if (up) {
            drawTRex(g, x, y);
        } else {
            drawTriceratops(g, x, y);
        }
    }

    private void drawTRex(GuiGraphics g, int x, int y) {
        int green = Theme.JUNGLE_GREEN;
        int dark = 0xFF1F7A47;
        int eye = Theme.OBSIDIAN_SOLID;
        int amber = Theme.AMBER_GOLD;
        // Head
        g.fill(x + 2, y, x + 10, y + 5, green);
        g.fill(x + 6, y + 1, x + 8, y + 2, eye);
        g.fill(x + 8, y + 4, x + 11, y + 5, dark);
        // Body & neck
        g.fill(x + 1, y + 5, x + 7, y + 10, green);
        // Tiny arm
        g.fill(x + 7, y + 6, x + 9, y + 7, amber);
        // Tail
        g.fill(x - 3, y + 7, x + 1, y + 9, dark);
        g.fill(x - 5, y + 6, x - 3, y + 8, dark);
        // Legs
        g.fill(x + 1, y + 10, x + 3, y + 12, dark);
        g.fill(x + 5, y + 10, x + 7, y + 12, dark);
    }

    private void drawTriceratops(GuiGraphics g, int x, int y) {
        int red = Theme.INGEN_RED;
        int dark = Theme.INGEN_RED_DARK;
        int horn = Theme.CREAM_TEXT;
        int eye = Theme.OBSIDIAN_SOLID;
        // Shield frill
        g.fill(x + 2, y + 1, x + 6, y + 7, dark);
        g.fill(x + 3, y, x + 5, y + 2, Theme.AMBER_GOLD);
        // Head & snout
        g.fill(x + 6, y + 3, x + 11, y + 8, red);
        g.fill(x + 7, y + 4, x + 8, y + 5, eye);
        // Three horns
        g.fill(x + 6, y + 1, x + 9, y + 2, horn);
        g.fill(x + 9, y + 2, x + 12, y + 3, horn);
        g.fill(x + 11, y + 5, x + 13, y + 6, horn);
        // Chunky body & tail
        g.fill(x - 4, y + 4, x + 3, y + 9, red);
        g.fill(x - 7, y + 6, x - 4, y + 8, dark);
        // Four sturdy legs
        g.fill(x - 3, y + 9, x - 1, y + 12, dark);
        g.fill(x + 1, y + 9, x + 3, y + 12, dark);
    }

    private void drawLine(GuiGraphics g, int x0, int y0, int x1, int y1, int col) {
        int steps = Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)));
        for (int i = 0; i <= steps; i++) {
            int px = x0 + Math.round((x1 - x0) * (i / (float) steps));
            int py = y0 + Math.round((y1 - y0) * (i / (float) steps));
            g.fill(px, py, px + 2, py + 2, col);
        }
    }

    /**
     * Animated two-layer ocean wave strip along the bottom edge with a swimming pixel-art Mosasaurus.
     */
    private void renderMosasaurusOcean(GuiGraphics g) {
        double time = System.currentTimeMillis() / 1000.0;
        int baseH = 22;

        // Back darker wave layer
        for (int x = 0; x < width; x += 2) {
            int wave = (int) Math.round(Math.sin((x * 0.035) + time * 1.4) * 3.0);
            int top = height - baseH - 4 + wave;
            g.fill(x, top, x + 2, height, 0x8814414D);
        }

        // Front brighter teal wave layer
        for (int x = 0; x < width; x += 2) {
            int wave = (int) Math.round(Math.sin((x * 0.045) - time * 1.9 + 1.2) * 3.0);
            int top = height - baseH + 2 + wave;
            g.fill(x, top, x + 2, height, 0xCC246B7A);
        }

        // Swimming Mosasaurus moving back and forth
        double span = Math.max(80, width - 80);
        double cycle = (time * 0.08) % 2.0;
        boolean facingRight = cycle < 1.0;
        double progress = facingRight ? cycle : (2.0 - cycle);
        int mx = 24 + (int) Math.round(progress * span);
        int my = height - baseH - 2 + (int) Math.round(Math.sin(time * 2.6) * 2.0);
        drawMosasaurus(g, mx, my, facingRight, time);
    }

    private void drawMosasaurus(GuiGraphics g, int x, int y, boolean right, double time) {
        int body = 0xFF3E6B7A;
        int dark = 0xFF23404B;
        int belly = 0xFFC7C9B4;
        int eye = 0xFFF5C224;
        int finWag = (int) Math.round(Math.sin(time * 8.0) * 1.5);
        int dir = right ? 1 : -1;

        // Body segments
        g.fill(x - 10, y + 3, x + 10, y + 9, body);
        g.fill(x - 8, y + 8, x + 8, y + 10, belly);
        // Snout / head
        int hx = right ? x + 10 : x - 20;
        g.fill(hx, y + 2, hx + 10, y + 8, body);
        g.fill(hx + (right ? 1 : 0), y + 7, hx + 9, y + 9, belly);
        // Glowing eye
        g.fill(right ? hx + 6 : hx + 2, y + 3, right ? hx + 8 : hx + 4, y + 5, eye);
        // Dorsal ridge
        g.fill(x - 6, y + 1, x + 6, y + 3, dark);
        // Flippers
        g.fill(x + 2 * dir - 2, y + 8, x + 2 * dir + 2, y + 12, dark);
        g.fill(x - 6 * dir - 2, y + 8, x - 6 * dir + 2, y + 11, dark);
        // Tail & caudal fin
        int tx = right ? x - 18 : x + 10;
        g.fill(tx, y + 4, tx + 8, y + 7, body);
        int fx = right ? tx - 6 : tx + 8;
        g.fill(fx, y + 1 + finWag, fx + 6, y + 8 + finWag, dark);
    }
}
