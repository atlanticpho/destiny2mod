package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.render.NativeLensRenderer;
import com.atlanticpho.destiny2mod.item.SourceSwordItem;
import com.google.gson.JsonObject;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** Test-only observers surround real item submissions and native layer capture. */
public final class SourceSwordRenderWitness {
    private record ItemDraw(long began,boolean shadow){}
    private record Capture(int queued,boolean shadow){}
    private static final ArrayDeque<ItemDraw> ITEMS=new ArrayDeque<>();
    private static final ArrayDeque<Capture> CAPTURES=new ArrayDeque<>();
    private static final List<Long> MAIN=new ArrayList<>(),SHADOW=new ArrayList<>();
    private static final java.util.Map<String,JsonObject> SHADERS=new java.util.LinkedHashMap<>();
    private static final java.lang.reflect.Field QUEUE;
    private static long rejected,mainLayers,shadowCaptures;
    private static String failure;
    private static int gripSamples;
    private static double maximumGripError;
    private static final com.google.gson.JsonArray GUARD_MODELS=new com.google.gson.JsonArray();
    private static final java.util.Set<Integer> GUARD_TICKS=new java.util.HashSet<>();
    private static final float[] LEG_MIN=new float[6],LEG_MAX=new float[6];
    private static final java.util.Set<Integer> STATIC_GUARD_TICKS=new java.util.HashSet<>();
    private static double staticGuardRotationError,staticGuardPositionError;
    public static void player(net.minecraft.client.player.AbstractClientPlayer player,net.minecraft.client.model.PlayerModel<?> model,float partial) {
        if(!enabled()||IrisShadowPass.active()||player!=net.minecraft.client.Minecraft.getInstance().player)return;
        var action=com.atlanticpho.destiny2mod.client.input.SourceSwordInput.state(player);
        var motion=com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.debug(player);
        if(action==null||!action.guarding()||motion==null||!player.onGround())return;
        var profile=com.atlanticpho.destiny2mod.combat.SourceSwordCombat.profile(player.getMainHandItem());
        if(profile!=null&&motion.mode().startsWith(profile.guard.clip+":")&&motion.transitionWeight()>=1&&motion.speed()==0) {
            var idle=com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.get(com.atlanticpho.destiny2mod.client.animation.SourceSwordPose.resource(profile.idleClip));
            float end=0;for(var frames:idle.tracks().values())end=Math.max(end,frames.getLast().tick());
            float modelPartial=com.atlanticpho.destiny2mod.compat.playeranimator.PlayerAnimatorCompat.isInstalled()?partial:(player.tickCount+partial)-player.tickCount;
            float time=profile.idlePoseSeconds!=null?(float)(profile.idlePoseSeconds*20):end>0?(float)((player.level().getGameTime()+(double)modelPartial)%end):0;
            String[] bones={"torso","leftLeg","rightLeg"};var parts=new net.minecraft.client.model.geom.ModelPart[]{model.body,model.leftLeg,model.rightLeg};
            for(int i=0;i<3;i++){
                var a=idle.sample(bones[i]+".rotation",time);var p=idle.sample(bones[i]+".position",time);var part=parts[i];float rad=(float)(Math.PI/180);
                var expected=new org.joml.Quaternionf().rotationZYX(a[2]*rad,a[1]*rad,a[0]*rad);
                var actual=new org.joml.Quaternionf().rotationZYX(part.zRot,part.yRot,part.xRot);
                staticGuardRotationError=Math.max(staticGuardRotationError,expected.transform(new org.joml.Vector3f(0,1,0)).distance(actual.transform(new org.joml.Vector3f(0,1,0))));
                float bx=i==1?1.9f:i==2?-1.9f:0,by=i==0?0:12;
                staticGuardPositionError=Math.max(staticGuardPositionError,new org.joml.Vector3f(p[0]+bx,p[1]+by,p[2]).distance(new org.joml.Vector3f(part.x,part.y,part.z)));
            }
            STATIC_GUARD_TICKS.add(player.tickCount);
            if(staticGuardRotationError>.002||staticGuardPositionError>.01)failure="Stationary guard replaced unkeyed pelvis/legs with attack basis: rotation="+staticGuardRotationError+" position="+staticGuardPositionError;
        }
        if(!motion.mode().equals("guard_locomotion"))return;
        float[] angles={model.leftLeg.xRot,model.leftLeg.yRot,model.leftLeg.zRot,model.rightLeg.xRot,model.rightLeg.yRot,model.rightLeg.zRot};
        for(int i=0;i<6;i++){LEG_MIN[i]=Math.min(LEG_MIN[i],angles[i]);LEG_MAX[i]=Math.max(LEG_MAX[i],angles[i]);}
        if(GUARD_TICKS.add(player.tickCount)){
            var row=new JsonObject();row.addProperty("tick",player.tickCount);row.addProperty("phase",motion.phase());row.addProperty("speed",motion.speed());
            row.add("rendered_leg_angles_radians",new com.google.gson.Gson().toJsonTree(angles));GUARD_MODELS.add(row);
        }
    }
    public static void grip(float error){gripSamples++;maximumGripError=Math.max(maximumGripError,error);
        if(!Float.isFinite(error)||error>1e-4f)failure="Actual sword root detached from MC palm: "+error;}
    static {try{QUEUE=NativeLensRenderer.class.getDeclaredField("QUEUE");QUEUE.setAccessible(true);}catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
    private SourceSwordRenderWitness(){}
    private static int queue(){try{return ((List<?>)QUEUE.get(null)).size();}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}
    public static boolean enabled(){return Boolean.getBoolean("destiny2mod.sourceSwordRenderClientSmoke");}
    public static void beginItem(ItemStack stack,net.minecraft.world.item.ItemDisplayContext context){if(enabled()){
        boolean sword=stack.getItem() instanceof SourceSwordItem&&context==net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
        if(sword){shader(false);shader(true);}ITEMS.push(sword?new ItemDraw(System.nanoTime(),IrisShadowPass.active()):new ItemDraw(0,false));}}
    private static void shader(boolean emission){
        var shader=emission?net.minecraft.client.renderer.GameRenderer.getRendertypeEyesShader():net.minecraft.client.renderer.GameRenderer.getRendertypeEntityCutoutShader();
        if(shader==null)return;String key=(IrisShadowPass.active()?"shadow:":"main:")+emission+":"+shader.getId();
        if(SHADERS.containsKey(key))return;var row=new JsonObject();row.addProperty("class",shader.getClass().getName());row.addProperty("program",shader.getId());
        row.addProperty("shadow",IrisShadowPass.active());row.addProperty("emission",emission);row.addProperty("ModelViewMat",shader.getUniform("ModelViewMat")!=null);
        row.addProperty("NormalMat",shader.getUniform("NormalMat")!=null);row.addProperty("iris_Normal_attribute",org.lwjgl.opengl.GL20.glGetAttribLocation(shader.getId(),"iris_Normal"));
        row.addProperty("Normal_attribute",org.lwjgl.opengl.GL20.glGetAttribLocation(shader.getId(),"Normal"));SHADERS.put(key,row);
    }
    public static void endItem(){if(!enabled())return;var draw=ITEMS.pop();if(draw.began>0)(draw.shadow?SHADOW:MAIN).add(System.nanoTime()-draw.began);}
    public static void beginCapture(){if(enabled())CAPTURES.push(new Capture(queue(),IrisShadowPass.active()));}
    public static void endCapture(){if(!enabled())return;var capture=CAPTURES.pop();int added=queue()-capture.queued;
        if(capture.shadow){shadowCaptures++;rejected+=added==0?1:0;if(added!=0)failure="Shadow traversal appended "+added+" deferred main-camera layers";}
        else if(added>0)mainLayers+=added;
    }
    public static String failure(){return failure;}
    public static void clear(){MAIN.clear();SHADOW.clear();SHADERS.clear();rejected=0;mainLayers=0;shadowCaptures=0;gripSamples=0;maximumGripError=0;
        GUARD_MODELS.asList().clear();GUARD_TICKS.clear();STATIC_GUARD_TICKS.clear();staticGuardRotationError=staticGuardPositionError=0;
        java.util.Arrays.fill(LEG_MIN,Float.POSITIVE_INFINITY);java.util.Arrays.fill(LEG_MAX,Float.NEGATIVE_INFINITY);}
    public static JsonObject sample(){
        var row=new JsonObject();row.add("main_item_draw_cpu_ms",stats(MAIN));row.add("shadow_item_draw_cpu_ms",stats(SHADOW));
        row.addProperty("actual_shadow_mesh_captures",shadowCaptures);row.addProperty("actual_shadow_captures_without_main_queue_append",rejected);
        row.addProperty("actual_main_layers_appended",mainLayers);row.addProperty("pending_item_observers",ITEMS.size());row.addProperty("pending_capture_observers",CAPTURES.size());
        row.addProperty("actual_palm_mount_samples",gripSamples);row.addProperty("maximum_palm_mount_error_blocks",maximumGripError);
        float legRange=0;for(int i=0;i<6;i++)if(Float.isFinite(LEG_MIN[i]))legRange=Math.max(legRange,LEG_MAX[i]-LEG_MIN[i]);
        row.addProperty("actual_guard_moving_rendered_ticks",GUARD_TICKS.size());row.addProperty("actual_guard_moving_leg_range_radians",legRange);
        row.add("actual_guard_moving_player_models",GUARD_MODELS.deepCopy());
        row.addProperty("actual_static_guard_rendered_ticks",STATIC_GUARD_TICKS.size());
        row.addProperty("actual_static_guard_base_axis_error",staticGuardRotationError);row.addProperty("actual_static_guard_base_position_error_pixels",staticGuardPositionError);
        row.add("actual_shader_contracts",new com.google.gson.Gson().toJsonTree(SHADERS.values()));
        return row;
    }
    public static JsonObject stats(List<Long> nanos){
        var row=new JsonObject();row.addProperty("samples",nanos.size());
        if(!nanos.isEmpty()){var sorted=new ArrayList<>(nanos);sorted.sort(Long::compareTo);double sum=0;for(long n:nanos)sum+=n;
            row.addProperty("mean",sum/nanos.size()/1e6);row.addProperty("p95",sorted.get(Math.min(sorted.size()-1,(int)Math.floor(sorted.size()*.95)))/1e6);
            row.addProperty("p99",sorted.get(Math.min(sorted.size()-1,(int)Math.floor(sorted.size()*.99)))/1e6);row.addProperty("maximum",sorted.getLast()/1e6);}
        return row;
    }
}
