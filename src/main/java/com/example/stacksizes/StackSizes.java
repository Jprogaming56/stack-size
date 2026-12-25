package com.example.stacksizes;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;

@Mod(StackSizes.ID)
public class StackSizes {
    public static final String ID = "stacksizes";
    private static final Logger LOG = LogManager.getLogger();
    private static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> ITEMS;
    private static final Map<Item, Integer> ORIGINALS = new HashMap<>();
    private static Field stackField;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        ITEMS = b.comment("One entry per item: \"minecraft:item_id=size\", size from 1 to 127.",
                        "Example: \"minecraft:ender_pearl=64\"",
                        "Use the same list on the server and on every client.")
                .defineListAllowEmpty(List.of("items"), () -> List.of(
                        "minecraft:wooden_pickaxe=16",
                        "minecraft:stone_pickaxe=16",
                        "minecraft:iron_pickaxe=16",
                        "minecraft:golden_pickaxe=16",
                        "minecraft:diamond_pickaxe=16",
                        "minecraft:netherite_pickaxe=16"),
                        o -> o instanceof String);
        SPEC = b.build();
    }

    public StackSizes() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SPEC);
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener((ModConfigEvent.Loading e) -> apply(e.getConfig()));
        modBus.addListener((ModConfigEvent.Reloading e) -> apply(e.getConfig()));
        MinecraftForge.EVENT_BUS.addListener(this::splitDamagedStacks);
        MinecraftForge.EVENT_BUS.addListener(this::keepRestOfStack);
    }

    // Found by value (a stick stacks to 64), so no obfuscated field name is needed.
    private static Field stackField() throws IllegalAccessException {
        if (stackField == null) {
            for (Field f : Item.class.getDeclaredFields()) {
                if (f.getType() != int.class || Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                if (f.getInt(Items.STICK) == 64) {
                    stackField = f;
                    break;
                }
            }
        }
        if (stackField == null) throw new IllegalStateException("Stack size field not found");
        return stackField;
    }

    private static synchronized void apply(ModConfig config) {
        if (config.getSpec() != SPEC) return;
        try {
            Field field = stackField();
            for (var entry : ORIGINALS.entrySet()) field.setInt(entry.getKey(), entry.getValue());
            for (String line : ITEMS.get()) applyLine(field, line);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Could not change stack sizes", e);
        }
    }

    private static void applyLine(Field field, String line) throws IllegalAccessException {
        String[] parts = line.split("=");
        ResourceLocation id = parts.length == 2 ? ResourceLocation.tryParse(parts[0].trim()) : null;
        if (id == null || !id.getNamespace().equals("minecraft") || !ForgeRegistries.ITEMS.containsKey(id)) {
            LOG.warn("Skipping bad stack size entry: {}", line);
            return;
        }
        int size;
        try {
            size = Integer.parseInt(parts[1].trim());
        } catch (NumberFormatException e) {
            LOG.warn("Skipping bad stack size entry: {}", line);
            return;
        }
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if ((item instanceof BucketItem && item != Items.BUCKET) || item instanceof SolidBucketItem) {
            LOG.warn("Filled buckets cannot be stacked safely, skipping: {}", line);
            return;
        }
        ORIGINALS.putIfAbsent(item, field.getInt(item));
        field.setInt(item, Math.max(1, Math.min(127, size)));
    }

    // A stack shares one durability bar, so move the unused tools out once one is damaged.
    private void splitDamagedStacks(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level.isClientSide) return;
        Inventory inv = event.player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.getCount() > 1 && stack.isDamaged()) {
                ItemStack fresh = stack.copy();
                fresh.setCount(stack.getCount() - 1);
                fresh.setDamageValue(0);
                stack.setCount(1);
                inv.placeItemBackInInventory(fresh);
            }
        }
    }

    // Vanilla stews and milk assume a stack of 1 and would delete the rest or the container.
    private void keepRestOfStack(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player) || player.getAbilities().instabuild) return;
        ItemStack before = event.getItem();
        if (before.getCount() <= 1) return;
        Item item = before.getItem();
        Item container;
        if (item instanceof BowlFoodItem || item instanceof SuspiciousStewItem) container = Items.BOWL;
        else if (item instanceof MilkBucketItem) container = Items.BUCKET;
        else return;
        ItemStack rest = before.copy();
        rest.shrink(1);
        event.setResultStack(rest);
        if (!player.level.isClientSide) {
            player.getInventory().placeItemBackInInventory(new ItemStack(container));
        }
    }
}
