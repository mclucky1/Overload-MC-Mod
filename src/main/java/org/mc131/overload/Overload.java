package org.mc131.overload;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.mc131.overload.effect.ModEffectInit;
import org.mc131.overload.entity.ModEntityInit;
import org.mc131.overload.item.ModCreativeTabInit;
import org.mc131.overload.item.ModItemInit;
import org.mc131.overload.loot.ModLootModifierInit;
import org.mc131.overload.network.OverloadGlitchSyncPayload;
import org.slf4j.Logger;

import java.util.Random;

@Mod(Overload.MODID)
public class Overload {
    public static final String MODID = "overload";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Random RANDOM = new Random();

    public Overload(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        ModItemInit.ITEMS.register(modEventBus);
        ModEffectInit.MOB_EFFECTS.register(modEventBus);
        ModLootModifierInit.LOOT_MODIFIER_SERIALIZERS.register(modEventBus);
        modEventBus.addListener(this::registerPayloads);
        ModCreativeTabInit.TABS.register(modEventBus);
        ModEntityInit.ENTITIES.register(modEventBus);
    }

    public static Logger getLogger() {
        return LOGGER;
    }

    public static Random getRandom() {
        return RANDOM;
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }

    public void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(
                OverloadGlitchSyncPayload.TYPE,
                OverloadGlitchSyncPayload.STREAM_CODEC,
                OverloadGlitchSyncPayload::handle
        );
    }
}
