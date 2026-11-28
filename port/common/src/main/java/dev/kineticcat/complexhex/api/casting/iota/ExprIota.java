package dev.kineticcat.complexhex.api.casting.iota;


import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import dev.kineticcat.complexhex.util.ExprDeSer;
import dev.kineticcat.complexhex.api.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

public class ExprIota extends Iota {
    private final Expr value;
    public ExprIota(@NotNull Expr expr) {
        super(() -> TYPE);
        this.value = expr;
    }

    public Expr expr() {return value;}

    public boolean isTruthy() {
        return true;
    }

    @Override
    protected boolean toleratesOther(Iota that) {return that instanceof ExprIota && ((ExprIota) that).expr().equals(expr());}

    public @NotNull Tag serialize() {
        return ExprDeSer.serialise(expr());
    }
    public static Expr deserialise(Tag tag) {return ExprDeSer.deserialise((CompoundTag) tag);}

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
        return Component.literal(expr().toString()).withStyle(ChatFormatting.GREEN);
    }

    public static final IotaType<ExprIota> TYPE = new IotaType<>() {
        private final MapCodec<ExprIota> data = CompoundTag.CODEC
                .xmap(tag -> new ExprIota(deserialise(tag).simp()), iota -> (CompoundTag) iota.serialize()).fieldOf("value");

        @Override
        public MapCodec<ExprIota> codec() {
            return data;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ExprIota> streamCodec() {
            return ByteBufCodecs.fromCodecWithRegistries(data.codec());
        }

        @Override
        public int color() {
            return 0xff00ff00;
        }
    };

}