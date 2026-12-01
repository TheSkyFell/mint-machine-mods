package com.mintmachine.tweaks.compat;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.event.CurioAttributeModifierEvent;

/**
 * L_Ender's Cataclysm's own "rings" and "waist" Curios slots are folded into the shared "ring" and "belt" slots by data
 * files (kubejs/data/curios/tags/item/ and kubejs/data/mintmachine/curios/slots/). The Ring of Grudged's +10
 * Additional Critical Damage is given by Cataclysm only in a slot named "rings", so this adds the same bonus when it's
 * worn in "ring": Curios posts CurioAttributeModifierEvent whenever it works out a worn curio's modifiers (and for the
 * tooltip). Only loaded when Curios is installed. Was curios_slot_merge.js.
 */
public final class CuriosSlotMerge {
    private CuriosSlotMerge() {}

    private static final String RING = "cataclysm:ring_of_grudged";
    private static final String SLOT = "ring";
    private static final ResourceLocation ATTRIBUTE = ResourceLocation.parse("cataclysm:additional_critical_damage");
    /** Cataclysm's own value (ModItems: withAttributes("rings", ADDITIONAL_CRITICAL_DAMAGE, 10, ADD_VALUE)). */
    private static final double BONUS = 10;

    private static boolean looked;
    private static Holder<Attribute> attribute;

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, CurioAttributeModifierEvent.class, CuriosSlotMerge::onModifiers);
    }

    private static void onModifiers(CurioAttributeModifierEvent event) {
        SlotContext ctx = event.getSlotContext();
        if (!SLOT.equals(ctx.identifier())) return;
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !RING.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())) return;
        if (!looked) {
            looked = true;
            attribute = BuiltInRegistries.ATTRIBUTE.getHolder(ATTRIBUTE).map(h -> (Holder<Attribute>) h).orElse(null);
            if (attribute == null) PackTweaks.LOG.error("[Pack Tweaks] {} is not registered; the Ring of Grudged gets no bonus in the ring slot", ATTRIBUTE);
        }
        if (attribute == null) return;
        // One id per ring slot, so two rings in two slots both count (as they did in Cataclysm's two slots)
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("mintmachine", "ring_of_grudged_" + SLOT + "_" + ctx.index());
        event.addModifier(attribute, new AttributeModifier(id, BONUS, AttributeModifier.Operation.ADD_VALUE));
    }
}
