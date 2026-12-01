package net.blay09.mods.waystones.api.requirement;

import net.minecraft.resources.ResourceLocation;

/** Stand-in for Waystones 21.1.47's WarpRequirementsContext (only received here, never implemented). */
public interface WarpRequirementsContext {
    float getContextValue(ResourceLocation id);
}
