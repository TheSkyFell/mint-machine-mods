package net.blay09.mods.waystones.api.requirement;

import net.blay09.mods.waystones.api.WaystoneTeleportContext;
import net.minecraft.resources.ResourceLocation;

/** Stand-in for Waystones 21.1.47 (all methods, since it is implemented). */
public interface ConditionResolver<P> {
    ResourceLocation getId();

    Class<P> getParameterType();

    boolean matches(WaystoneTeleportContext context, P parameters);
}
