package com.mintmachine.tweaks;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import com.mintmachine.tweaks.modules.BeltGrinderCopies;
import com.mintmachine.tweaks.modules.CreateSaCleanup;
import com.mintmachine.tweaks.modules.EveryCompatShapes;
import com.mintmachine.tweaks.modules.LetsDoCreate;
import com.mintmachine.tweaks.recipe.RecipePass;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Create: Mint &amp; Machine - Pack Tweaks: the modpack's recipe and list tweaks in Java, in place of KubeJS scripts
 * whose recipe event made KubeJS re-read every recipe in the pack on each world load. The recipe work happens in one
 * pass over the recipes' JSON before the game reads them ({@link com.mintmachine.tweaks.recipe.RecipeEdits} and the
 * recipe modules in {@link com.mintmachine.tweaks.recipe.RecipePass}).
 */
@Mod(PackTweaks.MOD_ID)
public final class PackTweaks {
    public static final String MOD_ID = "mintmachine_tweaks";
    public static final Logger LOG = LogUtils.getLogger();

    public PackTweaks(IEventBus modBus) {
        // In the order the pack's KubeJS scripts ran (by file name), after the recipe edit files
        RecipePass.MODULES.add(new CreateSaCleanup());
        RecipePass.MODULES.add(new LetsDoCreate());
        RecipePass.MODULES.add(new BeltGrinderCopies());
        RecipePass.MODULES.add(new EveryCompatShapes());
    }
}
