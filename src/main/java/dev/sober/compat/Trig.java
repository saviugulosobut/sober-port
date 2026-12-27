package dev.sober.compat;

import net.minecraft.util.math.MathHelper;

/** sin/cos que aceitam double, como nas versoes novas. */
public final class Trig {
    private Trig() {
    }

    public static float seno(double v) {
        return MathHelper.sin((float) v);
    }

    public static float cosseno(double v) {
        return MathHelper.cos((float) v);
    }
}
