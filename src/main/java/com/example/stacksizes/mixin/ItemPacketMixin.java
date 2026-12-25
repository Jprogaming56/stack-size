package com.example.stacksizes.mixin;

import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Same layout as Forge's, except the count is a VarInt instead of a byte.
@Mixin(FriendlyByteBuf.class)
public abstract class ItemPacketMixin {
    @Inject(method = "writeItemStack", at = @At("HEAD"), cancellable = true, remap = false)
    private void stacksizes$write(ItemStack stack, boolean limitedTag, CallbackInfoReturnable<FriendlyByteBuf> cir) {
        FriendlyByteBuf buf = (FriendlyByteBuf) (Object) this;
        if (stack.isEmpty()) {
            buf.writeBoolean(false);
        } else {
            buf.writeBoolean(true);
            Item item = stack.getItem();
            buf.writeId(Registry.ITEM, item);
            buf.writeVarInt(stack.getCount());
            CompoundTag tag = null;
            if (item.isDamageable(stack) || item.shouldOverrideMultiplayerNbt()) {
                tag = limitedTag ? stack.getShareTag() : stack.getTag();
            }
            buf.writeNbt(tag);
        }
        cir.setReturnValue(buf);
    }

    @Inject(method = "readItem", at = @At("HEAD"), cancellable = true)
    private void stacksizes$read(CallbackInfoReturnable<ItemStack> cir) {
        FriendlyByteBuf buf = (FriendlyByteBuf) (Object) this;
        if (!buf.readBoolean()) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        Item item = buf.readById(Registry.ITEM);
        ItemStack stack = new ItemStack(item, buf.readVarInt());
        stack.readShareTag(buf.readNbt());
        cir.setReturnValue(stack);
    }
}
