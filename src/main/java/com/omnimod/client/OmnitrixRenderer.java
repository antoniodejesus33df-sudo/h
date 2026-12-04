package com.omnimod.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Dibuja tu brazo izquierdo en 1ra persona con el Omnitrix 3D, con fisicas de resorte. */
public final class OmnitrixRenderer {
    private static final Identifier WHITE = Identifier.ofVanilla("textures/misc/white.png");
    private static final int FULL = LightmapTextureManager.MAX_LIGHT_COORDINATE;

    // ===== AJUSTES (si el reloj sale en otro lado del brazo, cambia esto en pasos de 90) =====
    public static float WATCH_YAW_DEG = 150f;
    public static float WATCH_CENTER_Y_PX = 9.5f;   // altura del reloj en el antebrazo
    // =========================================================================================

    private OmnitrixRenderer() { }

    public static void render(MatrixStack m, VertexConsumerProvider vc, int light) {
        OmnitrixState.frame();
        float r = OmnitrixState.raise.pos;
        if (r < 0.004f && OmnitrixState.raise.target < 0.5f) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || !mc.options.getPerspective().isFirstPerson()) return;

        float s = OmnitrixState.slam.pos;
        m.push();
        // Posicion en pantalla: sube desde abajo, se acerca a la camara y se inclina hacia ti.
        m.translate(-0.64f + 0.40f * r + OmnitrixState.swayX.pos,
                -0.6f - 0.9f * (1f - r) + 0.75f * r + OmnitrixState.swayY.pos,
                -0.72f + 0.05f * s);
        // Antebrazo levantado hacia arriba y girado: el dial queda mirando hacia tus ojos (calculado con la cadena de matrices).
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90f * r + 6f * s));
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(40f * r));
        // Misma cadena que el brazo vanilla de 1ra persona (mano izquierda).
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-45f));
        m.translate(1.0f, 3.6f, 3.5f);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-120f));
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(200f));
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(135f));
        m.translate(-5.6f, 0f, 0f);

        PlayerEntityRenderer pr = (PlayerEntityRenderer) (Object) mc.getEntityRenderDispatcher().getRenderer(p);
        pr.renderLeftArm(m, vc, light, p.getSkinTextures().texture(), p.isPartVisible(PlayerModelPart.LEFT_SLEEVE));

        drawWatch(m, vc, light);
        m.pop();
    }

    private static void drawWatch(MatrixStack m, VertexConsumerProvider vc, int light) {
        VertexConsumer v = vc.getBuffer(RenderLayer.getEntityCutoutNoCull(WHITE));
        OmnitrixState.Alien a = OmnitrixState.selectedAlien();
        float pop = OmnitrixState.pop.pos;
        float glow = OmnitrixState.glow.pos;

        m.push();
        m.translate(6f / 16f, WATCH_CENTER_Y_PX / 16f, 0f);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(WATCH_YAW_DEG));
        MatrixStack.Entry e = m.peek();

        // Correa, caja y bisel.
        box(v, e, -2.4f, -1.8f, -2.4f, 2.4f, 1.8f, 2.4f, 0x23282B, light);
        box(v, e, -3f, -3f, -3.7f, 3f, 3f, -2.3f, 0x14181A, light);
        int bez = 0x39702A;
        box(v, e, -3f, 2.4f, -4.5f, 3f, 3f, -3.7f, bez, light);
        box(v, e, -3f, -3f, -4.5f, 3f, -2.4f, -3.7f, bez, light);
        box(v, e, -3f, -2.4f, -4.5f, -2.4f, 2.4f, -3.7f, bez, light);
        box(v, e, 2.4f, -2.4f, -4.5f, 3f, 2.4f, -3.7f, bez, light);
        box(v, e, -0.5f, 2.9f, -4.7f, 0.5f, 3.4f, -3.7f, 0x8CFF35, FULL);

        // Placa del dial: sale hacia afuera (pop) y gira con rebote.
        m.push();
        m.translate(0f, 0f, -(3.9f + pop * 2.4f) / 16f);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(OmnitrixState.dial.pos));
        MatrixStack.Entry pe = m.peek();
        box(v, pe, -2.3f, -2.3f, -0.7f, 2.3f, 2.3f, 0f, 0x0B120D, light);

        int n = OmnitrixState.ALIENS.size();
        int selIdx = OmnitrixState.ALIENS.indexOf(a);
        for (int i = 0; i < n; i++) {
            double ang = Math.toRadians(i * OmnitrixState.STEP);
            float nx = (float) Math.sin(ang) * 1.9f, ny = (float) Math.cos(ang) * 1.9f;
            int col = OmnitrixState.ALIENS.get(i).rgb();
            if (i != selIdx) col = shade(col, 0.45f);
            box(v, pe, nx - 0.35f, ny - 0.35f, -0.9f, nx + 0.35f, ny + 0.35f, -0.7f, col, FULL);
        }

        // Reloj de arena central, brilla con el color del alien elegido.
        float k = 1f + glow * 0.3f;
        float hw = 1.1f * k, hh = 1.3f * k;
        int core = mix(a.rgb(), 0xFFFFFF, MathHelper.clamp((glow - 1f) * 1.4f, 0f, 1f));
        tri(v, pe, -hw, hh, hw, hh, 0f, 0f, -1.0f, core);
        tri(v, pe, -hw, -hh, hw, -hh, 0f, 0f, -1.0f, core);
        m.pop();

        m.pop();
    }

    private static int shade(int rgb, float f) {
        return (((int) (((rgb >> 16) & 255) * f)) << 16) | (((int) (((rgb >> 8) & 255) * f)) << 8) | (int) ((rgb & 255) * f);
    }

    private static int mix(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static void vtx(VertexConsumer v, MatrixStack.Entry e, float x, float y, float z,
                            int rgb, int light, float nx, float ny, float nz) {
        v.vertex(e, x / 16f, y / 16f, z / 16f)
                .color((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 255)
                .texture(0.5f, 0.5f)
                .overlay(OverlayTexture.DEFAULT_UV)
                .light(light)
                .normal(e, nx, ny, nz);
    }

    private static void quad(VertexConsumer v, MatrixStack.Entry e, int rgb, int light,
                             float nx, float ny, float nz, float... p) {
        for (int i = 0; i < 4; i++) vtx(v, e, p[i * 3], p[i * 3 + 1], p[i * 3 + 2], rgb, light, nx, ny, nz);
    }

    private static void tri(VertexConsumer v, MatrixStack.Entry e, float ax, float ay, float bx, float by,
                            float cx, float cy, float z, int rgb) {
        quad(v, e, rgb, FULL, 0, 0, -1, ax, ay, z, bx, by, z, cx, cy, z, cx, cy, z);
    }

    /** Caja en pixeles (1/16 de bloque). */
    private static void box(VertexConsumer v, MatrixStack.Entry e,
                            float x1, float y1, float z1, float x2, float y2, float z2, int rgb, int light) {
        quad(v, e, rgb, light, 0, 0, -1, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        quad(v, e, rgb, light, 0, 0, 1, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        quad(v, e, rgb, light, -1, 0, 0, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        quad(v, e, rgb, light, 1, 0, 0, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
        quad(v, e, rgb, light, 0, -1, 0, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        quad(v, e, rgb, light, 0, 1, 0, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
    }
}
