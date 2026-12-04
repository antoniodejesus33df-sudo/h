package com.omnimod.client;

import com.omnimod.OmniMod;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.util.Identifier;

/** Modelo de jugador (brazos normales) con animaciones de biped + pecho con físicas (sin cola de pelo). */
public class JennyModel<S extends BipedEntityRenderState> extends BipedEntityModel<S> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of(OmniMod.MOD_ID, "jenny"), "main");

    private final ModelPart root;
    private final ModelPart breasts;

    public JennyModel(ModelPart root) {
        super(root);
        this.root = root;
        this.breasts = body.getChild("breasts");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData md = PlayerEntityModel.getTexturedModelData(Dilation.NONE, false);
        ModelPartData root = md.getRoot();
        // Pechos alineados con la skin: piel en el torso (filas 24-26) y copas del bikini encima
        // (capa exterior, filas 40-42). Van a la altura del bikini (y = 4..7 del torso).
        ModelPartData breasts = root.getChild("body").addChild("breasts",
                ModelPartBuilder.create()
                        .uv(18, 22).cuboid(-4f, 0f, -4f, 4f, 3f, 2f)
                        .uv(22, 22).cuboid(0f, 0f, -4f, 4f, 3f, 2f),
                ModelTransform.pivot(0f, 4f, 0f));
        breasts.addChild("bikini",
                ModelPartBuilder.create()
                        .uv(18, 38).cuboid(-4f, 0f, -4f, 4f, 3f, 2f, new Dilation(0.3f))
                        .uv(22, 38).cuboid(0f, 0f, -4f, 4f, 3f, 2f, new Dilation(0.3f)),
                ModelTransform.NONE);
        return TexturedModelData.of(md, 64, 64);
    }

    private void follow(String name, ModelPart src) {
        if (root.hasChild(name)) root.getChild(name).copyTransform(src);
    }

    @Override
    public void setAngles(S s) {
        super.setAngles(s);
        follow("left_sleeve", leftArm);
        follow("right_sleeve", rightArm);
        follow("left_pants", leftLeg);
        follow("right_pants", rightLeg);
        follow("jacket", body);
        if (root.hasChild("ear")) root.getChild("ear").visible = false;
        if (root.hasChild("cloak")) root.getChild("cloak").visible = false;
        if (s instanceof JennyRenderState j) applyPhysics(j.breastY, j.breastSway, j.hairPitch, j.hairRoll);
        else applyPhysics(0, 0, 0, 0);
    }

    public void applyPhysics(float by, float bs, float hp, float hr) {
        breasts.pivotY = 4f + by;
        breasts.pitch = by * 0.07f;
        breasts.roll = bs * 0.06f;
    }
}
