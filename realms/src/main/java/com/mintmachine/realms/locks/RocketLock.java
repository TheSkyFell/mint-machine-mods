package com.mintmachine.realms.locks;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.mintmachine.realms.MintMachineRealms;
import com.mintmachine.realms.locks.LockRules.Lock;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Northstar rockets: when the pilot presses launch and Northstar's own checks (fuel, thrusters, heat shielding,
 * navigator) have passed, but before anyone is strapped in, every player inside the rocket must have the destination's
 * advancement. Otherwise the launch doesn't start and everyone aboard is told who needs what. Northstar is reached by
 * reflection (RocketContraptionEntity.getContraption().destination.dimKey(), the same in 0.6.5 and 0.6.6), so this
 * mod doesn't need it to build. Any error lets the launch go ahead and is logged.
 */
public final class RocketLock {
    private RocketLock() {}

    /** True if the launch may go on. */
    public static boolean allow(Object rocketEntity, Player pilot) {
        try {
            if (!(rocketEntity instanceof Entity rocket) || !(rocket.level() instanceof ServerLevel level)) return true;
            ResourceKey<Level> dimension = destination(rocketEntity);
            Optional<Lock> lock = DestinationLocks.lockFor(dimension);
            if (lock.isEmpty()) return true;

            Set<ServerPlayer> aboard = new LinkedHashSet<>();
            if (pilot instanceof ServerPlayer sp) aboard.add(sp);
            aboard.addAll(level.getEntitiesOfClass(ServerPlayer.class, rocket.getBoundingBox()));
            List<ServerPlayer> missing = new ArrayList<>();
            for (ServerPlayer p : aboard) {
                if (!DestinationLocks.has(p, lock.get())) missing.add(p);
            }
            if (missing.isEmpty()) return true;

            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatableWithFallback("mintmachine_realms.lock.rocket_held", "Launch held:").withStyle(ChatFormatting.RED));
            for (ServerPlayer p : missing) {
                lines.add(Component.literal(" - ").append(p.getDisplayName()).append(": ")
                        .append(DestinationLocks.needs(lock.get())).withStyle(ChatFormatting.RED));
            }
            for (ServerPlayer p : aboard) {
                for (Component line : lines) p.sendSystemMessage(line);
                p.playNotifySound(SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 1, 1);
            }
            MintMachineRealms.LOG.info("[Realms] Rocket launch to {} held: {} without {}", lock.get().dimension(),
                    missing.stream().map(p -> p.getGameProfile().getName()).toList(), lock.get().advancement());
            return false;
        } catch (ReflectiveOperationException | RuntimeException e) {
            MintMachineRealms.LOG.error("[Realms] Rocket destination lock failed; letting the launch go", e);
            return true;
        }
    }

    @SuppressWarnings("unchecked")
    static ResourceKey<Level> destination(Object rocketEntity) throws ReflectiveOperationException {
        Object contraption = rocketEntity.getClass().getMethod("getContraption").invoke(rocketEntity);
        if (contraption == null) return null;
        Object destination = contraption.getClass().getField("destination").get(contraption);
        if (destination == null) return null;
        return (ResourceKey<Level>) destination.getClass().getMethod("dimKey").invoke(destination);
    }
}
