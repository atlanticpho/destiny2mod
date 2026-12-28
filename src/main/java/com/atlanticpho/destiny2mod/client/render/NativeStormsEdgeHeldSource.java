package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import com.atlanticpho.destiny2mod.client.animation.NativeStormsEdgeMotion;
import com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** Two exact arrival38E7 rows own332CD at primary_weapon. The configured
 * source prop uses its own819D grip and this arrival's completed forearm.
 * MC8px wrist/scale and paid-arrival lifetime are explicit host adapters. */
final class NativeStormsEdgeHeldSource {
    // ACD4 kind2 event22 creates at frame0; event23 destroys at frame35.
    // The original CCEE10 reader scans floorf(playbackSeconds*30), while
    // the same body's final key remains frame40. Budget closure is unrelated.
    private static final float CREATE_TICKS=0f,DESTROY_TICKS=35f*20f/30f;
    private static NativeSolarGrenadeFactory.Resources resources;
    private static Matrix4f gripInverse;
    private static final Map<AbstractClientPlayer,NativeSkillHeldSourceCapture.Held> CURRENT=new WeakHashMap<>();
    static boolean supports(long item){return item==3769507635L;}
    record Prepared(Matrix4f gripInverse){}
    static Prepared prepare(NativeSolarSourceAssets assets)throws IOException{
        var proof=assets.parameter("storms_edge_held_model");
        if(proof.get("item").getAsLong()!=3769507635L||!"80C332CD".equals(proof.get("actor").getAsString())
                ||!"80C35066".equals(proof.get("model").getAsString())||!"80C35063".equals(proof.get("material").getAsString())
                ||!proof.get("material_consumer_verified").getAsBoolean()
                ||!proof.get("shader_bone_palette_consumer_verified").getAsBoolean())
            throw new IOException("Storm arrival original held material/consumer contract differs");
        if(!"80A8ACD4".equals(proof.get("source_clip").getAsString())
                ||proof.get("source_fps").getAsInt()!=30||proof.get("source_held_create_frame").getAsInt()!=0
                ||proof.get("source_held_destroy_frame").getAsInt()!=35)
            throw new IOException("Storm actual clip held creation/destruction events differ");
        var grip=proof.getAsJsonObject("grip");
        if(!"80C332A1".equals(grip.get("component").getAsString())||grip.get("row_offset").getAsInt()!=0x300
                ||!"2E085C75".equals(grip.get("name_hash").getAsString())||grip.get("condition20").getAsInt()!=0
                ||grip.get("pose_selector24").getAsInt()!=0)throw new IOException("Storm own819D grip differs");
        var values=grip.getAsJsonArray("inverse_column_major_source_lengths");float[] matrix=new float[16];
        if(values.size()!=16)throw new IOException("Storm source grip affine extent differs");
        for(int i=0;i<16;i++){matrix[i]=values.get(i).getAsFloat();if(!Float.isFinite(matrix[i]))throw new IOException("Nonfinite source grip");}
        for(int i=12;i<15;i++)matrix[i]=NativeSkillMetric.blocks(matrix[i]);
        var gripInverse=new Matrix4f().set(matrix);
        var vb=assets.modelBufferData("80C3325C");var ib=assets.modelBufferData("80C33260");
        if(vb.stride()!=24||vb.length()!=220*24||ib.length()!=948
                ||!assets.modelBufferData("80C3A649").singleBone())
            throw new IOException("Storm original model buffers differ");
        var vertices=vb.view();
        var indices=ib.view();int count=0;var unique=new java.util.HashSet<Integer>();
        for(int i=0;i<336;i++){int index=Short.toUnsignedInt(indices.getShort(i*2));if(index==65535)continue;
            if(index>=220||vertices.getShort(index*24+6)!=0)throw new IOException("Storm held vertex requires another bone");count++;unique.add(index);}
        if(count!=309||unique.size()!=161)throw new IOException("Storm selected original index set differs");
        return new Prepared(gripInverse);
    }
    static void install(NativeSolarGrenadeFactory.Resources actual,Prepared prepared){
        clear();resources=actual;gripInverse=prepared.gripInverse();
    }
    private static long currentFrame;
    private static Object currentLevel;
    static void clear(){resources=null;CURRENT.clear();currentLevel=null;}
    static boolean certified(JsonObject model,JsonObject mesh,JsonObject part,String material){
        return resources!=null&&"80C35066".equals(model.get("model").getAsString())&&mesh.get("mesh").getAsInt()==0
            &&"80C35063".equals(material)&&"GripStock0".equals(part.get("lod").getAsString())
            &&part.get("part").getAsInt()==0&&part.get("render_stage").getAsInt()==0
            &&part.get("index_offset").getAsInt()==0&&part.get("index_count").getAsInt()==336;
    }
    /** Called inside the actual posed TP model pass, after ArmorAnimatorBridge.prepare. */
    static void captureThirdPerson(AbstractClientPlayer player,PoseStack pose,PlayerModel<AbstractClientPlayer> model,float partial){
        if(resources==null||!NativeSolarMcRenderer.hasSession())return;
        var arrival=NativeStormsEdgeMotion.heldFrame(player,partial);if(arrival==null||!sourceHeldVisible(arrival.sourceTime()))return;
        var orientation=arrival.body().sample("weapon.rotation",0);var offset=arrival.body().sample("weapon.position",0);
        if(orientation==null||offset==null)throw new IllegalStateException("Actual Storm arrival source locator missing");
        var actual=GuardianPoseSockets.modelCaptureTransform(player,GuardianPoseSockets.View.THIRD_PERSON);
        var view=GuardianPoseSockets.currentWorldView();if(actual.isEmpty()||view.isEmpty())return;
        pose.pushPose();try{
            if(!ArmorAnimatorBridge.localCast(player))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
            model.rightArm.translateAndRotate(pose);ArmorAnimatorBridge.bend(pose,player,"right_arm",.25f);
            // Exporter.tracks composes the actual819D primary_weapon local
            // onto EF4BAB19, relative to b_r_hand in this lowerarm, times16.
            pose.translate(NativeSkillMetric.blocks(offset[0]/16),8f/16+NativeSkillMetric.blocks(offset[1]/16),NativeSkillMetric.blocks(offset[2]/16));
            float rad=(float)Math.PI/180;pose.mulPose(new Quaternionf().rotationZYX(orientation[2]*rad,orientation[1]*rad,orientation[0]*rad));
            pose.mulPose(gripInverse);
            var capture=actual.get();var matrix=capture.posedToWorldRelative().mul(pose.last().pose());
            var projection=new Matrix4f(RenderSystem.getProjectionMatrix());
            if(capture.frame()!=GuardianPoseSockets.frame()||!matrix.isFinite()||!projection.isFinite()||!view.get().isFinite())return;
            if(currentFrame!=capture.frame()||currentLevel!=capture.level()){CURRENT.clear();currentFrame=capture.frame();currentLevel=capture.level();}
            CURRENT.put(player,new NativeSkillHeldSourceCapture.Held(player.getId(),3769507635L,arrival.castIdentity(),arrival.sourceBank(),arrival.sourceTime(),
                arrival.bodyClip(),NativeSkillMeshAssets.View.TP,matrix,capture.cameraOrigin(),projection,view.get(),capture.frame(),capture.level()));
        }finally{pose.popPose();}
    }
    static List<NativeSkillHeldSourceCapture.Held> current(){
        return CURRENT.entrySet().stream().filter(e->visible(e.getKey(),e.getValue())).map(Map.Entry::getValue).toList();
    }
    private static boolean visible(AbstractClientPlayer p,NativeSkillHeldSourceCapture.Held h){
        var level=Minecraft.getInstance().level;
        return resources!=null&&level!=null&&h.level()==level&&h.frame()==GuardianPoseSockets.frame()&&level.getEntity(h.ownerId())==p
            &&!p.isRemoved()&&p.isAlive()&&!p.isInvisible()&&!p.isSpectator()&&sourceHeldVisible(h.sourceTime())
            &&NativeStormsEdgeMotion.ownsHeld(p,h.cast(),h.actionKind(),h.bodyClip(),h.sourceTime());
    }
    static boolean needsFrame(){
        for(var row:CURRENT.entrySet())if(visible(row.getKey(),row.getValue()))return true;
        return false;
    }
    private static boolean sourceHeldVisible(float sourceTime){return sourceTime>=CREATE_TICKS&&sourceTime<DESTROY_TICKS;}
    static void render(NativeSkillHeldSourceCapture.Held held,NativeSolarMcSpace space,NativeSolarMcMeshRenderer meshes,
            NativeSolarMcSharedBindings.Frame shared,NativeSolarMcFrameTargets targets,NativeSolarMcFrameTargets.Target scene,boolean transparent)throws IOException{
        if(transparent||!supports(held.inventoryHash())||held.view()!=NativeSkillMeshAssets.View.TP)return;
        var level=Minecraft.getInstance().level;
        if(level==null||!(level.getEntity(held.ownerId()) instanceof AbstractClientPlayer owner)||CURRENT.get(owner)!=held||!visible(owner,held))return;
        var pose=new NativeSolarWork33.Pose(new float[]{0,0,0,1},new float[]{0,0,0,1});
        int submitted=meshes.heldSource("80C35066",pose,Map.of(),Map.of(),shared,targets,scene,false,NativeHammerOfSolHeldSource.sourceModelToSourceWorld(held,space),false);

    }
    private NativeStormsEdgeHeldSource(){}
}
