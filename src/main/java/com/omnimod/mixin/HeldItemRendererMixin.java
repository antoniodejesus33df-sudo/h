package com.omnimod.mixin;

import com.omnimod.client.ClientTransforms;
import com.omnimod.client.OmnitrixRenderer;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dibuja el reloj Omnitrix en tu brazo y oculta la mano normal mientras eres T-Rex o Jenny. */
@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;Lnet/minecraft/client/network/ClientPlayerEntity;I)V",
            at = @At("HEAD"), cancellable = true)
    private void omni$hand(float td, MatrixStack m, VertexConsumerProvider.Immediate vcp, ClientPlayerEntity player, int light, CallbackInfo ci) {
        OmnitrixRenderer.render(m, vcp, light);
        int id = ClientTransforms.get(player.getUuid());
        if (id == 1 || id == 2) ci.cancel();
    }
}
