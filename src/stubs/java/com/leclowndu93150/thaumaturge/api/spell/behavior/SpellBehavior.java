package com.leclowndu93150.thaumaturge.api.spell.behavior;
import com.leclowndu93150.thaumaturge.api.spell.cast.CastContext;
import com.leclowndu93150.thaumaturge.api.spell.cast.SpellTarget;
import java.util.List;
public interface SpellBehavior {
    SpellBehaviorType<?> type();
    void execute(CastContext ctx, List<SpellTarget> incoming);
    default int maxChildren() { return 1; }
    default int minChildren() { return 0; }
}
