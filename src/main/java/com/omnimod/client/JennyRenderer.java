package com.omnimod.client;

import com.omnimod.JennyEntity;
import com.omnimod.OmniMod;
import net.minecraft.client.render.entity.BipedEntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.util.Identifier;

public class JennyRenderer extends BipedEntityRenderer<JennyEntity, JennyRenderState, JennyModel<JennyRenderState>> {
    public static final Identifier TEXTURE = Identifier.of(OmniMod.MOD_ID, "textures/entity/jenny.png");

    public JennyRenderer(EntityRendererFactory.Context ctx) {
        super(ctx, new JennyModel<>(ctx.getPart(JennyModel.LAYER)), 0.5f);
    }

    @Override public JennyRenderState createRenderState() { return new JennyRenderState(); }
    @Override public Identifier getTexture(JennyRenderState state) { return TEXTURE; }

    @Override
    public void updateRenderState(JennyEntity e, JennyRenderState s, float td) {
        super.updateRenderState(e, s, td);
        s.breastY = e.physics.breastY.get(td);
        s.breastSway = e.physics.breastSway.get(td);
        s.hairPitch = e.physics.hairPitch.get(td);
        s.hairRoll = e.physics.hairRoll.get(td);
    }
}
