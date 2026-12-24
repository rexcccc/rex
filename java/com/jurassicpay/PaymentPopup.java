package com.jurassicpay;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Animated Jurassic Park style payout alert banner with ember particles.
 */
public final class PaymentPopup {
    private static final long SHOW_MS = 3800L;
    private static final Random RNG = new Random();
    private static Alert activeAlert;
    private static final List<Particle> PARTICLES = new ArrayList<>();

    private record Alert(String headline, String subline, String amountText, int accent, long startMs, boolean meteorShower) {}
    private static class Particle {
        float x, y, vx, vy, life, maxLife;
        int color;
    }

    private PaymentPopup() {}

    public static void trigger(boolean incoming, String player, BigDecimal amount) {
        if (!JurassicPayConfig.get().popupEnabled) return;
        boolean meteor = amount.compareTo(BigDecimal.valueOf(500_000_000L)) >= 0;
        String headline = meteor ? "METEOR SHOWER PAYOUT!" : (incoming ? "APEX PAYOUT!" : "CONTAINMENT ALERT!");
        String subline = incoming ? ("From " + player + " • Amber Vault") : ("Sent to " + player + " • High Voltage");
        int accent = incoming ? Theme.AMBER_GOLD : Theme.INGEN_RED;
        activeAlert = new Alert(headline, subline, Money.formatSigned(incoming ? amount : amount.negate()), accent, System.currentTimeMillis(), meteor);

        Minecraft mc = Minecraft.getInstance();
        int cx = mc.getWindow().getGuiScaledWidth() / 2;
        int cy = 46;
        PARTICLES.clear();
        for (int i = 0; i < 28; i++) {
            Particle p = new Particle();
            p.x = cx + (RNG.nextFloat() - 0.5f) * 140f;
            p.y = cy + (RNG.nextFloat() - 0.5f) * 18f;
            p.vx = (RNG.nextFloat() - 0.5f) * 1.8f;
            p.vy = -0.5f - RNG.nextFloat() * 1.6f;
            p.maxLife = 45f + RNG.nextFloat() * 30f;
            p.life = p.maxLife;
            p.color = RNG.nextBoolean() ? accent : Theme.AMBER_SOFT;
            PARTICLES.add(p);
        }
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        if (activeAlert == null) return;
        long age = System.currentTimeMillis() - activeAlert.startMs();
        if (age > SHOW_MS) {
            activeAlert = null;
            PARTICLES.clear();
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        int sw = mc.getWindow().getGuiScaledWidth();
        float t = age / (float) SHOW_MS;
        float alpha = t < 0.12f ? (t / 0.12f) : (t > 0.80f ? (1f - t) / 0.20f : 1f);
        alpha = Math.max(0f, Math.min(1f, alpha));
        float slide = t < 0.12f ? (1f - (t / 0.12f)) * -20f : 0f;

        int w = 220;
        int h = 50;
        int x = (sw - w) / 2;
        int y = Math.round(18 + slide);


        if (activeAlert.meteorShower()) {
            int sh = mc.getWindow().getGuiScaledHeight();
            // Fiery horizon tint
            g.fill(0, sh - 36, sw, sh, Theme.withAlpha(0x3A140B, alpha * 0.55f));
            // Streaking diagonal meteors
            for (int i = 0; i < 6; i++) {
                float mx = ((i * 193f + age * 0.14f) % (sw + 100)) - 40f;
                float my = ((i * 47f + age * 0.11f) % (sh * 0.65f));
                for (int s = 0; s < 10; s++) {
                    int tx = Math.round(mx - s * 4);
                    int ty = Math.round(my - s * 3);
                    float ma = alpha * (1f - s / 10f) * 0.9f;
                    g.fill(tx, ty, tx + 3, ty + 3, Theme.withAlpha(s < 2 ? 0xFFF5B8 : (s < 5 ? Theme.AMBER_GOLD : Theme.INGEN_RED), ma));
                }
            }
            // Silhouette dinosaurs along bottom edge
            int gy = sh - 18;
            int sil = Theme.withAlpha(0x0A0708, alpha * 0.92f);
            // Brachiosaurus (left)
            g.fill(32, gy - 12, 46, gy - 2, sil);
            g.fill(44, gy - 26, 48, gy - 10, sil);
            g.fill(44, gy - 28, 53, gy - 24, sil);
            g.fill(34, gy - 2, 37, gy + 8, sil);
            g.fill(42, gy - 2, 45, gy + 8, sil);
            // T-Rex (center-left)
            int tx = sw / 3;
            g.fill(tx, gy - 10, tx + 10, gy, sil);
            g.fill(tx + 4, gy - 17, tx + 15, gy - 10, sil);
            g.fill(tx - 8, gy - 6, tx, gy - 2, sil);
            g.fill(tx + 1, gy, tx + 4, gy + 8, sil);
            g.fill(tx + 6, gy, tx + 9, gy + 8, sil);
            // Triceratops (right)
            int cx2 = (sw * 2) / 3;
            g.fill(cx2, gy - 8, cx2 + 14, gy, sil);
            g.fill(cx2 + 12, gy - 12, cx2 + 18, gy - 2, sil);
            g.fill(cx2 + 18, gy - 10, cx2 + 25, gy - 3, sil);
            g.fill(cx2 + 2, gy, cx2 + 5, gy + 8, sil);
            g.fill(cx2 + 10, gy, cx2 + 13, gy + 8, sil);
        }

        // Background card
        g.fill(x, y, x + w, y + h, Theme.withAlpha(0x14110F, alpha * 0.90f));
        // Top & bottom Jurassic warning bars
        g.fill(x, y, x + w, y + 3, Theme.withAlpha(activeAlert.accent(), alpha));
        g.fill(x, y + h - 3, x + w, y + h, Theme.withAlpha(activeAlert.accent(), alpha));
        // Side hazard ticks
        g.fill(x, y, x + 2, y + h, Theme.withAlpha(Theme.AMBER_SOFT, alpha * 0.7f));
        g.fill(x + w - 2, y, x + w, y + h, Theme.withAlpha(Theme.AMBER_SOFT, alpha * 0.7f));

        // Text
        g.drawCenteredString(mc.font, activeAlert.headline(), sw / 2, y + 7, Theme.withAlpha(activeAlert.accent(), alpha));
        g.drawCenteredString(mc.font, activeAlert.amountText(), sw / 2, y + 20, Theme.withAlpha(Theme.CREAM_TEXT, alpha));
        g.drawCenteredString(mc.font, activeAlert.subline(), sw / 2, y + 34, Theme.withAlpha(Theme.MUTED_STONE, alpha));

        // Ember particles
        Iterator<Particle> it = PARTICLES.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            p.x += p.vx;
            p.y += p.vy;
            p.vy += 0.03f;
            p.life -= 1f;
            if (p.life <= 0) {
                it.remove();
            } else {
                float pa = (p.life / p.maxLife) * alpha;
                int px = Math.round(p.x);
                int py = Math.round(p.y);
                g.fill(px, py, px + 2, py + 2, Theme.withAlpha(p.color, pa));
            }
        }
    }
}
