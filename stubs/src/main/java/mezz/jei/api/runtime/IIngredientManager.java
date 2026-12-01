package mezz.jei.api.runtime;

import java.util.Collection;

import mezz.jei.api.ingredients.IIngredientType;

/** Stub of JEI 19.76.1.484 (only the methods the mods use). */
public interface IIngredientManager {
    <V> void addIngredientsAtRuntime(IIngredientType<V> ingredientType, Collection<V> ingredients);
}
