package dev.kineticcat.complexhex.api.casting.iota;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.common.lib.hex.HexIotaTypes;
import dev.kineticcat.complexhex.Complexhex;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

public class ComplexHexIotaTypes {
    private static final Map<Identifier, IotaType<?>> TYPES = new LinkedHashMap<>();

    public static void register(DeferredRegister<IotaType<?>> registry) {
        TYPES.forEach((id, entry) -> registry.register(id.getPath(), () -> entry));
    }

    public static final IotaType<ComplexNumberIota> COMPLEXNUMBER = type("complexnumber", ComplexNumberIota.TYPE);
    public static final IotaType<QuaternionIota> QUATERNION = type("quaternion", QuaternionIota.TYPE);
    public static final IotaType<BubbleIota> BUBBLE = type("bubble", BubbleIota.TYPE);
    public static final IotaType<LongIota> LONG = type("long", LongIota.TYPE);
    public static final IotaType<ExprIota> EXPR = type("expr", ExprIota.TYPE);



    private static <U extends Iota, T extends IotaType<U>> T type(String name, T type) {
        IotaType<?> old = TYPES.put(Identifier.fromNamespaceAndPath(Complexhex.MOD_ID, name), type);
        if (old != null) {
            throw new IllegalArgumentException("duplicate id :" + name + ", dingus");
        }
        return type;
    }
}
