package dev.kineticcat.complexhex.api.casting.iota;

import at.petrak.hexcasting.api.casting.iota.DoubleIota;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.utils.HexUtils;
import dev.kineticcat.complexhex.stuff.ComplexNumber;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public class ComplexNumberIota extends Iota {
    private final ComplexNumber value;

    public ComplexNumberIota(ComplexNumber comp) {
        super(() -> TYPE);
        this.value = comp;
    }
    public ComplexNumber getComplex() {
        return ComplexNumber.fixNaN(value);
    }
    public boolean isTruthy() {
        return !( this.getComplex().real == 0 && this.getComplex().imag == 0 );
    }

    @Override
    protected boolean toleratesOther(Iota that) {
        return typesMatch(this, that)
                && that instanceof ComplexNumberIota iota
                && tolerates(this.getComplex(), iota.getComplex());
    }

    public static boolean tolerates(ComplexNumber cnA, ComplexNumber cnB) {
        return DoubleIota.tolerates(cnA.real, cnB.real) && DoubleIota.tolerates(cnA.imag,cnB.imag);
    }

    public @NotNull Tag serialize() {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("real", this.getComplex().real);
        tag.putDouble("imag", this.getComplex().imag);
        return tag;
    }
    @Override
    public boolean isTruthy(CastingEnvironment env) {
        return isTruthy();
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public Component display() {
        return display(getComplex());
    }

    public static final IotaType<ComplexNumberIota> TYPE = new IotaType<>() {
        private final MapCodec<ComplexNumberIota> data = CompoundTag.CODEC
                .xmap(ComplexNumberIota::deserialize, iota -> (CompoundTag) iota.serialize()).fieldOf("value");

        @Override
        public MapCodec<ComplexNumberIota> codec() {
            return data;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ComplexNumberIota> streamCodec() {
            return ByteBufCodecs.fromCodecWithRegistries(data.codec());
        }

        @Override
        public int color() {
            return 0xfffc0522;
        }
    };

    public static ComplexNumberIota deserialize(Tag tag) {
        CompoundTag ctag = HexUtils.downcast(tag, CompoundTag.TYPE);
        return new ComplexNumber(
                        ctag.getDouble("real").orElseThrow(),
                        ctag.getDouble("imag").orElseThrow()
                ).asIota();
    }
    private static final ChatFormatting ComplexNumberColour = ChatFormatting.DARK_RED;
    public static Component display(ComplexNumber cn) {
        if (cn.real == 0) return Component.literal(String.format("%.2f", cn.imag) + "i").withStyle(ComplexNumberColour);
        else
            if (cn.imag >= 0) return Component.literal(String.format("%.2f", cn.real) + " + " + String.format("%.2f", cn.imag) + "i").withStyle(ComplexNumberColour);
            else             return Component.literal(String.format("%.2f", cn.real) + " - " + String.format("%.2f", Math.abs(cn.imag)) + "i").withStyle(ComplexNumberColour);
    }
}
