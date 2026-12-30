package org.hexcasting.addons.acceptance;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.arithmetic.Arithmetic;
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.iota.*;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.server.ScrungledPatternsSave;
import com.mojang.authlib.GameProfile;
import dev.kineticcat.complexhex.Complexhex;
import dev.kineticcat.complexhex.api.casting.iota.*;
import dev.kineticcat.complexhex.api.util.Symbol;
import dev.kineticcat.complexhex.api.util.Vector;
import dev.kineticcat.complexhex.block.ComplexHexBlocks;
import dev.kineticcat.complexhex.block.HexboxBlock;
import dev.kineticcat.complexhex.block.entity.HexboxBlockEntity;
import dev.kineticcat.complexhex.entity.ParametricLineEntity;
import dev.kineticcat.complexhex.entity.ParametricSurfaceEntity;
import dev.kineticcat.complexhex.item.ComplexHexItems;
import dev.kineticcat.complexhex.stuff.ComplexNumber;
import dev.kineticcat.complexhex.stuff.Quaternion;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jblas.DoubleMatrix;
import org.slf4j.LoggerFactory;
import ram.talia.moreiotas.api.casting.iota.ItemStackIota;
import ram.talia.moreiotas.api.casting.iota.ItemTypeIota;
import ram.talia.moreiotas.api.casting.iota.MatrixIota;
import ram.talia.moreiotas.api.casting.iota.StringIota;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod("complexhex_acceptance")
public final class ComplexHexAcceptance {
    private static final BlockPos CHEST = new BlockPos(4, 81, 4);
    private static final BlockPos HEXBOX = CHEST.south();
    private static final BlockPos LINE = CHEST.offset(0, 1, 4);
    private static final Vec3 SURFACE = Vec3.atCenterOf(HEXBOX.offset(2, 1, 0));
    private static final org.slf4j.Logger LOG = LoggerFactory.getLogger("ComplexHexAcceptance");

    public ComplexHexAcceptance() {
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            var world = event.getServer().overworld();
            world.setChunkForced(0, 0, true);
            world.getChunk(0, 0);
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
            if (event.getServer().getTickCount() == 10) run(event);
        });
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    @SuppressWarnings("unchecked")
    private static HexPattern pattern(String path) {
        var actions = (Registry<ActionRegistryEntry>) BuiltInRegistries.REGISTRY.getValue(HexRegistries.ACTION.identifier());
        return actions.getValue(Complexhex.id(path)).prototype();
    }

    private static HexPattern great(ServerLevel world, String path) {
        var key = ResourceKey.create(HexRegistries.ACTION, Complexhex.id(path));
        var signature = ScrungledPatternsSave.open(world).lookupReverse(key);
        check(signature != null, "per-world pattern " + path);
        return new HexPattern(signature.getSecond().canonicalStartDir(), signature.getFirst());
    }

    private static CastingVM execute(ServerPlayer player, List<Iota> stack, List<Iota> program, boolean success) {
        var image = new CastingImage(TreeList.from(stack), 0, TreeList.empty(), false, false, 0, Map.of());
        var vm = new CastingVM(image, new StaffCastEnv(player, InteractionHand.MAIN_HAND));
        var result = vm.queueExecuteAndWrapIotas(program, player.level());
        check(result.getResolutionType().getSuccess() == success, "VM outcome " + result.getResolutionType() + " for " + program);
        return vm;
    }

    private static Iota cast(ServerPlayer player, HexPattern pattern, boolean success, Iota... inputs) {
        var result = execute(player, List.of(inputs), List.of(new PatternIota(pattern)), success).getImage().getStack();
        return result.isEmpty() ? null : result.getLast();
    }

    private static Iota cast(ServerPlayer player, String pattern, Iota... inputs) {
        return cast(player, pattern(pattern), true, inputs);
    }

    private static StringIota string(String value) {
        return StringIota.makeUnchecked(value);
    }

    private static void number(Iota value, double expected) {
        check(value.equals(new DoubleIota(expected)), "number " + expected + ", got " + value);
    }

    private static <D extends Display> D find(ServerLevel level, Class<D> type, Vec3 pos) {
        var values = level.getEntitiesOfClass(type, AABB.ofSize(pos, 1, 1, 1));
        check(values.size() == 1, "one " + type.getSimpleName() + " at spell target");
        return values.getFirst();
    }

    private static CompoundTag serialize(ServerLevel level, net.minecraft.world.entity.Entity entity) {
        var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        entity.saveWithoutId(output);
        return output.buildResult();
    }

    private static void capture(ServerPlayer player, ServerLevel world, Path directory) throws Exception {
        var value = new ComplexNumber(3, 4).asIota();
        var conjugate = (ComplexNumberIota) cast(player, "conjugate", value);
        check(conjugate.getComplex().real == 3 && conjugate.getComplex().imag == -4, "complex conjugate");
        number(cast(player, Arithmetic.ABS, true, value), 5);
        double half = Math.sqrt(.5);
        var quaternion = new Quaternion(half, 0, 0, half).asIota();
        var rotation = ((MatrixIota) cast(player, "quattomat", quaternion)).getMatrix();
        check(Math.abs(rotation.get(0, 0)) < 1e-8 && Math.abs(rotation.get(0, 1) + 1) < 1e-8
                && Math.abs(rotation.get(1, 0) - 1) < 1e-8, "quaternion rotation JBLAS contract");
        var literalPattern = HexPattern.fromAngleString("awdedwaawqwe", at.petrak.hexcasting.api.casting.math.HexDir.EAST);
        var literal = (LongIota) cast(player, literalPattern, true);
        check(literal.getLong() == 16, "registered long literal special handler");
        check(((LongIota) cast(player, "shift/left", literal, new DoubleIota(2))).getLong() == 64, "long bitshift");

        var symbol = cast(player, "new_symbol", string("x"));
        var squared = cast(player, Arithmetic.MUL, true, symbol, symbol);
        var derivative = cast(player, "derivative", squared, symbol);
        number(cast(player, "substitute", derivative, symbol, new DoubleIota(3)), 6);
        var bubble = (BubbleIota) cast(player, "bubble", string("contained"));
        var executed = execute(player, List.of(), List.of(bubble), true).getImage().getStack();
        check(executed.equals(List.of(string("contained"))), "bubble pushes one contained value");

        var blockPos = Vec3.atCenterOf(CHEST.offset(1, 0, 1));
        var itemPos = Vec3.atCenterOf(CHEST.offset(2, 0, 1));
        var textPos = Vec3.atCenterOf(CHEST.offset(3, 0, 1));
        var blockGreat = great(world, "summonblockdisplay");
        cast(player, blockGreat, false, new Vec3Iota(blockPos), new ItemTypeIota(Blocks.STONE));
        check(world.getEntitiesOfClass(Display.BlockDisplay.class, AABB.ofSize(blockPos, 1, 1, 1)).isEmpty(),
                "unenlightened great action does not spawn");
        var advancement = world.getServer().getAdvancements().get(Identifier.parse("hexcasting:enlightenment"));
        for (var criterion : advancement.value().criteria().keySet()) player.getAdvancements().award(advancement, criterion);
        cast(player, blockGreat, true, new Vec3Iota(blockPos), new ItemTypeIota(Blocks.STONE));
        cast(player, great(world, "summonitemdisplay"), true, new Vec3Iota(itemPos),
                ItemStackIota.createFiltered(new ItemStack(Items.DIAMOND)));
        cast(player, great(world, "summontextdisplay"), true, new Vec3Iota(textPos), string("Original"));
        var block = find(world, Display.BlockDisplay.class, blockPos);
        var item = find(world, Display.ItemDisplay.class, itemPos);
        var text = find(world, Display.TextDisplay.class, textPos);
        cast(player, "update_bit", new EntityIota(block), string("minecraft:gold_block"));
        cast(player, "update_bit", new EntityIota(item), string("minecraft:emerald"));
        cast(player, "update_bit", new EntityIota(text), string("Updated"));
        check(serialize(world, block).get("block_state").toString().contains("gold_block"), "actual block display changed");
        check(serialize(world, item).getCompoundOrEmpty("item").toString().contains("emerald"), "actual item display changed");
        check(serialize(world, text).get("text").toString().contains("Updated"), "actual text display changed");

        var transform = new MatrixIota(new DoubleMatrix(new double[][]{
                {1, 0, 0, 2}, {0, 1.5, 0, -1}, {0, 0, 2, .5}, {0, 0, 0, 1}
        }));
        var blockIota = new EntityIota(block);
        cast(player, "set_bit_4x4", blockIota, transform);
        check(cast(player, "get_bit_4x4", blockIota).equals(transform), "non-symmetric matrix roundtrip");
        var transformData = serialize(world, block).getCompoundOrEmpty("transformation");
        check(transformData.getListOrEmpty("translation").getFloatOr(0, 0) == 2
                && transformData.getListOrEmpty("translation").getFloatOr(1, 0) == -1, "actual display translation, no transpose");
        cast(player, pattern("set_bit_4x4"), false, blockIota, new MatrixIota(new DoubleMatrix(2, 2)));
        check(cast(player, "get_bit_4x4", blockIota).equals(transform), "bad shape leaves transform unchanged");
        cast(player, "killbit", new EntityIota(item));
        cast(player, "killbit", new EntityIota(text));
        check(item.isRemoved() && text.isRemoved(), "item and text displays removed");

        var lineIota = (EntityIota) cast(player, "summon/line", new Vec3Iota(Vec3.atCenterOf(LINE)), squared);
        var line = (ParametricLineEntity) lineIota.getEntity(world);
        check(line != null && new ExprIota(line.getExpr()).equals(squared), "parametric entity stores real expression");

        world.setBlockAndUpdate(CHEST, Blocks.CHEST.defaultBlockState());
        var focus = new ItemStack(HexItems.FOCUS.get());
        var list = new ListIota(List.of(derivative, symbol, transform, bubble, blockIota, lineIota, value, quaternion, literal));
        check(HexAPI.instance().findIotaHolder(focus).writeIota(list, false), "mixed complex data in native focus");
        var buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), world.registryAccess());
        try {
            ItemStack.STREAM_CODEC.encode(buffer, focus);
            check(HexAPI.instance().findIotaHolder(ItemStack.STREAM_CODEC.decode(buffer)).readIota().equals(list)
                    && buffer.readableBytes() == 0, "all complex iota wire types");
        } finally {
            buffer.release();
        }
        ((ChestBlockEntity) world.getBlockEntity(CHEST)).setItem(0, focus);

        world.setBlockAndUpdate(HEXBOX, ComplexHexBlocks.HEXBOX.get().defaultBlockState());
        var record = new ItemStack(ComplexHexItems.QUENCHED_RECORD.get());
        var surface = new ExprIota(new Vector(Symbol.U.times(2.0).plus(new Symbol("x")),
                Symbol.V.times(3.0).plus(new Symbol("z")), new Symbol("w").div(4.0).plus(Symbol.U.times(Symbol.V))));
        var escape = new PatternIota(HexActions.ESCAPE.value().prototype());
        var program = new ListIota(List.of(escape, new Vec3Iota(SURFACE), escape, surface,
                new PatternIota(pattern("summon/surface")), escape, string("Play from record"),
                new PatternIota(HexActions.PRINT.value().prototype())));
        check(HexAPI.instance().findIotaHolder(record).writeIota(program, false), "record holder writes program");
        var recordHit = new BlockHitResult(Vec3.atCenterOf(HEXBOX), Direction.UP, HEXBOX, false);
        world.getBlockState(HEXBOX).useItemOn(record, world, player, InteractionHand.OFF_HAND, recordHit);
        var box = (HexboxBlockEntity) world.getBlockEntity(HEXBOX);
        check(box.getHex(world).equals(program) && record.isEmpty(), "normal record insertion");
        box.setOwner(player);
        world.setBlockAndUpdate(HEXBOX, world.getBlockState(HEXBOX).setValue(HexboxBlock.ACTIVATED, true));
        box.setMedia(0);
        HexboxBlockEntity.serverTick(world, HEXBOX, world.getBlockState(HEXBOX), box);
        check(surfaces(world).isEmpty() && box.getMedia() == 0
                && box.getUpdateTag(world.registryAccess()).getCompoundOrEmpty(HexboxBlockEntity.TAG_ERROR_DISPLAY)
                    .toString().contains("minecraft:music_disc_11"), "unfunded playback produces the actual mishap without spawning");
        box.setMedia(MediaConstants.QUENCHED_SHARD_UNIT + 17);
        HexboxBlockEntity.serverTick(world, HEXBOX, world.getBlockState(HEXBOX), box);
        world.setBlockAndUpdate(HEXBOX, world.getBlockState(HEXBOX).setValue(HexboxBlock.ACTIVATED, false));
        var spawned = surfaces(world);
        check(spawned.size() == 1 && box.getMedia() == 17 && spawned.getFirst().position().equals(SURFACE)
                && box.getUpdateTag(world.registryAccess()).getCompoundOrEmpty(HexboxBlockEntity.TAG_ERROR_DISPLAY)
                    .toString().contains("minecraft:book"), "paid playback produces one surface and the actual print display");
        checkSurface(spawned.getFirst());
        var surfaceFocus = new ItemStack(HexItems.FOCUS.get());
        check(HexAPI.instance().findIotaHolder(surfaceFocus).writeIota(new EntityIota(spawned.getFirst()), false),
                "the native focus stores the paid surface reference");
        ((ChestBlockEntity) world.getBlockEntity(CHEST)).setItem(1, surfaceFocus);
        Files.writeString(directory.resolve("captured"), "ComplexHex focus and hexbox stored in world");
        LOG.info("COMPLEXHEX CAPTURE PASS");
    }

    private static List<ParametricSurfaceEntity> surfaces(ServerLevel world) {
        return world.getEntitiesOfClass(ParametricSurfaceEntity.class, AABB.ofSize(SURFACE, 1, 1, 1));
    }

    private static void checkSurface(ParametricSurfaceEntity surface) {
        var expr = surface.getExpr();
        check(ParametricSurfaceEntity.sample(expr, surface.position(), 20, 0.25, 0.75)
                        .equals(new Vec3(SURFACE.x + 0.5, SURFACE.z + 2.25, 5.1875))
                && ParametricSurfaceEntity.sample(expr, surface.position(), 36, 0.75, 0.5)
                        .equals(new Vec3(SURFACE.x + 1.5, SURFACE.z + 1.5, 9.375)),
                "asymmetric surface samples match the original u/v and world-coordinate substitutions");
        check(ParametricSurfaceEntity.sample(new Symbol("unbound"), SURFACE, 20, 0.25, 0.75)
                .equals(new Vec3(0.25, 0, 0.75)), "an unresolved expression uses the local plane fallback");
    }

    private static void restart(ServerPlayer player, ServerLevel world) {
        var chest = (ChestBlockEntity) world.getBlockEntity(CHEST);
        var focus = chest.getItem(0);
        var data = ((ListIota) HexAPI.instance().findIotaHolder(focus).readIota()).getList();
        number(cast(player, "substitute", data.get(0), data.get(1), new DoubleIota(4)), 8);
        var block = ((EntityIota) data.get(4)).getEntity(world);
        check(block != null && cast(player, "get_bit_4x4", data.get(4)).equals(data.get(2)), "actual saved display transform");
        cast(player, "killbit", data.get(4));
        check(block.isRemoved(), "restored block display removed");
        check(((EntityIota) data.get(5)).getEntity(world) instanceof ParametricLineEntity, "parametric line survives separate JVM");
        var box = (HexboxBlockEntity) world.getBlockEntity(HEXBOX);
        var surface = (EntityIota) HexAPI.instance().findIotaHolder(chest.getItem(1)).readIota();
        check(box.hasOwner() && box.getHex(world).getList().size() == 8 && box.getMedia() == 17
                && box.getUpdateTag(world.registryAccess()).getCompoundOrEmpty(HexboxBlockEntity.TAG_ERROR_DISPLAY)
                    .toString().contains("minecraft:book") && surfaces(world).size() == 1
                && surface.getEntity(world) == surfaces(world).getFirst(), "saved record, media, playback and exact surface identity");
        checkSurface((ParametricSurfaceEntity) surface.getEntity(world));
        LOG.info("COMPLEXHEX RESTART PASS");
    }

    private static void run(ServerTickEvent.Post event) {
        var directory = FMLPaths.GAMEDIR.get();
        try {
            var world = event.getServer().overworld();
            var player = new ServerPlayer(event.getServer(), world,
                    new GameProfile(UUID.fromString("c5f58ee0-d0f4-4c06-be45-2f62a545bd86"), "ComplexFixture"),
                    ClientInformation.createDefault());
            player.connection = FakePlayerFactory.getMinecraft(world).connection;
            player.connection.markClientLoaded();
            player.setPos(4, 81, 4);
            world.addNewPlayer(player);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(HexItems.STAFF_OAK.get()));
            player.getInventory().add(new ItemStack(HexItems.CHARGED_AMETHYST.get(), 64));
            if (Files.exists(directory.resolve("captured"))) restart(player, world);
            else capture(player, world, directory);
            Files.writeString(directory.resolve("acceptance-result.txt"), "PASS " + Files.readString(directory.resolve("expected-token.txt")));
        } catch (Throwable failure) {
            LOG.error("COMPLEXHEX ACCEPTANCE FAIL", failure);
        } finally {
            event.getServer().halt(false);
        }
    }
}
