package com.techhelper.mixin;

import com.techhelper.TechHelperConfig;
import com.techhelper.compat.CanteenCompat;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Makes the stack-aware food lookup {@code IItemExtension#getFoodProperties(ItemStack, LivingEntity)}
 * (used by the Sophisticated Backpacks feeding upgrade) return the canteen's dynamic food view on
 * 1.21.1, where the default implementation only reads the static {@code minecraft:food} component.
 *
 * <p>Mixin does not support injectors in interface mixins, so this uses {@link Overwrite} and
 * delegates every non-canteen item back to the original default ({@code stack.get(DataComponents.FOOD)}).
 * When the bridge is switched off in the config the canteen's food view is hidden again (the
 * component added at registration only disappears after a restart).
 */
@Mixin(IItemExtension.class)
public interface IItemExtensionMixin {
    /**
     * @author furina1013-love
     * @reason Canteen dynamic food view; non-canteens keep the vanilla default.
     */
    @Overwrite(remap = false)
    default FoodProperties getFoodProperties(ItemStack stack, LivingEntity entity) {
        if (CanteenCompat.isCanteenItem(stack)) {
            return TechHelperConfig.canteenBridgeEnabled() ? CanteenCompat.foodProperties(stack) : null;
        }
        return stack.get(DataComponents.FOOD);
    }
}
