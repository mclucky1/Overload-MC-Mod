package org.mc131.overload.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.mc131.overload.Overload;
import org.mc131.overload.effect.ModEffectInit;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = Overload.MODID)
public class OverloadedEffectEvents {
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;

        if (!entity.hasEffect(ModEffectInit.OVERLOADED)) return;

        DamageSource source = event.getSource();

        if (source.is(DamageTypes.IN_WALL)) {
            event.setCanceled(true);
            return;
        }

        if (source.is(DamageTypeTags.IS_FALL)) {
            event.setCanceled(true);
            entity.resetFallDistance();
            return;
        }

        if (source.is(DamageTypeTags.IS_DROWNING)) {
            event.setCanceled(true);
            entity.setAirSupply(entity.getMaxAirSupply());
            return;
        }

        if (source.is(DamageTypeTags.IS_FREEZING)) {
            event.setCanceled(true);
            entity.setTicksFrozen(0);
            return;
        }

        if (source.is(DamageTypeTags.IS_FIRE)) {
            event.setCanceled(true);
            entity.clearFire();
        }
    }

    private static final Set<UUID> MILK_CONSUMERS = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, MobEffectInstance> KEPT_EFFECTS_ON_DEATH = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onItemUseFinish(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity().level().isClientSide) return;
        if (!event.getItem().is(Items.MILK_BUCKET)) return;

        UUID uuid = event.getEntity().getUUID();
        MILK_CONSUMERS.add(uuid);
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        MobEffectInstance active = player.getEffect(ModEffectInit.OVERLOADED);
        if (active != null) {
            KEPT_EFFECTS_ON_DEATH.put(player.getUUID(), new MobEffectInstance(
                    ModEffectInit.OVERLOADED,
                    -1,
                    active.getAmplifier(),
                    true,
                    false,
                    true
            ));
        }
    }

    @SubscribeEvent
    public static void onServerTickPost(ServerTickEvent.Post event) {
        if (MILK_CONSUMERS.isEmpty()) return;

        var server = event.getServer();
        if (server == null) return;

        for (UUID uuid : MILK_CONSUMERS) {
            Player player = server.getPlayerList().getPlayer(uuid);
            if (player == null) continue;

            player.addEffect(new MobEffectInstance(
                    ModEffectInit.OVERLOADED,
                    -1,
                    1,
                    true,
                    false,
                    true
            ));
        }
        MILK_CONSUMERS.clear();
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        if (!(event.getEntity() instanceof ServerPlayer newPlayer)) return;

        MobEffectInstance saved = KEPT_EFFECTS_ON_DEATH.remove(newPlayer.getUUID());
        if (saved != null) newPlayer.addEffect(saved);
    }

    @SubscribeEvent
    public static void onEffectAdded(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!event.getEffectInstance().is(ModEffectInit.OVERLOADED)) return;
        ServerOverloadGlitchManager.triggerFor(player, 40);
    }
}
