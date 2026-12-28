package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

/** All installed native guns; real look/movement/ADS/recoil inputs and actual
 * GL reticle uniforms. Does not substitute animations or native parameters. */
public final class SourceReticleFrameClientSmoke {
    private static final org.joml.Matrix4f HOST_PARENT=new org.joml.Matrix4f();
    private static long hostFrame=-1;
    private static int parentSamples;
    private static float maxParentError;
    public static void hostParent(org.joml.Matrix4f pose){HOST_PARENT.set(pose);hostFrame=ClientEvent.frameSeq();}
    private static void neutralParent(org.joml.Matrix4f pose){
        if(index<0||tick<25)return;
        check(hostFrame==ClientEvent.frameSeq(),"missing independent host parent observer");
        float error=0;for(int c=0;c<4;c++)for(int r=0;r<4;r++)error=Math.max(error,Math.abs(pose.get(c,r)-HOST_PARENT.get(c,r)));
        maxParentError=Math.max(maxParentError,error);parentSamples++;
        check(error<.000003f,"upstream delayed MC rotation survived: "+error);
    }
    private static final JsonObject REPORT=new JsonObject();
    private static final JsonArray CASES=new JsonArray(),EXCLUDED=new JsonArray();
    private static List<String> guns;
    private static int index=-1,tick,wait,frames,cameraSamples,captureSamples,drawSamples,glErrors,shots,lagSamples;
    private static long lastFrame=-1,lastEvaluations,worldBase;
    private static volatile boolean equipped;
    private static volatile String instance;
    private static float maxBobLag,maxGpuError,maxOffsetError;
    private static JsonObject row;
    private static Path output;
    private static void check(boolean ok,String why){if(!ok)throw new AssertionError("Reticle frame: "+why);}
    private static void write(Minecraft mc,String status,String failure){
        REPORT.addProperty("status",status);if(failure!=null)REPORT.addProperty("failure",failure);
        REPORT.add("cases",CASES);REPORT.add("excluded",EXCLUDED);REPORT.addProperty("gl_errors",glErrors);
        REPORT.addProperty("original_visual_parity_claimed",false);
        REPORT.addProperty("actual_shaderpack_enabled",MeshShaders.isIrisShaderPackInUse());
        try{Files.writeString(output,new GsonBuilder().setPrettyPrinting().create().toJson(REPORT));}catch(Exception e){throw new IllegalStateException(e);}
    }
    private static ItemStack stack(String slug){return new ItemStack(slug.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(slug).value());}
    static void tick(Minecraft mc){try{
        mc.mouseHandler.releaseMouse();
        if(guns==null){
            output=mc.gameDirectory.toPath().resolve("reticle-frame-acceptance.json");
            var all=new TreeSet<>(ModRegistry.GENERATED_GUNS.keySet());all.add("mountaintop");guns=new ArrayList<>();
            for(String slug:all){var d=TimelessAPI.getGunDisplay(stack(slug)).orElse(null);
                if(d!=null&&NativeFirstPersonFrame.nativePose(d))guns.add(slug);else EXCLUDED.add(slug);}
            String requested=System.getProperty("destiny2mod.sourceSmokeWeapon","");
            if(!requested.isBlank())guns.removeIf(slug->!Arrays.asList(requested.split(",")).contains(slug));
            NativeFirstPersonFrame.neutralHandParentProbe=SourceReticleFrameClientSmoke::neutralParent;
            check(!guns.isEmpty(),"no native guns");NativeReticleRenderer.drawnMeshProbe=SourceReticleFrameClientSmoke::gpu;
            NativeFirstPersonFrame.worldPoseProbe=(model,isolated)->{
                if(isolated)for(String name:model.getIndexBones().keySet()){var p=model.getNode(name);if(p==null)continue;
                    check(p.offsetX==0&&p.offsetY==0&&p.offsetZ==0,"world inherited FP translation");
                    check(p.additionalQuaternion.x==0&&p.additionalQuaternion.y==0&&p.additionalQuaternion.z==0&&p.additionalQuaternion.w==1,"world inherited FP rotation");
                    check(p.xScale==1&&p.yScale==1&&p.zScale==1,"world inherited FP scale");}
            };
        }
        if(index<0||tick>=110){
            mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);
            if(index>=0){
                check(frames>30&&cameraSamples==frames,"every body sample has same-frame camera: "+guns.get(index));
                check(lagSamples>3,"look input did not exercise delayed MC bob");
                check(parentSamples>30,"host-parent cancellation not observed");
                row.addProperty("independent_host_parent_samples",parentSamples);row.addProperty("max_host_parent_matrix_error",maxParentError);
                row.addProperty("render_frames",frames);row.addProperty("camera_samples",cameraSamples);
                row.addProperty("animated_capture_samples",captureSamples);row.addProperty("actual_gpu_reticle_draws",drawSamples);
                row.addProperty("max_delayed_mc_bob_degrees",maxBobLag);row.addProperty("max_gpu_uniform_error",maxGpuError);
                row.addProperty("max_reticle_offset_error_gui_pixels",maxOffsetError);row.addProperty("accepted_trigger_calls",shots);
                row.addProperty("world_pose_isolations",NativeFirstPersonFrame.worldIsolations-worldBase);
                check(NativeFirstPersonFrame.worldIsolations>worldBase,"same-model world gun path was not rendered");
                row.addProperty("status","PASS");CASES.add(row);write(mc,"RUNNING",null);
            }
            if(++index>=guns.size()){write(mc,"PASS",null);NativeReticleRenderer.drawnMeshProbe=null;mc.stop();return;}
            tick=wait=frames=cameraSamples=captureSamples=drawSamples=shots=lagSamples=0;
            maxBobLag=maxGpuError=maxOffsetError=maxParentError=0;parentSamples=0;lastFrame=-1;lastEvaluations=NativeFirstPersonFrame.evaluations;equipped=false;
            row=new JsonObject();row.addProperty("weapon",guns.get(index));mc.options.bobView().set(index%2==0);
            worldBase=NativeFirstPersonFrame.worldIsolations;
            row.addProperty("view_bobbing",mc.options.bobView().get());mc.options.framerateLimit().set(index%3==0?30:index%3==1?60:144);
            mc.player.getInventory().selected=1;var id=mc.player.getUUID();var slug=guns.get(index);
            mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);var weapon=stack(slug);
                ((GunItem)weapon.getItem()).initializeStoredComponents(weapon);com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(weapon);
                instance=com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(weapon);
                weapon.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(weapon));
                p.getInventory().setItem(0,weapon);p.getInventory().setItem(1,ItemStack.EMPTY);p.inventoryMenu.broadcastChanges();equipped=true;
                for(var entity:p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class,p.getBoundingBox().inflate(64)))if(entity.getTags().contains("ReticleFrameFixture"))entity.discard();
                var stand=new net.minecraft.world.entity.decoration.ArmorStand(p.serverLevel(),p.getX(),p.getY(),p.getZ()-2);
                stand.setShowArms(true);stand.setNoGravity(true);stand.addTag("ReticleFrameFixture");
                stand.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND,weapon.copy());p.serverLevel().addFreshEntity(stand);
            });return;
        }
        if(!equipped||!Objects.equals(instance,com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(mc.player.getInventory().getItem(0)))){check(++wait<800,"equip timeout");return;}
        mc.player.getInventory().selected=0;tick++;var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(tick==35)op.aim(true);if(tick==85)op.aim(false);
        mc.options.keyUp.setDown(tick>=25&&tick<80);
        // Entity.turn is the real MouseHandler entry; MC's bob remains tick-owned.
        if(tick>=25)mc.player.turn(Math.sin(tick*.8)*180,Math.cos(tick*.6)*30);
        if(tick==48||tick==49)mc.player.setYRot(tick==48?179:-179);
        if(tick==60||tick==73)if(op.shoot()==com.atlanticpho.destiny2mod.api.entity.ShootResult.SUCCESS)shots++;
    }catch(Throwable e){if(output!=null)write(mc,"FAIL",e.toString());throw e instanceof RuntimeException r?r:new IllegalStateException(e);}}
    static void frame(Minecraft mc){
        if(index<0||guns==null||index>=guns.size()||tick<25||!equipped||mc.player==null)return;
        try{
            long f=ClientEvent.frameSeq();if(f==lastFrame)return;lastFrame=f;
            check(NativeFirstPersonFrame.preparedFrame()==f&&NativeFirstPersonFrame.bodyFrame==f,"stale animation/body frame");
            if(frames>0)check(NativeFirstPersonFrame.evaluations-lastEvaluations<=1,"pose advanced twice per frame");
            lastEvaluations=NativeFirstPersonFrame.evaluations;frames++;if(NativeFirstPersonFrame.cameraFrame==f)cameraSamples++;
            check(NativeFirstPersonFrame.legacyLookWeight==0,"MC delayed look contaminated native pose");
            float p=NativeFirstPersonFrame.partialTick;
            check(Math.abs(NativeFirstPersonFrame.inputYaw-mc.player.getViewYRot(p))<.001,"stale yaw");
            check(Math.abs(NativeFirstPersonFrame.inputPitch-mc.player.getViewXRot(p))<.001,"stale pitch");
            float lag=Math.abs(mc.player.getViewYRot(p)-net.minecraft.util.Mth.lerp(p,mc.player.yBobO,mc.player.yBob));
            maxBobLag=Math.max(maxBobLag,lag);if(lag>.1)lagSamples++;
            if(AdsReticleMotion.hasCapture()){captureSamples++;check(AdsReticleMotion.capturedFrame()==f,"stale animated optic");}
            while(GL11.glGetError()!=GL11.GL_NO_ERROR)glErrors++;check(glErrors==0,"GL error");
        }catch(Throwable e){write(mc,"FAIL",e.toString());throw e instanceof RuntimeException r?r:new IllegalStateException(e);}
    }
    private static void gpu(net.minecraft.client.renderer.ShaderInstance shader,float[][] points){
        if(index<0||tick<25)return;var mc=Minecraft.getInstance();
        int location=GL20.glGetUniformLocation(shader.getId(),"ProjMat");if(location<0)return;
        float[] actual=new float[16];GL20.glGetUniformfv(shader.getId(),location,actual);
        float[] expected=com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix().get(new float[16]);
        for(int i=0;i<16;i++)maxGpuError=Math.max(maxGpuError,Math.abs(actual[i]-expected[i]));
        check(maxGpuError<.00001f,"actual GPU projection differs from current HUD projection");
        if(AdsReticleMotion.appliedThisFrame){
            check(AdsReticleMotion.capturedFrame()==ClientEvent.frameSeq(),"HUD consumed previous optic frame");
            var a=AdsReticleMotion.actualOpticNdc;var n=AdsReticleMotion.neutralOpticNdc;
            if(a!=null&&n!=null){float dx=(a.x-n.x)*mc.getWindow().getGuiScaledWidth()*.5f,dy=-(a.y-n.y)*mc.getWindow().getGuiScaledHeight()*.5f;
                maxOffsetError=Math.max(maxOffsetError,Math.max(Math.abs(dx-AdsReticleMotion.lastX),Math.abs(dy-AdsReticleMotion.lastY)));
                check(maxOffsetError<.03f,"HUD offset differs from this frame's optic");}
        }drawSamples++;
    }
}
