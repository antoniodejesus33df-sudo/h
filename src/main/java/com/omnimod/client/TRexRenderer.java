package com.omnimod.client;

import com.omnimod.OmniMod;
import com.omnimod.TRexEntity;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class TRexRenderer extends MobEntityRenderer<TRexEntity, TRexRenderState, TRexModel> {
    public static final Identifier TEXTURE = Identifier.of(OmniMod.MOD_ID, "textures/entity/trex.png");
    private final ItemModelManager itemModels;

    public TRexRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new TRexModel(ctx.getPart(TRexModel.LAYER)), 1.8f);
        this.itemModels = ctx.getItemModelManager();
        this.addFeature(new MouthItemFeature(this));
    }

    @Override public TRexRenderState createRenderState() { return new TRexRenderState(); }
    @Override public Identifier getTexture(TRexRenderState state) { return TEXTURE; }

    @Override
    protected void scale(TRexRenderState state, MatrixStack matrices) {
        matrices.scale(1.4f, 1.4f, 1.4f);
    }

    @Override
    public void updateRenderState(TRexEntity e, TRexRenderState s, float td) {
        super.updateRenderState(e, s, td);
        s.holdingItem = !e.getMainHandStack().isEmpty();
        s.attackProgress = e.attackTicks > 0
                ? MathHelper.clamp(1f - (e.attackTicks - td) / TRexEntity.ATTACK_ANIM, 0f, 1f) : 0f;
        itemModels.updateForLivingEntity(s.heldItem, e.getMainHandStack(),
                ModelTransformationMode.THIRD_PERSON_RIGHT_HAND, false, e);
    }

    /**
     * Dibuja un item (espada) en la boca: la empuñadura entre los dientes y la hoja saliendo de lado
     * (hacia la derecha del T-Rex), plana, con el filo mirando adelante/atras. Asi, al girar la cabeza
     * el golpe cae de lado con el filo.
     * Los angulos salen de la transformacion "handheld" de 1.21.4 (rotacion 0,-90,55 mano derecha;
     * 0,90,-55 mano izquierda) y dejan la hoja exactamente sobre el eje X de la mandibula.
     */
    public static void renderMouthItem(TRexModel model, ItemRenderState item, boolean leftHand,
                                       MatrixStack m, VertexConsumerProvider vcp, int light) {
        if (item.isEmpty()) return;
        m.push();
        model.transformToMouth(m);
        if (!leftHand) {
            m.translate(-0.1557f, 0f, -0.1187f);          // empuñadura justo en la boca
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(10f));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(90f));
        } else {
            m.translate(-0.6596f, 0f, 0.3852f);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(80f));
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-90f));
        }
        m.scale(1.6f, 1.6f, 1.6f);
        item.render(m, vcp, light, OverlayTexture.DEFAULT_UV);
        m.pop();
    }

    static class MouthItemFeature extends FeatureRenderer<TRexRenderState, TRexModel> {
        MouthItemFeature(FeatureRendererContext<TRexRenderState, TRexModel> ctx) { super(ctx); }

        @Override
        public void render(MatrixStack m, VertexConsumerProvider vcp, int light, TRexRenderState s,
                           float limbAngle, float limbDistance) {
            renderMouthItem(getContextModel(), s.heldItem, false, m, vcp, light);
        }
    }
}
