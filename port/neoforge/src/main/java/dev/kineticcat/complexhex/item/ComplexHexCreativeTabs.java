package dev.kineticcat.complexhex.item;

import at.petrak.hexcasting.common.lib.HexItems;
import dev.kineticcat.complexhex.Complexhex;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ComplexHexCreativeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Complexhex.MOD_ID);
    public static final java.util.function.Supplier<CreativeModeTab> COMPLEXHEX = TABS.register("complexhex",
            () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.complexhex"))
                    .icon(() -> new ItemStack(HexItems.ABACUS.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ComplexHexItems.HEXBOX.get());
                        output.accept(ComplexHexItems.INERT_RECORD.get());
                        output.accept(ComplexHexItems.QUENCHED_RECORD.get());
                    }).build());

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }
}
