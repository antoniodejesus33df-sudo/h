package com.omnimod.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

/** Sin menu: solo el destello de pantalla y un nombre pequeno mientras giras el dial. */
public final class OmnitrixOverlay {
    public static boolean SHOW_NAME = true;

    private OmnitrixOverlay() { }

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        OmnitrixState.frame();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        OmnitrixState.Alien a = OmnitrixState.selectedAlien();

        float f = OmnitrixState.flash();
        if (f > 0.01f) {
            int a1 = (int) (f * 190);
            ctx.fill(0, 0, w, h, (a1 << 24) | 0x3BFF18);
            int a2 = (int) (f * 255);
            int r = (int) (f * Math.max(w, h) * 0.45f) + 8;
            int cx = w / 2, cy = h / 2;
            ctx.fill(cx - r, cy - 1, cx + r, cy + 1, (a2 << 24) | 0xFFFFFF);
            ctx.fill(cx - 1, cy - r, cx + 1, cy + r, (a2 << 24) | 0xFFFFFF);
        }

        float p = OmnitrixState.pop.pos;
        if (SHOW_NAME && OmnitrixState.isSelecting() && p > 0.2f) {
            int alpha = (int) (Math.min(1f, p) * 255);
            ctx.drawCenteredTextWithShadow(mc.textRenderer, Text.literal(a.name()),
                    w / 2, h - 62, (alpha << 24) | a.rgb());
        }
    }
}
