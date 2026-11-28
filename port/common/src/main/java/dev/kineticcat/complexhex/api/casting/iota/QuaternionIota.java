package dev.kineticcat.complexhex.api.casting.iota;

import at.petrak.hexcasting.api.casting.iota.DoubleIota;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.utils.HexUtils;
import dev.kineticcat.complexhex.stuff.Quaternion;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import static dev.kineticcat.complexhex.api.FunniesKt.*;

public class QuaternionIota extends Iota {
    private final Quaternion value;
    public QuaternionIota(Quaternion A) {
        super(() -> TYPE);
        this.value = A;
    }
    public Quaternion getQuaternion() {return (value).fixNaN(); }
    public boolean isTruthy() {
        Quaternion Q = this.getQuaternion();
        return !( Q.w==0 && Q.x==0 && Q.y==0 && Q.z==0);
    }

    @Override
    protected boolean toleratesOther(Iota that) {
        return typesMatch(this, that)
                && that instanceof QuaternionIota iota
                && tolerates(this.getQuaternion(), iota.getQuaternion());
    }

    private boolean tolerates(Quaternion QA, Quaternion QB) {
        return     DoubleIota.tolerates(QA.w, QB.w)
                && DoubleIota.tolerates(QA.x, QB.x)
                && DoubleIota.tolerates(QA.y, QB.y)
                && DoubleIota.tolerates(QA.z, QB.z);
    }

    public @NotNull Tag serialize() {
        CompoundTag ctag = new CompoundTag();
        ctag.putDouble("w", this.getQuaternion().w);
        ctag.putDouble("x", this.getQuaternion().x);
        ctag.putDouble("y", this.getQuaternion().y);
        ctag.putDouble("z", this.getQuaternion().z);
        return ctag;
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
        return display(getQuaternion());
    }

    public static final IotaType<QuaternionIota> TYPE = new IotaType<>() {
        private final MapCodec<QuaternionIota> data = CompoundTag.CODEC
                .xmap(QuaternionIota::deserialize, iota -> (CompoundTag) iota.serialize()).fieldOf("value");

        @Override
        public MapCodec<QuaternionIota> codec() {
            return data;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, QuaternionIota> streamCodec() {
            return ByteBufCodecs.fromCodecWithRegistries(data.codec());
        }

        @Override
        public int color() {
            return 0xff0000aa;
        }
    };

    public static QuaternionIota deserialize(Tag tag) {
        CompoundTag ctag = HexUtils.downcast(tag, CompoundTag.TYPE);
        return new Quaternion(
                ctag.getDouble("w").orElseThrow(),
                ctag.getDouble("x").orElseThrow(),
                ctag.getDouble("y").orElseThrow(),
                ctag.getDouble("z").orElseThrow()
        ).asIota();
    }
    public static ChatFormatting QuaternionColour = ChatFormatting.DARK_BLUE;
    public static Component display(Quaternion Q) {
        String text = "";
        text += Q.w==0 ? "" : String.format("%.2f", Q.w);
        text += text.equals("") ? ( Q.x==0 ? "" : String.format("%.2f", Q.x)+"i" )
                                : ( Q.x==0 ? "" : " " + (Q.x<0?"-":"+") + " " + String.format("%.2f", Math.abs(Q.x)) + "i" );
        text += text.equals("") ? ( Q.y==0 ? "" : String.format("%.2f", Q.y)+"j" )
                                : ( Q.y==0 ? "" : " " + (Q.y<0?"-":"+") + " " + String.format("%.2f", Math.abs(Q.y)) + "j" );
        text += text.equals("") ? ( Q.z==0 ? "" : String.format("%.2f", Q.z)+"k" )
                                : ( Q.z==0 ? "" : " " + (Q.z<0?"-":"+") + " " + String.format("%.2f", Math.abs(Q.z)) + "k" );
        text = text.equals("") ? String.format("%.2f", 0.0d) : text;
        return Component.literal(text).withStyle(QuaternionColour);
    }
}
