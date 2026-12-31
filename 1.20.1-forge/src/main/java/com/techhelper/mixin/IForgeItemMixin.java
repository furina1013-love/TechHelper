package com.techhelper.mixin;

import com.techhelper.compat.CanteenCompat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes the stack-aware food lookup {@code IForgeItem#getFoodProperties(ItemStack, LivingEntity)}
 * (used by the Sophisticated Backpacks feeding upgrade) return the canteen's dynamic food view.
 * The interface default has no access to the stack's fluid amount, so it cannot do this itself.
 * Only the canteen item is affected; everything else keeps the vanilla default.
 */
@Mixin(IForgeItem.class)
public interface IForgeItemMixin {
    @Inject(method = "getFoodProperties", at = @At("HEAD"), cancellable = true, remap = false)
    default void techhelper$dynamicCanteenFood(ItemStack stack, LivingEntity entity,
                                               CallbackInfoReturnable<FoodProperties> cir) {
        if (CanteenCompat.isCanteen(stack)) {
            cir.setReturnValue(CanteenCompat.foodProperties(stack));
        }
    }
}
