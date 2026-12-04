package com.omnimod.client;

import com.omnimod.JennyPhysics;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class ClientTransforms {
    private static final Map<UUID, Integer> MAP = new HashMap<>();
    private static final Map<UUID, JennyPhysics> PHYS = new HashMap<>();

    public static int get(UUID u) { return MAP.getOrDefault(u, 0); }
    public static void set(UUID u, int id) { if (id == 0) MAP.remove(u); else MAP.put(u, id); }
    public static void clear() { MAP.clear(); PHYS.clear(); }
    public static JennyPhysics physics(UUID u) { return PHYS.computeIfAbsent(u, k -> new JennyPhysics()); }

    public static void tick(MinecraftClient c) {
        if (c.world == null) return;
        for (Map.Entry<UUID, Integer> e : MAP.entrySet()) {
            if (e.getValue() == 2) {
                PlayerEntity p = c.world.getPlayerByUuid(e.getKey());
                if (p != null) physics(e.getKey()).step(p);
            }
        }
    }
}
