package com.example.stacksizes.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

// Creative mode otherwise rejects stacks above 64.
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class CreativeSlotMixin {
    @ModifyConstant(method = "handleSetCreativeModeSlot", constant = @Constant(intValue = 64))
    private int stacksizes$creativeLimit(int original) {
        return 127;
    }
}
