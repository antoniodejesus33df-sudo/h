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

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Forma de cada jugador: 0 humano, 1 T-Rex, 2 Jenny, 3..8 skins de alien (solo visual). */
public final class TransformManager {
    /** Ultimo id valido (debe coincidir con el dial del cliente: OmnitrixState.ALIENS.size() - 1). */
    public static final int MAX_ID = 8;
    public static final Map<UUID, Integer> STATE = new ConcurrentHashMap<>();
    private static final Identifier MOD = Identifier.of(OmniMod.MOD_ID, "trex_form");

    /** Cambia la forma y avisa a todos los clientes (opcionalmente sin avisar a {@code skip}). */
    public static void set(ServerPlayerEntity player, int id) {
        update(player, id, null);
    }

    /** Al desconectarse: quita su forma y avisa solo a los demas (el que sale ya no puede recibir paquetes). */
    public static void clear(ServerPlayerEntity player) {
        update(player, 0, player);
    }

    private static void update(ServerPlayerEntity player, int id, ServerPlayerEntity skip) {
        if (id < 0 || id > MAX_ID) id = 0;
        if (id == 0) STATE.remove(player.getUuid()); else STATE.put(player.getUuid(), id);
        if (skip == null) applyAttributes(player, id);
        MinecraftServer server = player.getServer();
        if (server == null) return;
        TransformS2C pkt = new TransformS2C(player.getUuid(), id);
        for (ServerPlayerEntity p : PlayerLookup.all(server)) {
            if (p == skip) continue;
            ServerPlayNetworking.send(p, pkt);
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
