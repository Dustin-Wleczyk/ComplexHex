package dev.kineticcat.complexhex.block.entity;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.addldata.ADMediaHolder;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.api.block.HexBlockEntity;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import at.petrak.hexcasting.api.utils.MediaHelper;
import at.petrak.hexcasting.common.items.magic.ItemCreativeUnlocker;
import at.petrak.hexcasting.common.lib.HexItems;

import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Pair;
import dev.kineticcat.complexhex.api.casting.eval.HexboxCastEnv;
import dev.kineticcat.complexhex.block.HexboxBlock;
import dev.kineticcat.complexhex.item.ComplexHexItems;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.List;
import java.util.UUID;

public class HexboxBlockEntity extends HexBlockEntity implements WorldlyContainer, ADMediaHolder {
    private static final DecimalFormat DUST_AMOUNT = new DecimalFormat("###,###.##");
    private static final long MAX_CAPACITY = 9_000_000_000_000_000_000L;
    public static final String TAG_DATA = "Data";
    public static final String TAG_MEDIA = "Media";
    public static final String TAG_PIGMENT = "Pigment";
    public static final String TAG_ERROR_MSG = "ErrorMsg";
    public static final String TAG_ERROR_DISPLAY = "ErrorDisplay";
    public static final String TAG_OWNER_UUID = "OwnerUUID";
    public static final String TAG_OWNER_NAME = "OwnerName";
    public static final String TAG_IOTA = "InternalIota";
    public HexboxBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(ComplexHexBlockEntities.HEXBOX.get(), blockPos, blockState);
    }

    private UUID ownerUUID = null;
    private String ownerName = null;
    private FakePlayer fake;
    private ListIota hex;
    public long media = 0;
    public FrozenPigment pigment = FrozenPigment.DEFAULT.get();
    protected Component displayMsg = null;

    protected ItemStack displayItem = null;

    private Iota iota;

    public void clearDisplay() {
        this.displayMsg = null;
        this.displayItem = null;
        this.sync();
    }

    public void postDisplay(Component error, ItemStack display) {
        this.displayMsg = error;
        this.displayItem = display;
        this.sync();
    }

    public void postMishap(Component mishapDisplay) {
        this.postDisplay(mishapDisplay, new ItemStack(Items.MUSIC_DISC_11));
    }

    public void postPrint(Component printDisplay) {
        this.postDisplay(printDisplay, new ItemStack(Items.BOOK));
    }
    public void setHex(@Nullable ListIota hex) {
        this.hex = hex;
        sync();
    }

    public @Nullable ListIota getHex(ServerLevel level) {
        return hex;
    }

    public void setIota(@Nullable Iota iota) {
        this.iota = iota;
        setChanged();
    }

    public @Nullable Iota getIota(ServerLevel level) {
        return iota;
    }

    @Override
    public long getMedia() {
        return media;
    }

    @Override
    public long getMaxMedia() {
        return MAX_CAPACITY;
    }

    public void setMedia(long media) {
        this.media = media;
        sync();
    }

    @Override
    public boolean canRecharge() {
        return true;
    }

    @Override
    public boolean canProvide() {
        return true;
    }

    @Override
    public int getConsumptionPriority() {
        return 0;
    }

    @Override
    public boolean canConstructBattery() {
        return false;
    }

    public void setOwner(ServerPlayer player) {
        var profile = player.getGameProfile();
        this.ownerName = profile.name();
        this.ownerUUID = profile.id();
        this.pigment = HexAPI.instance().getPigment(player);
        this.fake = null;
        sync();
    }

    public boolean hasOwner() {
        return ownerUUID != null && ownerName != null;
    }

    @Override
    protected void saveModData(ValueOutput output) {
        output.storeNullable(TAG_DATA, IotaType.TYPED_CODEC, hex);
        output.putLong(TAG_MEDIA, media);
        if (hasOwner()) {
            output.store(TAG_OWNER_UUID, UUIDUtil.CODEC, ownerUUID);
            output.putString(TAG_OWNER_NAME, ownerName);
        }
        output.store(TAG_PIGMENT, FrozenPigment.CODEC, pigment);
        output.storeNullable(TAG_ERROR_MSG, ComponentSerialization.CODEC, displayMsg);
        output.storeNullable(TAG_ERROR_DISPLAY, ItemStack.CODEC, displayItem);
        output.storeNullable(TAG_IOTA, IotaType.TYPED_CODEC, iota);
    }

    @Override
    public void loadModData(ValueInput input) {
        var saved = input.read(TAG_DATA, IotaType.TYPED_CODEC).orElse(null);
        hex = saved instanceof ListIota list ? list : null;
        media = input.getLongOr(TAG_MEDIA, 0);
        pigment = input.read(TAG_PIGMENT, FrozenPigment.CODEC).orElseGet(FrozenPigment.DEFAULT);
        displayMsg = input.read(TAG_ERROR_MSG, ComponentSerialization.CODEC).orElse(null);
        displayItem = input.read(TAG_ERROR_DISPLAY, ItemStack.CODEC).orElse(null);
        ownerUUID = input.read(TAG_OWNER_UUID, UUIDUtil.CODEC).orElse(null);
        ownerName = input.getString(TAG_OWNER_NAME).orElse(null);
        iota = input.read(TAG_IOTA, IotaType.TYPED_CODEC).orElse(null);
        fake = null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HexboxBlockEntity box) {
        if (!(level instanceof ServerLevel world) || !state.getValue(HexboxBlock.ACTIVATED)
                || box.hex == null || !box.hasOwner()) return;
        if (box.fake == null) {
            box.fake = FakePlayerFactory.get(world, new GameProfile(box.ownerUUID, box.ownerName + "'s_hexbox"));
        }
        box.fake.setPos(net.minecraft.world.phys.Vec3.atCenterOf(pos.below(2)));
        var vm = CastingVM.empty(new HexboxCastEnv(world, box.fake, box.pigment, pos));
        if (box.iota != null) {
            var image = vm.getImage();
            vm.setImage(image.copy(TreeList.from(List.of(box.iota)), image.getParenCount(), image.getParenthesized(),
                    image.getEscapeNext(), image.getSimulateNext(), image.getOpsConsumed(), image.getComponents()));
        }
        vm.queueExecuteAndWrapIotas(box.hex.getList(), world);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (!(level instanceof ServerLevel world) || state.getValue(HexboxBlock.DISC_TYPE) == 0) return;
        var disc = new ItemStack(state.getValue(HexboxBlock.DISC_TYPE) == 2
                ? ComplexHexItems.QUENCHED_RECORD.get() : ComplexHexItems.INERT_RECORD.get());
        if (hex != null && disc.is(ComplexHexItems.QUENCHED_RECORD.get())) {
            var holder = HexAPI.instance().findIotaHolder(disc);
            if (holder != null) holder.writeIota(hex, false);
        }
        net.minecraft.world.level.block.Block.popResourceFromFace(world, pos, Direction.UP, disc);
    }

    public void applyScryingLensOverlay(
            List<Pair<ItemStack, Component>> lines,
            Level level
    ) {
        if (media < 0) {
            lines.add(new Pair<>(new ItemStack(HexItems.AMETHYST_DUST.get()), ItemCreativeUnlocker.infiniteMedia(level)));
        } else {
            float dust = (float) media / MediaConstants.DUST_UNIT;
            Component comp = Component.translatable("hexcasting.tooltip.media", DUST_AMOUNT.format(dust));
            lines.add(new Pair<>(new ItemStack(HexItems.AMETHYST_DUST.get()), comp));
        }
        if (hex != null && !hex.getList().isEmpty()) {
            lines.add(new Pair<>(
                    new ItemStack(ComplexHexItems.QUENCHED_RECORD.get()),
                    hex.display()
            ));
        }
        if (this.displayMsg != null && this.displayItem != null) {
            lines.add(new Pair<>(this.displayItem, this.displayMsg));
        }
    }

    public void setInfiniteMedia() {
        this.media = -1;
        this.sync();
    }
    public long remainingMediaCapacity() {
        if (this.media < 0) {
            return 0;
        }
        return Math.max(0, MAX_CAPACITY - this.media);
    }
    public long extractMediaFromInsertedItem(ItemStack stack, boolean simulate) {
        if (this.media < 0) {
            return 0;
        }
        return MediaHelper.extractMedia(stack, remainingMediaCapacity(), true, simulate);
    }
    public void insertMedia(ItemStack stack) {
        if (media >= 0 && !stack.isEmpty() && stack.getItem() == HexItems.CREATIVE_UNLOCKER.get()) {
            setInfiniteMedia();
            stack.shrink(1);
        } else {
            var mediamount = extractMediaFromInsertedItem(stack, false);
            if (mediamount > 0) {
                this.media = Math.min(mediamount + media, MAX_CAPACITY);
                this.sync();
            }
        }
    }

    private static final int[] SLOTS = {0};
    @Override
    public int[] getSlotsForFace(Direction direction) {return SLOTS;}
    @Override
    public boolean canPlaceItemThroughFace(int i, ItemStack itemStack, @Nullable Direction direction) {return canPlaceItem(i, itemStack);}
    @Override
    public boolean canTakeItemThroughFace(int i, ItemStack itemStack, Direction direction) {return false;}
    @Override
    public int getContainerSize() {return 1;}
    @Override
    public boolean isEmpty() {return true;}
    @Override
    public ItemStack getItem(int i) {return ItemStack.EMPTY.copy();}
    @Override
    public ItemStack removeItem(int i, int j) {return ItemStack.EMPTY.copy();}
    @Override
    public ItemStack removeItemNoUpdate(int i) {return ItemStack.EMPTY.copy();}
    @Override
    public void setItem(int i, ItemStack itemStack) {insertMedia(itemStack);}
    @Override
    public boolean stillValid(Player player) {return false;}
    @Override
    public void clearContent() {}
    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        if (remainingMediaCapacity() == 0) {
            return false;
        }

        if (stack.is(HexItems.CREATIVE_UNLOCKER.get())) {
            return true;
        }

        var mediamount = extractMediaFromInsertedItem(stack, true);
        return mediamount > 0;
    }
}