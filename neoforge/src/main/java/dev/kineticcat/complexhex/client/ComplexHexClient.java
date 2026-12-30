package dev.kineticcat.complexhex.client;

import at.petrak.hexcasting.api.client.ScryingLensOverlayRegistry;
import dev.kineticcat.complexhex.Complexhex;
import dev.kineticcat.complexhex.block.entity.ComplexHexBlockEntities;
import dev.kineticcat.complexhex.block.entity.HexboxBlockEntity;
import dev.kineticcat.complexhex.client.render.be.HexboxBlockEntityRenderer;
import dev.kineticcat.complexhex.client.render.entity.ParametricLineRenderer;
import dev.kineticcat.complexhex.client.render.entity.ParametricSurfaceRenderer;
import dev.kineticcat.complexhex.entity.ComplexHexEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = Complexhex.MOD_ID, value = Dist.CLIENT)
public final class ComplexHexClient {
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ComplexHexEntities.PARAMETRIC_LINE.get(), ParametricLineRenderer::new);
        event.registerEntityRenderer(ComplexHexEntities.PARAMETRIC_SURFACE.get(), ParametricSurfaceRenderer::new);
        event.registerBlockEntityRenderer(ComplexHexBlockEntities.HEXBOX.get(), context -> new HexboxBlockEntityRenderer());
        ScryingLensOverlayRegistry.addDisplayer(Complexhex.id("hexbox"), (lines, state, pos, player, level, face) -> {
            if (level.getBlockEntity(pos) instanceof HexboxBlockEntity box) {
                box.applyScryingLensOverlay(lines, level);
            }
        });
    }
}
