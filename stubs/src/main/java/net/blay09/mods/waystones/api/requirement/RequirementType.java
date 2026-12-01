package net.blay09.mods.waystones.api.requirement;

import net.minecraft.resources.ResourceLocation;

/** Stand-in for Waystones 21.1.47 (all methods, since it is implemented). */
public interface RequirementType<T extends WarpRequirement> {
    ResourceLocation getId();

    T createInstance();
}
