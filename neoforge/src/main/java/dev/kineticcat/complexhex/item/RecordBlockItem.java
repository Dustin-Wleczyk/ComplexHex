package dev.kineticcat.complexhex.item;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Consumer;

public class RecordBlockItem extends BlockItem {
    public RecordBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static class Inert extends RecordBlockItem {
        public Inert(Block block, Properties properties) {
            super(block, properties.overrideDescription("item.complexhex.inert_record"));
        }
    }

    public static class Quenched extends RecordBlockItem implements IotaHolderItem {
        public Quenched(Block block, Properties properties) {
            super(block, properties.overrideDescription("item.complexhex.quenched_record"));
        }

        @Override
        public boolean canPlace(BlockPlaceContext context, BlockState state) {
            return false;
        }

        @Override
        public boolean writeable(ItemStack stack) {
            return true;
        }

        @Override
        public boolean canWrite(ItemStack stack, @Nullable Iota datum) {
            return datum == null || datum instanceof ListIota;
        }

        @Override
        public void writeDatum(ItemStack stack, @Nullable Iota datum) {
            stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), datum);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                    Consumer<Component> lines, TooltipFlag flag) {
            var description = new ArrayList<Component>();
            IotaHolderItem.appendHoverText(this, stack, description, flag);
            description.forEach(lines);
        }
    }
}
