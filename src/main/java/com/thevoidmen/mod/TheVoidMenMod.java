package com.thevoidmen.mod;

import com.thevoidmen.mod.config.VoidConfig;
import com.thevoidmen.mod.network.VoidNetwork;
import com.thevoidmen.mod.registry.ModBlocks;
import com.thevoidmen.mod.registry.ModCreativeTabs;
import com.thevoidmen.mod.registry.ModEntities;
import com.thevoidmen.mod.registry.ModItems;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(TheVoidMenMod.MOD_ID)
public class TheVoidMenMod {
    public static final String MOD_ID = "thevoidmen";

    public TheVoidMenMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModEntities.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, VoidConfig.COMMON_SPEC);
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, VoidConfig.CLIENT_SPEC);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(VoidNetwork::register);
    }
}
