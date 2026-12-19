package org.mc131.overload.effect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.mc131.overload.Overload;

public class ModEffectInit {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, Overload.MODID);

    public static final DeferredHolder<MobEffect, OverloadedEffect> OVERLOADED =
            MOB_EFFECTS.register("overloaded", () ->
                    new OverloadedEffect(MobEffectCategory.BENEFICIAL, 0xFFFFFF));
}
