package com.example.stacksizes;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StackSizes.ID)
public class SmokeTest {
    private static void check(String name, int got, int want) {
        System.out.println("SMOKE " + (got == want ? "PASS " : "FAIL ") + name + " " + got);
    }

    @SubscribeEvent
    public static void run(ServerStartedEvent e) {
        ItemStack s = new ItemStack(Items.GUNPOWDER, 999);
        check("item", s.getMaxStackSize(), 999);
        SimpleContainer c = new SimpleContainer(2);
        c.addItem(s.copy());
        check("container", c.getItem(0).getCount(), 999);
        check("slot", new Slot(c, 0, 0, 0).getMaxStackSize(), 999);
        ChestBlockEntity chest = new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        chest.setItem(0, s.copy());
        check("chest", chest.getItem(0).getCount(), 999);
        var player = FakePlayerFactory.getMinecraft(e.getServer().overworld());
        player.getInventory().add(s.copy());
        check("inventory", player.getInventory().getItem(0).getCount(), 999);
        check("save", ItemStack.of(s.save(new CompoundTag())).getCount(), 999);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeItem(s);
        check("network", buf.readItem().getCount(), 999);
        check("normal item", new ItemStack(Items.DIRT).getMaxStackSize(), 64);
        for (int n : new int[] {1, 64, 128, 256, 999}) {
            ItemStack x = new ItemStack(Items.GUNPOWDER, n);
            check("save " + n, ItemStack.of(x.save(new CompoundTag())).getCount(), n);
            FriendlyByteBuf b = new FriendlyByteBuf(Unpooled.buffer());
            b.writeItem(x);
            check("network " + n, b.readItem().getCount(), n);
            check("leftover bytes " + n, b.readableBytes(), 0);
        }
        ChestBlockEntity reloaded = new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        reloaded.load(chest.saveWithoutMetadata());
        check("chest reload", reloaded.getItem(0).getCount(), 999);
        e.getServer().halt(false);
    }
}
