package dev.nova.gui;

public final class Anim {
    /** Frame-rate independent exponential approach. */
    public static float to(float cur, float target, float speed, float dt) {
        return cur + (target - cur) * (1f - (float) Math.exp(-speed * dt));
    }
    private Anim() {}
}
