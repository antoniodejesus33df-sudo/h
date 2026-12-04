package com.omnimod.client;

import com.omnimod.OmniMod;
import com.omnimod.JennyEntity;
import com.omnimod.TRexEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Omnitrix en primera persona: el brazo izquierdo sube con el reloj. Flechas = cambiar, centro = transformarse. */
public class OmnitrixScreen extends Screen {
    private static final Identifier WATCH = Identifier.of(OmniMod.MOD_ID, "textures/gui/omnitrix.png");
    private static final int OPEN_TICKS = 10, CLOSE_TICKS = 8;
    private int selected;

    private int ticks, closeTicks = -1, flash = -1;
    private final LivingEntity[] previews = new LivingEntity[OmnitrixState.ALIENS.size()];

    // zonas clicables (se recalculan en cada frame)
    private int ax, ay, bxL, bxR, rr;

    public OmnitrixScreen() { super(Text.literal("Omnitrix")); }

    @Override
    protected void init() {
        MinecraftClient c = MinecraftClient.getInstance();
        selected = OmnitrixState.index();
        previews[0] = c.player;
        previews[1] = new TRexEntity(OmniMod.TREX, c.world);
        previews[2] = new JennyEntity(OmniMod.JENNY, c.world);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext ctx, int mx, int my, float delta) { }

    @Override
    public void tick() {
        if (closeTicks < 0) ticks = Math.min(ticks + 1, OPEN_TICKS);
        else if (++closeTicks >= CLOSE_TICKS) { super.close(); return; }
        if (flash >= 0) {
            flash++;
            if (flash == 6 && closeTicks < 0) closeTicks = 0;
        }
    }

    @Override
    public void close() {
        if (closeTicks < 0) closeTicks = 0;
    }

    private void cycle(int dir) {
        selected = Math.floorMod(selected + dir, OmnitrixState.ALIENS.size());
        OmnitrixState.setIndex(selected);
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.2f));
    }

    private void confirm() {
        if (flash >= 0 || closeTicks >= 0) return;
        OmnitrixState.requestTransform(selected);
        flash = 0;
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(SoundEvents.BLOCK_BEACON_ACTIVATE, 1.4f));
    }

    private float progress(float delta) {
        float prog = closeTicks < 0 ? Math.min((ticks + delta) / OPEN_TICKS, 1f)
                : 1f - Math.min((closeTicks + delta) / CLOSE_TICKS, 1f);
        float inv = 1f - prog;
        return 1f - inv * inv * inv;
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        float p = progress(delta);
        int sz = (int) (Math.min(width, height) * 0.78f);
        float f = sz / 256f;
        int cx = width / 2 + (int) (-(1f - p) * width * 0.45f);
        int cy = (int) (height * 0.52f + (1f - p) * height * 0.95f);

        // ---- Brazo izquierdo (textura de tu skin), sube desde abajo ----
        Identifier skin = mc.player.getSkinTextures().texture();
        int aw = (int) (sz * 0.34f), ah = aw * 3;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(cx, cy, 0);
        ctx.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(180f + 28f - (1f - p) * 20f));
        // muñeca = fila 8 de 12 del brazo; la mano queda hacia arriba
        ctx.drawTexture(RenderLayer::getGuiTextured, skin, -aw / 2, -(int) (ah * 0.67f), 36f, 52f, aw, ah, 4, 12, 64, 64);
        ctx.getMatrices().pop();

        // ---- Reloj ----
        ctx.drawTexture(RenderLayer::getGuiTextured, WATCH, cx - sz / 2, cy - sz / 2, 0f, 0f, sz, sz, 256, 256, 256, 256);

        // Holograma en el dial
        int r = (int) (60 * f);
        disc(ctx, cx, cy, r, 0xCC0C5A1C);
        disc(ctx, cx, cy, (int) (r * 0.93f), 0x9900FF55);
        LivingEntity e = previews[selected];
        if (e == null) {
            hourglass(ctx, cx, cy, (int) (r * 0.55f), 0xFF000000 | OmnitrixState.ALIENS.get(selected).rgb());
        } else {
            float hgt = Math.max(e.getHeight(), 0.5f);
            int size = (int) (r * 1.55f / hgt);
            float fakeMouse = cx + (float) Math.sin((mc.player.age + delta) * 0.06f) * 70f;
            InventoryScreen.drawEntity(ctx, cx - r, cy - r, cx + r, cy + r, size, 0.0625f, fakeMouse, cy - r * 0.3f, e);
        }

        // Flechas sobre los puntitos verdes
        int off = (int) (100 * f);
        int aSize = (int) (0.17f * sz);
        ax = cx; ay = cy; rr = r; bxL = cx - off; bxR = cx + off;
        boolean hl = isOver(mx, my, bxL, cy, aSize), hr = isOver(mx, my, bxR, cy, aSize);
        arrow(ctx, bxL, cy, aSize, true, hl ? 0xFFE8FFE8 : 0xFF3CFF6A);
        arrow(ctx, bxR, cy, aSize, false, hr ? 0xFFE8FFE8 : 0xFF3CFF6A);

        // Nombre
        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal(OmnitrixState.ALIENS.get(selected).name()), cx, cy + sz / 2 + 4, 0xFF7CFF7C);

        // Flash de transformación
        if (flash >= 0) {
            float a = flash < 3 ? flash / 3f : 1f - (flash - 3) / 9f;
            int alpha = (int) (MathHelper.clamp(a, 0f, 1f) * 200);
            ctx.fill(0, 0, width, height, (alpha << 24) | 0xB8FFB8);
        }
    }

    private boolean isOver(int mx, int my, int x, int y, int size) {
        return Math.abs(mx - x) <= size * 0.6f && Math.abs(my - y) <= size * 0.8f;
    }

    private void disc(DrawContext ctx, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt((double) r * r - (double) dy * dy);
            ctx.fill(cx - half, cy + dy, cx + half, cy + dy + 1, color);
        }
    }

    private void hourglass(DrawContext ctx, int cx, int cy, int h, int color) {
        for (int dy = -h; dy <= h; dy++) {
            int half = Math.max(1, (int) (h * 0.8f * Math.abs(dy) / h));
            ctx.fill(cx - half, cy + dy, cx + half, cy + dy + 1, color);
        }
    }

    private void arrow(DrawContext ctx, int x, int y, int size, boolean left, int color) {
        int w = (int) (size * 0.7f), h = size / 2;
        for (int dy = -h; dy <= h; dy++) {
            int len = (int) (w * (1f - Math.abs(dy) / (float) h));
            if (left) ctx.fill(x - w / 2, y + dy, x - w / 2 + len, y + dy + 1, color);
            else ctx.fill(x + w / 2 - len, y + dy, x + w / 2, y + dy + 1, color);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && progress(0) > 0.9f && closeTicks < 0) {
            int aSize = (int) (0.17f * Math.min(width, height) * 0.78f);
            if (isOver((int) mx, (int) my, bxL, ay, aSize)) { cycle(-1); return true; }
            if (isOver((int) mx, (int) my, bxR, ay, aSize)) { cycle(1); return true; }
            double dx = mx - ax, dy = my - ay;
            if (dx * dx + dy * dy <= (double) rr * rr) { confirm(); return true; }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (OmniModClient.OPEN_KEY.matchesKey(keyCode, scanCode)) { close(); return true; }
        if (keyCode == 263) { cycle(-1); return true; }   // izquierda
        if (keyCode == 262) { cycle(1); return true; }    // derecha
        if (keyCode == 257 || keyCode == 32) { confirm(); return true; } // Enter / espacio
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
