package com.omnimod.client;

import com.omnimod.OmniMod;
import com.omnimod.net.TransformC2S;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * Estado del reloj Omnitrix (animaciones con resortes + dial).
 * El indice de cada entrada es el id de transformacion: 0 humano, 1 T-Rex, 2 Jenny, 3+ aliens (solo skin).
 */
public final class OmnitrixState {
    public record Alien(String id, String name, int rgb) { }

    public static final List<Alien> ALIENS = List.of(
            new Alien("human", "HUMANO", 0x8CFF35),
            new Alien("trex", "T-REX", 0x6FD43A),
            new Alien("jenny", "JENNY", 0xFF6EC7),
            new Alien("heatblast", "HEATBLAST", 0xFF7138),
            new Alien("diamondhead", "DIAMONDHEAD", 0x53E8E4),
            new Alien("fourarms", "FOUR ARMS", 0xFF5B55),
            new Alien("xlr8", "XLR8", 0x54BFFF),
            new Alien("upgrade", "UPGRADE", 0xB1FF42),
            new Alien("wildmutt", "WILDMUTT", 0xFFB34D));

    /** Primer id que es solo skin (heatblast...). Debe coincidir con TransformManager.MAX_ID = ALIENS.size() - 1. */
    public static final int FIRST_SKIN_ID = 3;

    public enum Phase { IDLE, RAISE, SELECT, SLAM, FLASH, LOWER }

    public static final int RAISE_T = 12, SLAM_T = 10, FLASH_T = 26, LOWER_T = 12;
    public static final float STEP = 360f / ALIENS.size();

    public static final Spring raise = new Spring(120, 12);
    public static final Spring pop = new Spring(220, 14);
    public static final Spring dial = new Spring(260, 16);
    public static final Spring glow = new Spring(90, 12);
    public static final Spring slam = new Spring(500, 30);
    public static final Spring swayX = new Spring(70, 8);
    public static final Spring swayY = new Spring(70, 8);

    private static Phase phase = Phase.IDLE;
    private static int phaseTicks, selected;
    private static float dialTarget;
    private static long lastTickNano = System.nanoTime(), lastFrameNano = System.nanoTime();
    private static float lastYaw, lastPitch, lastVy;
    private static boolean haveLast;

    private OmnitrixState() { }

    public static Phase phase() { return phase; }
    public static boolean isSelecting() { return phase == Phase.SELECT; }
    public static Alien selectedAlien() { return ALIENS.get(selected); }
    public static int index() { return selected; }
    public static void setIndex(int i) { selected = Math.floorMod(i, ALIENS.size()); }

    /** Skin de alien para ese jugador (null = no usar). Funciona para cualquier jugador con el mod. */
    public static Identifier skinTexture(UUID uuid) {
        int id = ClientTransforms.get(uuid);
        if (id < FIRST_SKIN_ID || id >= ALIENS.size()) return null;
        return Identifier.of(OmniMod.MOD_ID, "textures/skin/" + ALIENS.get(id).id() + ".png");
    }

    /**
     * Pide la transformacion. Si el servidor tiene el mod, el servidor la aplica y avisa a todos.
     * Si NO lo tiene (servidor vanilla), se aplica solo en tu cliente para que no falle ni se desconecte.
     */
    public static void requestTransform(int id) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null) return;
        if (ClientPlayNetworking.canSend(TransformC2S.ID)) {
            ClientPlayNetworking.send(new TransformC2S(id));
        } else {
            ClientTransforms.set(c.player.getUuid(), id);
        }
    }

    private static void set(Phase p) { phase = p; phaseTicks = 0; }

    public static void toggle() {
        if (phase == Phase.IDLE) {
            MinecraftClient c = MinecraftClient.getInstance();
            if (c.player != null) {
                // El dial arranca en tu forma actual.
                selected = Math.min(ClientTransforms.get(c.player.getUuid()), ALIENS.size() - 1);
                dialTarget = selected * STEP;
                dial.pos = dialTarget;
                dial.vel = 0;
            }
            set(Phase.RAISE);
        } else if (phase == Phase.SELECT) set(Phase.LOWER);
    }

    public static void select(int dir) {
        if (phase != Phase.SELECT) return;
        selected = Math.floorMod(selected + dir, ALIENS.size());
        dialTarget += dir * STEP;
        sound(0.6f, 1.2f + 0.05f * selected);
    }

    public static void confirm() {
        if (phase == Phase.SELECT) set(Phase.SLAM);
    }

    public static void reset() {
        phase = Phase.IDLE; selected = 0; dialTarget = 0; haveLast = false;
        dial.pos = 0; dial.vel = 0; raise.pos = 0; raise.vel = 0;
    }

    private static float frac() {
        return MathHelper.clamp((System.nanoTime() - lastTickNano) / 50_000_000f, 0f, 1f);
    }

    /** Intensidad 0..1 del destello verde (pico a mitad de la fase FLASH). */
    public static float flash() {
        if (phase != Phase.FLASH) return 0f;
        float t = Math.min(1f, (phaseTicks + frac()) / FLASH_T);
        return (float) Math.sin(Math.PI * t);
    }

    public static void tick(MinecraftClient c) {
        ClientPlayerEntity p = c.player;
        if (p == null || c.world == null) { reset(); return; }
        lastTickNano = System.nanoTime();

        if (haveLast) {
            swayX.vel -= MathHelper.wrapDegrees(p.getYaw() - lastYaw) * 0.02f;
            swayY.vel += (p.getPitch() - lastPitch) * 0.02f;
            swayY.vel -= (float) (p.getVelocity().y - lastVy) * 0.5f;
        }
        lastYaw = p.getYaw(); lastPitch = p.getPitch(); lastVy = (float) p.getVelocity().y; haveLast = true;

        phaseTicks++;
        switch (phase) {
            case RAISE -> { if (phaseTicks >= RAISE_T) set(Phase.SELECT); }
            case SLAM -> {
                if (phaseTicks == 4) sound(1.0f, 0.7f);
                if (phaseTicks >= SLAM_T) set(Phase.FLASH);
            }
            case FLASH -> {
                if (phaseTicks == FLASH_T / 2) applyTransform(c);
                if (phaseTicks >= FLASH_T) set(Phase.LOWER);
            }
            case LOWER -> { if (phaseTicks >= LOWER_T) set(Phase.IDLE); }
            default -> { }
        }

        boolean up = phase != Phase.IDLE && phase != Phase.LOWER;
        raise.target = up ? 1f : 0f;
        pop.target = (phase == Phase.SELECT || (phase == Phase.RAISE && phaseTicks > 6)) ? 1f : 0f;
        slam.target = (phase == Phase.SLAM && phaseTicks > 3) ? 1f : 0f;
        dial.target = dialTarget;
        glow.target = switch (phase) {
            case SLAM -> phaseTicks > 4 ? 1.6f : 0.4f;
            case FLASH -> phaseTicks < FLASH_T / 2 ? 1.6f : 0.3f;
            case SELECT -> 0.35f;
            default -> 0.1f;
        };
        swayX.target = 0; swayY.target = 0;
    }

    /** Se llama una vez por frame (desde el render del brazo o del HUD). */
    public static void frame() {
        long now = System.nanoTime();
        float dt = MathHelper.clamp((now - lastFrameNano) / 1e9f, 0f, 0.05f);
        lastFrameNano = now;
        if (dt <= 0f) return;
        raise.step(dt); pop.step(dt); dial.step(dt); glow.step(dt);
        slam.step(dt); swayX.step(dt); swayY.step(dt);
    }

    /** Efectos + pide la transformacion al servidor (o la aplica local si el servidor no tiene el mod). */
    public static void applyTransform(MinecraftClient c) {
        requestTransform(selected);
        Alien a = ALIENS.get(selected);
        ClientPlayerEntity p = c.player;
        ClientWorld w = c.world;
        if (p == null || w == null) return;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int i = 0; i < 70; i++) {
            double ang = r.nextDouble() * Math.PI * 2;
            double s = 0.08 + r.nextDouble() * 0.18;
            w.addParticle(new DustParticleEffect(a.rgb(), 1.5f),
                    p.getX() + Math.cos(ang) * 0.5, p.getY() + r.nextDouble() * 1.9, p.getZ() + Math.sin(ang) * 0.5,
                    Math.cos(ang) * s, 0.04 + r.nextDouble() * 0.1, Math.sin(ang) * s);
        }
        for (int i = 0; i < 24; i++) {
            w.addParticle(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY() + 1.0, p.getZ(),
                    (r.nextDouble() - 0.5) * 0.6, r.nextDouble() * 0.4, (r.nextDouble() - 0.5) * 0.6);
        }
        p.playSound(SoundEvents.BLOCK_BEACON_ACTIVATE, 1.2f, 1.5f);
    }

    private static void sound(float vol, float pitch) {
        ClientPlayerEntity p = MinecraftClient.getInstance().player;
        if (p != null) p.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, vol, pitch);
    }
}
