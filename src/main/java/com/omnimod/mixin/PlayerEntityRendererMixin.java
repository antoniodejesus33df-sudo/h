package com.omnimod.mixin;

import com.omnimod.client.ClientTransforms;
import com.omnimod.client.OmniStateAccess;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    @Inject(method = "updateRenderState(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
            at = @At("TAIL"))
    private void omni$update(AbstractClientPlayerEntity player, PlayerEntityRenderState state, float td, CallbackInfo ci) {
        OmniStateAccess a = (OmniStateAccess) state;
        int id = ClientTransforms.get(player.getUuid());
        a.omni$setId(id);
        if (id == 2) ClientTransforms.physics(player.getUuid()).fill(a.omni$phys(), td);
    }
}
