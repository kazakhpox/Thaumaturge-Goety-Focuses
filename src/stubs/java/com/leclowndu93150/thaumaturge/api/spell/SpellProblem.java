package com.leclowndu93150.thaumaturge.api.spell;
import java.util.Optional;
import net.minecraft.network.chat.Component;
public record SpellProblem(Component message, boolean fatal, Optional<SpellNode> node) {}
