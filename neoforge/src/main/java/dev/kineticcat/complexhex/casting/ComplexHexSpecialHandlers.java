package dev.kineticcat.complexhex.casting;

import at.petrak.hexcasting.api.casting.castables.SpecialHandler;
import dev.kineticcat.complexhex.casting.actions.mathematics.longs.SpecialHandlerLongLiteral;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

import static dev.kineticcat.complexhex.Complexhex.id;

public class ComplexHexSpecialHandlers {
    private static final Map<Identifier, SpecialHandler.Factory<?>> SPECIAL_HANDLERS = new LinkedHashMap<>();

    public static final SpecialHandler.Factory<SpecialHandlerLongLiteral> LONG = make("long",
            new SpecialHandlerLongLiteral.Factory());

    private static <T extends SpecialHandler> SpecialHandler.Factory<T> make(String name,
                                                                             SpecialHandler.Factory<T> handler) {
        var old = SPECIAL_HANDLERS.put(id(name), handler);
        if (old != null) {
            throw new IllegalArgumentException("Typo? Duplicate id " + name);
        }
        return handler;
    }

//    public static void register(BiConsumer<SpecialHandler.Factory<?>, Identifier> r) {
//        for (var e : SPECIAL_HANDLERS.entrySet()) {
//            r.accept(e.getValue(), e.getKey());
//        }
//    }
    public static void register(DeferredRegister<SpecialHandler.Factory<?>> registry) {
        SPECIAL_HANDLERS.forEach((id, entry) -> registry.register(id.getPath(), () -> entry));
    }
}