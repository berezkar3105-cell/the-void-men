package com.thevoidmen.mod.registry;

import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.item.AbyssalKeyItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, TheVoidMenMod.MOD_ID);

    public static final RegistryObject<Item> VOID_STONE_ITEM = ITEMS.register("void_stone",
            () -> new BlockItem(ModBlocks.VOID_STONE.get(), new Item.Properties()));

    public static final RegistryObject<Item> VOID_TURF_ITEM = ITEMS.register("void_turf",
            () -> new BlockItem(ModBlocks.VOID_TURF.get(), new Item.Properties()));

    public static final RegistryObject<Item> VOID_CRYSTAL_ITEM = ITEMS.register("void_crystal",
            () -> new BlockItem(ModBlocks.VOID_CRYSTAL.get(), new Item.Properties()));

    public static final RegistryObject<Item> VOID_TENDRIL_ITEM = ITEMS.register("void_tendril",
            () -> new BlockItem(ModBlocks.VOID_TENDRIL.get(), new Item.Properties()));

    public static final RegistryObject<Item> VOID_ALTAR_ITEM = ITEMS.register("void_altar",
            () -> new BlockItem(ModBlocks.VOID_ALTAR.get(), new Item.Properties().rarity(Rarity.RARE)));

    public static final RegistryObject<Item> VOID_SHARD = ITEMS.register("void_shard",
            () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final RegistryObject<Item> VOID_CORE = ITEMS.register("void_core",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE).stacksTo(16)));

    public static final RegistryObject<Item> ABYSSAL_KEY = ITEMS.register("abyssal_key",
            () -> new AbyssalKeyItem(new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));

    public static final RegistryObject<Item> VOID_MAN_SPAWN_EGG = ITEMS.register("void_man_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.VOID_MAN, 0x090410, 0x9d4edd, new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
