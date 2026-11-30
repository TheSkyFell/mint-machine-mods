package com.mintmachine.magic;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/**
 * Keeps the pack's magic schools from undercutting each other.
 * <ul>
 * <li>Ars Nouveau's Volcanic Sourcelink eats one fuel item a second, so it turned a bucket of lava into 1,666 Source in
 * an instant. Now, after eating an item, it waits before the next one, for longer the more Source the item gave:
 * by default a quarter of the time a Botania Endoflame would take to burn the same fuel (one coal every 10 seconds,
 * one lava bucket every 2 minutes). Each item is still worth the same.</li>
 * </ul>
 * Settings: config/mintmachine_magic-common.toml.
 */
@Mod(MagicBalance.MOD_ID)
public final class MagicBalance {
    public static final String MOD_ID = "mintmachine_magic";
    static final Logger LOG = LogUtils.getLogger();

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);

    /** Game time at which a Volcanic Sourcelink may eat its next item; saved with the block. */
    public static final Supplier<AttachmentType<Long>> NEXT_INTAKE = ATTACHMENTS.register("volcanic_next_intake",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build());

    public MagicBalance(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, MagicConfig.SPEC);
        ATTACHMENTS.register(modBus);
    }
}
