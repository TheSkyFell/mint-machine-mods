package com.mintmachine.magic;

import org.slf4j.Logger;

import com.mintmachine.magic.twilight.TwilightHooks;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Create: Mint &amp; Machine's own magic choices (ported from the pack's KubeJS scripts so a world loads faster):
 * <ul>
 * <li>{@link ForgeEssences}: Hephaestus Forge values for other schools' items (config/mintmachine_magic/forge_essences.json),
 * shown in their tooltips by {@link ForgeTooltips}.</li>
 * <li>Recipes (data in this jar): Forbidden &amp; Arcanus and Thaumaturge ores through Botania's Orechid, Create's Crushing
 * Wheels, Millstone and Mixer and Ars Nouveau's Crush; Enchanted's Quicklime from Hearth &amp; Timber's.</li>
 * <li>Recipe edit files for Pack Tweaks (data in this jar): no starmetal seeds; Enchanted's own Quicklime smelting off.</li>
 * <li>{@link com.mintmachine.magic.twilight.TwilightPortal}: a Twilight Forest portal also takes a mix of flowers and a
 * Mana Pool's worth of mana (config/mintmachine_magic/twilight_portal.json).</li>
 * </ul>
 * Pieces other packs could use live in their own mods (Botania &amp; Ars Nouveau Balance, Thaumaturge OPAC Compat).
 */
@Mod(MagicBalance.MOD_ID)
public final class MagicBalance {
    public static final String MOD_ID = "mintmachine_magic";
    public static final Logger LOG = LogUtils.getLogger();

    public MagicBalance(IEventBus modBus) {
        modBus.addListener(ForgeEssences::onModifyDefaultComponents);
        NeoForge.EVENT_BUS.addListener(ForgeTooltips::onTooltip);
        modBus.addListener(FMLCommonSetupEvent.class, e -> {
            if (!ModList.get().isLoaded("twilightforest") || !ModList.get().isLoaded("botania")) return;
            if (TwilightHooks.found() > 0) LOG.info("[Magic Balance] Twilight Forest portal price in place (flowers and mana)");
            else LOG.error("[Magic Balance] Twilight Forest portal hook did not land (TFPortalBlock.tryToCreatePortal changed?): portals only need Twilight Forest's own rules");
        });
    }
}
