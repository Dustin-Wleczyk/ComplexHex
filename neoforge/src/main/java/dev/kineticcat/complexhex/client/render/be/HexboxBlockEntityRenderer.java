package dev.kineticcat.complexhex.client.render.be;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.kineticcat.complexhex.block.HexboxBlock;
import dev.kineticcat.complexhex.block.entity.HexboxBlockEntity;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.Identifier;

import static dev.kineticcat.complexhex.Complexhex.id;

public class HexboxBlockEntityRenderer implements BlockEntityRenderer<HexboxBlockEntity, HexboxBlockEntityRenderer.State> {

    public static Identifier InertRecordTexture = id("textures/block/hexbox_inert_record.png");
    public static Identifier QuenchedRecordTexture = id("textures/block/hexbox_quenched_record.png");
    public static Identifier LittleBitsTexture = id("textures/block/hexbox_littlebits.png");
    public static Identifier TableTexture = id("textures/block/hexbox.png");
    public static Identifier GloweyTableTexture = id("textures/block/hexbox_glowey.png");

    private static final float record_spin = 0.25f;

    private final ModelPart record;
    private final ModelPart spindle;
    private final ModelPart arm;
    public HexboxBlockEntityRenderer() {
        LayerDefinition layerdef = getLayerDefinition();
        var root = layerdef.bakeRoot();
        this.record = root.getChild("record");
        this.spindle = root.getChild("spindle");
        this.arm = root.getChild("arm");
    }
    public static LayerDefinition getLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild(
                "base",
                CubeListBuilder.create().texOffs(0, 0).addBox(0, 0, 0, 16.0f, 14.0f, 16.0f),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "record",
                CubeListBuilder.create().texOffs(5, 1).addBox(1, 14.5f, 1, 14, 0.1f, 14),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "spindle",
                CubeListBuilder.create().texOffs(0, 0).addBox(7.5f, 13, 7.5f, 1, 2, 1),
                PartPose.ZERO
        );
        root.addOrReplaceChild(
                "arm",
                CubeListBuilder.create().texOffs(0, 3).addBox(2, 14, 2, 7, 1, 1),
                PartPose.ZERO
        );
        return LayerDefinition.create(mesh, 16, 16);
    }


    public static final class State extends BlockEntityRenderState {
        int disc;
        boolean activated;
        float spin;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(HexboxBlockEntity box, State state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(box, state, partialTick, camera, breaking);
        state.activated = box.getBlockState().getValue(HexboxBlock.ACTIVATED);
        state.disc = box.getBlockState().getValue(HexboxBlock.DISC_TYPE);
        state.spin = state.activated && box.getLevel() != null
                ? (box.getLevel().getGameTime() + partialTick) / record_spin : 0;
    }

    @Override
    public void submit(State state, PoseStack stack, SubmitNodeCollector collector, CameraRenderState camera) {
        stack.pushPose();
        stack.translate(0.5, 0, 0.5);
        stack.rotate(Axis.YP.rotationDegrees(-state.spin));
        stack.translate(-0.5, 0, -0.5);
        if (state.disc != 0) {
            var texture = state.disc == 1 ? InertRecordTexture : QuenchedRecordTexture;
            collector.submitModelPart(record, stack, RenderTypes.entityCutout(texture),
                    state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        }
        var details = RenderTypes.entityCutout(LittleBitsTexture);
        collector.submitModelPart(spindle, stack, details, state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        stack.popPose();
        stack.pushPose();
        stack.rotate(Axis.YP.rotationDegrees(state.activated ? -10 : 0));
        collector.submitModelPart(arm, stack, details, state.lightCoords, OverlayTexture.NO_OVERLAY, null);
        stack.popPose();
    }
}
