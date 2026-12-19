package org.mc131.overload.event;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.mc131.overload.Overload;
import org.mc131.overload.effect.ModEffectInit;

@EventBusSubscriber(modid = Overload.MODID)
public class OverloadedActionConsequences {
    private static final float NO_AI_CHANCE = 0.1F;
    private static final float BLINDNESS_CHANCE = 0.15F;

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) return;

        if (!(event.getSource().getEntity() instanceof Player player)) return;
        if (!player.hasEffect(ModEffectInit.OVERLOADED)) return;

        if (target.getRandom().nextFloat() < BLINDNESS_CHANCE) {
            target.addEffect(new MobEffectInstance(
                    MobEffects.BLINDNESS,
                    5*20,
                    0,
                    false,
                    true
            ));
        }

        if (!(target instanceof Mob mob)) return;

        if (mob.isNoAi()) return;
        if (target.getRandom().nextFloat() <= NO_AI_CHANCE) mob.setNoAi(true);
    }
}
