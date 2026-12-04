package com.omnimod;

import com.omnimod.net.TransformC2S;
import com.omnimod.net.TransformS2C;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.UUID;

public class OmniMod implements ModInitializer {
    public static final String MOD_ID = "omnimod";

    public static final EntityType<TRexEntity> TREX = register("trex",
            EntityType.Builder.create(TRexEntity::new, SpawnGroup.MONSTER).dimensions(2.6f, 4.0f).maxTrackingRange(10));
    public static final EntityType<JennyEntity> JENNY = register("jenny",
            EntityType.Builder.create(JennyEntity::new, SpawnGroup.CREATURE).dimensions(0.6f, 1.8f).maxTrackingRange(10));

    public static final Item TREX_EGG = egg("trex_spawn_egg", TREX);
    public static final Item JENNY_EGG = egg("jenny_spawn_egg", JENNY);

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(MOD_ID, name));
        return Registry.register(Registries.ENTITY_TYPE, key, builder.build(key));
    }

    private static Item egg(String name, EntityType<? extends MobEntity> type) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(MOD_ID, name));
        return Registry.register(Registries.ITEM, key, new SpawnEggItem(type, new Item.Settings().registryKey(key)));
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(TREX, TRexEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(JENNY, JennyEntity.createAttributes());
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(e -> {
            e.add(TREX_EGG);
            e.add(JENNY_EGG);
        });

        PayloadTypeRegistry.playC2S().register(TransformC2S.ID, TransformC2S.CODEC);
        PayloadTypeRegistry.playS2C().register(TransformS2C.ID, TransformS2C.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(TransformC2S.ID,
                (payload, context) -> TransformManager.set(context.player(), payload.id()));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            for (Map.Entry<UUID, Integer> e : TransformManager.STATE.entrySet())
                sender.sendPacket(new TransformS2C(e.getKey(), e.getValue()));
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            ServerPlayerEntity p = handler.player;
            TransformManager.set(p, 0);
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((oldP, newP, alive) ->
                TransformManager.applyAttributes(newP, TransformManager.get(newP.getUuid())));
    }
}
