package dev.kineticcat.complexhex.block;

import at.petrak.hexcasting.common.lib.HexBlocks;
import dev.kineticcat.complexhex.Complexhex;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ComplexHexBlocks {
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Complexhex.MOD_ID);

    public static final net.neoforged.neoforge.registries.DeferredBlock<RecordBlock.Inert> INERT_RECORD =
            BLOCKS.register("inert_record", key -> new RecordBlock.Inert(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK)
                    .pushReaction(PushReaction.POPPED).setId(ResourceKey.create(Registries.BLOCK, key))));
    public static final net.neoforged.neoforge.registries.DeferredBlock<RecordBlock.Quenched> QUENCHED_RECORD =
            BLOCKS.register("quenched_record", key -> new RecordBlock.Quenched(BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK)
                    .setId(ResourceKey.create(Registries.BLOCK, key))));
    public static final net.neoforged.neoforge.registries.DeferredBlock<HexboxBlock> HEXBOX =
            BLOCKS.register("hexbox", key -> new HexboxBlock(BlockBehaviour.Properties.ofFullCopy(HexBlocks.SLATE_BLOCK.get())
                    .pushReaction(PushReaction.IMMOVEABLE).setId(ResourceKey.create(Registries.BLOCK, key))));

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
    }
}
