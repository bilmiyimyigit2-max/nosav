package com.nosavmodu.mixin;

import com.nosavmodu.NoSavState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {
    @Inject(method = "getKnockback", at = @At("RETURN"), cancellable = true)
    private static void nosavmodu$inventoryKnockback(LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        int fromInventory = NoSavState.inventoryKnockbackLevel(entity);
        if (fromInventory > cir.getReturnValueI()) {
            cir.setReturnValue(fromInventory);
        }
    }
}
