package com.omnimod.mixin;

import com.omnimod.client.OmniStateAccess;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntityRenderState.class)
public class PlayerRenderStateMixin implements OmniStateAccess {
    @Unique private int omni$id;
    @Unique private final float[] omni$phys = new float[4];
    @Override public int omni$getId() { return omni$id; }
    @Override public void omni$setId(int id) { omni$id = id; }
    @Override public float[] omni$phys() { return omni$phys; }
}
