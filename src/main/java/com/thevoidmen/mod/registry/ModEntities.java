package com.thevoidmen.mod.registry;

import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.entity.VoidManEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, TheVoidMenMod.MOD_ID);

    public static final RegistryObject<EntityType<VoidManEntity>> VOID_MAN = ENTITIES.register("void_man",
            () -> EntityType.Builder.of(VoidManEntity::new, MobCategory.MONSTER)
                    .sized(0.85F, 3.2F)
                    .clientTrackingRange(10)
                    .build(new ResourceLocation(TheVoidMenMod.MOD_ID, "void_man").toString()));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}
