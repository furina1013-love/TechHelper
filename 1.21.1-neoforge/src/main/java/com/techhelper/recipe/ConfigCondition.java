package com.techhelper.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.techhelper.TechHelperConfig;
import net.neoforged.neoforge.common.conditions.ICondition;

/**
 * Recipe condition {@code tech_helper:config_enabled} with an {@code option} field. Lets datapack
 * users toggle a recipe from the mod's own common config (and still override/remove it as usual).
 */
public record ConfigCondition(String option) implements ICondition {
    public static final MapCodec<ConfigCondition> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(Codec.STRING.fieldOf("option").forGetter(ConfigCondition::option))
                    .apply(instance, ConfigCondition::new));

    @Override
    public boolean test(IContext context) {
        return TechHelperConfig.isFeatureEnabled(option);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
