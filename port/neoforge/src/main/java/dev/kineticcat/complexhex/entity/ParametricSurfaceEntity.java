package dev.kineticcat.complexhex.entity;

import at.petrak.hexcasting.api.pigment.FrozenPigment;
import dev.kineticcat.complexhex.api.util.Expr;
import dev.kineticcat.complexhex.api.util.Symbol;
import dev.kineticcat.complexhex.api.util.Value;
import dev.kineticcat.complexhex.api.util.Vector;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

public class ParametricSurfaceEntity extends Entity {
    private static final EntityDataAccessor<CompoundTag> EXPRESSION =
            SynchedEntityData.defineId(ParametricSurfaceEntity.class, ComplexHexEntities.EXPRESSION.get());
    private static final EntityDataAccessor<FrozenPigment> PIGMENT =
            SynchedEntityData.defineId(ParametricSurfaceEntity.class, ComplexHexEntities.PIGMENT.get());
    public static final String EXPR_TAG = "Xpression";
    public static final String PIGMENT_TAG = "Pigment";

    public ParametricSurfaceEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public Expr getExpr() { return Expr.deserialise(entityData.get(EXPRESSION));}
    public void setExpr(Expr expr) {entityData.set(EXPRESSION, expr.serialise());}

    public FrozenPigment getPigment() {return entityData.get(PIGMENT);}
    public void setPigment(FrozenPigment pigment) {entityData.set(PIGMENT, pigment);}

    public static Vec3 sample(Expr expression, Vec3 origin, long time, double u, double v) {
        var point = expression.invoke("u", u).invoke("v", v)
                .invoke("x", origin.x).invoke("y", origin.y).invoke("z", origin.z).invoke("w", time).simp();
        if (point instanceof Vector vector && vector.isPure()) {
            return new Vec3(((Value) vector.x).x, ((Value) vector.y).x, ((Value) vector.z).x);
        }
        return new Vec3(u, 0, v);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(EXPRESSION, new Vector(Symbol.U, Symbol.V, new Value(0.0)).serialise());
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
