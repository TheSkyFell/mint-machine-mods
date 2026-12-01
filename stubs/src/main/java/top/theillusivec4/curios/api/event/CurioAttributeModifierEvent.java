package top.theillusivec4.curios.api.event;

import com.google.common.collect.Multimap;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import top.theillusivec4.curios.api.SlotContext;

/** Stub of Curios 9.6.1+1.21.1 (only the methods the mods use). */
public class CurioAttributeModifierEvent extends Event {
    public CurioAttributeModifierEvent(ItemStack stack, SlotContext slotContext, ResourceLocation id,
                                       Multimap<Holder<Attribute>, AttributeModifier> modifiers) {
        throw new AssertionError("stub");
    }

    public SlotContext getSlotContext() {
        throw new AssertionError("stub");
    }

    public ItemStack getItemStack() {
        throw new AssertionError("stub");
    }

    public ResourceLocation getId() {
        throw new AssertionError("stub");
    }

    public boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier) {
        throw new AssertionError("stub");
    }
}
