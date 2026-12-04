package com.omnimod.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Dibuja al jugador como T-Rex (1) o Jenny (2), con las mismas animaciones del jugador. */
public final class TransformedPlayerRenderer {
    private static TRexModel trex;
    private static JennyModel<PlayerEntityRenderState> jenny;
    private static final TRexRenderState TS = new TRexRenderState();

    public static void render(int id, float[] phys, PlayerEntityRenderState s, MatrixStack m,
                              VertexConsumerProvider vcp, int light) {
        LoadedEntityModels models = MinecraftClient.getInstance().getLoadedEntityModels();
        int overlay = LivingEntityRenderer.getOverlay(s, 0f);

        m.push();
        float bs = s.baseScale;
        m.scale(bs, bs, bs);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f - s.bodyYaw));
        if (s.deathTime > 0f) {
            float f = MathHelper.sqrt((s.deathTime - 1f) / 20f * 1.6f);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(Math.min(f, 1f) * 90f));
        }
        m.scale(-1f, -1f, 1f);
        m.translate(0f, -1.501f, 0f);

        ItemRenderState main = s.mainArm == Arm.RIGHT ? s.rightHandItemState : s.leftHandItemState;

        if (id == 1) {
            if (trex == null) trex = new TRexModel(models.getModelPart(TRexModel.LAYER));
            m.scale(0.85f, 0.85f, 0.85f);
            TS.age = s.age;
            TS.limbFrequency = s.limbFrequency;
            TS.limbAmplitudeMultiplier = s.limbAmplitudeMultiplier;
            TS.pitch = s.pitch;
            TS.yawDegrees = s.yawDegrees;
            TS.attackProgress = s.handSwingProgress;
            TS.holdingItem = !main.isEmpty();
            trex.setAngles(TS);
            trex.render(m, vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(TRexRenderer.TEXTURE)), light, overlay);
            TRexRenderer.renderMouthItem(trex, main, s.mainArm == Arm.LEFT, m, vcp, light);
        } else {
            if (jenny == null) jenny = new JennyModel<>(models.getModelPart(JennyModel.LAYER));
            jenny.setAngles(s);
            jenny.applyPhysics(phys[0], phys[1], phys[2], phys[3]);
            jenny.render(m, vcp.getBuffer(RenderLayer.getEntityCutoutNoCull(JennyRenderer.TEXTURE)), light, overlay);
            hand(jenny.rightArm, s.rightHandItemState, false, m, vcp, light);
            hand(jenny.leftArm, s.leftHandItemState, true, m, vcp, light);
        }
        m.pop();
    }

    private static void hand(net.minecraft.client.model.ModelPart arm, ItemRenderState item, boolean left,
                             MatrixStack m, VertexConsumerProvider vcp, int light) {
        if (item.isEmpty()) return;
        m.push();
        arm.rotate(m);
        m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90f));
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180f));
        m.translate((left ? -1 : 1) / 16f, 0.125f, -0.625f);
        item.render(m, vcp, light, OverlayTexture.DEFAULT_UV);
        m.pop();
    }
}
