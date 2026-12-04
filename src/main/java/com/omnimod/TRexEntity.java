package com.omnimod;

import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TRexEntity extends PathAwareEntity {
    public static final int ATTACK_ANIM = 16;
    /** Ticks restantes de la animación de golpe (cliente y servidor). */
    public int attackTicks;

    public TRexEntity(EntityType<? extends TRexEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 40;
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.MAX_HEALTH, 120)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.30)
                .add(EntityAttributes.ATTACK_DAMAGE, 14)
                .add(EntityAttributes.FOLLOW_RANGE, 32)
                .add(EntityAttributes.KNOCKBACK_RESISTANCE, 0.9)
                .add(EntityAttributes.STEP_HEIGHT, 1.5);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new SwimGoal(this));
        goalSelector.add(2, new TRexMeleeGoal(this, 1.1, true));
        goalSelector.add(5, new WanderAroundFarGoal(this, 0.8));
        goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 16f));
        goalSelector.add(7, new LookAroundGoal(this));
        targetSelector.add(1, new RevengeGoal(this));
        targetSelector.add(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        targetSelector.add(3, new ActiveTargetGoal<>(this, AnimalEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (attackTicks > 0) attackTicks--;
    }

    public void startAttackAnim() {
        attackTicks = ATTACK_ANIM;
        getWorld().sendEntityStatus(this, (byte) 4);
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 4) attackTicks = ATTACK_ANIM;
        else super.handleStatus(status);
    }

    /** Clic derecho con un ítem: se lo pone en la boca. Agachado + mano vacía: lo recupera. */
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

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_RAVAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENTITY_RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_RAVAGER_DEATH; }
    @Override protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.ENTITY_RAVAGER_STEP, 1.0f, 0.6f);
    }

    /** Ataque con "windup": la animación empieza y el daño cae en el momento del golpe. */
    static class TRexMeleeGoal extends MeleeAttackGoal {
        private final TRexEntity rex;
        private int windup = -1;

        TRexMeleeGoal(TRexEntity mob, double speed, boolean pauseWhenIdle) {
            super(mob, speed, pauseWhenIdle);
            this.rex = mob;
        }

        private boolean inReach(LivingEntity target) {
            double r = rex.getWidth() * 2.0 + target.getWidth();
            return rex.squaredDistanceTo(target) <= r * r;
        }

        @Override
        protected void attack(LivingEntity target) {
            if (windup >= 0) {
                if (--windup == 0) {
                    if (inReach(target)) rex.tryAttack((ServerWorld) rex.getWorld(), target);
                    resetCooldown();
                    windup = -1;
                }
                return;
            }
            if (isCooledDown() && inReach(target)) {
                rex.startAttackAnim();
                windup = 9; // ~55% de la animación de 16 ticks
            }
        }

        @Override
        public void stop() {
            super.stop();
            windup = -1;
        }
    }
}
