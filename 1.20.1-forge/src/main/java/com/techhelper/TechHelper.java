package com.techhelper;

import com.mojang.logging.LogUtils;
import com.techhelper.recipe.ModRecipes;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Tech Helper (Forge 1.20.1).
 *
 * <p>A small quality-of-life companion for tech mods. Every integration is optional:
 * <ul>
 *   <li>Flux Networks: crafting-table recipe for Flux Dust (8 redstone around obsidian, the obsidian is
 *       returned) plus a furnace recipe (redstone dust to Flux Dust); both are data-driven and only
 *       load when {@code fluxnetworks:flux_dust} exists.</li>
 *   <li>Mekanism + Sophisticated Backpacks/Core: makes the Mekanism Canteen visible to the feeding
 *       upgrade (see {@code com.techhelper.mixin}); the mixin only applies when Mekanism is installed.</li>
 * </ul>
 */
@Mod(TechHelper.MODID)
public class TechHelper {
    public static final String MODID = "tech_helper";
    private static final Logger LOGGER = LogUtils.getLogger();

    public TechHelper() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModRecipes.SERIALIZERS.register(modEventBus);
        LOGGER.info("{} loaded", MODID);
    }
}
