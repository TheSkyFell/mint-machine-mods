package com.mintmachine.magic;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Create: Mint &amp; Machine's own magic choices (ported from the pack's KubeJS scripts so a world loads faster):
 * <ul>
 * <li>{@link ForgeEssences}: Hephaestus Forge values for other schools' items (config/mintmachine_magic/forge_essences.json),
 * shown in their tooltips by {@link ForgeTooltips}.</li>
 * <li>Recipes (data in this jar): Forbidden &amp; Arcanus and Thaumaturge ores through Botania's Orechid, Create's Crushing
 * Wheels, Millstone and Mixer and Ars Nouveau's Crush; Enchanted's Quicklime from Hearth &amp; Timber's.</li>
 * <li>Recipe edit files for Pack Tweaks (data in this jar): no starmetal seeds; Enchanted's own Quicklime smelting off.</li>
 * </ul>
 * Pieces other packs could use live in their own mods (Botania &amp; Ars Nouveau Balance, Thaumaturge OPAC Compat).
 */
@Mod(MagicBalance.MOD_ID)
public final class MagicBalance {
    public static final String MOD_ID = "mintmachine_magic";
    static final Logger LOG = LogUtils.getLogger();

    public MagicBalance(IEventBus modBus) {
        modBus.addListener(ForgeEssences::onModifyDefaultComponents);
        NeoForge.EVENT_BUS.addListener(ForgeTooltips::onTooltip);
    }
}
