package com.omnimod.client;

import com.omnimod.OmniMod;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.util.Identifier;

/** Modelo de jugador (brazos normales) con animaciones de biped + pecho y pelo con físicas. */
public class JennyModel<S extends BipedEntityRenderState> extends BipedEntityModel<S> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of(OmniMod.MOD_ID, "jenny"), "main");

    private final ModelPart root;
    private final ModelPart breasts, hair;

    public JennyModel(ModelPart root) {
        super(root);
        this.root = root;
        this.breasts = body.getChild("breasts");
        this.hair = head.getChild("hair");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData md = PlayerEntityModel.getTexturedModelData(Dilation.NONE, false);
        ModelPartData root = md.getRoot();
        root.getChild("body").addChild("breasts",
                ModelPartBuilder.create()
                        .uv(16, 20).cuboid(-3.7f, 0f, -3.4f, 3.5f, 3f, 1.5f)
                        .uv(16, 20).cuboid(0.2f, 0f, -3.4f, 3.5f, 3f, 1.5f),
                ModelTransform.pivot(0f, 2.5f, 0f));
        root.getChild("head").addChild("hair",
                ModelPartBuilder.create().uv(24, 8).cuboid(-2f, 0f, 0f, 4f, 8f, 2f),
                ModelTransform.pivot(0f, -7f, 4f));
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
        breasts.pivotY = 2.5f + by;
        breasts.pitch = by * 0.12f;
        breasts.roll = bs * 0.10f;
        hair.pitch = 0.15f + hp;
        hair.roll = hr;
    }
}
