package com.mintmachine.tweaks;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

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

    public PackTweaks(IEventBus modBus) {}
}
