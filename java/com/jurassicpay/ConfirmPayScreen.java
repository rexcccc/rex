package com.jurassicpay;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.math.BigDecimal;

/**
 * High-voltage confirmation modal before sending large /pay commands.
 */
public class ConfirmPayScreen extends Screen {
    private final Screen parent;
    private final String recipient;
    private final BigDecimal amount;
    private final String rawCommand;

    public ConfirmPayScreen(Screen parent, String recipient, BigDecimal amount, String rawCommand) {
        super(Component.literal("High-Voltage Transfer"));
        this.parent = parent;
        this.recipient = recipient;
        this.amount = amount;
        this.rawCommand = rawCommand.startsWith("/") ? rawCommand.substring(1) : rawCommand;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;
        addRenderableWidget(Button.builder(Component.literal("Confirm /pay"), b -> {
            Minecraft mc = Minecraft.getInstance();
            JurassicPayClient.allowNextPay = true;
            if (mc.getConnection() != null) {
                mc.getConnection().sendCommand(rawCommand);
            }
            mc.setScreen(parent);
        }).bounds(cx - 104, cy + 26, 98, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Abort"), b -> {
            Minecraft.getInstance().setScreen(parent);
        }).bounds(cx + 6, cy + 26, 98, 20).build());
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x99000000);
        int w = 240, h = 112;
        int x = (width - w) / 2, y = (height - h) / 2;
        g.fill(x, y, x + w, y + h, Theme.PANEL_DARK);
        g.fill(x, y, x + w, y + 3, Theme.INGEN_RED);
        g.fill(x, y + h - 3, x + w, y + h, Theme.AMBER_GOLD);

        g.drawCenteredString(font, "HIGH-VOLTAGE TRANSFER", width / 2, y + 12, Theme.INGEN_RED);
        g.drawCenteredString(font, "Send " + Money.format(amount) + " to " + recipient + "?", width / 2, y + 30, Theme.CREAM_TEXT);
        g.drawCenteredString(font, "/" + rawCommand, width / 2, y + 46, Theme.MUTED_STONE);

        super.render(g, mouseX, mouseY, partialTick);
    }
}
