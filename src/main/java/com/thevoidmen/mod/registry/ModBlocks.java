package com.thevoidmen.mod.registry;

import com.thevoidmen.mod.TheVoidMenMod;
import com.thevoidmen.mod.block.VoidAltarBlock;
import com.thevoidmen.mod.block.VoidCrystalBlock;
import com.thevoidmen.mod.block.VoidTendrilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, TheVoidMenMod.MOD_ID);

    public static final RegistryObject<Block> VOID_STONE = BLOCKS.register("void_stone",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(2.5F, 8.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.DEEPSLATE)));

    public static final RegistryObject<Block> VOID_TURF = BLOCKS.register("void_turf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.8F, 6.0F)
                    .sound(SoundType.SCULK)));

    public static final RegistryObject<Block> VOID_CRYSTAL = BLOCKS.register("void_crystal",
            () -> new VoidCrystalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(1.5F)
                    .lightLevel(state -> 10)
                    .noOcclusion()
                    .sound(SoundType.AMETHYST)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> VOID_TENDRIL = BLOCKS.register("void_tendril",
            () -> new VoidTendrilBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.WEEPING_VINES)
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> VOID_ALTAR = BLOCKS.register("void_altar",
            () -> new VoidAltarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(4.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 4 + state.getValue(VoidAltarBlock.CHARGE) * 3)
                    .sound(SoundType.LODESTONE)));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
