package com.omnimod.mixin;

import com.omnimod.client.OmniStateAccess;
import com.omnimod.client.TransformedPlayerRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public class LivingEntityRendererMixin {
    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void omni$render(LivingEntityRenderState state, MatrixStack m, VertexConsumerProvider v, int light, CallbackInfo ci) {
        if (state instanceof PlayerEntityRenderState ps) {
            OmniStateAccess a = (OmniStateAccess) ps;
            int id = a.omni$getId();
            if (id == 1 || id == 2) {
                TransformedPlayerRenderer.render(id, a.omni$phys(), ps, m, v, light);
                ci.cancel();
            }
        }
    }
}
