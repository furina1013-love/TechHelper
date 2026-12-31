package com.techhelper;

import com.mojang.logging.LogUtils;
import com.techhelper.compat.CanteenCompat;
import com.techhelper.recipe.ModRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.slf4j.Logger;

/**
 * Tech Helper (NeoForge 1.21.1).
 *
 * <p>Optional, data-driven quality-of-life additions for tech mods:
 * <ul>
 *   <li>Flux Networks: crafting-table recipe for Flux Dust (8 redstone around obsidian, the obsidian is
 *       returned) plus a furnace recipe (redstone dust to Flux Dust); both only load when
 *       {@code fluxnetworks:flux_dust} exists.</li>
 *   <li>Mekanism + Sophisticated Backpacks/Core: the feeding upgrade only sees food items, while the
 *       Mekanism Canteen is a fluid container. On 1.21.1 the food view is a default data component, so
 *       we add a synthetic {@code minecraft:food} component to the canteen when Mekanism is present.
 *       Mekanism's own {@code use()} already returns {@code InteractionResult.CONSUME}, which is what
 *       the feeding upgrade expects, so no bytecode patch is needed on this version.</li>
 * </ul>
 */
@Mod(TechHelper.MODID)
public class TechHelper {
    public static final String MODID = "tech_helper";
    private static final Logger LOGGER = LogUtils.getLogger();

    public TechHelper(IEventBus modEventBus) {
        ModRecipes.SERIALIZERS.register(modEventBus);
        modEventBus.addListener(TechHelper::onModifyDefaultComponents);
        LOGGER.info("{} loaded", MODID);
    }

    private static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        if (!ModList.get().isLoaded("mekanism")) {
            return;
        }
        Item canteen = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("mekanism", "canteen"));
        if (canteen == null) {
            return;
        }
        event.modify(canteen, builder -> builder.set(DataComponents.FOOD, CanteenCompat.CANTEEN_FOOD));
        LOGGER.info("Exposed mekanism:canteen to food-aware upgrades (synthetic food component)");
    }
}
