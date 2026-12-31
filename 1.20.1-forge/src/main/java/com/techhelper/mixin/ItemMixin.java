package com.techhelper.mixin;

import com.techhelper.compat.CanteenCompat;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Gives the Mekanism Canteen a food view on 1.20.1, where food properties live on the {@link Item}
 * instance instead of a data component. Only the canteen item is affected (matched by registry id).
 */
@Mixin(Item.class)
public abstract class ItemMixin {
    @Inject(method = "isEdible", at = @At("HEAD"), cancellable = true)
    private void techhelper$isEdible(CallbackInfoReturnable<Boolean> cir) {
        if (CanteenCompat.isCanteen((Item) (Object) this)) {
            cir.setReturnValue(Boolean.TRUE);
        }
    }

    @Inject(method = "getFoodProperties", at = @At("HEAD"), cancellable = true)
    private void techhelper$getFoodProperties(CallbackInfoReturnable<FoodProperties> cir) {
        if (CanteenCompat.isCanteen((Item) (Object) this)) {
            cir.setReturnValue(CanteenCompat.foodProperties());
        }
    }
}
