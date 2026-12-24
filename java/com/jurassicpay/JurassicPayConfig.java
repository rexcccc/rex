package com.jurassicpay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

public class JurassicPayConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("jurassicpay.json");
    private static JurassicPayConfig INSTANCE;

    public boolean chatColors = true;
    public boolean trackSells = true;
    public boolean trackBuys = true;
    public boolean popupEnabled = true;
    public boolean soundEffects = true;
    public boolean confirmPayEnabled = true;

    public String bigPopupThreshold = "5B";
    public double animationIntensity = 0.65; // 0.0 = 10M (weak), 1.0 = 1B+ (max)
    public String bigAnimPreset = "500M"; // 300M, 400M, 500M, 600M, 750M, 1B+
    public String confirmPayThreshold = "1B";
    public double taxPercent = 5.0;

    public boolean showProfitHud = true;
    public int profitHudX = 12;
    public int profitHudY = 12;

    public boolean showStreakHud = true;
    public int streakHudX = 12;
    public int streakHudY = 74;

    public boolean showTaxHud = true;
    public int taxHudX = 12;
    public int taxHudY = 114;

    public static JurassicPayConfig get() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }

    public BigDecimal getBigPopupThresholdValue() {
        BigDecimal v = Money.parseCompact(bigPopupThreshold);
        return v != null ? v : BigDecimal.valueOf(5_000_000_000L);
    }

    public BigDecimal getConfirmPayThresholdValue() {
        BigDecimal v = Money.parseCompact(confirmPayThreshold);
        return v != null ? v : BigDecimal.valueOf(1_000_000_000L);
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException ignored) {}
    }

    private static JurassicPayConfig load() {
        try {
            if (Files.exists(FILE)) {
                JurassicPayConfig cfg = GSON.fromJson(Files.readString(FILE), JurassicPayConfig.class);
                if (cfg != null) return cfg;
            }
        } catch (Exception ignored) {}
        JurassicPayConfig def = new JurassicPayConfig();
        def.save();
        return def;
    }
}
