package com.jurassicpay;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Drag-and-drop editor for repositioning JurassicPay HUD cards.
 */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private int dragging = -1; // 0=profit, 1=streak, 2=tax
    private int dragOffX, dragOffY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("JurassicPay HUD Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> {
            JurassicPayConfig.get().save();
            minecraft.setScreen(parent);
        }).bounds(width / 2 - 40, height - 30, 80, 20).build());
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        JurassicPayConfig cfg = JurassicPayConfig.get();
        if (hit(mx, my, cfg.profitHudX, cfg.profitHudY, JurassicHud.PROFIT_W, JurassicHud.PROFIT_H)) {
            dragging = 0; dragOffX = (int) mx - cfg.profitHudX; dragOffY = (int) my - cfg.profitHudY; return true;
        }
        if (hit(mx, my, cfg.streakHudX, cfg.streakHudY, JurassicHud.STREAK_W, JurassicHud.STREAK_H)) {
            dragging = 1; dragOffX = (int) mx - cfg.streakHudX; dragOffY = (int) my - cfg.streakHudY; return true;
        }
        if (hit(mx, my, cfg.taxHudX, cfg.taxHudY, JurassicHud.TAX_W, JurassicHud.TAX_H)) {
            dragging = 2; dragOffX = (int) mx - cfg.taxHudX; dragOffY = (int) my - cfg.taxHudY; return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == -1) return super.mouseDragged(mx, my, button, dx, dy);
        JurassicPayConfig cfg = JurassicPayConfig.get();
        int nx = Math.max(0, Math.min(width - 40, (int) mx - dragOffX));
        int ny = Math.max(0, Math.min(height - 20, (int) my - dragOffY));
        switch (dragging) {
            case 0 -> { cfg.profitHudX = nx; cfg.profitHudY = ny; }
            case 1 -> { cfg.streakHudX = nx; cfg.streakHudY = ny; }
            case 2 -> { cfg.taxHudX = nx; cfg.taxHudY = ny; }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = -1;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x55000000);
        g.drawCenteredString(font, "Drag any JurassicPay card to move it", width / 2, 12, Theme.AMBER_GOLD);
        JurassicPayConfig cfg = JurassicPayConfig.get();
        ProfitTracker pt = ProfitTracker.get();
        JurassicHud.drawProfitCard(g, minecraft, cfg.profitHudX, cfg.profitHudY, pt);
        JurassicHud.drawStreakCard(g, minecraft, cfg.streakHudX, cfg.streakHudY, pt);
        JurassicHud.drawTaxCard(g, minecraft, cfg.taxHudX, cfg.taxHudY, pt, cfg.taxPercent);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
}
