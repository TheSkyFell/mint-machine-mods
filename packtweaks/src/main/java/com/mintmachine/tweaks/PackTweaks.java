package com.mintmachine.tweaks;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import com.mintmachine.tweaks.client.ExtraTooltips;
import com.mintmachine.tweaks.compat.CuriosSlotMerge;
import com.mintmachine.tweaks.modules.BeltGrinderCopies;
import com.mintmachine.tweaks.modules.CreateSaCleanup;
import com.mintmachine.tweaks.modules.CreateSaHidden;
import com.mintmachine.tweaks.modules.EveryCompatShapes;
import com.mintmachine.tweaks.modules.LetsDoCreate;
import com.mintmachine.tweaks.recipe.RecipePass;
import com.mintmachine.tweaks.tags.TagPass;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Create: Mint &amp; Machine - Pack Tweaks: the modpack's recipe and list tweaks in Java, in place of KubeJS scripts
 * whose recipe event made KubeJS re-read every recipe in the pack on each world load. The recipe work happens in one
 * pass over the recipes' JSON before the game reads them ({@link com.mintmachine.tweaks.recipe.RecipeEdits} and the
 * recipe modules in {@link com.mintmachine.tweaks.recipe.RecipePass}). Tag additions happen as the tags load
 * ({@link com.mintmachine.tweaks.tags.TagEdits} files and the modules in {@link TagPass}). Also: the JEI plugin
 * {@link com.mintmachine.tweaks.compat.JeiKeepPlugin}, the Curios ring fix {@link CuriosSlotMerge} and the extra
 * tooltip lines {@link ExtraTooltips}.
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
        TagPass.MODULES.add(new CreateSaHidden());
        if (ModList.get().isLoaded("curios")) CuriosSlotMerge.register();
        if (FMLEnvironment.dist == Dist.CLIENT) ExtraTooltips.register(modBus);
    }
}
