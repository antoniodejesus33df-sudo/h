package com.omnimod.client;

/** Resorte amortiguado: da rebote y inercia a brazo, dial y brillo. */
public final class Spring {
    public float pos, vel, target;
    private final float k, d;

    public Spring(float k, float d) { this.k = k; this.d = d; }

    public void step(float dt) {
        int n = Math.max(1, (int) Math.ceil(dt / 0.008f));
        float h = dt / n;
        for (int i = 0; i < n; i++) {
            vel += (k * (target - pos) - d * vel) * h;
            pos += vel * h;
        }
    }
}
