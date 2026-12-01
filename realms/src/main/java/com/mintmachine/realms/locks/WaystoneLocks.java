package com.mintmachine.realms.locks;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.mintmachine.realms.MintMachineRealms;
import com.mintmachine.realms.locks.LockRules.Lock;

import net.blay09.mods.waystones.api.WaystoneTeleportContext;
import net.blay09.mods.waystones.api.WaystonesAPI;
import net.blay09.mods.waystones.api.requirement.ConditionResolver;
import net.blay09.mods.waystones.api.requirement.ParameterSerializer;
import net.blay09.mods.waystones.api.requirement.RequirementFunction;
import net.blay09.mods.waystones.api.requirement.RequirementType;
import net.blay09.mods.waystones.api.requirement.WarpRequirement;
import net.blay09.mods.waystones.api.requirement.WarpRequirementsContext;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Waystones (21.1.47): every teleport it makes (waystone, sharestone, warp plate, bound scroll, Twinbound Feather)
 * goes through the warpRequirements list in config/waystones-common.toml. This adds two entries to Waystones' own
 * registry for that list, used together as
 * {@code "[mintmachine_realms:destination_locked] mintmachine_realms:destination_lock()"}:
 * <ul>
 * <li>the condition {@code destination_locked}: the teleporting player lacks the target dimension's advancement;</li>
 * <li>the requirement {@code destination_lock()}: can't be paid, so the waystone list greys the entry out with
 * "Locked: needs ..." in red, and the server refuses the teleport (with that line on the action bar).</li>
 * </ul>
 * Waystones checks a line's conditions right before it applies the line's requirement, on the same thread, so the
 * condition hands the lock it found to the requirement through a thread-local.
 */
public final class WaystoneLocks {
    private WaystoneLocks() {}

    /** The (empty) parameter of both entries. */
    public record LockParameter() {}

    static final ResourceLocation REQUIREMENT = ResourceLocation.fromNamespaceAndPath(MintMachineRealms.MOD_ID, "destination_lock");
    static final ResourceLocation CONDITION = ResourceLocation.fromNamespaceAndPath(MintMachineRealms.MOD_ID, "destination_locked");
    private static final ThreadLocal<Lock> FOUND = new ThreadLocal<>();
    /** Warp plates ask every tick while someone stands on them: one action-bar line per player per 2 seconds. */
    private static final Map<UUID, Long> lastMessage = new ConcurrentHashMap<>();

    public static void register() {
        WaystonesAPI.registerParameterSerializer(new ParameterSerializer<LockParameter>() {
            @Override
            public Class<LockParameter> getType() {
                return LockParameter.class;
            }

            @Override
            public LockParameter deserialize(String value) {
                return new LockParameter();
            }
        });
        WaystonesAPI.registerRequirementType(new RequirementType<LockedRequirement>() {
            @Override
            public ResourceLocation getId() {
                return REQUIREMENT;
            }

            @Override
            public LockedRequirement createInstance() {
                return new LockedRequirement();
            }
        });
        WaystonesAPI.registerConditionPredicate(new ConditionResolver<LockParameter>() {
            @Override
            public ResourceLocation getId() {
                return CONDITION;
            }

            @Override
            public Class<LockParameter> getParameterType() {
                return LockParameter.class;
            }

            @Override
            public boolean matches(WaystoneTeleportContext context, LockParameter parameters) {
                FOUND.remove();
                try {
                    Entity entity = context.getEntity();
                    if (!(entity instanceof Player player)) return false;
                    Optional<Lock> lock = DestinationLocks.lockFor(context.getTargetWaystone().getDimension());
                    if (lock.isEmpty() || DestinationLocks.has(player, lock.get())) return false;
                    FOUND.set(lock.get());
                    return true;
                } catch (RuntimeException e) {
                    MintMachineRealms.LOG.error("[Realms] Waystones destination lock failed; not locking", e);
                    return false;
                }
            }
        });
        WaystonesAPI.registerRequirementModifier(new RequirementFunction<LockedRequirement, LockParameter>() {
            @Override
            public ResourceLocation getId() {
                return REQUIREMENT;
            }

            @Override
            public ResourceLocation getRequirementType() {
                return REQUIREMENT;
            }

            @Override
            public Class<LockParameter> getParameterType() {
                return LockParameter.class;
            }

            @Override
            public boolean isEnabled() {
                return true;
            }

            @Override
            public LockedRequirement apply(LockedRequirement requirement, WarpRequirementsContext context, LockParameter parameters) {
                Lock lock = FOUND.get();
                FOUND.remove();
                if (lock != null) requirement.lock = lock;
                return requirement;
            }
        });
        MintMachineRealms.LOG.info("[Realms] Waystones destination lock registered (needs the warpRequirements line {} )",
                "\"[mintmachine_realms:destination_locked] mintmachine_realms:destination_lock()\"");
    }

    /** A cost nobody can pay while the lock is there. Without a lock (used on its own) it costs nothing. */
    static final class LockedRequirement implements WarpRequirement {
        Lock lock;

        @Override
        public boolean canAfford(Player player) {
            if (lock == null) return true;
            if (player instanceof ServerPlayer sp) {
                long now = System.currentTimeMillis();
                Long last = lastMessage.get(sp.getUUID());
                if (last == null || now - last > 2000) {
                    lastMessage.put(sp.getUUID(), now);
                    sp.displayClientMessage(DestinationLocks.needs(lock).withStyle(ChatFormatting.RED), true);
                }
            }
            return false;
        }

        @Override
        public void consume(Player player) {}

        @Override
        public void rollback(Player player) {}

        @Override
        public void appendHoverText(Player player, List<Component> tooltip) {
            if (lock != null) tooltip.add(DestinationLocks.needs(lock).withStyle(ChatFormatting.RED));
        }

        @Override
        public boolean isEmpty() {
            return lock == null;
        }
    }
}
