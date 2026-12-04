package com.omnimod;

import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;

/** Físicas de pecho y pelo con resortes amortiguados. Solo se usa en el cliente. */
public class JennyPhysics {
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

    public void step(LivingEntity e) {
        if (!init) { lx = e.getX(); ly = e.getY(); lz = e.getZ(); init = true; }
        double dx = e.getX() - lx, dy = e.getY() - ly, dz = e.getZ() - lz;
        lx = e.getX(); ly = e.getY(); lz = e.getZ();
        float accY = (float) (dy - lastDy);
        lastDy = dy;

        float yaw = (float) Math.toRadians(e.bodyYaw);
        float fwd = (float) (-dx * MathHelper.sin(yaw) + dz * MathHelper.cos(yaw));
        float side = (float) (dx * MathHelper.cos(yaw) + dz * MathHelper.sin(yaw));
        float sp = e.limbAnimator.getSpeed();
        float walkBob = -Math.abs(MathHelper.cos(e.limbAnimator.getPos() * 0.6662f)) * sp * 0.35f;

        breastY.step(walkBob, 0.24f, 0.80f, -accY * 2.2f, 0.6f);
        breastSway.step(0f, 0.24f, 0.80f, -side * 0.5f, 0.5f);
        hairPitch.step(MathHelper.clamp(fwd * 3f, -0.5f, 0.9f) + 0.1f * (float) Math.max(0, -dy * 4), 0.12f, 0.82f, 0f, 1.0f);
        hairRoll.step(MathHelper.clamp(side * 3f, -0.6f, 0.6f), 0.12f, 0.82f, 0f, 0.7f);
    }

    public void fill(float[] out, float td) {
        out[0] = breastY.get(td); out[1] = breastSway.get(td);
        out[2] = hairPitch.get(td); out[3] = hairRoll.get(td);
    }
}
