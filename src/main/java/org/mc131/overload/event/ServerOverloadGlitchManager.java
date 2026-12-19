package org.mc131.overload.event;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.mc131.overload.Overload;
import org.mc131.overload.effect.ModEffectInit;
import org.mc131.overload.network.OverloadGlitchSyncPayload;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = Overload.MODID)
public class ServerOverloadGlitchManager {
    public record GlitchEntry(int remainingTicks, long seed) {}

    private static final int ROLL_INTERVAL_TICKS = 15 * 20;
    private static final int GLITCH_DURATION_TICKS = 2 * 20;

    private static final Map<UUID, Integer> ROLL_COUNTERS = new ConcurrentHashMap<>();
    private static final Map<UUID, GlitchEntry> ACTIVE_GLITCHES = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        if (server == null) return;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            UUID id = player.getUUID();

            GlitchEntry current = ACTIVE_GLITCHES.get(id);
            if (current != null) {
                int next = current.remainingTicks() - 1;
                if (next <= 0) {
                    ACTIVE_GLITCHES.remove(id);
                    onGlitchStateChanged(player, 0, 0L);
                } else {
                    ACTIVE_GLITCHES.put(id, new GlitchEntry(next, current.seed()));
                }
            }

            if (!player.hasEffect(ModEffectInit.OVERLOADED)) {
                ROLL_COUNTERS.remove(id);
                if (current != null) {
                    ACTIVE_GLITCHES.remove(id);
                    onGlitchStateChanged(player, 0, 0L);
                }
                continue;
            }

            int counter = ROLL_COUNTERS.getOrDefault(id, 0) + 1;
            if (counter >= ROLL_INTERVAL_TICKS) {
                counter = 0;
                if (player.getRandom().nextInt(2) == 0) {
                    triggerFor(player, GLITCH_DURATION_TICKS);
                }
            }
            ROLL_COUNTERS.put(id, counter);
        }
    }

    public static void triggerFor(ServerPlayer player, int durationTicks) {
        long seed = player.getRandom().nextLong();
        GlitchEntry updated = ACTIVE_GLITCHES.compute(player.getUUID(), (uuid, old) -> {
            int nextTicks = old == null ? durationTicks : Math.max(old.remainingTicks(), durationTicks);
            return new GlitchEntry(nextTicks, seed);
        });
        if (updated != null) {
            onGlitchStateChanged(player, updated.remainingTicks(), updated.seed());
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer joiningPlayer)) return;

        for (var entry : ACTIVE_GLITCHES.entrySet()) {
            ServerPlayer target = joiningPlayer.server.getPlayerList().getPlayer(entry.getKey());
            if (target != null) {
                PacketDistributor.sendToPlayer(
                        joiningPlayer,
                        new OverloadGlitchSyncPayload(entry.getKey(), entry.getValue().remainingTicks(), entry.getValue().seed())
                );
            }
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer watcher)) return;
        if (!(event.getTarget() instanceof ServerPlayer target)) return;

        GlitchEntry active = ACTIVE_GLITCHES.get(target.getUUID());
        if (active != null && active.remainingTicks() > 0) {
            PacketDistributor.sendToPlayer(
                    watcher,
                    new OverloadGlitchSyncPayload(target.getUUID(), active.remainingTicks(), active.seed())
            );
        }
    }

    public static boolean isGlitching(UUID playerId) {
        GlitchEntry entry = ACTIVE_GLITCHES.get(playerId);
        return entry != null && entry.remainingTicks() > 0;
    }

    public static GlitchEntry getEntry(UUID playerId) {
        return ACTIVE_GLITCHES.get(playerId);
    }

    private static void onGlitchStateChanged(ServerPlayer player, int remainingTicks, long seed) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(
                player,
                new OverloadGlitchSyncPayload(player.getUUID(), remainingTicks, seed)
        );
    }

    public static void applySync(UUID playerId, int remainingTicks, long seed) {
        if (remainingTicks <= 0) {
            ACTIVE_GLITCHES.remove(playerId);
        } else {
            ACTIVE_GLITCHES.put(playerId, new GlitchEntry(remainingTicks, seed));
        }
    }
}