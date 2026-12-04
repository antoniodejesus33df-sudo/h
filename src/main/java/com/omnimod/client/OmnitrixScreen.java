package com.omnimod.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Capa transparente mientras el reloj 3D esta levantado: no dibuja menu.
 * Toca izquierda/derecha = girar el dial, centro = transformar. (Teclas: flechas, Enter, G / Shift derecho.)
 */
public class OmnitrixScreen extends Screen {
    public OmnitrixScreen() { super(Text.literal("Omnitrix")); }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public void renderBackground(DrawContext ctx, int mx, int my, float delta) { }

    @Override
    public void tick() {
        if (OmnitrixState.phase() == OmnitrixState.Phase.IDLE) close();
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        if (!OmnitrixState.isSelecting()) return;
        int col = 0xFF000000 | OmnitrixState.selectedAlien().rgb();
        int cy = height / 2;
        arrow(ctx, 14, cy, true, col);
        arrow(ctx, width - 14, cy, false, col);
        int bw = 110, bh = 20, bx = width / 2 - bw / 2, by = height - 100;
        ctx.fill(bx - 1, by - 1, bx + bw + 1, by + bh + 1, col);
        ctx.fill(bx, by, bx + bw, by + bh, 0xCC0B120D);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("TRANSFORMAR"), width / 2, by + 6, col);
    }

    private void arrow(DrawContext ctx, int x, int y, boolean left, int color) {
        for (int dy = -12; dy <= 12; dy++) {
            int len = 14 - Math.abs(dy) * 14 / 12;
            if (left) ctx.fill(x, y + dy, x + len, y + dy + 1, color);
            else ctx.fill(x - len, y + dy, x, y + dy + 1, color);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (!OmnitrixState.isSelecting()) return true;
        if (mx < width / 3.0) OmnitrixState.select(-1);
        else if (mx > width * 2 / 3.0) OmnitrixState.select(1);
        else OmnitrixState.confirm();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        if (v != 0) OmnitrixState.select(v > 0 ? -1 : 1);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 263) { OmnitrixState.select(-1); return true; }              // izquierda
        if (keyCode == 262) { OmnitrixState.select(1); return true; }               // derecha
        if (keyCode == 257 || keyCode == 335 || keyCode == 32) { OmnitrixState.confirm(); return true; }
        if (keyCode == 256 || OmniModClient.OPEN_KEY.matchesKey(keyCode, scanCode)
                || OmniModClient.watchKey.matchesKey(keyCode, scanCode)) {
            OmnitrixState.toggle();                                                  // bajar el reloj
            return true;
        }
        return false;
    }
}
