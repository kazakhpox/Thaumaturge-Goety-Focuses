package com.leclowndu93150.thaumaturge.api.wands.render;
import java.util.function.Predicate;
public final class WandRenderers {
    public static synchronized void register(int priority, Predicate<WandRenderContext> predicate, IWandRenderer renderer) {
        throw new AssertionError();
    }
}
