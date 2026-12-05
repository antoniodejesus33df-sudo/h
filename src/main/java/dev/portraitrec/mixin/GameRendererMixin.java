package dev.portraitrec.mixin;

import dev.portraitrec.Recorder;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // Al final del frame, cuando ya se dibujó mundo + HUD
    @Inject(method = "render", at = @At("TAIL"))
    private void portraitrec$afterRender(CallbackInfo ci) {
        Recorder.onFrameEnd();
    }
}
