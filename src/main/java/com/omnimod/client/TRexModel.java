package com.omnimod.client;

import com.omnimod.OmniMod;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class TRexModel extends EntityModel<TRexRenderState> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of(OmniMod.MOD_ID, "trex"), "main");

    private final ModelPart body, head, jaw, tail1, tail2, armL, armR, legL, legR, lowL, lowR, footL, footR;

    public TRexModel(ModelPart root) {
        super(root);
        body = root.getChild("body");
        head = body.getChild("head");
        jaw = head.getChild("jaw");
        tail1 = body.getChild("tail1");
        tail2 = tail1.getChild("tail2");
        armL = body.getChild("arm_l");
        armR = body.getChild("arm_r");
        legL = root.getChild("leg_l");
        legR = root.getChild("leg_r");
        lowL = legL.getChild("low");
        lowR = legR.getChild("low");
        footL = lowL.getChild("foot");
        footR = lowR.getChild("foot");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();

        ModelPartData body = root.addChild("body",
                ModelPartBuilder.create().uv(0, 0).cuboid(-9, -11, -17, 18, 22, 34),
                ModelTransform.pivot(0, -7, 0));

        ModelPartData head = body.addChild("head",
                ModelPartBuilder.create()
                        .uv(110, 0).cuboid(-7, -8, -14, 14, 16, 14)
                        .uv(110, 34).cuboid(-5, -4, -28, 10, 8, 14),
                ModelTransform.pivot(0, -7, -14));
        head.addChild("jaw",
                ModelPartBuilder.create().uv(170, 0).cuboid(-5, 0, -24, 10, 3, 22),
                ModelTransform.pivot(0, 4, -4));

        ModelPartData tail1 = body.addChild("tail1",
                ModelPartBuilder.create().uv(170, 30).cuboid(-6, -6, 0, 12, 12, 22),
                ModelTransform.pivot(0, -2, 16));
        tail1.addChild("tail2",
                ModelPartBuilder.create().uv(0, 60).cuboid(-4, -4, 0, 8, 8, 22),
                ModelTransform.pivot(0, 0, 22));

        body.addChild("arm_r", ModelPartBuilder.create().uv(70, 60).cuboid(-1.5f, 0, -1.5f, 3, 10, 3),
                ModelTransform.pivot(-9.5f, 5, -14));
        body.addChild("arm_l", ModelPartBuilder.create().uv(70, 60).cuboid(-1.5f, 0, -1.5f, 3, 10, 3),
                ModelTransform.pivot(9.5f, 5, -14));

        for (int side : new int[]{-1, 1}) {
            String s = side < 0 ? "r" : "l";
            ModelPartData leg = root.addChild("leg_" + s,
                    ModelPartBuilder.create().uv(0, 95).cuboid(-4, 0, -5, 8, 13, 10),
                    ModelTransform.pivot(8 * side, 0, 3));
            ModelPartData low = leg.addChild("low",
                    ModelPartBuilder.create().uv(40, 95).cuboid(-3, 0, -3, 6, 8, 6),
                    ModelTransform.pivot(0, 13, 0));
            low.addChild("foot",
                    ModelPartBuilder.create().uv(70, 95).cuboid(-3.5f, 0, -8, 7, 3, 11),
                    ModelTransform.pivot(0, 8, 0));
        }
        return TexturedModelData.of(md, 256, 256);
    }

    private static float smooth(float t) { return t * t * (3 - 2 * t); }

    @Override
    public void setAngles(TRexRenderState s) {
        super.setAngles(s);
        float t = s.age;
        float f = s.limbFrequency * 0.55f;
        float a = Math.min(s.limbAmplitudeMultiplier, 1f);
        float c = MathHelper.cos(f) * a;

        // Patas
        legR.pitch = c * 0.9f;
        legL.pitch = -c * 0.9f;
        lowR.pitch = Math.max(0f, -MathHelper.cos(f)) * 0.9f * a;
        lowL.pitch = Math.max(0f, MathHelper.cos(f)) * 0.9f * a;
        footR.pitch = -(legR.pitch + lowR.pitch);
        footL.pitch = -(legL.pitch + lowL.pitch);

        // Cuerpo
        float breathe = MathHelper.sin(t * 0.06f);
        body.pivotY -= Math.abs(MathHelper.sin(f)) * 1.5f * a;
        body.roll = c * 0.04f;
        body.pitch = 0.04f + breathe * 0.01f;

        // Cabeza y mandíbula
        head.pitch = s.pitch * 0.0174533f * 0.5f + 0.1f - body.pitch;
        head.yaw = s.yawDegrees * 0.0174533f * 0.6f;
        jaw.pitch = 0.04f + (breathe + 1f) * 0.03f;

        // Cola
        tail1.yaw = c * 0.3f + MathHelper.sin(t * 0.05f) * 0.08f;
        tail2.yaw = MathHelper.cos(f - 0.8f) * a * 0.4f + MathHelper.sin(t * 0.05f - 0.8f) * 0.12f;
        tail1.pitch = -0.08f;

        // Bracitos
        armR.pitch = 0.5f + MathHelper.sin(t * 0.09f) * 0.06f;
        armL.pitch = 0.5f + MathHelper.sin(t * 0.09f + 1f) * 0.06f;

        float p = s.attackProgress;
        if (p > 0f && s.holdingItem) {
            // Con espada en la boca: golpe DE LADO. La hoja sale hacia la derecha; la cabeza se echa
            // atras y barre hacia adelante y a la izquierda, con el filo por delante.
            float yaw, twist, lunge;
            if (p < 0.30f) {                       // preparar (hoja hacia atras)
                float k = smooth(p / 0.30f);
                yaw = MathHelper.lerp(k, 0f, 0.95f);
                twist = MathHelper.lerp(k, 0f, 0.35f);
                lunge = MathHelper.lerp(k, 0f, -0.06f);
            } else if (p < 0.60f) {                // barrido (el golpe cae aqui, ~55%)
                float k = smooth((p - 0.30f) / 0.30f);
                yaw = MathHelper.lerp(k, 0.95f, -1.45f);
                twist = MathHelper.lerp(k, 0.35f, -0.5f);
                lunge = MathHelper.lerp(k, -0.06f, 0.18f);
            } else {                               // recuperar
                float k = smooth((p - 0.60f) / 0.40f);
                yaw = MathHelper.lerp(k, -1.45f, 0f);
                twist = MathHelper.lerp(k, -0.5f, 0f);
                lunge = MathHelper.lerp(k, 0.18f, 0f);
            }
            head.yaw += yaw;
            body.yaw += twist;
            body.pitch += lunge;
        } else if (p > 0f) {
            // Sin item: mordisco (levanta la cabeza abriendo la boca y azota hacia abajo).
            float pitch, jawOpen, lunge;
            if (p < 0.35f) {
                float k = smooth(p / 0.35f);
                pitch = MathHelper.lerp(k, 0f, -0.9f);
                jawOpen = MathHelper.lerp(k, 0f, 0.8f);
                lunge = MathHelper.lerp(k, 0f, -0.12f);
            } else if (p < 0.55f) {
                float k = smooth((p - 0.35f) / 0.2f);
                pitch = MathHelper.lerp(k, -0.9f, 0.8f);
                jawOpen = MathHelper.lerp(k, 0.8f, 0f);
                lunge = MathHelper.lerp(k, -0.12f, 0.3f);
            } else {
                float k = smooth((p - 0.55f) / 0.45f);
                pitch = MathHelper.lerp(k, 0.8f, 0f);
                jawOpen = 0f;
                lunge = MathHelper.lerp(k, 0.3f, 0f);
            }
            head.pitch += pitch;
            jaw.pitch += jawOpen;
            body.pitch += lunge;
        }
    }

    /** Lleva la matriz hasta el centro de la mandíbula (donde va el ítem). */
    public void transformToMouth(MatrixStack m) {
        getRootPart().rotate(m);
        body.rotate(m);
        head.rotate(m);
        jaw.rotate(m);
        m.translate(0f, 0.5f / 16f, -13f / 16f);
    }
}
