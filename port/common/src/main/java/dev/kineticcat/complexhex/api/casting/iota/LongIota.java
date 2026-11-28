package dev.kineticcat.complexhex.api.casting.iota;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.utils.HexUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class LongIota extends Iota {
    private final Long value;
    public LongIota(Long num) {
        super(() -> TYPE);
        this.value = num;
    }

    public Long getLong() {return value;}

    public boolean isTruthy() {
        return getLong() != 0L;
    }

    @Override
    protected boolean toleratesOther(Iota that) {
        return typesMatch(this, that)
                && that instanceof  LongIota iota
                && Objects.equals(getLong(), iota.getLong());
    }

    public @NotNull Tag serialize() {
        return LongTag.valueOf(getLong());
    }

    @Override
    public boolean isTruthy(CastingEnvironment env) {
        return isTruthy();
    }

    @Override
    public int hashCode() {
        return getLong().hashCode();
    }

    @Override
    public Component display() {
        return display(getLong());
    }

    public static final IotaType<LongIota> TYPE = new IotaType<>() {
        private final MapCodec<LongIota> data = Codec.LONG
                .xmap(LongIota::new, LongIota::getLong).fieldOf("value");

        @Override
        public MapCodec<LongIota> codec() {
            return data;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, LongIota> streamCodec() {
            return ByteBufCodecs.fromCodecWithRegistries(data.codec());
        }

        @Override
        public int color() {
            return 0xff00aa00;
        }
    };
    public static LongIota deserialise(Tag tag) {
        LongTag ltag = HexUtils.downcast(tag, LongTag.TYPE);
        return new LongIota(ltag.value());
    }
    public static Component display(Long l) {
        return Component.literal(String.format("%s", l)).withStyle(ChatFormatting.DARK_GREEN);
    }
}
