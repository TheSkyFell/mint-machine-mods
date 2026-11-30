package com.mintmachine.botaniaars;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Evens out Botania Revived and Ars Nouveau where Botania Revived's link lets mana and Source flow between them.
 * <ul>
 * <li>Growth an Agricarnation buys with mana earns no Agronomic Sourcelink Source (otherwise 5 mana buys growth worth
 * 20 Source, and the link turns that back into several times the mana spent).</li>
 * <li>The Volcanic Sourcelink takes time to work through fuel: after each item it waits, by default, a quarter of the
 * time an Endoflame would burn the same fuel (one coal every 10 seconds, one lava bucket every 2 minutes). Each item
 * is still worth the same.</li>
 * <li>The Mycelial Sourcelink keeps half of each food's Source and eats one food at a time, about as fast as a
 * Gourmaryllis on the same food, instead of one from every stack and pedestal every 2 seconds.</li>
 * <li>The Vitalic Sourcelink pays nothing for a while after each payout (15 s after a death by default), so a mob farm
 * can't run it at any speed.</li>
 * </ul>
 * Settings: config/botania_ars_balance-common.toml.
 */
@Mod(BotaniaArsBalance.MOD_ID)
public final class BotaniaArsBalance {
    public static final String MOD_ID = "botania_ars_balance";

    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MOD_ID);

    /** Game time at which a Volcanic Sourcelink may eat its next item; saved with the block. */
    public static final Supplier<AttachmentType<Long>> NEXT_INTAKE = ATTACHMENTS.register("volcanic_next_intake",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build());

    /** Game time at which a Mycelial Sourcelink may eat its next food; saved with the block. */
    public static final Supplier<AttachmentType<Long>> MYCELIAL_NEXT_INTAKE = ATTACHMENTS.register("mycelial_next_intake",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build());

    /** Game time from which a Vitalic Sourcelink's next payout counts; saved with the block. */
    public static final Supplier<AttachmentType<Long>> VITALIC_NEXT_PAYOUT = ATTACHMENTS.register("vitalic_next_payout",
            () -> AttachmentType.builder(() -> 0L).serialize(Codec.LONG).build());

    public BotaniaArsBalance(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, BalanceConfig.SPEC);
        ATTACHMENTS.register(modBus);
    }
}
