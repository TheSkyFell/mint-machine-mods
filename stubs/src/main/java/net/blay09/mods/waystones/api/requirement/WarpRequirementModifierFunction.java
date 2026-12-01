package net.blay09.mods.waystones.api.requirement;

/** Stand-in for Waystones 21.1.47 (all methods, since it is implemented). */
public interface WarpRequirementModifierFunction<TRequirement, TParameter> {
    TRequirement apply(TRequirement requirement, WarpRequirementsContext context, TParameter parameters);
}
