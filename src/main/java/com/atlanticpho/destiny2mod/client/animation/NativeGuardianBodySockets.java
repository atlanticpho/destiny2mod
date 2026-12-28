package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.HeldWeaponRenderContext;
import com.atlanticpho.destiny2mod.client.render.NativeWeaponInstance;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Actor-owned primary_weapon locator. Shares the body clock and MC wrist frame.
 * Conditional primary only; original live IK and independent FP holding remain open. */
public final class NativeGuardianBodySockets {
    private static volatile Map<String,String> bindings=Map.of();
    private record Mount(float scale,Vector3f proportionOffset,Vector3f gripPoint,Vector3f supportPoint,Vector3f supportDelta){}
    public static final class Prepared {
        private final Map<String,String> bindings;
        private final Map<ResourceLocation,Mount> mounts=new HashMap<>();
        public Prepared(ResourceManager manager){bindings=loadBindings(manager);}
        public JsonObject readMount(ResourceManager manager,ResourceLocation gun) {
            var location=ResourceLocation.fromNamespaceAndPath(gun.getNamespace(),"native/"+gun.getPath()+"_mounts.json");
            var input=manager.getResource(location);
            if(input.isEmpty())return null;
            var resource=input.get();
            try(var reader=resource.openAsReader()){
                var root=JsonParser.parseReader(reader).getAsJsonObject();
                var mount=decodeMount(manager,gun,resource,root);
                if(mount!=null)mounts.put(gun,mount);
                return root;
            }catch(Exception error){
                Destiny2Mod.LOGGER.warn("Invalid source weapon mount {}",gun,error);
                return null;
            }
        }
    }
    public static long ownedGripDraws;
    public static double lastGripError;
    public static String lastOwnedGripGun="";
    public static String lastOwnedPalm="right";
    public static long supportFits;
    public static float lastSupportError,lastSupportShift;
    public static long renderedSupportFrame=-1;
    public static Vector3f renderedSupportCamera=new Vector3f();
    public static Vector3f renderedGripCamera=new Vector3f();
    private static volatile Map<ResourceLocation,Mount> mounts=Map.of();
    private static Map<String,String> loadBindings(ResourceManager manager) {
        var resource=manager.getResource(ResourceLocation.parse("destiny2mod:guardian_body_sockets.json"));
        if(resource.isEmpty())return Map.of();
        try(var reader=resource.get().openAsReader()) {
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            var result=new HashMap<String,String>();
            for(var value:root.getAsJsonArray("bindings")) {
                var row=value.getAsJsonObject();String body=row.get("body_clip").getAsString(),socket=row.get("socket_clip").getAsString();
                var bodyFile=manager.getResource(ResourceLocation.fromNamespaceAndPath("destiny2mod","guardian_animations/"+body+".json"));
                var socketFile=manager.getResource(ResourceLocation.fromNamespaceAndPath("destiny2mod","guardian_animations/"+socket+".json"));
                if(bodyFile.isEmpty()||socketFile.isEmpty()||!bodyFile.get().sourcePackId().equals(socketFile.get().sourcePackId()))continue;
                result.put(body,socket);
            }
            return result;
        }catch(Exception error){Destiny2Mod.LOGGER.error("Could not load native body sockets",error);return Map.of();}
    }
    public static void apply(Prepared loaded) {
        bindings=loaded.bindings;mounts=loaded.mounts;NativeGuardianGroundPose.clear();NativeGuardianAirPose.clear();
    }
    /** Add only admitted socket channels before body loop closure/direction blending. */
    public static Map<String,float[]> snapshot(String body,GuardianMotionClips.Clip clip,float time) {
        var result=GuardianPoseComposition.snapshot(clip,time);String id=bindings.get(body);
        var socket=id==null?null:GuardianMotionClips.get(id);
        if(socket!=null&&socket.localRig()) {
            var rotation=socket.sample("weapon.rotation",time);var position=socket.sample("weapon.position",time);
            if(rotation!=null&&position!=null){result.put("weapon.rotation",rotation);result.put("weapon.position",position);}
        }
        return result;
    }
    private static Mount sourceMount(ResourceLocation gun) {
        return mounts.get(gun);
    }
    private static Mount decodeMount(ResourceManager manager,ResourceLocation id,Resource resource,JsonObject root) {
        try {
            var source=root.getAsJsonObject("source");
                String schema=source.get("schema").getAsString();
                boolean modelLocator=schema.equals("mc_model_hand_locator");
                if(!modelLocator&&!schema.equals("8080819D"))return null;
                if(modelLocator){
                    var model=ResourceLocation.parse(source.get("model").getAsString());
                    var asset=manager.getResource(ResourceLocation.fromNamespaceAndPath(
                        model.getNamespace(),"geo_models/"+model.getPath()+".json"));
                if(asset.isEmpty()||!asset.get().sourcePackId().equals(resource.sourcePackId()))return null;
                }
                boolean grip=modelLocator;
                if(!modelLocator)for(var value:source.getAsJsonArray("rows")) {
                    var row=value.getAsJsonObject();
                    if(row.has("name")&&!row.get("name").isJsonNull()&&row.get("name").getAsString().equals("grip")
                        &&row.get("name_hash").getAsString().equals("2E085C75"))grip=true;
                }
                float scale=root.get("thirdperson_scale").getAsFloat();
                if(!grip||!Float.isFinite(scale)||scale<=0||scale>16)return null;
                var correction=new Vector3f();
                if(root.has("model_units_per_metre")){
                    float units=root.get("model_units_per_metre").getAsFloat();
                    if(!Float.isFinite(units)||units<=0||units>256)return null;
                    var pivot=root.getAsJsonObject("mounts").getAsJsonObject("thirdperson_hand").getAsJsonArray("pivot");
                    // Body socket tracks retain their source-metre wrist offset.
                    // Enlarge around the owned grip so that changing weapon
                    // proportions does not pull its handle away from the palm.
                    correction.set(pivot.get(0).getAsFloat(),-pivot.get(1).getAsFloat(),pivot.get(2).getAsFloat())
                        .mul((16f/units-scale)/16f);
                    if(!correction.isFinite())return null;
                }
                Vector3f ownedGrip=null;
                if(root.has("grip_binding")&&root.get("grip_binding").getAsString().equals("owned_socket_at_mc_palm")) {
                    var p=root.getAsJsonObject("mounts").getAsJsonObject("thirdperson_hand").getAsJsonArray("pivot");
                    ownedGrip=new Vector3f(p.get(0).getAsFloat(),-p.get(1).getAsFloat(),p.get(2).getAsFloat()).div(16);
                    if(!ownedGrip.isFinite())return null;
                }
                Vector3f support=null;
                if(ownedGrip!=null&&root.has("owned_support")){
                    var row=root.getAsJsonObject("owned_support");
                    if(!row.get("policy").getAsString().equals("owned_idle_internal_hold")||!row.get("name_hash").getAsString().equals("92F2F49E"))return null;
                    var v=row.getAsJsonArray("render_pixels");support=new Vector3f(v.get(0).getAsFloat(),v.get(1).getAsFloat(),v.get(2).getAsFloat());
                    if(!support.isFinite())return null;
                }
                return new Mount(scale,correction,ownedGrip,support,support==null?null:new Vector3f(support).sub(new Vector3f(ownedGrip).mul(16)).mul(scale));
            }catch(Exception error){Destiny2Mod.LOGGER.warn("Invalid source weapon mount {}",id,error);return null;}
    }
    /** Actual render partial is required only for Golden's selected grip palette.
     * The legacy public entrance and ordinary weapon fitting remain unchanged. */
    public static GuardianMotionClips.Clip fitSupport(Player player,GuardianMotionClips.Clip pose,float partial){
        if(com.atlanticpho.destiny2mod.client.SuperClient.active(player)||NativeGuardianSuperMotion.goldenPresentation(player,partial)!=null)return NativeGuardianSuperMotion.fitHands(player,pose,partial);
        return fitGun(player,pose);
    }
    public static GuardianMotionClips.Clip fitSupport(Player player,GuardianMotionClips.Clip pose){
        // The roaming super owns a different held actor. Inventory equipment
        // still exists, but its hidden gun must not constrain either hand.
        if(com.atlanticpho.destiny2mod.client.SuperClient.active(player)||NativeGuardianSuperMotion.goldenPresentation(player,Float.NaN)!=null)return NativeGuardianSuperMotion.fitHands(player,pose);
        return fitGun(player,pose);
    }
    private static GuardianMotionClips.Clip fitGun(Player player,GuardianMotionClips.Clip pose){
        var stack=player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);if(gun==null)return pose;
        if(NativeGuardianBowPose.enabled(stack))return pose;
        var mount=sourceMount(gun.getGunId(stack));if(mount==null||mount.supportPoint==null)return pose;
        var values=GuardianPoseComposition.snapshot(pose,0);
        var delta=mount.supportDelta;
        var result=NativeWeaponSupportConstraint.fit(values,delta);
        if(!result.applied())return pose;
        supportFits++;lastSupportError=result.leftError();lastSupportShift=result.shift();
        return GuardianPoseComposition.frozen(values);
    }
    public static boolean ownsPalm(Player player){
        var stack=player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);if(gun==null)return false;
        var mount=sourceMount(gun.getGunId(stack));return mount!=null&&mount.gripPoint!=null;
    }
    static float modelScale(Player player){
        var stack=player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);if(gun==null)return 0;
        var mount=sourceMount(gun.getGunId(stack));return mount==null?0:mount.scale;
    }
    public static boolean heldRoot(PoseStack pose,ItemStack stack,Vector3f displayScale) {
        return heldRoot(pose,stack,displayScale,false);
    }
    public static boolean heldRoot(PoseStack pose,ItemStack stack,Vector3f displayScale,boolean leftDisplay) {
        var context=HeldWeaponRenderContext.current();
        if(context==null||!(context.owner() instanceof Player player)
            ||!NativeWeaponInstance.same(stack,player.getMainHandItem())||displayScale==null)return false;
        var gun=IGun.getIGunOrNull(stack);if(gun==null)return false;
        var mount=sourceMount(gun.getGunId(stack));if(mount==null)return false;float scale=mount.scale;
        // A custom display scale needs a separate proportion adapter.
        if(Math.abs(displayScale.x-scale)>1e-5||Math.abs(displayScale.y-scale)>1e-5||Math.abs(displayScale.z-scale)>1e-5)return false;
        var sample=NativeGuardianGroundPose.presentation(player,context.partialTick());if(sample==null)return false;
        var rotation=sample.clip().sample("weapon.rotation",sample.time());
        var offset=sample.clip().sample("weapon.position",sample.time());if(rotation==null||offset==null)return false;
        boolean bow=!com.atlanticpho.destiny2mod.client.SuperClient.active(player)&&NativeGuardianBowPose.enabled(stack);
        var bowFrame=bow?com.atlanticpho.destiny2mod.client.render.NativeBowWorldPose.sample(player,stack,context.partialTick()):null;
        if(bow&&bowFrame==null)return false;
        var gripPoint=bow?new Vector3f(bowFrame.grip()).div(16):mount.gripPoint;
        var supportPoint=bow?bowFrame.support():mount.supportPoint;
        var anchor=bow?new Vector3f(supportPoint).div(16):gripPoint;
        var orientation=quaternion(rotation);
        if(bow){
            // Source socket channels retain their right-forearm convention for
            // action deltas. Rendering alone rebases the rigid bow onto the
            // actual left forearm; its arrow remains an internal source bone.
            var right=quaternion(sample.clip().sample("rightArm.rotation",sample.time()))
                .mul(quaternion(sample.clip().sample("rightArm.joint_rotation",sample.time())));
            var left=quaternion(sample.clip().sample("leftArm.rotation",sample.time()))
                .mul(quaternion(sample.clip().sample("leftArm.joint_rotation",sample.time())));
            orientation=left.invert().mul(right).mul(orientation);
        }
        // Invert ItemRenderer centering, vanilla hand offset and its -90/180 display rotations.
        // These rotations cancel the host's item frame; they do not turn the source model around.
        pose.translate(.5,.5,.5);pose.translate(leftDisplay?1./16:-1./16,-.125,.625);
        pose.mulPose(Axis.YN.rotationDegrees(180));pose.mulPose(Axis.XP.rotationDegrees(90));
        // The visible MC palm/socket is at pixel 9 (GuardianSocketLayer).
        // Pixel 12 is the arm's end; mounting there leaves a three-pixel gap.
        pose.translate(0,.5625,0);
        var palm=new Vector3f();pose.last().pose().transformPosition(palm);
        if(anchor==null)pose.translate(offset[0]/16.,offset[1]/16.,offset[2]/16.);
        pose.mulPose(orientation);
        if(anchor==null)pose.translate(mount.proportionOffset.x,mount.proportionOffset.y,mount.proportionOffset.z);
        pose.scale(scale,scale,scale);
        if(anchor!=null)pose.translate(-anchor.x,-anchor.y,-anchor.z);
        // BedrockModel.convertPivot places a root at Y=24 pixels.
        pose.translate(0,-1.5,0);
        if(anchor!=null){
            var actual=new Vector3f(anchor).add(0,1.5f,0);pose.last().pose().transformPosition(actual);
            lastGripError=actual.distance(palm);ownedGripDraws++;lastOwnedGripGun=gun.getGunId(stack).toString();lastOwnedPalm=bow?"left":"right";
        }
        if(supportPoint!=null&&gripPoint!=null&&com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.worldPass()){
            var view=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.currentWorldView();
            if(view.isPresent()&&view.get().equals(com.mojang.blaze3d.systems.RenderSystem.getModelViewMatrix(),1e-4f)){
                var point=new Vector3f(supportPoint).div(16).add(0,1.5f,0);pose.last().pose().transformPosition(point);
                view.get().transformPosition(point);renderedSupportCamera=point;
                var grip=new Vector3f(gripPoint).add(0,1.5f,0);pose.last().pose().transformPosition(grip);
                view.get().transformPosition(grip);renderedGripCamera=grip;
                renderedSupportFrame=com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets.frame();
            }
        }
        return true;
    }
    private static Quaternionf quaternion(float[] value){
        if(value==null)return new Quaternionf();float rad=(float)Math.PI/180;
        return new Quaternionf().rotationZYX(value[2]*rad,value[1]*rad,value[0]*rad);
    }
    private NativeGuardianBodySockets(){}
}
