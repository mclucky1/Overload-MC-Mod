package org.mc131.overload.item;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.mc131.overload.Overload;

public class ModCreativeTabInit {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Overload.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> OVERLOAD_TAB =
            TABS.register("overload", () -> CreativeModeTab.builder()
                    .title(Component.translatable("creativetab." + Overload.MODID + ".overload"))
                    .icon(() -> new ItemStack(ModItemInit.REALITY_GEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItemInit.REALITY_GEM.get());
                        output.accept(ModItemInit.REALITY_GEM_SANDWICH.get());
                        output.accept(ModItemInit.GEM_EXTRACTOR.get());
                        output.accept(ModItemInit.PLAYER_COMPASS.get());
                    })
                    .build()
            );
}
