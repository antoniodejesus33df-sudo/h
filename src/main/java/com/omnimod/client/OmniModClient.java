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
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class OmniModClient implements ClientModInitializer {
    private static final String CATEGORY = "category.omnimod";

    /** Levanta/baja el reloj (igual que G). Por defecto: Shift derecho. */
    public static KeyBinding OPEN_KEY;
    /** Reloj 3D en el brazo: G levanta/baja, flechas giran el dial, Enter transforma (o toca la pantalla). */
    public static KeyBinding watchKey;
    private static KeyBinding previousKey, nextKey, transformKey;

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.omnimod." + name, InputUtil.Type.KEYSYM, code, CATEGORY));
    }

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(TRexModel.LAYER, TRexModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(JennyModel.LAYER, JennyModel::getTexturedModelData);
        EntityRendererRegistry.register(OmniMod.TREX, TRexRenderer::new);
        EntityRendererRegistry.register(OmniMod.JENNY, JennyRenderer::new);

        OPEN_KEY = key("omnitrix", GLFW.GLFW_KEY_RIGHT_SHIFT);
        watchKey = key("watch", GLFW.GLFW_KEY_G);
        previousKey = key("previous", GLFW.GLFW_KEY_LEFT);
        nextKey = key("next", GLFW.GLFW_KEY_RIGHT);
        transformKey = key("transform", GLFW.GLFW_KEY_ENTER);

        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            boolean ingame = c.player != null && c.world != null;
            boolean free = ingame && c.currentScreen == null;
            while (OPEN_KEY.wasPressed()) if (free) OmnitrixState.toggle();
            while (watchKey.wasPressed()) if (free) OmnitrixState.toggle();
            while (previousKey.wasPressed()) if (free) OmnitrixState.select(-1);
            while (nextKey.wasPressed()) if (free) OmnitrixState.select(1);
            while (transformKey.wasPressed()) if (free) OmnitrixState.confirm();
            // Al levantar el reloj se abre una capa transparente que solo recibe toques/teclas (se ve el reloj 3D).
            if (free && OmnitrixState.phase() == OmnitrixState.Phase.RAISE) c.setScreen(new OmnitrixScreen());
            OmnitrixState.tick(c);   // se resetea solo si no hay mundo
            ClientTransforms.tick(c);
        });

        HudRenderCallback.EVENT.register(OmnitrixOverlay::render);

        ClientPlayNetworking.registerGlobalReceiver(TransformS2C.ID,
                (payload, context) -> ClientTransforms.set(payload.uuid(), payload.id()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            ClientTransforms.clear();
            OmnitrixState.reset();
        });
    }
}
