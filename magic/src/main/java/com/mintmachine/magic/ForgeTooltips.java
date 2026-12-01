package com.mintmachine.magic;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * "Hephaestus Forge: N Aureal" on every item with a forge value: the ones {@link ForgeEssences} gives a value, and
 * Forbidden &amp; Arcanus's own (Aureal Bottle, Soul, Xpetrified Orb), which don't show it either.
 */
public final class ForgeTooltips {
    private ForgeTooltips() {}

    private static DataComponentType<?> type;
    private static boolean looked;

    static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) return;
        if (!looked) {
            type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(ForgeEssences.COMPONENT);
            looked = true;
        }
        if (type == null || type.codec() == null) return;
        Object value = stack.get(type);
        if (value == null) return;
        JsonElement json = encode(type.codec(), value);
        if (json == null || !json.isJsonObject()) return;
        JsonObject o = json.getAsJsonObject();
        if (!o.has("amount") || !o.has("type")) return;
        int amount = o.get("amount").getAsInt();
        if (amount <= 0) return;
        String name = EssenceTable.displayName(o.get("type").getAsString());
        event.getToolTip().add(Component.literal("Hephaestus Forge: " + amount + " " + name).withStyle(ChatFormatting.GOLD));
    }

    @SuppressWarnings("unchecked")
    private static <T> JsonElement encode(Codec<T> codec, Object value) {
        return codec.encodeStart(JsonOps.INSTANCE, (T) value).result().orElse(null);
    }
}
