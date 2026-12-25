package com.example.stacksizes.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Vanilla saves the count as a byte (max 127). Larger counts are saved as an int.
@Mixin(ItemStack.class)
public abstract class ItemStackSaveMixin {
    @Inject(method = "save", at = @At("RETURN"))
    private void stacksizes$saveCount(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        int count = ((ItemStack) (Object) this).getCount();
        if (count > 127) cir.getReturnValue().putInt("Count", count);
    }

    @Inject(method = "<init>(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("RETURN"))
    private void stacksizes$loadCount(CompoundTag tag, CallbackInfo ci) {
        int count = tag.getInt("Count");
        if (count > 127) ((ItemStack) (Object) this).setCount(count);
    }
}
