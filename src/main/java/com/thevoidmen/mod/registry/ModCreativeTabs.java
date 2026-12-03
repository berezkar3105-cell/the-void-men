package com.thevoidmen.mod.registry;

import com.thevoidmen.mod.TheVoidMenMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TheVoidMenMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> VOID_TAB = TABS.register("thevoidmen_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.VOID_CORE.get()))
                    .title(Component.translatable("creativetab.thevoidmen"))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.VOID_STONE_ITEM.get());
                        output.accept(ModItems.VOID_TURF_ITEM.get());
                        output.accept(ModItems.VOID_CRYSTAL_ITEM.get());
                        output.accept(ModItems.VOID_TENDRIL_ITEM.get());
                        output.accept(ModItems.VOID_ALTAR_ITEM.get());
                        output.accept(ModItems.VOID_SHARD.get());
                        output.accept(ModItems.VOID_CORE.get());
                        output.accept(ModItems.ABYSSAL_KEY.get());
                        output.accept(ModItems.VOID_MAN_SPAWN_EGG.get());
                    })
                    .build());

    public static void register(IEventBus eventBus) {
        TABS.register(eventBus);
    }
}
