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
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class JennyEntity extends PathAwareEntity {

    /** Resorte amortiguado para las físicas (solo se usa en el cliente). */
    public static class Spring {
        public float pos, prev, vel;
        public void step(float target, float k, float damp, float impulse, float limit) {
            prev = pos;
            vel = vel * damp + (target - pos) * k + impulse;
            pos = MathHelper.clamp(pos + vel, -limit, limit);
        }
        public float get(float td) { return MathHelper.lerp(td, prev, pos); }
    }

    public final Spring breastY = new Spring();
    public final Spring breastSway = new Spring();
    public final Spring hairPitch = new Spring();
    public final Spring hairRoll = new Spring();
    private double lx, ly, lz, lastDy;
    private boolean init;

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
        if (getWorld().isClient) stepPhysics();
    }

    private void stepPhysics() {
        if (!init) { lx = getX(); ly = getY(); lz = getZ(); init = true; }
        double dx = getX() - lx, dy = getY() - ly, dz = getZ() - lz;
        lx = getX(); ly = getY(); lz = getZ();
        float accY = (float) (dy - lastDy);
        lastDy = dy;

        float yaw = (float) Math.toRadians(bodyYaw);
        float fwd = (float) (-dx * MathHelper.sin(yaw) + dz * MathHelper.cos(yaw));
        float side = (float) (dx * MathHelper.cos(yaw) + dz * MathHelper.sin(yaw));
        float sp = limbAnimator.getSpeed();
        float walkBob = -Math.abs(MathHelper.cos(limbAnimator.getPos() * 0.6662f)) * sp * 0.9f;

        // Pecho: rebote vertical (saltos, caídas, pasos) y vaivén lateral.
        breastY.step(walkBob, 0.30f, 0.70f, -accY * 7f, 1.6f);
        breastSway.step(0f, 0.30f, 0.70f, -side * 1.2f, 1.2f);
        // Pelo: se echa hacia atrás al avanzar y hacia los lados al desplazarse.
        hairPitch.step(MathHelper.clamp(fwd * 3f, -0.5f, 0.9f) + 0.1f * (float) Math.max(0, -dy * 4), 0.12f, 0.82f, 0f, 1.0f);
        hairRoll.step(MathHelper.clamp(side * 3f, -0.6f, 0.6f), 0.12f, 0.82f, 0f, 0.7f);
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
