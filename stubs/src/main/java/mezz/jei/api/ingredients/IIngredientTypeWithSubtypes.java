package mezz.jei.api.ingredients;

/** Stub of JEI 19.76.1.484 (only the methods the mods use). */
public interface IIngredientTypeWithSubtypes<B, I> extends IIngredientType<I> {
    Class<? extends B> getIngredientBaseClass();
}
