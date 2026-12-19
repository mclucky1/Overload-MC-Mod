package org.mc131.overload.client;

import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.LodestoneTracker;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.mc131.overload.Overload;
import org.mc131.overload.client.renderer.OverloadedBlockPhaseMarkerRenderer;
import org.mc131.overload.entity.ModEntityInit;
import org.mc131.overload.item.ModItemInit;

@EventBusSubscriber(modid = Overload.MODID, value = Dist.CLIENT)
public class ModClientEvents {
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    ModItemInit.PLAYER_COMPASS.get(),
                    ResourceLocation.withDefaultNamespace("angle"),
                    new CompassItemPropertyFunction((level, stack, entity) -> {
                        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
                        if (tracker != null && tracker.target().isPresent()) {
                            return tracker.target().get();
                        }
                        return null;
                    })
            );
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModEntityInit.OVERLOADED_BLOCK_PHASE_MARKER.get(),
                OverloadedBlockPhaseMarkerRenderer::new
        );
    }
}
