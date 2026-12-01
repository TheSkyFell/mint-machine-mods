package top.theillusivec4.curios.api;

import net.minecraft.world.entity.LivingEntity;

/** Stub of Curios 9.6.1+1.21.1. */
public record SlotContext(String identifier, LivingEntity entity, int index, boolean cosmetic, boolean visible) {
}
