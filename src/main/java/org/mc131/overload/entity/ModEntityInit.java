package org.mc131.overload.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.mc131.overload.Overload;

import java.util.function.Supplier;

public class ModEntityInit {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(
                    Registries.ENTITY_TYPE,
                    Overload.MODID
            );

    public static final Supplier<EntityType<OverloadedBlockPhaseMarker>> OVERLOADED_BLOCK_PHASE_MARKER =
            ENTITIES.register("overloaded_block_phase_marker",
                    () -> EntityType.Builder
                            .<OverloadedBlockPhaseMarker>of(
                                    OverloadedBlockPhaseMarker::new,
                                    MobCategory.MISC
                            )
                            .sized(0.1f, 0.1f)
                            .clientTrackingRange(200)
                            .updateInterval(1)
                            .build("overloaded_block_phase_marker")
            );
}
