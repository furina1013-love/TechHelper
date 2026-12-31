package com.techhelper;

import com.mojang.logging.LogUtils;
import com.techhelper.command.TechHelperCommand;
import com.techhelper.compat.CanteenCompat;
import com.techhelper.recipe.ModRecipes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.slf4j.Logger;

/**
 * Tech Helper (NeoForge 1.21.1).
 *
 * <p>Optional, data-driven quality-of-life additions for tech mods:
 * <ul>
 *   <li>Flux Networks: crafting-table recipe for Flux Dust (8 redstone around obsidian, the obsidian is
 *       returned); it only loads when {@code fluxnetworks:flux_dust} exists. The recipe can be
 *       toggled from the mod's common config and overridden by any datapack (id
 *       {@code tech_helper:flux_dust_crafting}).</li>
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

    public TechHelper(IEventBus modEventBus, ModContainer modContainer) {
        ModRecipes.SERIALIZERS.register(modEventBus);
        ModRecipes.CONDITION_SERIALIZERS.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.COMMON, TechHelperConfig.SPEC);
        modEventBus.addListener(TechHelper::onModifyDefaultComponents);
        NeoForge.EVENT_BUS.addListener(TechHelperCommand::onRegisterCommands);
        LOGGER.info("{} loaded", MODID);
    }

    private static void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        if (!ModList.get().isLoaded("mekanism") || !TechHelperConfig.canteenBridgeEnabled()) {
            return;
        }
        Item canteen = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("mekanism", "canteen"));
        if (canteen == null) {
            return;
        }
        event.modify(canteen, builder -> builder.set(DataComponents.FOOD, CanteenCompat.foodProperties()));
        LOGGER.info("Exposed mekanism:canteen to food-aware upgrades (synthetic food component)");
    }
}
