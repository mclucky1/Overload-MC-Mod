package org.mc131.overload.item;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.mc131.overload.Overload;
import org.mc131.overload.effect.ModEffectInit;

public class ModItemInit {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Overload.MODID);

    public static final DeferredItem<Item> REALITY_GEM =
            ITEMS.registerItem(
                    "reality_gem",
                    Item::new,
                    new Item.Properties()
                            .stacksTo(64)
                            .fireResistant()
                            .rarity(Rarity.EPIC)
            );

    public static final DeferredItem<Item> PLAYER_COMPASS =
            ITEMS.registerItem(
                    "player_compass",
                    PlayerCompass::new,
                    new Item.Properties()
                            .stacksTo(1)
            );

    public static final DeferredItem<Item> REALITY_GEM_SANDWICH =
            ITEMS.registerItem("reality_gem_sandwich",
                    properties -> new Item(properties.food(
                            new FoodProperties.Builder()
                                    .nutrition(4)
                                    .saturationModifier(0.3F)
                                    .effect(() -> new MobEffectInstance(
                                            ModEffectInit.OVERLOADED,
                                            -1,
                                            0,
                                            true,
                                            false,
                                            true
                                    ), 1.0F)
                                    .alwaysEdible()
                                    .build()
                    )),
                    new Item.Properties()
                            .stacksTo(64)
                            .rarity(Rarity.EPIC)
            );

    public static final DeferredItem<Item> GEM_EXTRACTOR =
            ITEMS.registerItem("gem_extractor",
                    GemExtractor::new,
                    new Item.Properties()
                            .stacksTo(1)
                            .durability(100)
            );
}
