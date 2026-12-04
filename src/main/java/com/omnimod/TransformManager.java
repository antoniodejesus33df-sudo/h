package com.omnimod;

import com.omnimod.net.TransformS2C;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Estado de transformación de cada jugador (0 = humano, 1 = T-Rex, 2 = Jenny). */
public final class TransformManager {
    public static final Map<UUID, Integer> STATE = new HashMap<>();
    private static final Identifier MOD = Identifier.of(OmniMod.MOD_ID, "trex_form");

    public static void set(ServerPlayerEntity player, int id) {
        if (id < 0 || id > 2) id = 0;
        if (id == 0) STATE.remove(player.getUuid()); else STATE.put(player.getUuid(), id);
        applyAttributes(player, id);
        MinecraftServer server = player.getServer();
        if (server != null) {
            TransformS2C pkt = new TransformS2C(player.getUuid(), id);
            for (ServerPlayerEntity p : PlayerLookup.all(server)) ServerPlayNetworking.send(p, pkt);
        }
    }

    public static void applyAttributes(ServerPlayerEntity player, int id) {
        mod(player, EntityAttributes.SCALE, id == 1 ? 0.5 : 0);
        mod(player, EntityAttributes.ATTACK_DAMAGE, id == 1 ? 6 : 0);
        mod(player, EntityAttributes.ENTITY_INTERACTION_RANGE, id == 1 ? 1.5 : 0);
        mod(player, EntityAttributes.STEP_HEIGHT, id == 1 ? 0.5 : 0);
    }

    private static void mod(ServerPlayerEntity p, RegistryEntry<EntityAttribute> attr, double value) {
        EntityAttributeInstance inst = p.getAttributeInstance(attr);
        if (inst == null) return;
        inst.removeModifier(MOD);
        if (value != 0) inst.addTemporaryModifier(new EntityAttributeModifier(MOD, value, EntityAttributeModifier.Operation.ADD_VALUE));
    }

    public static int get(UUID u) { return STATE.getOrDefault(u, 0); }
}
