package com.omnimod;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class JennyEntity extends PathAwareEntity {
    public final JennyPhysics physics = new JennyPhysics();

    public JennyEntity(EntityType<? extends JennyEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.MAX_HEALTH, 30)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.ATTACK_DAMAGE, 3)
                .add(EntityAttributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.9));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 8f));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) physics.step(this);
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (!held.isEmpty() && getMainHandStack().isEmpty()) {
            if (!getWorld().isClient) {
                equipStack(EquipmentSlot.MAINHAND, held.copyWithCount(1));
                setEquipmentDropChance(EquipmentSlot.MAINHAND, 1f);
                held.decrementUnlessCreative(1, player);
                setPersistent();
            }
            return ActionResult.SUCCESS;
        }
        if (held.isEmpty() && player.isSneaking() && !getMainHandStack().isEmpty()) {
            if (!getWorld().isClient) {
                player.giveItemStack(getMainHandStack().copy());
                equipStack(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }
}
