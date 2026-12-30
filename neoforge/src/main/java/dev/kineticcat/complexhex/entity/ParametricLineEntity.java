package dev.kineticcat.complexhex.entity;

import at.petrak.hexcasting.api.pigment.FrozenPigment;
import dev.kineticcat.complexhex.api.util.Expr;
import dev.kineticcat.complexhex.api.util.Symbol;
import dev.kineticcat.complexhex.api.util.Vector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class ParametricLineEntity extends Entity {
    private static final EntityDataAccessor<CompoundTag> EXPRESSION =
            SynchedEntityData.defineId(ParametricLineEntity.class, ComplexHexEntities.EXPRESSION.get());
    private static final EntityDataAccessor<FrozenPigment> PIGMENT =
            SynchedEntityData.defineId(ParametricLineEntity.class, ComplexHexEntities.PIGMENT.get());
    public static final String EXPR_TAG = "Expression";
    public static final String PIGMENT_TAG = "Pigment";

    public ParametricLineEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public Expr getExpr() { return Expr.deserialise(entityData.get(EXPRESSION));}
    public void setExpr(Expr expr) {entityData.set(EXPRESSION, expr.serialise());}


    public FrozenPigment getPigment() {return entityData.get(PIGMENT);}
    public void setPigment(FrozenPigment pigment) {entityData.set(PIGMENT, pigment);}

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(EXPRESSION, new Vector(Symbol.T, Symbol.T, Symbol.T).serialise());
        builder.define(PIGMENT, FrozenPigment.DEFAULT.get());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        input.read(EXPR_TAG, CompoundTag.CODEC).ifPresent(value -> entityData.set(EXPRESSION, value));
        input.read(PIGMENT_TAG, FrozenPigment.CODEC).ifPresent(value -> entityData.set(PIGMENT, value));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.store(EXPR_TAG, CompoundTag.CODEC, entityData.get(EXPRESSION));
        output.store(PIGMENT_TAG, FrozenPigment.CODEC, entityData.get(PIGMENT));
    }

    @Override
    public boolean hurtServer(net.minecraft.server.level.ServerLevel world,
                              net.minecraft.world.damagesource.DamageSource source, float amount) {
        return false;
    }
}
