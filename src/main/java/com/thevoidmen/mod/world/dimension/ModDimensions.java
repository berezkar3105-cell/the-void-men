package com.thevoidmen.mod.world.dimension;

import com.thevoidmen.mod.TheVoidMenMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

public class ModDimensions {
    public static final ResourceKey<Level> THE_VOID_KEY = ResourceKey.create(
            Registries.DIMENSION,
            new ResourceLocation(TheVoidMenMod.MOD_ID, "the_void")
    );

    public static final ResourceKey<DimensionType> THE_VOID_TYPE = ResourceKey.create(
            Registries.DIMENSION_TYPE,
            new ResourceLocation(TheVoidMenMod.MOD_ID, "the_void")
    );
}
