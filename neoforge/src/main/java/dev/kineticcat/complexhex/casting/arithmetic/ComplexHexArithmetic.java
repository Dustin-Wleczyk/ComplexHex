package dev.kineticcat.complexhex.casting.arithmetic;

import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.common.lib.hex.HexArithmetics;
import dev.kineticcat.complexhex.Complexhex;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;

public class ComplexHexArithmetic {

    public static HexPattern SINH = HexPattern.fromAngleString("eqqqqqaaw", HexDir.EAST);
    public static HexPattern COSH = HexPattern.fromAngleString("eqqqqqadw", HexDir.EAST);
    public static HexPattern TANH = HexPattern.fromAngleString("ewqqqqqadqe", HexDir.SOUTH_EAST);
    public static HexPattern ASINH = HexPattern.fromAngleString("wddeeeeeq", HexDir.SOUTH_EAST);
    public static HexPattern ACOSH = HexPattern.fromAngleString("wadeeeeeqw", HexDir.NORTH_EAST);
    public static HexPattern ATANH = HexPattern.fromAngleString("qeadeeeeewq", HexDir.EAST);
    private static final Map<Identifier, Arithmetic> ARITHMETICS = new LinkedHashMap<>();

    public static void register(DeferredRegister<Arithmetic> registry) {
        ARITHMETICS.forEach((id, entry) -> registry.register(id.getPath(), () -> entry));
    }

    public static ComplexArithmetic COMPLEX = make(ComplexArithmetic.INSTANCE.arithName(), ComplexArithmetic.INSTANCE);
    public static QuaternionArithmetic QUATERNION = make(QuaternionArithmetic.INSTANCE.arithName(), QuaternionArithmetic.INSTANCE);
    public static LongArithmetic LONG = make(LongArithmetic.INSTANCE.arithName(), LongArithmetic.INSTANCE);
    public static ExprArithmetic EXPR = make(ExprArithmetic.INSTANCE.arithName(), ExprArithmetic.INSTANCE);
    public static ComplexHexDoubleArith DOUBLE = make(ComplexHexDoubleArith.INSTANCE.arithName(), ComplexHexDoubleArith.INSTANCE);

    private static <T extends Arithmetic> T make(String name, T arithmetic) {
        var old = ARITHMETICS.put(Identifier.fromNamespaceAndPath(Complexhex.MOD_ID, name), arithmetic);
        if (old != null) {
            throw new IllegalArgumentException("Typo? Duplicate id " + name);
        }
        return arithmetic;
    }

}
