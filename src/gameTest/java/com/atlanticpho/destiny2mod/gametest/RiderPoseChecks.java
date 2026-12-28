package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.mobility.*;
import com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import java.util.*;

/** Compare actual player parts, armor hinges and submitted skin vertices to BB. */
final class RiderPoseChecks {
    private static final JsonObject EXPECTED=load();
    private static JsonObject load(){
        try(var in=RiderPoseChecks.class.getResourceAsStream("/rider_bb_expected.json")){
            return JsonParser.parseReader(new java.io.InputStreamReader(java.util.Objects.requireNonNull(in),java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    private static float n(JsonArray a,int i){return a.get(i).getAsFloat();}
    private static Vector3f vector(JsonArray a){return new Vector3f(n(a,0),n(a,1),n(a,2));}
    private static Quaternionf rotation(JsonArray a){return new Quaternionf(n(a,0),n(a,1),n(a,2),n(a,3));}
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static void compare(String name,Vector3f position,Quaternionf rotation,JsonObject expected){
        check(position.distance(vector(expected.getAsJsonArray("position")))<.01f,"BB position mismatch "+name+": "+position);
        check(Math.abs(rotation.dot(rotation(expected.getAsJsonArray("quaternion"))))>.99999f,"BB rotation mismatch "+name);
    }
    static void check(Minecraft mc){
        var renderer=(net.minecraft.client.renderer.entity.player.PlayerRenderer)mc.getEntityRenderDispatcher().getRenderer(mc.player);
        var m=renderer.getModel();
        var parts=new ModelPart[]{m.head,m.body,m.leftArm,m.rightArm,m.leftLeg,m.rightLeg};
        String[] names={"head","torso","leftArm","rightArm","leftLeg","rightLeg"};
        String[] armorNames={"head","body","left_arm","right_arm","left_leg","right_leg"};
        ArmorAnimatorBridge.prepare(mc.player,0);
        check(ArmorAnimatorBridge.localCast(mc.player),"waist must not be reapplied to flattened head/arms");
        for(int i=0;i<parts.length;i++){
            var p=parts[i];
            compare(names[i],new Vector3f(p.x,p.y,p.z),new Quaternionf().rotationZYX(p.zRot,p.yRot,p.xRot),EXPECTED.getAsJsonObject("bones").getAsJsonObject(names[i]));
            if(i==0)continue;
            float pivot=names[i].endsWith("Arm")?.25f:.375f;
            var pose=new PoseStack();p.translateAndRotate(pose);ArmorAnimatorBridge.bend(pose,mc.player,armorNames[i],pivot);
            var point=new Vector3f(0,pivot,0).mulPosition(pose.last().pose()).mul(16);
            var q=pose.last().pose().getNormalizedRotation(new Quaternionf());
            String joint=i==1?"body__bend":names[i]+"__bend";
            compare(joint,point,q,EXPECTED.getAsJsonObject("joints").getAsJsonObject(joint));
        }
        check(new Vector3f(m.jacket.x,m.jacket.y,m.jacket.z).distance(m.body.x,m.body.y,m.body.z)<.01f,"jacket detached");
        // Run the same geometry hook used by ModelPart.render, with an identity
        // world stack. This catches a missing waist bend or bending the wrong half.
        var vertices=new Collector();
        check(EmoteSkinParts.render(m.body,new PoseStack(),vertices,0,0,-1),"body skin hinge not rendered");
        for(var point:EXPECTED.getAsJsonArray("body_vertices")){
            var want=vector(point.getAsJsonArray());
            check(vertices.points.stream().anyMatch(v->v.distance(want)<.01f),"BB skin vertex missing "+want);
        }
        var jacket=new Collector();check(EmoteSkinParts.render(m.jacket,new PoseStack(),jacket,0,0,-1)&&!jacket.points.isEmpty(),"jacket skin hinge not rendered");
    }
    private static final class Collector implements VertexConsumer {
        final List<Vector3f> points=new ArrayList<>();
        public VertexConsumer addVertex(float x,float y,float z){points.add(new Vector3f(x,y,z).mul(16));return this;}
        public VertexConsumer setColor(int r,int g,int b,int a){return this;}
        public VertexConsumer setUv(float u,float v){return this;}
        public VertexConsumer setUv1(int u,int v){return this;}
        public VertexConsumer setUv2(int u,int v){return this;}
        public VertexConsumer setNormal(float x,float y,float z){return this;}
    }
}
