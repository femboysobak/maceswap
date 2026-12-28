package dev.maceswap;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

class SettingsScreen extends Screen {
    private static final int WIDTH = 250;
    private static final int ROW = 28;
    private static final int KEY_SECTION = 22;
    private static final String[] NAMES = {
            "Авто-удар булавой", "Бить только в падении", "Сбивать щит топором", "Клик по хранилищу", "Свап копья (по клавише)",
            "Свап атрибутов (меч → булава)"};
    private static final String[] KEY_NAMES = {"Меню", "Режим", "Свап копья", "Зум"};

    private KeyMapping listening;

    SettingsScreen() {
        super(Component.literal("Zoom"));
    }

    private int contentHeight() {
        return 34 + ROW * NAMES.length + KEY_SECTION + ROW * KEY_NAMES.length;
    }

    private int left() { return (width - WIDTH) / 2; }
    private int top() { return (height - contentHeight()) / 2; }
    private int keysHeaderY() { return top() + 30 + ROW * NAMES.length + 4; }
    private int firstKeyRowY() { return keysHeaderY() + 14; }

    private boolean value(int i) {
        return switch (i) {
            case 0 -> Settings.mace;
            case 1 -> Settings.fallOnly;
            case 2 -> Settings.shield;
            case 3 -> Settings.vault;
            case 4 -> Settings.spear;
            default -> Settings.swap;
        };
    }

    private void flip(int i) {
        switch (i) {
            case 0 -> Settings.mace = !Settings.mace;
            case 1 -> Settings.fallOnly = !Settings.fallOnly;
            case 2 -> Settings.shield = !Settings.shield;
            case 3 -> Settings.vault = !Settings.vault;
            case 4 -> Settings.spear = !Settings.spear;
            default -> Settings.swap = !Settings.swap;
        }
        Settings.save();
    }

    private KeyMapping keyMapping(int i) {
        return switch (i) {
            case 0 -> MaceSwap.menuKey;
            case 1 -> MaceSwap.modeKey;
            case 2 -> MaceSwap.spearKey;
            default -> MaceSwap.zoomKey;
        };
    }

    private int rowAt(double x, double y) {
        if (x < left() + 6 || x >= left() + WIDTH - 6) return -1;
        int start = top() + 30;
        int i = (int) Math.floor((y - start) / ROW);
        return y >= start && i >= 0 && i < NAMES.length ? i : -1;
    }

    private int keyRowAt(double x, double y) {
        if (x < left() + 6 || x >= left() + WIDTH - 6) return -1;
        int start = firstKeyRowY();
        int i = (int) Math.floor((y - start) / ROW);
        return y >= start && i >= 0 && i < KEY_NAMES.length ? i : -1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        int x = left();
        int y = top();
        int h = contentHeight();
        g.fill(x - 1, y - 1, x + WIDTH + 1, y + h + 1, 0xFF8B5CF6);
        g.fill(x, y, x + WIDTH, y + h, 0xF0151520);
        g.fill(x, y, x + WIDTH, y + 24, 0xFF6D28D9);
        g.centeredText(font, "Zoom", width / 2, y + 8, 0xFFFFFFFF);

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

        // Клавиши: их не видно в ванильном меню управления
        g.text(font, "Клавиши (клик — изменить)", x + 14, keysHeaderY(), 0xFFA78BFA);
        int hoveredKey = keyRowAt(mouseX, mouseY);
        for (int i = 0; i < KEY_NAMES.length; i++) {
            int ry = firstKeyRowY() + i * ROW;
            KeyMapping km = keyMapping(i);
            boolean active = km != null && km == listening;
            g.fill(x + 6, ry, x + WIDTH - 6, ry + ROW - 4, i == hoveredKey ? 0xFF2E2E44 : 0xFF222232);
            g.text(font, KEY_NAMES[i], x + 14, ry + 8, 0xFFE5E7EB);
            String label = active ? "..." : (km == null ? "?" : km.getTranslatedKeyMessage().getString());
            int bw = Math.max(40, font.width(label) + 12);
            int bx = x + WIDTH - 12 - bw;
            g.fill(bx, ry + 4, bx + bw, ry + 20, active ? 0xFF6D28D9 : 0xFF151520);
            g.centeredText(font, label, bx + bw / 2, ry + 8, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (listening != null) {
            listening = null;
            return true;
        }
        int i = rowAt(event.x(), event.y());
        if (i >= 0) {
            flip(i);
            return true;
        }
        int k = keyRowAt(event.x(), event.y());
        if (k >= 0) {
            listening = keyMapping(k);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening != null) {
            if (event.key() == InputConstants.KEY_ESCAPE) {
                listening = null;
                return true;
            }
            listening.setKey(InputConstants.getKey(event));
            if (minecraft != null) minecraft.options.save();
            listening = null;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
