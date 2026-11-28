package dev.kineticcat.complexhex.block.entity;

import dev.kineticcat.complexhex.Complexhex;
import dev.kineticcat.complexhex.block.ComplexHexBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ComplexHexBlockEntities {
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Complexhex.MOD_ID);
    public static final java.util.function.Supplier<BlockEntityType<HexboxBlockEntity>> HEXBOX = TYPES.register(
            "hexbox", () -> new BlockEntityType<>(HexboxBlockEntity::new, ComplexHexBlocks.HEXBOX.get()));

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }
}
