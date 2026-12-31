package com.techhelper.command;

import com.mojang.brigadier.context.CommandContext;
import com.techhelper.TechHelperConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * {@code /techhelper status}: prints which optional integrations are present and which feature
 * toggles are on. Read-only diagnostics, no permissions beyond the usual command level 0.
 */
public final class TechHelperCommand {
    private static final ResourceLocation FLUX_DUST = ResourceLocation.fromNamespaceAndPath("fluxnetworks", "flux_dust");
    private static final ResourceLocation CANTEEN = ResourceLocation.fromNamespaceAndPath("mekanism", "canteen");
    private static final ResourceLocation FLUX_DUST_RECIPE = ResourceLocation.fromNamespaceAndPath("tech_helper", "flux_dust_crafting");

    private TechHelperCommand() {
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("techhelper")
                .then(Commands.literal("status").executes(TechHelperCommand::status)));
    }

    private static int status(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        boolean fluxNetworks = ModList.get().isLoaded("fluxnetworks");
        boolean mekanism = ModList.get().isLoaded("mekanism");
        boolean sophisticatedCore = ModList.get().isLoaded("sophisticatedcore");
        source.sendSuccess(() -> Component.literal("Tech Helper status (NeoForge 1.21.1)"), false);
        boolean recipeLoaded = source.getServer().getRecipeManager().byKey(FLUX_DUST_RECIPE).isPresent();
        source.sendSuccess(() -> Component.literal("  fluxnetworks loaded: " + fluxNetworks
                + ", flux dust registered: " + BuiltInRegistries.ITEM.containsKey(FLUX_DUST)
                + ", recipe flux_dust_crafting enabled: " + TechHelperConfig.isFeatureEnabled("flux_dust_crafting")
                + ", recipe loaded: " + recipeLoaded), false);
        source.sendSuccess(() -> Component.literal("  mekanism loaded: " + mekanism
                + ", canteen registered: " + BuiltInRegistries.ITEM.containsKey(CANTEEN)
                + ", feeding bridge enabled: " + TechHelperConfig.canteenBridgeEnabled()
                + " (canteenFoodNutrition=" + TechHelperConfig.canteenFoodNutrition() + ")"), false);
        source.sendSuccess(() -> Component.literal("  mekanism fast item output enabled: " + TechHelperConfig.fastMekanismItemOutput()
                + " (interval=" + TechHelperConfig.mekanismItemOutputInterval() + " ticks)"), false);
        source.sendSuccess(() -> Component.literal("  sophisticatedcore loaded: " + sophisticatedCore), false);
        return 1;
    }
}
