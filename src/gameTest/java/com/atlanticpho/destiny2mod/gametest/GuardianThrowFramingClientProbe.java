package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.armor.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** Read-only render-path diagnosis, actual C2S casts in one isolated client/world. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class GuardianThrowFramingClientProbe {
    private record ArmFrame(long frame,int stage,float elapsed,boolean canceled,float[] parent,float[] mvm,float[] projection){}
    private record ServerFrame(long time,int busy,int grenades,int cooldown){}
    private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
    private static final List<Object> samples=new ArrayList<>(),captures=new ArrayList<>();
    private static final List<String> checks=new ArrayList<>();
    private static final Set<Integer> captured=new HashSet<>();
    private static final int[] TIMES={6,7,11,16,24};
    private static int stage,ticks,age,total;private static boolean prepared,sent,finished;
    private static volatile boolean ready;private static volatile Throwable failure;
    private static volatile ServerFrame serverState;private static ArmFrame arm;
    private static double handFov,worldFov;private static Path output;private static String runId;
    private static boolean active(){return Boolean.getBoolean("destiny2mod.guardianThrowFramingClientProbe");}
    private static boolean armored(){return stage%2==0;}
    private static boolean gun(){return stage>=3;}
    private static boolean ads(){return stage>=5;}
    private static String label(){return (gun()?(ads()?"gun-ads":"gun-hip"):"empty")+(armored()?"-armor":"-skin");}
    private static void check(boolean value,String message){if(!value)throw new IllegalStateException(message);checks.add(message);}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){
        var server=mc.getSingleplayerServer();var id=mc.player.getUUID();server.execute(()->{try{task.accept(Objects.requireNonNull(server.getPlayerList().getPlayer(id)));}catch(Throwable t){failure=t;}});
    }
    private static ServerFrame state(ServerPlayer p){int n=0;for(var e:p.serverLevel().getAllEntities())if(e instanceof PulseGrenadeEntity)n++;
        return new ServerFrame(p.level().getGameTime(),p.getData(ModAttachmentTypes.ARC_BUSY.get()),n,p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()));}
    private static void prepare(ServerPlayer p,boolean world){
        GuardianAbilities.cancel(p);p.setGameMode(GameType.CREATIVE);p.setInvulnerable(true);p.getInventory().clearContent();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.ARC));
        p.setData(ModAttachmentTypes.ARC_GRENADE.get(),0);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        for(var slot:ArmorSlot.values())ArmorEquipment.set(p,slot,ItemStack.EMPTY);
        if(armored())ArmorEquipment.set(p,ArmorSlot.GAUNTLET,ArmorItems.create("brave_titan",ArmorSlot.GAUNTLET,1,10,new Random(1)));
        var level=p.serverLevel();if(world){
            var entities=new ArrayList<net.minecraft.world.entity.Entity>();level.getAllEntities().forEach(entities::add);
            entities.stream().filter(e->!(e instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
            level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
            for(int x=-8;x<=8;x++)for(int z=-10;z<=8;z++){
                level.setBlock(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState(),2);
                for(int y=80;y<86;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
            }
        }
        p.teleportTo(level,.5,80,3.5,180,0);p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.getInventory().selected=0;
        if(gun()){
            var stack=new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("destiny2mod:weapon_1946491241_gun")));
            ((GunItem)stack.getItem()).initializeStoredComponents(stack);ShotContext.ensureWeaponId(stack);
            stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty());
            stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),4);p.getInventory().setItem(0,stack);
        }
        p.inventoryMenu.broadcastChanges();GuardianAbilities.sync(p);serverState=state(p);ready=true;
    }
    private static void begin(Minecraft mc,int next){
        stage=next;age=0;ready=false;sent=false;captured.clear();arm=null;
        if(stage>6){finish(mc,null);return;}server(mc,p->prepare(p,false));
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void fov(ViewportEvent.ComputeFov event){
        if(!active()||finished)return;if(event.usedConfiguredFov())worldFov=event.getFOV();else handFov=event.getFOV();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true) public static void arm(RenderArmEvent event){
        if(!active()||finished||!sent||event.getArm()!=HumanoidArm.LEFT||event.getPlayer()!=Minecraft.getInstance().player)return;
        var mc=Minecraft.getInstance();float partial=mc.getTimer().getGameTimeDeltaPartialTick(false);
        float t=GuardianActionClient.throwTime(mc.player,partial);if(t<0)return;
        arm=new ArmFrame(GuardianPoseSockets.frame(),stage,t,event.isCanceled(),event.getPoseStack().last().pose().get(new float[16]),
            RenderSystem.getModelViewMatrix().get(new float[16]),RenderSystem.getProjectionMatrix().get(new float[16]));
    }
    private static Map<String,Object> point(org.joml.Vector4f camera,org.joml.Matrix4f projection){
        var clip=new Vector4f(camera).mul(projection);var result=new LinkedHashMap<String,Object>();
        result.put("camera",new float[]{camera.x,camera.y,camera.z,camera.w});
        result.put("clip",new float[]{clip.x,clip.y,clip.z,clip.w});
        if(Math.abs(clip.w)>1e-6)result.put("ndc",new float[]{clip.x/clip.w,clip.y/clip.w,clip.z/clip.w});
        result.put("inside",clip.w>0&&Math.abs(clip.x)<=clip.w&&Math.abs(clip.y)<=clip.w&&Math.abs(clip.z)<=clip.w);return result;
    }
    private static Map<String,Object> geometry(ArmFrame witness){
        var mc=Minecraft.getInstance();var player=mc.player;
        var parent=new Matrix4f().set(witness.parent());var mvm=new Matrix4f().set(witness.mvm());var projection=new Matrix4f().set(witness.projection());
        var art=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.GAUNTLET));
        var vertices=new ArrayList<Vector4f>();var result=new LinkedHashMap<String,Object>();
        if(art!=null){
            var matrix=new Matrix4f(mvm).mul(parent).translate(.3125f,.125f,0);
            for(var batch:art.batches())if(batch.bone().equals("left_arm")){
                var v=batch.vertices();for(int i=0;i<v.length;i+=8)vertices.add(new Vector4f(v[i],v[i+1],v[i+2],1).mul(matrix));
            }
            result.put("geometry_kind","current equipped armor actual vertices, exact production arm anchor; no pulse elbow transform exists");
        }else if(mc.getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer renderer){
            // visit gives current cube corners after the real draw/setupAnim. This is a bounded
            // skin proxy, not proof of every PlayerAnimator-bent polygon or sleeve vertex.
            var pose=new PoseStack();pose.mulPose(parent);
            renderer.getModel().leftArm.visit(pose,(matrix,path,index,cube)->{
                var modelToCamera=new Matrix4f(mvm).mul(matrix.pose());
                for(float x:new float[]{cube.minX,cube.maxX})for(float y:new float[]{cube.minY,cube.maxY})for(float z:new float[]{cube.minZ,cube.maxZ})
                    vertices.add(new Vector4f(x/16,y/16,z/16,1).mul(modelToCamera));
            });
            var model=renderer.getModel().leftArm;
            result.put("skin_model_position",new float[]{model.x,model.y,model.z});result.put("skin_model_rotation",new float[]{model.xRot,model.yRot,model.zRot});
            result.put("geometry_kind","current skin ModelPart cube-corner bound; not complete bent polygon/sleeve equivalence");
        }
        int visible=0,front=0;float minX=Float.POSITIVE_INFINITY,minY=minX,maxX=Float.NEGATIVE_INFINITY,maxY=maxX;
        for(var vertex:vertices){var clip=new Vector4f(vertex).mul(projection);if(clip.w<=0)continue;front++;
            float x=clip.x/clip.w,y=clip.y/clip.w;minX=Math.min(minX,x);maxX=Math.max(maxX,x);minY=Math.min(minY,y);maxY=Math.max(maxY,y);
            if(Math.abs(x)<=1&&Math.abs(y)<=1&&Math.abs(clip.z)<=clip.w)visible++;
        }
        result.put("vertices",vertices.size());result.put("front_vertices",front);result.put("inside_vertices",visible);
        if(front>0)result.put("ndc_bounds",new float[]{minX,minY,maxX,maxY});
        var hand=GuardianPoseSockets.current(player,GuardianPoseSockets.View.FIRST_PERSON,GuardianPoseSockets.Socket.LEFT_HAND);
        hand.ifPresent(s->{var c=s.cameraPosition();result.put("actual_hand_socket",point(new Vector4f((float)c.x,(float)c.y,(float)c.z,1),projection));});
        var shoulder=GuardianPoseSockets.current(player,GuardianPoseSockets.View.FIRST_PERSON,GuardianPoseSockets.Socket.LEFT_SHOULDER);
        shoulder.ifPresent(s->{var c=s.cameraPosition();result.put("actual_shoulder_socket",point(new Vector4f((float)c.x,(float)c.y,(float)c.z,1),projection));});
        result.put("arm_event_cancelled",witness.canceled());return result;
    }
    @SubscribeEvent public static void render(RenderFrameEvent.Post event){
        if(!active()||finished||!sent)return;var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null)return;
        try{
            float partial=mc.getTimer().getGameTimeDeltaPartialTick(false),t=GuardianActionClient.throwTime(mc.player,partial);
            if(t<0)return;var row=new LinkedHashMap<String,Object>();row.put("frame",GuardianPoseSockets.frame());row.put("stage",stage);row.put("label",label());
            row.put("time",mc.level.getGameTime());row.put("elapsed",t);row.put("hand_fov",handFov);row.put("world_fov",worldFov);
            row.put("aim_progress",IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(partial));row.put("action",GuardianActionClient.actionKind(mc.player));
            row.put("server",serverState);row.put("held_gun",gun());row.put("armored",armored());
            if(arm!=null&&arm.frame()==GuardianPoseSockets.frame()&&arm.stage()==stage){row.put("arm",arm);row.put("geometry",geometry(arm));}
            samples.add(row);
            for(int target:TIMES)if(!captured.contains(target)&&t>=target){
                var file=output.resolve(runId+"-"+label()+"-target"+target+".png");try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){image.writeToFile(file);}
                captured.add(target);var shot=new LinkedHashMap<>(row);shot.put("target_elapsed",target);shot.put("path",file.toString());captures.add(shot);break;
            }
        }catch(Throwable error){finish(mc,error);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!active()||finished)return;var mc=Minecraft.getInstance();try{
            mc.noRender=false;mc.options.pauseOnLostFocus=false;mc.options.renderDistance().set(3);mc.options.framerateLimit().set(60);
            if(++total>5000)throw new IllegalStateException("Probe timeout stage="+stage);
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null)return;
            if(!prepared){prepared=true;stage=1;runId="throw-framing-"+System.currentTimeMillis();output=mc.gameDirectory.toPath().resolve("throw-framing-evidence");Files.createDirectories(output);
                var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();check(game.equals(Path.of("E:/destiny2mod-workspace/research/runs/guardian-throw-framing").toAbsolutePath().normalize()),"isolated probe directory");
                check(mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(game.resolve("saves")),"isolated copy world");
                mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.fov().set(70);mc.options.bobView().set(false);
                server(mc,p->prepare(p,true));return;
            }
            if(failure!=null)throw new IllegalStateException("Server probe failed",failure);if(!ready)return;
            server(mc,p->serverState=state(p));age++;mc.setScreen(null);
            mc.options.keyUp.setDown(false);mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(ads());
            var art=ArmorPlayerLayer.art(mc.player,ArmorPlayerLayer.visibleStack(mc.player,ArmorSlot.GAUNTLET));
            if(!sent&&age>=50&&((art!=null)==armored())&&(mc.player.getMainHandItem().getItem() instanceof GunItem)==gun()
                    &&(!ads()||IClientPlayerGunOperator.fromLocalPlayer(mc.player).getClientAimingProgress(0)>.99)){
                check((art!=null)==armored(),"actual requested skin/armor draw stage "+stage);
                NetworkHandler.sendToServer(new AbilityRequestPacket(1));sent=true;ticks=0;
            }
            if(sent&&++ticks>50&&GuardianActionClient.actionKind(mc.player)==0){
                check(captured.size()==TIMES.length,"five actual rendered cast timeline captures stage "+stage);
                check(serverState.cooldown()>0,"actual accepted server grenade budget stage "+stage);mc.options.keyUse.setDown(false);begin(mc,stage+1);
            }
            if(age>600)throw new IllegalStateException("Stage timeout "+stage);
        }catch(Throwable error){finish(mc,error);}
    }
    @SubscribeEvent public static void initialEntities(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
        if(active()&&!prepared&&!event.getLevel().isClientSide&&!(event.getEntity() instanceof net.minecraft.world.entity.player.Player)
                &&event.getLevel() instanceof net.minecraft.server.level.ServerLevel level&&level.getServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize().startsWith(Path.of("E:/destiny2mod-workspace/research/runs/guardian-throw-framing/saves")))event.setCanceled(true);
    }
    private static void finish(Minecraft mc,Throwable error){if(finished)return;finished=true;try{
        if(output==null){output=mc.gameDirectory.toPath().resolve("throw-framing-evidence");Files.createDirectories(output);}if(runId==null)runId="throw-framing-failed-"+System.currentTimeMillis();
        var r=new LinkedHashMap<String,Object>();r.put("run_id",runId);r.put("time_utc",Instant.now().toString());r.put("passed",error==null);r.put("error",error==null?null:error.toString());
        r.put("checks",checks);r.put("stage",stage);r.put("samples",samples);r.put("captures",captures);r.put("native_skill_animation_verified",false);
        r.put("scope","single real client render diagnostics: skin/armor x empty/actual gun hip/actual gun ADS; no production/asset edits or fake S2C");
        Files.writeString(output.resolve(runId+".json"),GSON.toJson(r));
    }catch(Throwable t){Destiny2Mod.LOGGER.error("[GuardianThrowFramingClientProbe] receipt failure",t);}
        if(error==null)Destiny2Mod.LOGGER.info("[GuardianThrowFramingClientProbe] PASS stages={} captures={}",stage,captures.size());else Destiny2Mod.LOGGER.error("[GuardianThrowFramingClientProbe] FAIL",error);mc.stop();}
    private GuardianThrowFramingClientProbe(){}
}
