package com.benbenlaw.portals.api;

import java.util.function.Consumer;
import java.util.function.Function;

import com.benbenlaw.portals.util.ShouldTeleport;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Stub of BBL Portals 1.2.2 (only the methods the mods use). */
public class CustomPortalBuilder {
    private CustomPortalBuilder() {}

    public static CustomPortalBuilder beginPortal() {
        throw new AssertionError("stub");
    }

    public void registerPortal() {
        throw new AssertionError("stub");
    }

    public CustomPortalBuilder frameBlock(Block block) {
        throw new AssertionError("stub");
    }

    public CustomPortalBuilder destDimID(ResourceLocation dimID) {
        throw new AssertionError("stub");
    }

    public CustomPortalBuilder tintColor(int color) {
        throw new AssertionError("stub");
    }

    public CustomPortalBuilder lightWithItem(Item item) {
        throw new AssertionError("stub");
    }

    public CustomPortalBuilder returnDim(ResourceLocation returnDimID, boolean onlyIgniteInReturnDim) {
        throw new AssertionError("stub");
    }

    public CustomPortalBuilder registerBeforeTPEvent(Function<Entity, ShouldTeleport> event) {
        throw new AssertionError("stub");
    }

    public CustomPortalBuilder registerPostTPEvent(Consumer<Entity> event) {
        throw new AssertionError("stub");
    }
}
