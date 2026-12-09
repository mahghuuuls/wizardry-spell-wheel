package com.mahghuuuls.wizardryspellwheel;

/** Latest server sample for one wand. The HUD rounds positive remaining ticks up to seconds. */
public final class SlotCooldowns {
    private int[] sampled = new int[0];

    public void reset(int[] ticks) {
        sampled = ticks == null ? new int[0] : ticks.clone();
    }

    public int remaining(int slot) {
        if (slot < 0 || slot >= sampled.length) return 0;
        return Math.max(0, sampled[slot]);
    }

    public boolean sameDisplay(int[] current) {
        int length = current == null ? 0 : current.length;
        if (length != sampled.length) return false;
        for (int i = 0; i < length; i++) {
            if (seconds(remaining(i)) != seconds(current[i])) return false;
        }
        return true;
    }

    private static int seconds(int ticks) {
        return ticks <= 0 ? 0 : 1 + (ticks - 1) / 20;
    }
}
