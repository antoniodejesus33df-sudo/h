package com.omnimod.mixin;

import com.omnimod.client.OmnitrixState;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Skins de alien: se aplican a cualquier jugador que tenga esa forma (los ven todos los que tengan el mod). */
@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {
    @Inject(method = "getSkinTextures", at = @At("RETURN"), cancellable = true)
    private void omni$alienSkin(CallbackInfoReturnable<SkinTextures> cir) {
        Identifier id = OmnitrixState.skinTexture(((AbstractClientPlayerEntity) (Object) this).getUuid());
        if (id == null) return;
        SkinTextures o = cir.getReturnValue();
        cir.setReturnValue(new SkinTextures(id, null, o.capeTexture(), o.elytraTexture(),
                SkinTextures.Model.WIDE, true));
    }
}
