package dev.maceswap;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

class SettingsScreen extends Screen {
    private static final int WIDTH = 220;
    private static final int ROW = 28;
    private static final String[] NAMES = {
            "Авто-удар булавой", "Бить только в падении", "Сбивать щит топором", "Клик по хранилищу", "Свап копья (по клавише)"};

    SettingsScreen() {
        super(Component.literal("MaceSwap"));
    }

    private int left() { return (width - WIDTH) / 2; }
    private int top() { return (height - (34 + ROW * NAMES.length)) / 2; }

    private boolean value(int i) {
        return switch (i) {
            case 0 -> Settings.mace;
            case 1 -> Settings.fallOnly;
            case 2 -> Settings.shield;
            case 3 -> Settings.vault;
            default -> Settings.spear;
        };
    }

    private void flip(int i) {
        switch (i) {
            case 0 -> Settings.mace = !Settings.mace;
            case 1 -> Settings.fallOnly = !Settings.fallOnly;
            case 2 -> Settings.shield = !Settings.shield;
            case 3 -> Settings.vault = !Settings.vault;
            default -> Settings.spear = !Settings.spear;
        }
        Settings.save();
    }

    private int rowAt(double x, double y) {
        int i = (int) Math.floor((y - top() - 30) / ROW);
        return x >= left() + 6 && x < left() + WIDTH - 6 && i >= 0 && i < NAMES.length ? i : -1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = left();
        int y = top();
        g.fill(x - 1, y - 1, x + WIDTH + 1, y + 35 + ROW * NAMES.length, 0xFF8B5CF6);
        g.fill(x, y, x + WIDTH, y + 34 + ROW * NAMES.length, 0xF0151520);
        g.fill(x, y, x + WIDTH, y + 24, 0xFF6D28D9);
        g.centeredText(font, "MaceSwap", width / 2, y + 8, 0xFFFFFFFF);

        int hovered = rowAt(mouseX, mouseY);
        for (int i = 0; i < NAMES.length; i++) {
            int ry = y + 30 + i * ROW;
            g.fill(x + 6, ry, x + WIDTH - 6, ry + ROW - 4, i == hovered ? 0xFF2E2E44 : 0xFF222232);
            g.text(font, NAMES[i], x + 14, ry + 8, 0xFFE5E7EB);
            // переключатель
            boolean on = value(i);
            int sx = x + WIDTH - 44;
            g.fill(sx, ry + 6, sx + 30, ry + 18, on ? 0xFF22C55E : 0xFF4B5563);
            int knob = on ? sx + 20 : sx + 2;
            g.fill(knob, ry + 8, knob + 8, ry + 16, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int i = rowAt(event.x(), event.y());
        if (i >= 0) {
            flip(i);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
