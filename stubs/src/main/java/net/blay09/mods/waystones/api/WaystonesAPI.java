package net.blay09.mods.waystones.api;

import net.blay09.mods.waystones.api.requirement.ConditionResolver;
import net.blay09.mods.waystones.api.requirement.ParameterSerializer;
import net.blay09.mods.waystones.api.requirement.RequirementFunction;
import net.blay09.mods.waystones.api.requirement.RequirementType;

/** Stand-in for Waystones 21.1.47's WaystonesAPI (only the methods used). */
public class WaystonesAPI {
    public static void registerRequirementType(RequirementType<?> requirementType) { throw new AssertionError("stub"); }
    public static void registerRequirementModifier(RequirementFunction<?, ?> requirementModifier) { throw new AssertionError("stub"); }
    public static void registerConditionPredicate(ConditionResolver<?> conditionResolver) { throw new AssertionError("stub"); }
    public static void registerParameterSerializer(ParameterSerializer<?> parameterSerializer) { throw new AssertionError("stub"); }
}
