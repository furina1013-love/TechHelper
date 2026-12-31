package com.techhelper.mixin;

import com.techhelper.TechHelperConfig;
import com.techhelper.compat.CanteenCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the stack-aware food lookup {@code IItemExtension#getFoodProperties(ItemStack, LivingEntity)}
 * (used by the Sophisticated Backpacks feeding upgrade) return the canteen's dynamic food view on
 * 1.21.1, where the default implementation only reads the static {@code minecraft:food} component.
 * When the bridge is switched off in the config the canteen's food view is hidden again (the
 * component added at registration only disappears after a restart).
 */
@Mixin(IItemExtension.class)
public interface IItemExtensionMixin {
    @Inject(method = "getFoodProperties", at = @At("HEAD"), cancellable = true, remap = false)
    default void techhelper$dynamicCanteenFood(ItemStack stack, LivingEntity entity,
                                               CallbackInfoReturnable<FoodProperties> cir) {
        if (CanteenCompat.isCanteenItem(stack)) {
            cir.setReturnValue(TechHelperConfig.canteenBridgeEnabled() ? CanteenCompat.foodProperties(stack) : null);
        }
    }
}
