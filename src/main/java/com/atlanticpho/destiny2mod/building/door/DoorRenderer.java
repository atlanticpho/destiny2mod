package com.atlanticpho.destiny2mod.building.door;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

@EventBusSubscriber(modid="destiny2mod",bus=EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class DoorRenderer implements BlockEntityRenderer<DoorController> {
    private static final RenderType LAYER=RenderType.entityCutout(InventoryMenu.BLOCK_ATLAS);
    private static Map<DoorType,Model> models=Map.of();

    private record Node(int parent,float[] origin,float[][] quads,
                        float[][] open_position,float[][] open_rotation,
                        float[][] close_position,float[][] close_rotation) {
        private static float value(float[][] keys,int end,int channel,float t) {
            if (end==0) return keys[0][channel];
            float[] b=keys[end],a=keys[end-1];
            return a[channel]+(b[channel]-a[channel])*Math.clamp((t-a[0])/(b[0]-a[0]),0f,1f);
        }
        void animate(PoseStack pose,boolean opening,float time) {
            pose.translate(origin[0],origin[1],origin[2]);
            float[][] pos=opening?open_position:close_position;
            if (pos.length!=0) {
                int i=0;
                while (i+1<pos.length && pos[i][0]<time) i++;
                pose.translate(value(pos,i,1,time),value(pos,i,2,time),value(pos,i,3,time));
            }
            float[][] rot=opening?open_rotation:close_rotation;
            if (rot.length!=0) {
                int i=0;
                while (i+1<rot.length && rot[i][0]<time) i++;
                pose.mulPose(Axis.ZP.rotationDegrees(value(rot,i,3,time)));
                pose.mulPose(Axis.YP.rotationDegrees(value(rot,i,2,time)));
                pose.mulPose(Axis.XP.rotationDegrees(value(rot,i,1,time)));
            }
        }
    }
    private record Model(Node[] nodes,float offset) {
        // The drawing stack visits whole subtrees. Input indices only guarantee parent-before-child.
        Model drawOrder() {
            int[] child=new int[nodes.length+1], sibling=new int[nodes.length], mapped=new int[nodes.length];
            java.util.Arrays.fill(child,-1);
            for(int i=nodes.length-1;i>=0;i--){
                int parent=nodes[i].parent+1;
                sibling[i]=child[parent];
                child[parent]=i;
            }
            Node[] ordered=new Node[nodes.length];
            int index=0;
            for(int i=child[0];i>=0;){
                Node n=nodes[i];
                mapped[i]=index;
                ordered[index++]=new Node(n.parent<0?-1:mapped[n.parent],n.origin,n.quads,
                        n.open_position,n.open_rotation,n.close_position,n.close_rotation);
                if(child[i+1]>=0){i=child[i+1];continue;}
                while(i>=0 && sibling[i]<0)i=nodes[i].parent;
                if(i>=0)i=sibling[i];
            }
            return new Model(ordered,offset);
        }
        void bind(TextureAtlasSprite sprite) {
            for (Node node:nodes) for (float[] q:node.quads) for (int i=3;i<23;i+=5) {
                q[i+3]=sprite.getU(q[i+3]);
                q[i+4]=sprite.getV(q[i+4]);
            }
        }
    }
    @SubscribeEvent public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(DoorRegistry.TYPE.get(),ctx->new DoorRenderer());
    }
    @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SimplePreparableReloadListener<EnumMap<DoorType,Model>>() {
            @Override protected EnumMap<DoorType,Model> prepare(ResourceManager resources,ProfilerFiller profiler) {
                var out=new EnumMap<DoorType,Model>(DoorType.class);
                Gson gson=new Gson();
                for (DoorType type:DoorRegistry.KITS.keySet()) {
                    var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","cabal_doors/"+type.id+".json");
                    try (var reader=resources.openAsReader(id)) {
                        out.put(type,gson.fromJson(reader,Model.class).drawOrder());
                    } catch(IOException e) {throw new UncheckedIOException(e);}
                }
                return out;
            }
            @Override protected void apply(EnumMap<DoorType,Model> data,ResourceManager resources,ProfilerFiller profiler) {
                // The vanilla block atlas owns texture upload, UV layout and disposal.
                var atlas=Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
                data.forEach((type,model)->model.bind(atlas.apply(
                        ResourceLocation.fromNamespaceAndPath("destiny2mod","block/cabal_door/"+type.id))));
                models=data;
            }
        });
    }
    @Override public int getViewDistance(){return 160;}
    @Override public AABB getRenderBoundingBox(DoorController d) {
        double radius=switch(d.kind()){case R->38;case G,HB,HA->18;case W->10;default->6;};
        return new AABB(d.getBlockPos()).inflate(radius);
    }
    @Override public void render(DoorController door,float partial,PoseStack pose,MultiBufferSource buffers,int light,int overlay) {
        Model model=models.get(door.kind());
        boolean open=door.targetOpen();
        float time=door.seconds(partial);
        VertexConsumer out=buffers.getBuffer(LAYER);
        pose.pushPose();
        pose.translate(.5,0,.5);
        pose.mulPose(Axis.YP.rotationDegrees(-door.facing().toYRot()));
        pose.translate(model.offset,0,0);
        int active=-1;
        for (int i=0;i<model.nodes.length;i++) {
            Node node=model.nodes[i];
            while (active!=node.parent) {
                pose.popPose();
                active=model.nodes[active].parent;
            }
            pose.pushPose();
            active=i;
            node.animate(pose,open,time);
            PoseStack.Pose at=pose.last();
            for (float[] q:node.quads) for (int j=3;j<23;j+=5) {
                out.addVertex(at.pose(),q[j],q[j+1],q[j+2]).setColor(-1)
                        .setUv(q[j+3],q[j+4]).setOverlay(overlay).setLight(light).setNormal(at,q[0],q[1],q[2]);
            }
        }
        while (active>=0) {
            pose.popPose();
            active=model.nodes[active].parent;
        }
        pose.popPose();
    }
}
