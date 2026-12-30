package dev.kineticcat.complexhex;

import at.petrak.hexcasting.api.HexRegistries;
import dev.kineticcat.complexhex.api.casting.iota.ComplexHexIotaTypes;
import dev.kineticcat.complexhex.api.util.BITHandlers;
import dev.kineticcat.complexhex.casting.ComplexHexSpecialHandlers;
import dev.kineticcat.complexhex.casting.ComplexhexPatternRegistry;
import dev.kineticcat.complexhex.casting.arithmetic.ComplexHexArithmetic;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Complexhex.MOD_ID)
public final class Complexhex {
    public static final String MOD_ID = "complexhex";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public Complexhex(IEventBus bus) {
        var types = DeferredRegister.create(HexRegistries.IOTA_TYPE, MOD_ID);
        ComplexHexIotaTypes.register(types);
        types.register(bus);

        var actions = DeferredRegister.create(HexRegistries.ACTION, MOD_ID);
        ComplexhexPatternRegistry.register(actions);
        actions.register(bus);

        var arithmetic = DeferredRegister.create(HexRegistries.ARITHMETIC, MOD_ID);
        ComplexHexArithmetic.register(arithmetic);
        arithmetic.register(bus);

        var specials = DeferredRegister.create(HexRegistries.SPECIAL_HANDLER, MOD_ID);
        ComplexHexSpecialHandlers.register(specials);
        specials.register(bus);

        dev.kineticcat.complexhex.block.ComplexHexBlocks.register(bus);
        dev.kineticcat.complexhex.item.ComplexHexItems.register(bus);
        dev.kineticcat.complexhex.item.ComplexHexCreativeTabs.register(bus);
        dev.kineticcat.complexhex.block.entity.ComplexHexBlockEntities.register(bus);
        dev.kineticcat.complexhex.entity.ComplexHexEntities.register(bus);

        var sounds = DeferredRegister.create(net.minecraft.core.registries.Registries.SOUND_EVENT, MOD_ID);
        dev.kineticcat.complexhex.util.ComplexHexSounds.registerSounds((sound, id) -> sounds.register(id.getPath(), () -> sound));
        sounds.register(bus);

        BITHandlers.INSTANCE.init();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
