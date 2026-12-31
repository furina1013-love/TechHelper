package com.techhelper.recipe;

import com.google.gson.JsonObject;
import com.techhelper.TechHelperConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;

/**
 * Recipe condition {@code tech_helper:config_enabled} with an {@code option} field. Lets datapack
 * users toggle a recipe from the mod's own common config (and still override/remove it as usual).
 */
public final class ConfigCondition implements ICondition {
    public static final ResourceLocation ID = new ResourceLocation("tech_helper", "config_enabled");

    private final String option;

    public ConfigCondition(String option) {
        this.option = option;
    }

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public boolean test(IContext context) {
        return TechHelperConfig.isFeatureEnabled(option);
    }

    public static final class Serializer implements IConditionSerializer<ConfigCondition> {
        @Override
        public void write(JsonObject json, ConfigCondition value) {
            json.addProperty("option", value.option);
        }

        @Override
        public ConfigCondition read(JsonObject json) {
            return new ConfigCondition(json.has("option") ? json.get("option").getAsString() : "");
        }

        @Override
        public ResourceLocation getID() {
            return ID;
        }
    }
}
