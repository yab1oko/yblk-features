package yblk.features.client.ui;

import net.minecraft.util.Mth;

/** Exact critically damped integration keeps motion consistent across frame rates. */
public final class ScrollMotion {
    private double position, target, velocity;
    private long last;
    private int shown;

    public void snap(int value) {
        shown = value;
        target = position = value;
        velocity = 0;
        last = System.nanoTime();
    }

    public void wheel(int current, double amount, int max) {
        if (shown != current) snap(current);
        if (amount * velocity < 0) velocity = 0;
        target = Mth.clamp(target + amount, 0, max);
    }

    public int update(int current, int max) {
        if (current != shown) snap(current);
        long now = System.nanoTime();
        double dt = Math.min(.05, (now - last) * 1e-9);
        last = now;
        target = Mth.clamp(target, 0, max);
        double x = position - target;
        double omega = 19;
        double impulse = velocity + omega * x;
        double decay = Math.exp(-omega * dt);
        position = Mth.clamp(target + (x + impulse * dt) * decay, 0, max);
        velocity = (velocity - omega * impulse * dt) * decay;
        if (Math.abs(position - target) < .04 && Math.abs(velocity) < 1) {
            position = target;
            velocity = 0;
        }
        return shown = (int)Math.round(position);
    }

    public double offset() { return shown - position; }
}
