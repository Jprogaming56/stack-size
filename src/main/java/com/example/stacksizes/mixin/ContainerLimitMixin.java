package com.example.stacksizes.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.vehicle.AbstractMinecartContainer;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;

// Raises the slot limit of vanilla inventories. Each item's own stack size still applies.
@Mixin({Inventory.class, SimpleContainer.class, BaseContainerBlockEntity.class, CraftingContainer.class,
        ResultContainer.class, AbstractMinecartContainer.class, ChestBoat.class})
public abstract class ContainerLimitMixin implements Container {
    @Override
    public int getMaxStackSize() {
        return 999;
    }
}
