package com.jurassicpay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.math.BigDecimal;
import java.util.List;

/**
 * Renders the draggable Jurassic Park themed HUD cards and toast notices.
 */
public final class JurassicHud {
    public static final int PROFIT_W = 148, PROFIT_H = 54;
    public static final int STREAK_W = 148, STREAK_H = 34;
    public static final int TAX_W    = 148, TAX_H    = 34;

    private JurassicHud() {}

    public static void renderAll(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        JurassicPayConfig cfg = JurassicPayConfig.get();
        ProfitTracker pt = ProfitTracker.get();

        if (cfg.showProfitHud) {
            drawProfitCard(g, mc, cfg.profitHudX, cfg.profitHudY, pt);
        }
        if (cfg.showStreakHud) {
            drawStreakCard(g, mc, cfg.streakHudX, cfg.streakHudY, pt);
        }
        if (cfg.showTaxHud) {
            drawTaxCard(g, mc, cfg.taxHudX, cfg.taxHudY, pt, cfg.taxPercent);
        }

        // Toast notifications (bottom-right)
        List<Notices.NoteView> notes = Notices.active();
        if (!notes.isEmpty()) {
            int sw = mc.getWindow().getGuiScaledWidth();
            int sh = mc.getWindow().getGuiScaledHeight();
            int ny = sh - 28;
            for (Notices.NoteView n : notes) {
                int tw = mc.font.width(n.text()) + 16;
                int nx = sw - tw - 10;
                g.fill(nx, ny, nx + tw, ny + 18, Theme.withAlpha(0x14110F, n.alpha() * 0.88f));
                g.fill(nx, ny, nx + 3, ny + 18, Theme.withAlpha(n.accentColor(), n.alpha()));
                g.drawString(mc.font, n.text(), nx + 8, ny + 5, Theme.withAlpha(Theme.CREAM_TEXT, n.alpha()), false);
                ny -= 22;
            }
        }
    }

    public static void drawProfitCard(GuiGraphics g, Minecraft mc, int x, int y, ProfitTracker pt) {
        drawCardFrame(g, x, y, PROFIT_W, PROFIT_H, Theme.AMBER_GOLD);
        String status = pt.tracking ? "PARK PROFIT" : "PROFIT (PAUSED)";
        g.drawString(mc.font, status, x + 8, y + 6, pt.tracking ? Theme.AMBER_GOLD : Theme.MUTED_STONE, false);

        BigDecimal net = pt.getNetProfit();
        int netCol = net.signum() > 0 ? Theme.JUNGLE_GREEN : (net.signum() < 0 ? Theme.INGEN_RED : Theme.CREAM_TEXT);
        g.drawString(mc.font, Money.formatSigned(net), x + 8, y + 18, netCol, true);

        String sub = "In " + Money.format(pt.getReceived()) + " | Out " + Money.format(pt.getSent());
        g.drawString(mc.font, sub, x + 8, y + 32, Theme.MUTED_STONE, false);
        String mkt = "Sell " + Money.format(pt.getSellTotal()) + " | Buy " + Money.format(pt.getBuyTotal());
        g.drawString(mc.font, mkt, x + 8, y + 42, Theme.MUTED_STONE, false);
    }

    public static void drawStreakCard(GuiGraphics g, Minecraft mc, int x, int y, ProfitTracker pt) {
        drawCardFrame(g, x, y, STREAK_W, STREAK_H, Theme.JUNGLE_GREEN);
        g.drawString(mc.font, "HUNT STREAK", x + 8, y + 6, Theme.JUNGLE_GREEN, false);
        g.drawString(mc.font, "Current: " + pt.streak + "   Best: " + pt.bestStreak, x + 8, y + 19, Theme.CREAM_TEXT, false);
    }

    public static void drawTaxCard(GuiGraphics g, Minecraft mc, int x, int y, ProfitTracker pt, double pct) {
        drawCardFrame(g, x, y, TAX_W, TAX_H, Theme.INGEN_RED);
        g.drawString(mc.font, "FENCE TAX (" + String.format("%.1f", pct) + "%)", x + 8, y + 6, Theme.INGEN_RED, false);
        g.drawString(mc.font, Money.format(pt.getTaxTotal()), x + 8, y + 19, Theme.CREAM_TEXT, false);
    }

    private static void drawCardFrame(GuiGraphics g, int x, int y, int w, int h, int accent) {
        g.fill(x, y, x + w, y + h, Theme.OBSIDIAN_BG);
        g.fill(x, y, x + 3, y + h, accent);
        g.fill(x, y, x + w, y + 1, Theme.BORDER_DARK);
        g.fill(x, y + h - 1, x + w, y + h, Theme.BORDER_DARK);
        g.fill(x + w - 1, y, x + w, y + h, Theme.BORDER_DARK);
    }
}
