package dev.kineticcat.complexhex.client.render.entity

import at.petrak.hexcasting.api.pigment.FrozenPigment
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import dev.kineticcat.complexhex.Complexhex
import dev.kineticcat.complexhex.api.util.Expr
import dev.kineticcat.complexhex.api.util.Value
import dev.kineticcat.complexhex.api.util.Vector
import dev.kineticcat.complexhex.entity.ParametricLineEntity
import dev.kineticcat.complexhex.entity.ParametricSurfaceEntity
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider
import net.minecraft.client.renderer.entity.state.EntityRenderState
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.state.level.CameraRenderState
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.util.LightCoordsUtil
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

abstract class ParametricRenderer<T : Entity>(context: EntityRendererProvider.Context) :
    EntityRenderer<T, ParametricRenderer.State>(context) {

    class State : EntityRenderState() {
        lateinit var expr: Expr
        lateinit var pigment: FrozenPigment
        var gameTime: Long = 0

        fun position(expression: Expr, fallback: Vec3): Vec3 {
            val value = expression("x", x)("y", y)("z", z)("w", gameTime.toDouble())
            return if (value is Vector && value.isPure()) {
                Vec3((value.x as Value).x, (value.y as Value).x, (value.z as Value).x)
            } else fallback
        }
    }

    override fun createRenderState() = State()

    override fun getBoundingBoxForCulling(entity: T, partialTicks: Float): AABB =
        AABB.ofSize(entity.position(), 20.0, 20.0, 20.0)

    override fun submit(state: State, stack: PoseStack, collector: SubmitNodeCollector, camera: CameraRenderState) {
        val type = RenderTypes.entityCutout(Complexhex.id("textures/entity/holdout.png"))
        collector.submitCustomGeometry(stack, type) { pose, vertices -> geometry(state, pose, vertices) }
        super.submit(state, stack, collector, camera)
    }

    protected abstract fun geometry(state: State, pose: PoseStack.Pose, vertices: VertexConsumer)

    protected fun vertex(pose: PoseStack.Pose, vertices: VertexConsumer, position: Vec3, state: State, time: Float) {
        vertices.addVertex(pose, position.x.toFloat(), position.y.toFloat(), position.z.toFloat())
            .setColor(state.pigment.colorProvider.getColor(time, position))
            .setUv(0f, 0f)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightCoordsUtil.FULL_BRIGHT)
            .setNormal(pose, 0f, 1f, 0f)
    }
}

class ParametricLineRenderer(context: EntityRendererProvider.Context) : ParametricRenderer<ParametricLineEntity>(context) {
    override fun extractRenderState(entity: ParametricLineEntity, state: State, partialTicks: Float) {
        super.extractRenderState(entity, state, partialTicks)
        state.expr = entity.expr
        state.pigment = entity.pigment
        state.gameTime = entity.level().gameTime
    }

    override fun geometry(state: State, pose: PoseStack.Pose, vertices: VertexConsumer) {
        val steps = 30
        var start = state.position(state.expr("t", 0.0), Vec3.ZERO)
        for (step in 1..steps) {
            val t = step.toDouble() / steps
            val end = state.position(state.expr("t", t), Vec3(t, t, t))
            val axis = end.subtract(start).normalize()
            val reference = if (kotlin.math.abs(axis.x) < .99) Vec3(1.0, 0.0, 0.0) else Vec3(0.0, 1.0, 0.0)
            val u = axis.cross(reference).normalize().scale(0.05)
            val v = u.cross(axis)
            for (edge in 0 until 6) {
                val a = edge * 2 * PI / 6
                val b = (edge + 1) * 2 * PI / 6
                val offsetA = u.scale(cos(a)).add(v.scale(sin(a)))
                val offsetB = u.scale(cos(b)).add(v.scale(sin(b)))
                vertex(pose, vertices, start.add(offsetA), state, 0f)
                vertex(pose, vertices, start.add(offsetB), state, 0f)
                vertex(pose, vertices, end.add(offsetB), state, 0f)
                vertex(pose, vertices, end.add(offsetA), state, 0f)
            }
            start = end
        }
    }
}

class ParametricSurfaceRenderer(context: EntityRendererProvider.Context) : ParametricRenderer<ParametricSurfaceEntity>(context) {
    override fun extractRenderState(entity: ParametricSurfaceEntity, state: State, partialTicks: Float) {
        super.extractRenderState(entity, state, partialTicks)
        state.expr = entity.expr
        state.pigment = entity.pigment
        state.gameTime = entity.level().gameTime
    }

    override fun geometry(state: State, pose: PoseStack.Pose, vertices: VertexConsumer) {
        val steps = 6
        val origin = Vec3(state.x, state.y, state.z)
        val positions = Array(steps + 1) { u ->
            val x = u.toDouble() / steps
            Array(steps + 1) { v ->
                val z = v.toDouble() / steps
                ParametricSurfaceEntity.sample(state.expr, origin, state.gameTime, x, z)
            }
        }
        for (u in 0 until steps) {
            for (v in 0 until steps) {
                val first = positions[u][v]
                val second = positions[u][v + 1]
                val third = positions[u + 1][v + 1]
                val fourth = positions[u + 1][v]
                for (point in listOf(first, second, third, fourth, fourth, third, second, first)) {
                    vertex(pose, vertices, point, state, state.gameTime.toFloat())
                }
            }
        }
    }
}
