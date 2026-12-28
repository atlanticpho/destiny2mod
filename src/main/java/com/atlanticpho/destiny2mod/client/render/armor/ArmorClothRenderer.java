package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.client.render.SurfaceSkin;
import com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.*;

/** Per-player cages use the actual rendered body/leg frames, including PlayerAnimator root twists. */
public final class ArmorClothRenderer {
    private record Worn(ArmorArtAssets.Art art,Map<String,State> panels,Map<ArmorArtAssets.Batch,SurfaceSkin.Output> surfaces) {}
    private static final Map<AbstractClientPlayer,EnumMap<ArmorSlot,Worn>> states=new WeakHashMap<>();
    static void forget(AbstractClientPlayer player){states.remove(player);}
    static void equipped(AbstractClientPlayer player,ArmorSlot slot,ArmorArtAssets.Art art){
        var slots=states.get(player);
        if(slots==null)return;
        var worn=slots.get(slot);
        if(worn!=null && worn.art()!=art)slots.remove(slot);
        if(slots.isEmpty())states.remove(player);
    }
    private static int revision=-1;
    private static final class State {
        final ClothSimulation simulation;Vec3 origin;double time=-1;final Vector3f[] local;
        State(ArmorArtAssets.Cloth cloth){simulation=new ClothSimulation(cloth.rows(),cloth.cols(),cloth.closed(),cloth.nodes());
            local=new Vector3f[cloth.nodes().size()];Arrays.setAll(local,i->new Vector3f());}
    }
    public static final class Frame {
        final AbstractClientPlayer player;final Vec3 origin;final Matrix4f cameraToPlayer,body,head;
        List<ClothSimulation.Capsule> capsules;final double time;
        Frame(PoseStack pose,AbstractClientPlayer player,PlayerModel<AbstractClientPlayer> model,float partial){
            this.player=player;origin=player.getPosition(partial);time=(player.tickCount+partial)/20.0;
            var camera=Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            cameraToPlayer=new Matrix4f().translation((float)(camera.x-origin.x),(float)(camera.y-origin.y),(float)(camera.z-origin.z));
            pose.pushPose();model.body.translateAndRotate(pose);body=new Matrix4f(pose.last().pose());
            pose.popPose();
            pose.pushPose();
            if(!ArmorAnimatorBridge.localCast(player))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
            model.head.translateAndRotate(pose);head=new Matrix4f(pose.last().pose());pose.popPose();
        }
        void collisions(PoseStack pose,PlayerModel<AbstractClientPlayer> model){
            if(capsules!=null)return;
            capsules=new ArrayList<>(5);
            capsule(body,0,.68f,.15f);
            for(int side=0;side<2;side++){
                boolean left=side==1;
                var part=left?model.leftLeg:model.rightLeg;
                pose.pushPose();
                try{
                    part.translateAndRotate(pose);capsule(pose.last().pose(),0,.36f,.175f);
                    ArmorAnimatorBridge.bend(pose,player,left?"left_leg":"right_leg",.375f);
                    capsule(pose.last().pose(),.37f,.72f,.17f);
                }finally{pose.popPose();}
            }
        }
        private void capsule(Matrix4f pose,float from,float to,float radius){var matrix=new Matrix4f(cameraToPlayer).mul(pose);capsules.add(new ClothSimulation.Capsule(new Vector3f(0,from,0).mulPosition(matrix),new Vector3f(0,to,0).mulPosition(matrix),radius*player.getScale()));}
    }
    public static Frame prepare(PoseStack pose,AbstractClientPlayer player,PlayerModel<AbstractClientPlayer> model,float partial){
        if(revision!=ArmorArtAssets.revision()){states.clear();revision=ArmorArtAssets.revision();}
        float scale=pose.last().pose().getScale(new Vector3f()).length();
        // Inventory portraits have a screen-space transform, not a world/camera transform.
        if(scale>7||scale<.1f||Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(player.position())>48*48)return null;
        return new Frame(pose,player,model,partial);
    }
    public static float[] deform(Frame context,ArmorSlot slot,ArmorArtAssets.Art art,ArmorArtAssets.Batch batch,PoseStack pose){
        if(context==null||batch.skin()==null)return batch.vertices();
        var slots=states.computeIfAbsent(context.player,p->new EnumMap<>(ArmorSlot.class));
        var worn=slots.get(slot);
        if(worn==null||worn.art()!=art){worn=new Worn(art,new HashMap<>(),new IdentityHashMap<>());slots.put(slot,worn);}
        var surface=worn.surfaces().computeIfAbsent(batch,b->b.skin().output());
        if(batch.segment().equals("cowl"))
            return surface.blend(context.body,context.head,new Matrix4f(pose.last().pose()).invert());
        var cage=art.cloth().get(batch.cloth());
        var state=worn.panels().computeIfAbsent(cage.id(),id->new State(cage));
        if(state.time!=context.time){
            var matrix=new Matrix4f(context.cameraToPlayer).mul(pose.last().pose());
            Vec3 delta=state.origin==null?Vec3.ZERO:context.origin.subtract(state.origin);
            // Remote players interpolate their position and may report zero delta movement.
            double elapsed=context.time-state.time;
            var wind=new Vector3f();
            if(state.origin!=null && elapsed>0 && elapsed<=.4 && delta.lengthSqr()<=16)
                wind.set((float)(-delta.x/elapsed),(float)(-delta.y/elapsed),(float)(-delta.z/elapsed)).mul(4);
            if(wind.lengthSquared()>32*32)wind.normalize(32);
            if(context.player.isInWater())wind.mul(.3f);
            state.simulation.update(context.time,new Vector3f((float)delta.x,(float)delta.y,(float)delta.z),matrix,context.capsules,wind,context.player.onGround());
            state.origin=context.origin;state.time=context.time;
            var inverse=new Matrix4f(matrix).invert();
            for(int i=0;i<state.local.length;i++)
                state.local[i].set(state.simulation.positions()[i]).mulPosition(inverse).sub(cage.nodes().get(i));
        }
        return surface.cage(state.local,state.time);
    }
}
