package com.omnimod.client;

import com.omnimod.OmniMod;
import com.omnimod.net.TransformS2C;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class OmniModClient implements ClientModInitializer {
    /** Configurable en Opciones > Controles > Omni Mod. Por defecto: Shift derecho. */
    public static KeyBinding OPEN_KEY;

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(TRexModel.LAYER, TRexModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(JennyModel.LAYER, JennyModel::getTexturedModelData);
        EntityRendererRegistry.register(OmniMod.TREX, TRexRenderer::new);
        EntityRendererRegistry.register(OmniMod.JENNY, JennyRenderer::new);

        OPEN_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.omnimod.omnitrix", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.omnimod"));

        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            while (OPEN_KEY.wasPressed()) {
                if (c.player != null && c.currentScreen == null) c.setScreen(new OmnitrixScreen());
            }
            ClientTransforms.tick(c);
        });

        ClientPlayNetworking.registerGlobalReceiver(TransformS2C.ID,
                (payload, context) -> ClientTransforms.set(payload.uuid(), payload.id()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientTransforms.clear());
    }
}
