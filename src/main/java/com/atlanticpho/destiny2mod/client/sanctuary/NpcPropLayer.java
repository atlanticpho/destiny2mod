package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcEntity;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** Actor-space attachment transforms already include the root. Never apply it twice. */
final class NpcPropLayer extends GeoRenderLayer<SanctuaryNpcEntity> {
    NpcPropLayer(GeoRenderer<SanctuaryNpcEntity> renderer) { super(renderer); }
    @Override public void render(PoseStack stack,SanctuaryNpcEntity npc,BakedGeoModel model,
            RenderType type,MultiBufferSource buffers,VertexConsumer buffer,float tick,int light,int overlay) {
        if(npc.isInvisible()) return;
        var state=NpcPerformance.of(npc);
        var clip=state.display(tick);
        float frame=state.sample(clip,tick);
        for(var prop:clip.props()) {
            float local=frame-prop.start();
            if(!state.selected(prop) || local<0 || local>=prop.frames()) continue;
            int f=(int)local,i=f*7,j=Math.min(f+1,prop.frames()-1)*7;
            float t=local-f;
            var data=prop.transforms();
            stack.pushPose();
            // GeoEntityRenderer has popped the body transform before invoking render layers.
            SanctuaryNpcRenderer.orient(npc,stack,tick);
            stack.translate(0,.01f,0);
            stack.translate(NpcPerformance.lerp(data,i,j,t)/16,NpcPerformance.lerp(data,i+1,j+1,t)/16,
                    NpcPerformance.lerp(data,i+2,j+2,t)/16);
            stack.mulPose(state.rotation(data,i+3,j+3,t));
            var out=buffers.getBuffer(prop.mesh().type());
            prop.mesh().geometry().draw(stack.last(),out,-1,overlay,light);
            stack.popPose();
        }
    }
}