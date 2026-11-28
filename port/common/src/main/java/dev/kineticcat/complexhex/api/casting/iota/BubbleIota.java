package dev.kineticcat.complexhex.api.casting.iota;

import at.petrak.hexcasting.api.casting.eval.CastResult;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.CastingRegistries;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;

import java.util.List;
import java.util.function.UnaryOperator;

public class BubbleIota extends Iota {
    private final Iota contained;

    public BubbleIota(Iota iota) {
        super(() -> TYPE);
        this.contained = iota;
    }

    @SuppressWarnings("unchecked")
    public <T extends Iota> T getContainedIota() {
        return (T) contained;
    }

    @Override
    public boolean isTruthy(CastingEnvironment env) {
        return true;
    }

    @Override
    protected boolean toleratesOther(Iota that) {
        return that instanceof BubbleIota other && tolerates(contained, other.contained);
    }

    public static boolean tolerates(Iota first, Iota second) {
        return Iota.typesMatch(first, second) && Iota.tolerates(first, second);
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public boolean executable() {
        return true;
    }

    @Override
    public Iterable<Iota> subIotas() {
        return List.of(contained);
    }

    @Override
    public int size() {
        return 1 + contained.size();
    }

    @Override
    public int depth() {
        return 1 + contained.depth();
    }

    @Override
    protected Iota visitChildren(UnaryOperator<Iota> visitor) {
        var updated = contained.visit(visitor);
        return updated == contained ? this : new BubbleIota(updated);
    }

    @Override
    public CastResult execute(CastingVM vm, ServerLevel world, SpellContinuation continuation) {
        var image = vm.getImage();
        var updated = image.copy(image.getStack().appended(contained), image.getParenCount(), image.getParenthesized(),
                image.getEscapeNext(), image.getSimulateNext(), image.getOpsConsumed() + 1, image.getComponents());
        return new CastResult(this, continuation, updated, List.of(), ResolvedPatternType.EVALUATED, CastingRegistries.active().sound("mute"));
    }

    @Override
    public Component display() {
        return Component.translatable("complexhex.tooltip.bubble_contents", contained.display()).withStyle(ChatFormatting.AQUA);
    }

    public static final IotaType<BubbleIota> TYPE = new IotaType<>() {
        private final MapCodec<BubbleIota> data = TYPED_CODEC.xmap(BubbleIota::new, iota -> iota.contained).fieldOf("content");

        @Override
        public MapCodec<BubbleIota> codec() {
            return data;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BubbleIota> streamCodec() {
            return TYPED_STREAM_CODEC.map(BubbleIota::new, iota -> iota.contained);
        }

        @Override
        public int color() {
            return 0xff55ffff;
        }
    };
}
