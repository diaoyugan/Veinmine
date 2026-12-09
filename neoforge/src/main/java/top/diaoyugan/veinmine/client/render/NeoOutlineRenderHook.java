package top.diaoyugan.veinmine.client.render;

import net.minecraft.client.renderer.feature.submit.TranslucentSubmit;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterFeatureRenderersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.submit.RenderPhaseKey;
import top.diaoyugan.veinmine.Constants;
import top.diaoyugan.veinmine.client.highlight.ClientHighlightState;
import top.diaoyugan.veinmine.config.IntrusiveConfig;
import top.diaoyugan.veinmine.utils.Utils;

import java.util.List;

@EventBusSubscriber(modid = Constants.ID, value = Dist.CLIENT)
public final class NeoOutlineRenderHook {
    private static final ContextKey<HighlightRenderState> HIGHLIGHT =
            new ContextKey<>(Identifier.fromNamespaceAndPath(Constants.ID, "highlight_outline"));
    private static final RenderPhaseKey<TranslucentSubmit> SEE_THROUGH_PHASE =
            new RenderPhaseKey<>(collection -> collection.seeThrough);

    private NeoOutlineRenderHook() {}

    @SubscribeEvent
    public static void registerRenderer(RegisterFeatureRenderersEvent event) {
        event.register(SeeThroughOutlineRenderer.TYPE, new SeeThroughOutlineRenderer());
    }

    @SubscribeEvent
    public static void onExtractLevel(ExtractLevelRenderStateEvent event) {
        if (!Utils.getConfig().enableHighlights || !ClientHighlightState.SHOW_HIGHLIGHT) return;

        List<BlockOutlineBuilder.Line> lines = BlockOutlineBuilder.buildLines(
                event.getCamera(),
                ClientHighlightState.HIGHLIGHTED_BLOCKS,
                UtilsColorHelper.fromConfig()
        );

        if (lines.isEmpty()) return;

        boolean seeThrough = IntrusiveConfig.isEnabled();
        event.getRenderState().setRenderData(HIGHLIGHT, new HighlightRenderState(lines, seeThrough));
    }

    @SubscribeEvent
    public static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        event.addCustomRenderer((state, collector, poseStack, levelRenderState) ->
                levelRenderState.getRenderData(HIGHLIGHT) != null);
    }

    @SubscribeEvent
    public static void submitHighlights(SubmitCustomGeometryEvent event) {
        var highlight = event.getLevelRenderState().getRenderData(HIGHLIGHT);
        if (highlight == null) return;

        var collector = event.getSubmitNodeCollector();
        var poseStack = event.getPoseStack();
        LineRenderProfile profile = RenderProfiles.of(highlight.seeThrough());
        if (highlight.seeThrough()) {
            collector.order(0).submitSpecial(
                    SEE_THROUGH_PHASE,
                    new SeeThroughOutlineRenderer.Submit(poseStack.last().copy(), profile, highlight.lines())
            );
            return;
        }

        collector.submitCustomGeometry(
                poseStack,
                profile.type(),
                (pose, consumer) -> LineRenderDispatcher.drawAll(consumer, pose, highlight.lines(), profile.style())
        );
    }

    private record HighlightRenderState(List<BlockOutlineBuilder.Line> lines, boolean seeThrough) {}
}
