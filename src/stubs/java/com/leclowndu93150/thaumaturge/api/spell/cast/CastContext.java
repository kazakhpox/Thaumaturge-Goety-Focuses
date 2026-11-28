package com.leclowndu93150.thaumaturge.api.spell.cast;
import com.leclowndu93150.thaumaturge.api.spell.SpellNode;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
public interface CastContext {
    ServerLevel level();
    LivingEntity caster();
    SpellNode node();
    void proceed(List<SpellTarget> targets);
}
