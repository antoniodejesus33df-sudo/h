package com.omnimod.client;

import com.omnimod.OmniMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class OmniModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(TRexModel.LAYER, TRexModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(JennyModel.LAYER, JennyModel::getTexturedModelData);
        EntityRendererRegistry.register(OmniMod.TREX, TRexRenderer::new);
        EntityRendererRegistry.register(OmniMod.JENNY, JennyRenderer::new);
    }
}
