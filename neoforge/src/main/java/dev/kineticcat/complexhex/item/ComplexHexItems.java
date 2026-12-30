package dev.kineticcat.complexhex.item;

import dev.kineticcat.complexhex.Complexhex;
import dev.kineticcat.complexhex.block.ComplexHexBlocks;
import net.minecraft.world.item.BlockItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ComplexHexItems {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Complexhex.MOD_ID);
    public static final net.neoforged.neoforge.registries.DeferredItem<RecordBlockItem.Inert> INERT_RECORD =
            ITEMS.registerItem("inert_record", properties -> new RecordBlockItem.Inert(ComplexHexBlocks.INERT_RECORD.get(), properties));
    public static final net.neoforged.neoforge.registries.DeferredItem<RecordBlockItem.Quenched> QUENCHED_RECORD =
            ITEMS.registerItem("quenched_record", properties -> new RecordBlockItem.Quenched(ComplexHexBlocks.QUENCHED_RECORD.get(), properties.rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final net.neoforged.neoforge.registries.DeferredItem<BlockItem> HEXBOX = ITEMS.registerSimpleBlockItem(ComplexHexBlocks.HEXBOX);

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
