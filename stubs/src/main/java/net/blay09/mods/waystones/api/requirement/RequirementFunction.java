package net.blay09.mods.waystones.api.requirement;

import net.minecraft.resources.ResourceLocation;

/** Stand-in for Waystones 21.1.47 (all methods, since it is implemented). */
public interface RequirementFunction<TRequirement extends WarpRequirement, TParameter> extends WarpRequirementModifierFunction<TRequirement, TParameter> {
    ResourceLocation getId();

    ResourceLocation getRequirementType();

    Class<TParameter> getParameterType();

    boolean isEnabled();
}
