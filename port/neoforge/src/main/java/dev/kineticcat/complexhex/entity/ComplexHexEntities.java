package dev.kineticcat.complexhex.entity;

import at.petrak.hexcasting.api.pigment.FrozenPigment;
import dev.kineticcat.complexhex.Complexhex;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ComplexHexEntities {
    private static final DeferredRegister<EntityDataSerializer<?>> DATA =
            DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, Complexhex.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, Complexhex.MOD_ID);

    public static final Supplier<EntityDataSerializer<CompoundTag>> EXPRESSION = DATA.register(
            "expression", () -> EntityDataSerializer.forValueType(ByteBufCodecs.COMPOUND_TAG));
    public static final Supplier<EntityDataSerializer<FrozenPigment>> PIGMENT = DATA.register(
            "pigment", () -> EntityDataSerializer.forValueType(FrozenPigment.STREAM_CODEC));
    public static final Supplier<EntityType<ParametricLineEntity>> PARAMETRIC_LINE = ENTITIES.register(
            "parametric/line", id -> EntityType.Builder.of(ParametricLineEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f).clientTrackingRange(32).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static final Supplier<EntityType<ParametricSurfaceEntity>> PARAMETRIC_SURFACE = ENTITIES.register(
            "parametric/surface", id -> EntityType.Builder.of(ParametricSurfaceEntity::new, MobCategory.MISC)
                    .sized(0.5f, 0.5f).clientTrackingRange(32).updateInterval(1)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static void register(IEventBus bus) {
        DATA.register(bus);
        ENTITIES.register(bus);
    }
}
