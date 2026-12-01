package com.mintmachine.tweaks.recipe;

/**
 * A recipe change written in Java because it has to look at the pack's recipes to know what to do (a "recipe scan":
 * copy every sand paper recipe to the Belt Grinder, say). Modules run on the recipes' JSON before the game reads
 * them, after the recipe edit files.
 */
public interface RecipeModule {
    /** A short name for the log. */
    String name();

    /** Changes the recipes; returns a line for the log (what it did). */
    String run(RecipeSet recipes);
}
