package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.network.GuardianLoadoutRequest;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import java.nio.file.*;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Run only in the dedicated QA save. Test fixtures are server-side. All actions
 * use real client bindings and the production packets. No test renders an effect. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class VoidFxClientSmoke {
    private static final boolean ACTIVE=Boolean.getBoolean("destiny2mod.voidFxClientSmoke");
    private static final String PREFIX="[VoidFx] ";
    private static final int Y=170;
    private static final java.util.Map<String,java.util.Set<String>> nativeRasters=new java.util.TreeMap<>();
    private static final java.util.Set<String> startedWorks=new java.util.HashSet<>();
    private static final java.util.Queue<String> phaseClips=new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static int stageFrame,readyFrames;
    private static final boolean COMPLETE="1".equals(System.getenv("D2_VOID_COMPLETE_QA"));
    private static final java.util.Map<String,java.io.ByteArrayOutputStream> samples=new java.util.concurrent.ConcurrentHashMap<>();
    private static void recordSamples(int seq,int work,int sound,int channels,java.nio.ByteBuffer data){
        String key=Integer.toHexString(seq)+"-"+work+"-"+Integer.toHexString(sound)+"-"+channels;
        var bytes=samples.computeIfAbsent(key,k->new java.io.ByteArrayOutputStream());
        synchronized(bytes){
            int n=Math.min(data.remaining(),48000*channels*2*4-bytes.size());
            if(n>0){var block=new byte[n];data.get(block);bytes.writeBytes(block);}
        }
    }
    private static final boolean DETAIL_QA="1".equals(System.getenv("D2_VOID_DETAIL_QA"));
    private static final boolean SUPER_QA="1".equals(System.getenv("D2_VOID_SUPER_QA"));
    private static final boolean CLASS_QA="1".equals(System.getenv("D2_VOID_CLASS_QA"));
    private static final java.util.Set<String> classSounds=new java.util.LinkedHashSet<>();
    private static final boolean CANCEL_QA="1".equals(System.getenv("D2_VOID_CANCEL_QA"));
    private static int bounces;
    private static boolean cancelled;
    private static final boolean SNARE_QA="1".equals(System.getenv("D2_VOID_SNARE_QA"));
    private static final boolean SIDE_QA=SNARE_QA||"1".equals(System.getenv("D2_VOID_SIDE_QA"));
    private static final boolean MELEE_QA=SIDE_QA||"1".equals(System.getenv("D2_VOID_MELEE_QA"));
    private static final boolean ACTORS=MELEE_QA||COMPLETE||"1".equals(System.getenv("D2_VOID_ACTOR_QA"));
    private static final java.util.Set<String> actorTags=new java.util.TreeSet<>();
    private static final java.util.Set<Integer> particleWorks=new java.util.TreeSet<>();
    private static boolean holdCase(){return GUIDED_ONLY||ACTORS&&index<3;}
    private static final boolean CHARGED_VORTEX="vortex".equals(System.getenv("D2_VOID_GUIDED_QA"));
    private static final boolean GUIDED_ONLY=CHARGED_VORTEX||"1".equals(System.getenv("D2_VOID_GUIDED_QA"));
    private static final boolean SHIELD_ONLY="1".equals(System.getenv("D2_VOID_SHIELD_QA"));
    private static final boolean CONTACT_ONLY="1".equals(System.getenv("D2_VOID_CONTACT_QA"));
    private static final boolean OVERLAP=SUPER_QA&&"1".equals(System.getenv("D2_VOID_OVERLAP_QA"));
    private static final boolean STRESS=OVERLAP||SUPER_QA&&"1".equals(System.getenv("D2_VOID_REPEAT_QA"));
    private static final boolean INPUT_QA="1".equals(System.getenv("D2_VOID_INPUT_QA"));
    private static void clickKey(net.minecraft.client.KeyMapping key){
        net.minecraft.client.KeyMapping.click(key.getKey());
        Destiny2Mod.LOGGER.info(PREFIX+"click={} age={}",key.getKey().getName(),age);
    }
    private static void alternateClick(net.minecraft.client.KeyMapping key,int code){
        var original=key.getKey();
        try{
            key.setKey(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(code));
            net.minecraft.client.KeyMapping.resetMapping();
            clickKey(key);
        }finally{
            key.setKey(original);
            net.minecraft.client.KeyMapping.resetMapping();
        }
    }
    private static net.minecraft.client.player.RemotePlayer otherCaster;
    private static net.minecraft.world.scores.PlayerTeam temporaryLocalTeam,otherTeam;
    private static final boolean MIX_QA=System.getenv("D2_VOID_MIX_WAVE")!=null;
    private static final boolean RELIC_EXHAUST_QA="1".equals(System.getenv("D2_VOID_EXHAUST_QA"));
    private static final boolean PLAYER_LINK_QA="1".equals(System.getenv("D2_VOID_PLAYER_LINK_QA"));
    private static final boolean ASPECT_QA="1".equals(System.getenv("D2_VOID_ASPECT_QA"));
    private static final long[] CASES=ASPECT_QA?new long[]{1016030582L,2209081649L,2209081648L,2299867342L,4260353955L}:OVERLAP?new long[]{2722573681L,2722573682L,2722573681L,2722573682L,2722573681L,2722573682L,2722573681L,2722573682L}:STRESS?new long[]{2722573682L,2722573682L,2722573682L,4260353952L,2722573682L,2722573682L,2722573682L,1656118681L}:SUPER_QA?new long[]{2722573681L,2722573682L,2722573683L,4260353952L,4260353953L,4260353955L,1656118680L,1656118681L,1656118682L}:CLASS_QA?new long[]{2816982784L,2816982785L,2722641740L,2722641741L,2209081649L,2209081648L}:MELEE_QA?new long[]{1514173218L,1547656727L,1016030582L,
        2299867342L,1139822081L,1139822080L,4220332374L,4220332375L}:COMPLETE?new long[]{1514173218L,1547656727L,1016030582L,3232422679L,
        1547656727L,2265076177L,1255073825L,2809141585L,1016030582L,1514173218L}:ACTORS?new long[]{1514173218L,1547656727L,1016030582L,
        3232422679L,1547656727L,2265076177L,1255073825L,2809141585L}:CONTACT_ONLY?new long[]{1255073825L,1255073825L,3232422679L,1547656727L}:new long[]{1016030582L,2299867342L,1514173218L,1547656727L,3232422679L,
        4220332374L,1255073825L,2809141585L,2265076177L,1139822081L,2209081649L,2209081648L,4220332375L};
    private static long beforeShield;
    private static boolean melee(long hash){return hash==4220332375L||hash==2299867342L||hash==4220332374L||hash==1139822081L||hash==1139822080L;}
    private static boolean rift(long hash){return hash==2209081649L||hash==2209081648L;}
    private static final java.util.Queue<String> clips=new java.util.concurrent.ConcurrentLinkedQueue<>();
    private static void sound(net.minecraft.client.resources.sounds.SoundInstance instance){
        if(!ACTIVE)return;
        String name=instance.getLocation().toString();
        if(name.startsWith("destiny2mod:native_skills.void.phases."))phaseClips.add(name);
        if(name.startsWith("destiny2mod:native_skills.void.grenade."))clips.add(name);
    }
    @SubscribeEvent public static void streaming(net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent event){
        sound(event.getSound());
    }
    @SubscribeEvent public static void source(net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent event){
        sound(event.getSound());
    }
    private static int initialCharges,shieldCapture,outerBest,fieldFrames;
    private static boolean outerFrame,fieldShot;
    private static long fieldId;
    private static java.util.concurrent.CompletableFuture<Void> reload;
    private static int index,total,age,arc,draws,best,shield,failures;
    private static long cast;
    private static boolean done,submitted,seen,wantFrame;
    private static Path output;
    private static volatile Throwable failure;
    private static volatile boolean configured,paid,bashReady;
    private static com.mojang.blaze3d.platform.NativeImage before;
    private static NativeVoidMesh.Draw sampled;
    private static String detail;
    private static void check(boolean condition,String message){
        if(!condition)throw new IllegalStateException(message);
    }
    private static void onServer(Minecraft mc,Consumer<ServerPlayer> work){
        var server=mc.getSingleplayerServer();var id=mc.player.getUUID();
        server.execute(()->{
            try{work.accept(java.util.Objects.requireNonNull(server.getPlayerList().getPlayer(id)));}
            catch(Throwable ex){failure=ex;}
        });
    }
    private static void learn(ServerPlayer p,String category,long hash){
        var l=GuardianLoadouts.current(p);
        if(IkoraLearning.learned(p,l.guardianClass(),l.element(),category,hash))return;
        var entry=GuardianSkillDefinitions.find(l.guardianClass(),l.element(),category,hash).orElseThrow();
        check(IkoraLearning.learn(p,IkoraLearning.id(entry)).accepted(),"learn "+hash);
    }
    private static void configure(ServerPlayer p,GuardianClass kind){
        GuardianAbilities.cancel(p);
        p.removeAllEffects();
        // Repeated tests share this isolated save. Sprint requires food and server-side tenure.
        p.getFoodData().setFoodLevel(20);
        bashReady=false;
        p.setGameMode(GameType.SURVIVAL);p.setInvulnerable(true);p.setNoGravity(false);
        p.getInventory().clearContent();p.inventoryMenu.broadcastChanges();
        p.getInventory().selected=8;
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(8));
        p.getAbilities().flying=false;p.onUpdateAbilities();
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,GuardianElement.VOID));
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
        PlayerWallet.setGlimmer(p,30000);
        var level=p.serverLevel();
        p.server.setDifficulty(net.minecraft.world.Difficulty.NORMAL,true);
        level.getGameRules().getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(false,p.server);
        level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
        level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false,p.server);
        p.teleportTo(level,.5,Y,3.5,180,cast==4220332374L?MELEE_QA?4:-4:rift(cast)?38:cast==4220332375L?0:5);
        for(var e:level.getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(30),m->m.getTags().contains("void_world_fixture")))e.discard();
        for(int x=-10;x<=10;x++)for(int z=cast==4220332375L?-22:-10;z<=10;z++){
            level.setBlock(new BlockPos(x,Y-1,z),(x%4==0||z%4==0?Blocks.POLISHED_ANDESITE:Blocks.SMOOTH_STONE).defaultBlockState(),2);
            for(int y=Y;y<Y+5;y++)level.setBlock(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState(),2);
        }

        if(SUPER_QA||ASPECT_QA)for(int x=-7;x<=7;x++)for(int y=Y;y<Y+5;y++)
            level.setBlock(new BlockPos(x,y,-8),Blocks.STONE.defaultBlockState(),2);
        if(CONTACT_ONLY&&index==1)
            for(int x=-3;x<=3;x++)for(int y=Y;y<Y+4;y++)
                level.setBlock(new BlockPos(x,y,-4),Blocks.POLISHED_ANDESITE.defaultBlockState(),2);
        if(MELEE_QA&&cast==4220332374L){
            if(SIDE_QA)for(int dx=-2;dx<=2;dx++)for(int dy=0;dy<4;dy++)
                level.setBlock(new BlockPos(dx,Y+dy,-4),Blocks.POLISHED_ANDESITE.defaultBlockState(),2);
            else for(int n=0;n<3;n++){
                var mob=EntityType.HUSK.create(level);
                mob.moveTo(.5+n*3,Y,n==1?-4.5:-2.5,0,0);
                mob.setNoAi(true);mob.addTag("void_world_fixture");
                level.addFreshEntity(mob);
            }
        }
        if(ASPECT_QA||!(!OVERLAP&&SUPER_QA&&index==0)&&!(CANCEL_QA&&index==3)&&(SUPER_QA&&(OVERLAP||index!=4)||cast==3232422679L||(MELEE_QA?index>=3&&index<=5:ACTORS&&index>=4))){
            var target=EntityType.HUSK.create(level);
            // Keep the Nova target at the same blast radius but out of the front camera.
            boolean frontWarp=SUPER_QA&&index==6&&"1".equals(System.getenv("D2_VOID_FRONT_REVIEW"));
            target.moveTo(ASPECT_QA&&index==0?1.55:frontWarp?2.5:cast==3232422679L?3.5:SIDE_QA&&cast==1139822081L?5.5:.5,Y,ASPECT_QA?(index==0?1.8:index==3?-1.0:-4.5):frontWarp?2.0:SUPER_QA&&index==6?1.0:cast==1139822080L?1.0:-5.5,0,0);
            target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(250);
            target.setHealth(250);
            target.setNoAi(true);
            target.addTag("void_world_fixture");
            level.addFreshEntity(target);
        }
        // Side recipients give the seekers a real flight between their birth and their hit.
        if(SUPER_QA&&cast==1656118682L)for(int side:new int[]{-1,1}){
            var target=EntityType.HUSK.create(level);
            target.moveTo(.5+6*side,Y,-3.5,0,0);
            target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(250);
            target.setHealth(250);
            target.setNoAi(true);
            target.addTag("void_world_fixture");
            level.addFreshEntity(target);
        }
        long hash=CASES[index%CASES.length];
        boolean isMelee=melee(hash);
        learn(p,(SUPER_QA||ASPECT_QA&&index==4)?"super":CLASS_QA||rift(hash)?"class":isMelee?"melee":"grenade",hash);
        if(SUPER_QA||ASPECT_QA&&index==4){
            NativeRoamingSupers.clear(p);
            var options=NativeSuperAnimations.options(kind,GuardianElement.VOID);
            for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash)NativeSuperAnimations.select(p,i);
            check(NativeSuperAnimations.selected(p).inventoryHash()==hash,"super selection");
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            FistsAbilities.sync(p);
        }else if(CLASS_QA&&kind==GuardianClass.HUNTER){
            int choice=hash==2816982785L?1:0;
            ArcClassAbilities.choose(p,"class",choice);
            check(ArcClassAbilities.choice(p,"class")==choice,"dodge choice");
        }else if(CLASS_QA||rift(hash)){
            var options=NativeClassAnimations.options(kind,GuardianElement.VOID);
            for(int i=0;i<options.size();i++)if(options.get(i).entry().inventoryHash()==hash)NativeClassAnimations.select(p,i);
            check(NativeClassAnimations.selected(p).inventoryHash()==hash,"rift selection");
        }else if(isMelee){
            var options=NativeMeleeAnimations.options(kind,GuardianElement.VOID);
            for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash)NativeMeleeAnimations.select(p,i);
            check(NativeMeleeAnimations.selected(p).inventoryHash()==hash,"melee selection");
        }else{
            var options=NativeGrenadeAnimations.options(kind,GuardianElement.VOID);
            for(int i=0;i<options.size();i++)if(options.get(i).inventoryHash()==hash)NativeGrenadeAnimations.select(p,i);
        }
        if(ASPECT_QA&&index<4){
            long aspect=index==0?1602994571L:index==3?2321824286L:2321824287L;
            learn(p,"aspect",aspect);
            check(GuardianLoadouts.selectAspect(p,0,aspect).accepted(),"equip "+aspect);
            p.teleportTo(level,.5,Y,3.5,180,index==3?7:0);
        }else if(ACTORS&&index==2){
            learn(p,"aspect",VoidGrenadeCharge.SHIELD);
            check(GuardianLoadouts.selectAspect(p,0,VoidGrenadeCharge.SHIELD).accepted(),"equip Unbreakable");
        }else if(holdCase()){
            learn(p,"aspect",VoidGrenadeCharge.CHAOS);
            check(GuardianLoadouts.selectAspect(p,0,VoidGrenadeCharge.CHAOS).accepted(),"equip Chaos Accelerant");
        }
        GuardianMovementEvents.sync(p,"");GuardianSkillSelection.sync(p);GuardianAbilities.sync(p);
        initialCharges=charges(p,hash);
        configured=true;
    }
    private static int charges(ServerPlayer p,long hash){
        if(SUPER_QA)return p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE?1:0;
        if(CLASS_QA||rift(hash))return p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())>0?0:1;
        var profile=NativeMeleeGameplay.profile(hash);
        if(melee(hash)&&profile!=null)return NativeMeleeGameplay.charges(p,profile);
        return p.getData((melee(hash)?ModAttachmentTypes.MELEE_COOLDOWN:ModAttachmentTypes.GRENADE_COOLDOWN).get())>0?0:1;
    }
    private static final java.util.Map<String,Integer> layers=new java.util.TreeMap<>();
    private static void startShield(String part){
        if(cast!=4220332374L||!submitted||age<9||age>24||layers.getOrDefault(part,0)>450)return;
        before=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget());
    }
    private static void endShield(String part,Object evidence){
        if(cast!=4220332374L||!submitted)return;
        if(shield++==0)detail=evidence.toString();
        if(age>=10&&age<=25&&age>=shieldCapture+2){shieldCapture=age;wantFrame=true;}
        compare(part);
    }
    // Keep PNG encoding and file IO outside the short-lived sampled work.
    private static final java.util.Map<String,NativeImage> images=new java.util.HashMap<>();
    private static void retain(String name,NativeImage image){
        var old=images.put(name,image);
        if(old!=null)old.close();
    }
    private static void flush()throws java.io.IOException{
        try{
            for(var e:images.entrySet())e.getValue().writeToFile(output.resolve(e.getKey()+".png"));
        }finally{images.values().forEach(NativeImage::close);images.clear();}
    }
    private static int compare(String key){
        if(before==null)return 0;
        var first=before;
        NativeImage last=null;
        try{
            last=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget());
            int count=0;
            for(int y=0;y<last.getHeight();y++)for(int x=0;x<last.getWidth();x++)
                if(((first.getPixelRGBA(x,y)^last.getPixelRGBA(x,y))&0xffffff)!=0)count++;
            if(count<=layers.getOrDefault(key,0))return 0;
            layers.put(key,count);
            String name=STRESS?"run-"+index+"-"+cast:ACTORS?"actor-"+index+"-"+cast:CONTACT_ONLY&&index==1?"wall-"+cast:(index>=CASES.length?"third-":"")+cast+key;
            retain(name+"-before",first);
            retain(name+"-after",last);
            first=last=null;
            return count;
        }catch(Throwable ex){failure=ex;return 0;}finally{if(first!=null)first.close();if(last!=null)last.close();before=null;}
    }
    private static void probe(NativeVoidMesh.Draw draw,boolean after){
        if(!submitted||draw.inventory()!=cast||done)return;
        String key=switch(draw.particle()){
            case "80C3218F"->"-outer";
            case "80C3466F","80C34671","80C328F3","80C328EA","80C328EE"->"-"+draw.particle();
            default->"";
        };
        if(!after){
            if(layers.getOrDefault(key,0)>250||draw.age()<.005f)return;
            before=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget());
            return;
        }
        draws++;
        int count=compare(key);
        if(count<=0)return;
        if(key.equals("-outer")){outerBest=count;outerFrame=true;}
        if(key.isEmpty()){best=count;sampled=draw;wantFrame=true;}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(!ACTIVE||done||!wantFrame&&!outerFrame&&stageFrame==0)return;
        try{
            String name=STRESS?"run-"+index+"-"+cast:ACTORS?"actor-"+index+"-"+cast:CONTACT_ONLY&&index==1?"wall-"+cast:(index>=CASES.length?"third-":"")+cast;
            var target=Minecraft.getInstance().getMainRenderTarget();
            if(stageFrame>0){
                try(var image=Screenshot.takeScreenshot(target)){
                    image.writeToFile(output.resolve(name+"-tick-"+stageFrame+".png"));
                }
                stageFrame=0;
            }
            if(outerFrame)retain(name+"-outer-frame",Screenshot.takeScreenshot(target));
            if(wantFrame)retain(name+(cast==4220332374L||cast==4220332375L?"-"+shieldCapture:"")+"-frame",Screenshot.takeScreenshot(target));
            wantFrame=outerFrame=false;
        }catch(Throwable ex){failure=ex;}
    }
    // Only in this isolated smoke process. Preserve the original debug sink
    // and capture the first actual offending GL call, even on non-debug GPUs.
    private static org.lwjgl.opengl.GLDebugMessageCallback debugTrace,previous;
    private static long debugUser;
    private static boolean synchronous;
    private static int glErrors;
    private static void startTrace(){
        if(!org.lwjgl.opengl.GL.getCapabilities().OpenGL43)return;
        previous=org.lwjgl.opengl.GLDebugMessageCallback.createSafe(org.lwjgl.opengl.GL11.glGetPointer(org.lwjgl.opengl.GL43.GL_DEBUG_CALLBACK_FUNCTION));
        if(previous==null)return;
        debugUser=org.lwjgl.opengl.GL11.glGetPointer(org.lwjgl.opengl.GL43.GL_DEBUG_CALLBACK_USER_PARAM);
        synchronous=org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL43.GL_DEBUG_OUTPUT_SYNCHRONOUS);
        debugTrace=org.lwjgl.opengl.GLDebugMessageCallback.create((src,type,id,level,length,msg,user)->{
            previous.invoke(src,type,id,level,length,msg,user);
            if(type==org.lwjgl.opengl.GL43.GL_DEBUG_TYPE_ERROR&&glErrors++==0)
                Destiny2Mod.LOGGER.warn(PREFIX+"GL call site inventory="+cast+" id="+id,new Exception("GL debug trace"));
        });
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL43.GL_DEBUG_OUTPUT_SYNCHRONOUS);
        org.lwjgl.opengl.GL43.glDebugMessageCallback(debugTrace,debugUser);
    }
    private static void finish(Minecraft mc,Throwable error){
        if(debugTrace!=null){
            org.lwjgl.opengl.GL43.glDebugMessageCallback(previous,debugUser);
            if(!synchronous)org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL43.GL_DEBUG_OUTPUT_SYNCHRONOUS);
            debugTrace.free();debugTrace=null;
            Destiny2Mod.LOGGER.info(PREFIX+"GL errors={}",glErrors);
        }
        images.values().forEach(NativeImage::close);images.clear();
        done=true;AbilityClient.MELEE.setDown(false);
        com.atlanticpho.destiny2mod.client.render.GuardianSkillProjectileRenderer.bodyProbe=null;
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.rasterProbe=null;
        if(ASPECT_QA||SUPER_QA||CLASS_QA||COMPLETE||MELEE_QA){
            NativeSolarGrenadeAudio.sampleProbe=null;
            if(mc.player!=null)mc.setCameraEntity(mc.player);
            if(SIDE_QA)mc.options.hideGui=false;
            for(var entry:samples.entrySet())try{
                var bytes=entry.getValue();
                synchronized(bytes){Files.write(output.resolve(entry.getKey()+".pcm"),bytes.toByteArray());}
            }catch(java.io.IOException e){if(error==null)error=e;}
        }
        if(GUIDED_ONLY||ACTORS||INPUT_QA)AbilityClient.GRENADE.setDown(false);
        NativeSolarMcRenderer.layerProbe=null;NativeSolarMcRenderer.layerReadback=null;
        if(CLASS_QA)NativeArcSkillAudio.sourceEventProbe=null;
        NativeVoidMesh.drawProbe=null;NativeArcAbilityAudioClient.packetProbe=null;
        mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);
        if(ASPECT_QA){mc.options.keyLeft.setDown(false);mc.options.keyShift.setDown(false);}
        NativeSkillMeshRenderer.sustainedMeshProbe=null;
        NativeShieldThrowEffect.beforeDrawProbe=NativeShieldThrowTrailEffect.beforeDrawProbe=null;
        NativeShieldThrowEffect.drawProbe=null;NativeShieldThrowTrailEffect.drawProbe=null;
        if(error!=null)Destiny2Mod.LOGGER.error(PREFIX+"FAIL "+cast,error);
        else Destiny2Mod.LOGGER.info(PREFIX+"PASS output={}",output);
        mc.stop();
    }
    private static final java.util.EnumSet<com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind> observed=
        java.util.EnumSet.noneOf(com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.class);
    private static java.util.List<net.minecraft.world.phys.Vec3> beforeMobMove;
    private static int pickupWait,contactWait;
    private static void aspectTick(Minecraft mc){
        // The integrated server may be catching up while several client ticks
        // run in a single frame. Do not advance the camera script until the
        // pickup request is acknowledged. Never resubmit the input.
        if(INPUT_QA&&index==4&&(age==86||age==156||age==211)){
            if(!VoidAspectView.carrying(mc.player)){
                if(++pickupWait==10)onServer(mc,p->Destiny2Mod.LOGGER.info(PREFIX+"pickup awaiting sync server={} pos={}",
                        VoidAspectRuntime.holding(p),p.position()));
                check(pickupWait<=40,"pickup was not acknowledged at "+age);
                return;
            }
            Destiny2Mod.LOGGER.info(PREFIX+"pickup ack age={} waited={} remaining={}",age,pickupWait,VoidAspectView.groundAxes(mc.player).size());
            pickupWait=0;
        }
        if(MIX_QA&&index==4&&(age==333||age==365||age==397)){
            if(VoidAspectView.relicAction(mc.player)==null){
                check(++contactWait<40,"no contact response at "+age);
                return;
            }
            contactWait=0;
        }
        age++;
        var K=com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.values();
        for(var kind:K){
            var event=VoidAspectView.get(mc.player,kind);
            if(event!=null&&observed.add(kind))Destiny2Mod.LOGGER.info(PREFIX+"aspect={} age={} event={} at={}",cast,age,kind,event.point());
        }
        if(age%4==0||age==43||age==45||age==99||age==103||index==4&&(age>=276&&age<=286||age>=86&&age<=130||age>=156&&age<=184)||
                (index==1||index==2)&&age>=36&&age<=52||index==3&&age>=40&&age<=70)stageFrame=age;
        if(index==0){
            if(age==8)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            if(age==17||INPUT_QA&&(age==32||age==47||age==62||age==74))onServer(mc,p->{
                var target=p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(15)).getFirst();
                p.setInvulnerable(false);
                p.invulnerableTime=0;
                p.hurt(p.damageSources().mobAttack(target),9);
                p.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);p.hurtMarked=true;
                p.setInvulnerable(true);
            });
            if(age==25)mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(age==34)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if(INPUT_QA){
                if(age==95)AbilityClient.GRENADE.setDown(false);
            }else if(age==39)onServer(mc,p->GuardianAbilities.request(p,VoidGrenadeCharge.RELEASE));
        }else if(index==1||index==2){
            if(age==39)onServer(mc,p->{
                var target=p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(15)).getFirst();
                p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),240);p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),240);
                p.setHealth(Math.max(1,p.getMaxHealth()-8));
                var shot=ShotContext.capture(p,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK));
                target.hurt(new ShotContext.GunDamageSource(p.damageSources().playerAttack(p),shot,false),2);
            });
            if(age==56)onServer(mc,p->{
                var target=p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(15)).getFirst();
                target.teleportTo(3.25,Y,-4.5);
            });
            if(age==57)mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(PLAYER_LINK_QA&&index==2&&age==60){
                // Isolated local recipient test. The event is injected after the real field
                // anchors. It exercises player-only playback, never awards a gameplay hit.
                var field=VoidAspectView.get(mc.player,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.DRAIN);
                check(field!=null,"recipient test needs the anchored field");
                long start=mc.level.getGameTime();
                VoidAspectView.receive(new com.atlanticpho.destiny2mod.network.VoidAspectEvent(
                    Long.MIN_VALUE,mc.player.getId(),mc.player.getUUID(),
                    com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.TETHER,start,start+18,
                    field.point(),net.minecraft.world.phys.Vec3.ZERO,mc.player.getId(),0));
                Destiny2Mod.LOGGER.info(PREFIX+"injected local player recipient at tick={}",age);
            }
            if(age==89)onServer(mc,com.atlanticpho.destiny2mod.ability.NativeClassGameplay::clear);
            if(index==1&&age==100)onServer(mc,p->{
                p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
                GuardianAbilities.sync(p);
            });
            if(index==1&&age==110){
                if(INPUT_QA)clickKey(AbilityClient.KEY);
                else onServer(mc,p->GuardianAbilities.request(p,0));
            }
            if(index==1&&age==126)check(VoidAspectView.get(mc.player,
                    com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.SOUL)!=null,"rift recast did not summon");
            if(index==1&&age==130)onServer(mc,com.atlanticpho.destiny2mod.ability.NativeClassGameplay::clear);
        }else if(index==3){
            if(age==40)onServer(mc,p->{
                p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),300);
                Destiny2Mod.LOGGER.info(PREFIX+"siphon primed={}",VoidPassives.siphonReady(p));
                if(!INPUT_QA)GuardianAbilities.request(p,2);
            });
            if(INPUT_QA&&age==40)clickKey(AbilityClient.MELEE);
            // Move off axis after Pocket Singularity lands, before starting the pull.
            if(age==35)onServer(mc,p->{
                var target=p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(15)).getFirst();
                target.teleportTo(3.25,Y,-1);
            });
            if(age==39)mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(age==48)onServer(mc,p->{
                var second=EntityType.HUSK.create(p.serverLevel());
                second.moveTo(-2.25,Y,-1,0,0);
                second.setNoAi(true);
                second.addTag("void_world_fixture");
                second.addTag("second_pull_target");
                p.serverLevel().addFreshEntity(second);
            });
            if(age==58)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if(age==79)onServer(mc,p->{
                var second=p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(15),
                        mob->mob.getTags().contains("second_pull_target")).getFirst();
                check(second.getHealth()<second.getMaxHealth(),"multi-target siphon");
                Destiny2Mod.LOGGER.info(PREFIX+"siphon extra target={}",second.getHealth());
            });
        }else{
            if(age==74||age==95||age==139){
                var points=VoidAspectView.groundAxes(mc.player);
                int count=points.size();
                Destiny2Mod.LOGGER.info(PREFIX+"axes tick={} count={}",age,count);
                check(count==(age==74?3:2),"incorrect pickup count "+count+" at "+age);
            }
            if(age==74){
                var drops=VoidAspectView.groundAxes(mc.player);
                Destiny2Mod.LOGGER.info(PREFIX+"separate landings={}",drops);
                for(int i=0;i<drops.size();i++)for(int b=0;b<i;b++)
                    check(drops.get(i).distanceToSqr(drops.get(b))>1,"overlapping ground axes");
                onServer(mc,p->{
                    var mob=p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(18)).getFirst();
                    for(var at:drops)check(!mob.getBoundingBox().inflate(.79,0,.79).contains(at),"axe overlaps mob");
                    p.teleportTo(p.serverLevel(),1.48,Y,-2.2,180,7);
                });
            }
            if(age==139){
                beforeMobMove=VoidAspectView.groundAxes(mc.player);
                onServer(mc,p->p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(18)).getFirst().teleportTo(-3.9,Y,-4.4));
            }
            if(age==148){
                var mob=mc.level.getEntitiesOfClass(Mob.class,mc.player.getBoundingBox().inflate(18)).getFirst();
                check(mob.getX()<-3&&mob.getMainHandItem().isEmpty()&&mob.getOffhandItem().isEmpty(),"mob move / hands");
                check(beforeMobMove.equals(VoidAspectView.groundAxes(mc.player)),"axes followed mob");
                Destiny2Mod.LOGGER.info(PREFIX+"mob moved={} hands=empty axes unchanged={}",mob.position(),beforeMobMove);
                onServer(mc,p->p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(18)).getFirst().teleportTo(.5,Y,-4.5));
            }
            if(INPUT_QA){
                if(age==86||age==128||age==156||age==191)clickKey(mc.options.keyUse);
                // Isolate the second pickup from the remaining grounded axe and turn the camera.
                if(age==158){mc.options.setCameraType(CameraType.FIRST_PERSON);mc.player.setYRot(115);mc.player.setXRot(-16);}
                if(age==163){mc.player.setYRot(180);mc.player.setXRot(7);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);}
                if(age==166||age==187)mc.options.keyJump.setDown(true);
                if(age==169||age==190)mc.options.keyJump.setDown(false);
                if(age==170){
                    if(MIX_QA)alternateClick(mc.options.keyAttack,org.lwjgl.glfw.GLFW.GLFW_KEY_F22);
                    else clickKey(mc.options.keyAttack);
                }
                if(age==164)check(VoidAspectView.groundAxes(mc.player).size()==1,"second pickup count");
                if(age==203)onServer(mc,p->check(!VoidAspectRuntime.holding(p),"air throw retained axe"));
                if(age==96||age==109)clickKey(mc.options.keyAttack);
                if(age==205)onServer(mc,p->{
                    p.teleportTo(p.serverLevel(),.5,Y,-2.2,180,7);
                    p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STICK));
                });
                if(age==211)clickKey(mc.options.keyUse);
                if(age==217){
                    check(VoidAspectView.carrying(mc.player)&&VoidAspectView.groundAxes(mc.player).isEmpty(),"third pickup");
                    mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                    mc.options.keyLeft.setDown(true);
                }
                if(age==229)mc.options.keyLeft.setDown(false);
                if(age==234)mc.options.keyShift.setDown(true);
                if(age==245)mc.options.keyShift.setDown(false);
                if(age==257)mc.player.setYRot(125);
                if(age==224||age==241||age==256){
                    var diag=com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.diagnostic(mc.player,0);
                    Destiny2Mod.LOGGER.info(PREFIX+"relic stance tick={} diag={}",age,diag);
                    check((age==241?"sword_crouch":"sword").equals(diag.get("context")),"relic pose");
                    check((age==224?"locomotion":"standing").equals(diag.get("mode")),"ground motion");
                    check(!mc.player.getMainHandItem().isEmpty()&&NativeSkillMeshRenderer.hideHeld(mc.player,0),"previous item visible");
                }
                if(MIX_QA){
                    if(age==226||age==255||age==523){
                        float expected=age==226?5:age==255?7:10;
                        onServer(mc,p->VoidRelicDuelFixture.incoming(p,expected));
                    }
                    if(age==318||age==350||age==382)onServer(mc,VoidRelicDuelFixture::setup);
                    if(age==333||age==365||age==397){
                        int sample=age;
                        onServer(mc,p->VoidRelicDuelFixture.challenge(p,sample==333,sample==365));
                    }
                    if(age==335||age==367||age==399){
                        var action=VoidAspectView.relicAction(mc.player);
                        String received=action==null?"none":action.kind().name();
                        if(!received.equals(age==335?"CLASH":"AIR_SLASH"))failures++;
                        Destiny2Mod.LOGGER.info(PREFIX+"mixed tick={} local={} enemyGround={}",age,received,age==367);
                        stageFrame=age;
                    }
                    if(age==438){mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);mc.player.setYRot(180);}
                    if(age==453)alternateClick(mc.options.keyUse,org.lwjgl.glfw.GLFW.GLFW_KEY_F23);
                    if(age==248){
                        net.minecraft.client.KeyMapping.click(AbilityClient.MELEE.getKey());
                        net.minecraft.client.KeyMapping.click(com.atlanticpho.destiny2mod.client.input.ShootInputHandler.RELOAD_KEY.getKey());
                    }
                    if(age==257){
                        var hold=VoidAspectView.get(mc.player,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.CARRY);
                        boolean tag=com.atlanticpho.destiny2mod.client.render.NativeFistsControlTagStorage.swordContext(mc.player);
                        check(tag&&hold!=null&&hold.amount()==6&&VoidAspectView.relicAction(mc.player)==null,"block/reload leaked");
                        Destiny2Mod.LOGGER.info(PREFIX+"equipped_sword active, no block/reload attack");
                    }
                    if(age==532)mc.getSoundManager().stop();
                    if(age==447||age>=453&&age<=479||age==524){
                        float h=com.atlanticpho.destiny2mod.client.render.NativeFistsCameraFov.relicHorizontal();
                        boolean owns=VoidAspectView.ownsEquipment(mc.player);
                        Destiny2Mod.LOGGER.info(PREFIX+"lens tick={} horizontal={} owns={} wave={}",age,h,owns,new java.io.File(System.getenv("D2_VOID_MIX_WAVE")).length());
                        if(age==447)check(h==80&&owns,"held lens/context");
                        if(age==524)check(h==0&&!owns,"released lens/context");
                        if(age==447||age==457||age==464||age==477)stageFrame=age;
                    }
                    if(age>=540)com.atlanticpho.destiny2mod.client.render.VoidMixFixture.tick(mc,age-540);
                }
                if(age==260)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                if(age==269)mc.player.setYRot(180);
                if(age==272||age==284||age==300||age==524){
                    var camera=com.atlanticpho.destiny2mod.client.render.NativeThirdPersonCamera.lastApplied();
                    check(camera!=null&&(age<524)=="80C3B209".equals(camera.profile()),"relic camera "+age+" "+camera);
                    Destiny2Mod.LOGGER.info(PREFIX+"relic camera tick={} profile={} identity={} position={} blend={}",
                            age,camera.profile(),camera.identity(),camera.actual(),camera.transitionRemaining());
                }
                if(!RELIC_EXHAUST_QA){
                    if(age==264)onServer(mc,com.atlanticpho.destiny2mod.ability.VoidRelicDuelFixture::setup);
                    if(age==276)onServer(mc,com.atlanticpho.destiny2mod.ability.VoidRelicDuelFixture::challenge);
                    if(age==282){
                        var action=VoidAspectView.relicAction(mc.player);
                        check(action!=null&&action.kind()==com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.CLASH,"server did not select clash");
                        Destiny2Mod.LOGGER.info(PREFIX+"reciprocal relic clash target={} at={}",action.target(),action.point());
                    }
                }
                if(age==305){
                    // Extra client-only fixture for the last five seconds of an
                    // unclaimed axe. The three actual server drops were picked up.
                    long now=mc.level.getGameTime();
                    var floor=mc.player.position().add(1.32,0,-3.2);
                    VoidAspectView.receive(new com.atlanticpho.destiny2mod.network.VoidAspectEvent(
                            Long.MAX_VALUE-2,mc.player.getId(),mc.player.getUUID(),
                            com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.AXE,now-300,now+100,
                            floor,new net.minecraft.world.phys.Vec3(0,0,-1),-1,0));
                    Destiny2Mod.LOGGER.info(PREFIX+"local ground expiry fixture at {}",floor);
                    // A second owner tests E729F6E8 through real team lookup,
                    // without overriding the source gate for the player's own axe.
                    var board=mc.level.getScoreboard();
                    if(mc.player.getTeam()==null){
                        temporaryLocalTeam=board.addPlayerTeam("void_qa_local");
                        board.addPlayerToTeam(mc.player.getScoreboardName(),temporaryLocalTeam);
                    }
                    otherCaster=new net.minecraft.client.player.RemotePlayer(mc.level,
                            new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"VoidQaCaster"));
                    otherCaster.setId(-963452);
                    otherCaster.setPos(mc.player.position().add(0,0,12));
                    mc.level.addEntity(otherCaster);
                    otherTeam=board.addPlayerTeam("void_qa_other");
                    board.addPlayerToTeam(otherCaster.getScoreboardName(),otherTeam);
                    check(otherCaster.getTeam()!=null&&!otherCaster.isAlliedTo(mc.player),"opposing team");
                    VoidAspectView.receive(new com.atlanticpho.destiny2mod.network.VoidAspectEvent(
                            Long.MAX_VALUE-3,otherCaster.getId(),otherCaster.getUUID(),
                            com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.AXE,now-300,now+100,
                            mc.player.position().add(-3.6,0,-3.2),new net.minecraft.world.phys.Vec3(1,0,0),-1,0));
                    Destiny2Mod.LOGGER.info(PREFIX+"opposing team ground expiry fixture");
                }
                if(age==417){
                    check(VoidAspectView.groundAxes(mc.player).isEmpty(),"ground expiry");
                    var board=mc.level.getScoreboard();
                    mc.level.removeEntity(otherCaster.getId(),net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
                    board.removePlayerTeam(otherTeam);
                    if(temporaryLocalTeam!=null)board.removePlayerTeam(temporaryLocalTeam);
                    otherCaster=null;temporaryLocalTeam=null;otherTeam=null;
                }
                if(age==424){mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);mc.player.setYRot(125);}
                if(age==512)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                if(RELIC_EXHAUST_QA&&age>=390&&age<=490&&(age-390)%20==0)
                    NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.AbilityRequestPacket(VoidAspectRuntime.SWING));
                if(RELIC_EXHAUST_QA&&age>=395&&age<=495&&(age-395)%20==0){
                    var carried=VoidAspectView.get(mc.player,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.CARRY);
                    check(carried!=null&&carried.amount()==(495-age)/20,"wrong remaining swings at "+age);
                    Destiny2Mod.LOGGER.info(PREFIX+"relic exhausted test tick={} remaining={}",age,carried.amount());
                    if(age==495)NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.AbilityRequestPacket(VoidAspectRuntime.HURL));
                }
                if(RELIC_EXHAUST_QA&&age==507)check(!VoidAspectView.carrying(mc.player),"last swing did not end");
                if(!RELIC_EXHAUST_QA&&(age==302||age==435||!MIX_QA&&(age==460||age==486||age==501))){
                    var relic=VoidAspectView.get(mc.player,com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.CARRY);
                    check(relic!=null,"relic released early");
                    Destiny2Mod.LOGGER.info(PREFIX+"relic expiry tick={} remaining={}",age,relic.end()-mc.level.getGameTime());
                }
                if(age==529){
                    check(!VoidAspectView.carrying(mc.player)&&!NativeSkillMeshRenderer.hideHeld(mc.player,0),"expiry did not restore hand");
                    Destiny2Mod.LOGGER.info(PREFIX+"relic expired, original hand restored");
                }
            }
            if(!INPUT_QA&&age==86)NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.AbilityRequestPacket(VoidAspectRuntime.PICK_UP));
            if(age==90)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            if(age==104)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if(!INPUT_QA&&(age==96||age==109))NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.AbilityRequestPacket(VoidAspectRuntime.SWING));
            if(age==117)mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(age==125)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            if(!INPUT_QA&&age==128)NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.AbilityRequestPacket(VoidAspectRuntime.HURL));
            if(age==139)onServer(mc,p->check(!VoidAspectRuntime.holding(p),"axe retained after throw"));
        }
        if(age==24||age==45||age==60||age==74||index==3&&age>=40&&age<=80&&age%2==0||index==0&&age==97||index==4&&(age==90||age==101||age==114||age==138||age==164||age==174||age==203)){
            int sample=age;long item=cast;
            onServer(mc,p->{
                var mob=p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(18)).stream().filter(m->!m.getTags().contains("second_pull_target")).findFirst().orElse(null);
                Destiny2Mod.LOGGER.info(PREFIX+"fixture item={} tick={} target={} hp={} melee={} grenade={} class={} carry={}",
                        item,sample,mob==null?-1:mob.getHealth(),p.getHealth(),p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get()),
                        p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get()),VoidAspectRuntime.holding(p));
            });
        }
        if(age<(index==4?(INPUT_QA?(MIX_QA?867:536):152):index==1?154:index==2?109:INPUT_QA&&index==0?105:88)||stageFrame!=0)return;
        String required=switch(index){case 0->"GUARD BLOCK WAVE";case 1,2->"SOUL FLIGHT DRAIN TETHER";case 3->"SIPHON TETHER";default->INPUT_QA?"AXE CARRY SLASH THROW AIR_SLASH AIR_THROW":"AXE CARRY SLASH THROW";};
        for(var k:required.split(" "))if(!observed.contains(com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.valueOf(k))){
            failures++;Destiny2Mod.LOGGER.warn(PREFIX+"missing aspect={} event={}",cast,k);
        }
        Destiny2Mod.LOGGER.info(PREFIX+"aspect={} events={}",cast,observed);
        observed.clear();index++;cast=0;submitted=false;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!ACTIVE||done)return;
        var mc=Minecraft.getInstance();
        try{
            if(failure!=null)throw failure;
            mc.options.pauseOnLostFocus=false;
            check(++total<3200,"timeout");
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.getSingleplayerServer()==null||mc.level==null||mc.getOverlay()!=null)return;
            if(output==null){
                var game=mc.gameDirectory.toPath().toAbsolutePath().normalize();
                var save=mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
                check(game.endsWith(Path.of("validation/runs/guardian-loadout-client-smoke"))&&save.equals(game.resolve("saves/void-fields-qa")),"isolated QA save");
                com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.rasterProbe=(inventory,sequence,material)->{
                    if(DETAIL_QA&&submitted&&(index==4&&age>=145||index==5&&age<6))
                        Destiny2Mod.LOGGER.info(PREFIX+"tail case={} tick={} inv={} seq={} mat={}",index,age,inventory,Integer.toHexString(sequence),material);
                    if(inventory==cast)nativeRasters.computeIfAbsent(Integer.toHexString(sequence),key->new java.util.TreeSet<>()).add(material);
                };
                if(ASPECT_QA&&INPUT_QA){
                    NativeSolarMcRenderer.layerProbe=layer->index==1&&(age==60||age==132)
                            ?output.resolve("soul-"+age):index==4&&age>=331&&age<=333&&
                            (layer.equals("02c_light_diffuse")||layer.equals("02d_light_specular")||
                             layer.equals("03_mesh_translucent")||layer.equals("04_particles")||layer.equals("05_flares"))?
                            output.resolve("relic-light"):null;
                }else if(DETAIL_QA){
                    NativeSolarMcRenderer.layerReadback=VoidFxClientSmoke::retain;
                    com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=layer->{
                        if(!submitted||output==null)return null;
                        if(STRESS&&cast==2722573682L&&age>=31&&age<=48)
                            return layer.equals("01_world")||layer.startsWith("particle_after_")||layer.startsWith("06_final")
                                    ||layer.equals("03_mesh_translucent")||layer.startsWith("03b_")?output.resolve("layers-"+index+"-"+age):null;
                        if(SUPER_QA&&((index==1&&(age==32||age==35||age==38||age==42||age==46))
                                ||(index==7&&(age==42||age==74||age==118||age==155))))
                            return layer.startsWith("particle_after_")||layer.startsWith("low_colour_after_")
                                    ||layer.startsWith("post_particle_after_")||layer.startsWith("surface_")
                                    ||layer.matches("0[123456].*")?output.resolve("layers-"+index+"-"+age):null;
                        if(SUPER_QA)return (layer.startsWith("surface_")&&(age>=39&&age<=56&&index==6)
                                ||(layer.startsWith("surface_")||layer.startsWith("impact_"))&&(age==6||age==10||age==14||age==18||age==24||age==32||age==42||age==62))
                                ?output.resolve("layers-"+index+"-"+age):null;
                        if(CLASS_QA)return (age==11||age==14||age==17||age==21)&&layer.startsWith("impact_")
                                ?output.resolve("layers-"+index+"-"+age):null;
                        if((index==5||index==7)&&(layer.startsWith("impact_")||layer.startsWith("surface_")))
                            return output.resolve("layers-"+index+"-"+age);
                        return null;
                    };
                }
                if(ACTORS)com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.particleRasterProbe=(inventory,sequence,tag)->{
                    if(cast==inventory&&sequence==(index<3?0x80C34C4B:0x80A5B9A5))actorTags.add(tag);
                };
                if(ACTORS)com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.particleWorkProbe=(inventory,sequence,work)->{
                    if(cast==inventory&&sequence==(index<3?0x80C34C4B:0x80A5B9A5))particleWorks.add(work);
                };
                if(ASPECT_QA||SUPER_QA||CLASS_QA||COMPLETE||MELEE_QA)NativeSolarGrenadeAudio.sampleProbe=VoidFxClientSmoke::recordSamples;
                output=Files.createDirectories(game.resolve("void-fx-"+System.currentTimeMillis()));
                Destiny2Mod.LOGGER.info(PREFIX+"output={}",output);
                mc.options.renderDistance().set(4);mc.options.guiScale().set(2);mc.resizeDisplay();
                mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.hideGui=false;
                if(SNARE_QA)index=4;else if(SIDE_QA&&!CANCEL_QA)index=3;
                else if(GUIDED_ONLY)index=CHARGED_VORTEX?0:2;else if(SHIELD_ONLY)index=5;
                if(MIX_QA)NativeSolarGrenadeAudio.mixProbe=(tag,host,leaf,dt,fade,volume)->{
                    if(tag==0x80D4C2C5||tag==0x80D4C308)
                        Destiny2Mod.LOGGER.info(PREFIX+"mix tick={} tag={} host={} leaf={} dt={} fade={} gain={} wave={}",
                                age,Integer.toHexString(tag),host,leaf,dt,fade,volume,new java.io.File(System.getenv("D2_VOID_MIX_WAVE")).length());
                };
                NativeSolarGrenadeAudio.sourceEventProbe=e->{
                    if(e.inventory()==cast&&e.phase().equals("start")){
                        if(ASPECT_QA&&e.parent()!=-8877L&&(e.sequence()==0x80C35B0D||e.sequence()==0x80C35A29))
                            Destiny2Mod.LOGGER.info(PREFIX+"relic audio tick={} id={} seq={} work={} host={}",
                                    age,e.parent(),Integer.toHexString(e.sequence()),e.work(),e.playbackIdentity());
                        startedWorks.add(Integer.toHexString(e.sequence())+"/"+e.work());
                        Destiny2Mod.LOGGER.info(PREFIX+"phase_work={} seq={} work={} event={} at={}",
                            cast,Integer.toHexString(e.sequence()),e.work(),e.parent(),e.actualMcPoint());
                    }
                };
                startTrace();
                NativeVoidMesh.drawProbe=VoidFxClientSmoke::probe;
                com.atlanticpho.destiny2mod.client.render.GuardianSkillProjectileRenderer.bodyProbe=(hash,after)->{
                    if(!submitted||hash!=cast||done||layers.getOrDefault("-body",0)>500)return;
                    if(!after)before=Screenshot.takeScreenshot(mc.getMainRenderTarget());
                    else if(compare("-body")>0&&index>=6)wantFrame=true;
                };
                if(CLASS_QA)NativeArcSkillAudio.sourceEventProbe=e->{
                    if(e.inventory()==cast){
                        String work=Integer.toHexString(e.sequence())+"/"+e.work()+"/"+e.phase();
                        classSounds.add(work);
                        Destiny2Mod.LOGGER.info(PREFIX+"class_work={} {} tick={}",cast,work,age);
                    }
                };
                NativeArcAbilityAudioClient.packetProbe=p->{if(p.ownerId()==mc.player.getId()){
                    if((SUPER_QA||CLASS_QA)&&p.inventoryHash()==cast){Destiny2Mod.LOGGER.info(PREFIX+"shared_action={}",p);return;}
                    arc++;Destiny2Mod.LOGGER.info(PREFIX+"arc={}",p);}};
                NativeShieldThrowEffect.beforeDrawProbe=()->startShield("-edge");
                NativeShieldThrowTrailEffect.beforeDrawProbe=()->startShield("-trail");
                NativeShieldThrowEffect.drawProbe=d->endShield("-edge",d);
                NativeShieldThrowTrailEffect.drawProbe=d->endShield("-trail",d);
                NativeSkillMeshRenderer.sustainedMeshProbe=d->{
                    if(submitted&&cast==4220332375L&&d.inventoryHash()==cast&&mc.player.getId()==d.ownerId()){
                        draws++;detail=d.toString();
                        if(d.sourceTime()>=2&&d.sourceTime()<=16&&age>=shieldCapture+3){wantFrame=true;shieldCapture=age;}
                    }
                };
            }
            if(mc.screen!=null){mc.setScreen(null);return;}
            if(cast==0){
                if(SIDE_QA&&mc.getCameraEntity()!=mc.player){mc.setCameraEntity(mc.player);mc.options.hideGui=false;}
                if(CHARGED_VORTEX&&index==1){
                    check(failures==0&&glErrors==0&&nativeRasters.getOrDefault("80c3652a",java.util.Set.of()).contains("80C35654"),
                        "charged vortex field branch");
                    finish(mc,null);return;
                }
                if(GUIDED_ONLY&&index==3){
                    check(failures==0&&glErrors==0&&nativeRasters.containsKey("80c3673d")
                        &&!nativeRasters.containsKey("80c3673a"),"guided scatter raster selection");
                    finish(mc,null);return;
                }
                if(CANCEL_QA&&index==2){
                    if(SIDE_QA)index=3;
                    else{check(glErrors==0,"GL");finish(mc,null);return;}
                }
                if((SNARE_QA||CANCEL_QA&&SIDE_QA)&&index==5){
                    check(failures==0&&glErrors==0,"negative and controlled cases");
                    finish(mc,null);return;
                }
                if(SHIELD_ONLY&&index==6){check(failures==0&&shieldCapture>=10,"shield evidence");finish(mc,null);return;}
                if((ASPECT_QA||ACTORS||CONTACT_ONLY||CLASS_QA||SUPER_QA)&&index==CASES.length){
                    check(failures==0&&glErrors==0,"contact failures "+failures+" gl "+glErrors);
                    finish(mc,null);return;
                }
                if(index==CASES.length){
                    if(reload==null){reload=mc.reloadResourcePacks();return;}
                    if(!reload.isDone())return;
                    reload.join();
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    Destiny2Mod.LOGGER.info(PREFIX+"resource reload completed, third person");
                }
                if(index==CASES.length+2){mc.options.setCameraType(CameraType.FIRST_PERSON);check(failures==0,"failed cases "+failures);check(glErrors==0,"OpenGL errors "+glErrors);finish(mc,null);return;}
                cast=CASES[index%CASES.length];age=arc=draws=best=shield=0;detail="";sampled=null;
                configured=paid=submitted=seen=fieldShot=false;
                classSounds.clear();bounces=0;readyFrames=0;particleWorks.clear();actorTags.clear();nativeRasters.clear();startedWorks.clear();clips.clear();phaseClips.clear();layers.clear();shieldCapture=fieldFrames=outerBest=0;fieldId=0;
                if(MELEE_QA)mc.options.setCameraType(CameraType.FIRST_PERSON);
                if(ASPECT_QA||SUPER_QA||CLASS_QA||rift(cast)||MELEE_QA&&cast==1139822080L)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                if(cast==4220332375L){
                    beforeShield=com.atlanticpho.destiny2mod.client.render.NativeVoidShieldMaterial.submissions();
                    mc.options.setCameraType(MELEE_QA?CameraType.THIRD_PERSON_BACK:CameraType.THIRD_PERSON_FRONT);
                }
                var kind=ASPECT_QA?(index==0||index==4?GuardianClass.TITAN:GuardianClass.WARLOCK):OVERLAP||STRESS&&cast==2722573682L?GuardianClass.HUNTER:SUPER_QA?(index<3?GuardianClass.HUNTER:index<6?GuardianClass.TITAN:GuardianClass.WARLOCK):CLASS_QA?(index<2?GuardianClass.HUNTER:index<4?GuardianClass.TITAN:GuardianClass.WARLOCK):ACTORS&&index==2||cast==4220332374L||cast==4220332375L?GuardianClass.TITAN:(cast==1139822081L||cast==1139822080L)?GuardianClass.HUNTER:GuardianClass.WARLOCK;
                onServer(mc,p->configure(p,kind));return;
            }
            if(!configured)return;
            if(!submitted){
                if(cast==4220332375L&&age>=5){
                    mc.options.keyUp.setDown(true);mc.options.keySprint.setDown(true);
                }
                if(++age<(cast==4220332375L?30:index==0?58:18)||GuardianSkillClient.element()!=GuardianElement.VOID||AbilityClient.arcBusy())return;
                if(cast==4220332375L&&!bashReady){
                    check(age<75,"server sprint requirement not met");
                    onServer(mc,p->bashReady=NativeMeleeGameplay.ready(p,NativeMeleeGameplay.profile(4220332375L)));
                    return;
                }
                if(ASPECT_QA){
                    int slot=switch(index){case 0->VoidGrenadeCharge.START;case 1,2->0;case 3->2;default->3;};
                    if(INPUT_QA){
                        if(index==0)AbilityClient.GRENADE.setDown(true);
                        clickKey(switch(index){
                            case 0->AbilityClient.GRENADE;
                            case 1,2->AbilityClient.KEY;
                            case 3->AbilityClient.MELEE;
                            default->com.atlanticpho.destiny2mod.client.SuperClient.SUPER;
                        });
                    }else onServer(mc,p->GuardianAbilities.request(p,slot));
                    submitted=true;age=0;return;
                }
                if(holdCase())AbilityClient.GRENADE.setDown(true);
                if(MELEE_QA&&cast==4220332375L)Destiny2Mod.LOGGER.info(PREFIX+"bash ready={} tick={} sprint={}",bashReady,age,mc.player.isSprinting());
                KeyMapping.click((SUPER_QA?SuperClient.SUPER:CLASS_QA||rift(cast)?AbilityClient.KEY:melee(cast)?AbilityClient.MELEE:AbilityClient.GRENADE).getKey());
                submitted=true;age=0;return;
            }
            if(ASPECT_QA){aspectTick(mc);return;}
            if(holdCase()&&AbilityClient.GRENADE.isDown()){
                if(age==13)stageFrame=201;
                if(ACTORS&&index==2?AbilityClient.voidCharge().progress()>=0:AbilityClient.voidCharge().progress()<100){
                    check(++age<100,"charge did not reach 100%");return;
                }
                if(++readyFrames==6)stageFrame=202;
                if((COMPLETE||MELEE_QA)&&readyFrames==18)stageFrame=203;
                if((COMPLETE||MELEE_QA)&&index<2&&readyFrames==26)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                if((COMPLETE||MELEE_QA)&&index<2&&readyFrames==32)stageFrame=204;
                if((COMPLETE||MELEE_QA)&&index<2&&readyFrames==34)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                if((COMPLETE||MELEE_QA)&&index<2&&readyFrames==40)stageFrame=205;
                if(readyFrames<((COMPLETE||MELEE_QA)?44:ACTORS?36:18)||stageFrame!=0)return;
                if(COMPLETE||MELEE_QA)mc.options.setCameraType(CameraType.FIRST_PERSON);
                if(CANCEL_QA&&index<2){
                    com.atlanticpho.destiny2mod.network.NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.AbilityRequestPacket(VoidGrenadeCharge.CANCEL));
                    if(index==1)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                }
                Destiny2Mod.LOGGER.info(PREFIX+"releasing charged grenade {}",AbilityClient.voidCharge());
                AbilityClient.GRENADE.setDown(false);age=0;
            }
            ++age;
            if(CANCEL_QA&&index<2){
                var stage=com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.heldStage(mc.player);
                if(stage==com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.CANCEL)cancelled=true;
                if(age<=10)stageFrame=age;
                if(age==13){
                    check(cancelled&&stage==com.atlanticpho.destiny2mod.network.VoidGrenadeHand.Stage.END,"cancel transition");
                    onServer(mc,p->{
                        check(charges(p,cast)==initialCharges,"cancellation spent energy");
                        Destiny2Mod.LOGGER.info(PREFIX+"cancelled={} retained={}",cast,initialCharges);
                    });
                }
                if(age>=25){flush();index++;cast=0;submitted=false;cancelled=false;return;}
                return;
            }
            if(SIDE_QA&&cast==1139822081L){
                if(age==40)onServer(mc,p->{
                    for(var target:p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(30),
                            m->m.getTags().contains("void_world_fixture")))target.teleportTo(.5,Y,-5.5);
                });
                if(age==36||age==42||age==46||age==52||age==69||age==120)stageFrame=age;
            }
            if(SIDE_QA&&age==3){
                // Keep the camera out of the flight path and the target out of the lens.
                // This local observation point is never inserted into the level.
                var eye=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,0,0,0);
                double z=mc.player.getZ()-(index==7?3:index==5?1:5.5);
                eye.moveTo(mc.player.getX()+(index==5||index==7?5.5:6.5),Y+.45,z,index==5?112:90,10);
                // Living camera interpolation reads head yaw, not just Entity.yRot.
                eye.yHeadRotO=eye.yHeadRot=eye.yRotO=index==5?112:90;
                eye.xRotO=10;
                eye.xo=eye.xOld=eye.getX();eye.yo=eye.yOld=eye.getY();eye.zo=eye.zOld=eye.getZ();
                mc.options.hideGui=true;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.setCameraEntity(eye);
            }
            if(COMPLETE&&index==6){
                if(age==29)for(var target:mc.level.entitiesForRendering())if(target instanceof net.minecraft.world.entity.monster.Husk){
                    mc.setCameraEntity(target);
                    Destiny2Mod.LOGGER.info(PREFIX+"viewing spike subject {}",target.getId());
                    break;
                }
                if(age==72)onServer(mc,p->{
                    for(var mob:p.serverLevel().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(30),
                            m->m.getTags().contains("void_world_fixture")))mob.teleportTo(9,Y,6);
                });
                if(age==99)mc.setCameraEntity(mc.player);
            }
            // Move the observer off the flight axis so the original VS angle fade is testable.
            if(CONTACT_ONLY&&index==1&&age==24)onServer(mc,p->p.teleportTo(p.serverLevel(),6.5,Y,.5,105,6));
            if(!MELEE_QA&&cast==4220332374L&&age==9)onServer(mc,p->p.teleportTo(p.serverLevel(),7.5,Y,-2.5,103,-3));
                if(MELEE_QA&&age==2&&cast==4220332375L)onServer(mc,p->{
                    var target=EntityType.HUSK.create(p.serverLevel());
                    var at=p.position().add(p.getLookAngle().scale(3.75));
                    target.moveTo(at.x,Y,at.z,0,0);
                    target.setNoAi(true);target.addTag("void_world_fixture");
                    p.serverLevel().addFreshEntity(target);
                });
            if(cast==4220332375L&&age==4){mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);}
            if(age==16&&holdCase()&&!(ACTORS&&index==2)){
                paid=AbilityClient.voidCharge().spareCharging();
                Destiny2Mod.LOGGER.info(PREFIX+"reserve after release {}",AbilityClient.voidCharge());
            }else if(age==16){
                long hash=cast;
                onServer(mc,p->{
                    int left=charges(p,hash);
                    paid=left==initialCharges-1;
                    Destiny2Mod.LOGGER.info(PREFIX+"charges {} {} -> {}",hash,initialCharges,left);
                });
            }
            for(var entity:mc.level.entitiesForRendering())if(entity instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity projectile
                &&projectile.inventoryHash()==cast&&!projectile.isDerivedProjectile()){
                    seen=true;
                    if(cast==4220332374L&&MELEE_QA){
                        bounces=Math.max(bounces,projectile.grenadeBounceCount());
                        Destiny2Mod.LOGGER.info(PREFIX+"shield tick={} turns={} pos={} velocity={}",age,bounces,projectile.position(),projectile.getDeltaMovement());
                    }
                }
            if(SUPER_QA){
                if(age==3||age==6||age==10||age==14||age==18||age==24||age==32||age==42||age==62)stageFrame=age;
                if((cast==1656118681L||cast==1656118682L)&&(age==21||age==26||age==28||age==30||age==40||age==78||age==86))stageFrame=age;
                if(cast==1656118682L)for(var entity:mc.level.entitiesForRendering())
                    if(entity instanceof com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity orb
                            &&orb.inventoryHash()==cast&&orb.guidanceTargetId()>=0)
                        Destiny2Mod.LOGGER.info(PREFIX+"guided nova tick={} child={} actor={} target={}",
                                age,orb.isDerivedProjectile(),orb.getId(),orb.guidanceTargetId());
                if(DETAIL_QA&&"1".equals(System.getenv("D2_VOID_FRONT_REVIEW"))){
                    boolean front=cast==4260353952L&&age>=42&&age<47||cast==4260353955L&&age>=13&&age<=42
                            ||cast==1656118680L&&age>=23&&age<90||cast==2722573682L&&age>=19&&age<68;
                    var camera=front?CameraType.THIRD_PERSON_FRONT:CameraType.THIRD_PERSON_BACK;
                    if(mc.options.getCameraType()!=camera)mc.options.setCameraType(camera);
                }
                if(DETAIL_QA&&(cast==2722573682L||cast==4260353952L||cast==1656118680L)&&(age==24||age==41||age==52||age==62)){
                    Destiny2Mod.LOGGER.info(PREFIX+"void motion cast={} tick={} ground={} motion={}",cast,age,
                        com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.diagnostic(mc.player,0),
                        com.atlanticpho.destiny2mod.client.GuardianActionClient.motion(mc.player)!=null);
                    stageFrame=age;
                }
                if(cast==2722573682L&&DETAIL_QA){
                    // Work 12 / 80C391C7 samples route 1 (owner). A stationary
                    // owner leaves every history point on the same line.
                    if(age==26)onServer(mc,player->check(NativeRoamingSupers.request(player,5),"Spectral light"));
                    if(age==55)onServer(mc,player->check(NativeRoamingSupers.request(player,6),"Spectral heavy"));
                    if(age==22||age==31||age==59||age==74){
                        boolean hidden=age==22||age==59;
                        Destiny2Mod.LOGGER.info(PREFIX+"spectral visibility age={} hidden={}",age,mc.player.isInvisible());
                        check(mc.player.isInvisible()==hidden,"Spectral visibility at "+age);
                        check(com.atlanticpho.destiny2mod.client.VoidCloakClient.active(mc.player)==hidden,"Spectral marker at "+age);
                        stageFrame=age;
                    }
                    if(age==30)mc.options.keyLeft.setDown(true);
                    if(age==46)mc.options.keyLeft.setDown(false);
                    if(age==40||age==44)Destiny2Mod.LOGGER.info(PREFIX+"spectral travel tick={} position={}",age,mc.player.position());
                }
                if(STRESS&&age>=31&&age<=48&&cast==2722573682L)stageFrame=age;
                if((STRESS||"1".equals(System.getenv("D2_VOID_SHIELD_EVENT")))&&age==28&&cast==4260353952L)onServer(mc,player->{
                    check(!NativeRoamingSupers.shieldModifier(player,0x7F4BA6E0,0x811C9DC5,true),"wrong namespace");
                    check(NativeRoamingSupers.shieldModifier(player,0x7F4BA6E0,0x142BFCE9,true),"replay shield modifier");
                });
                if(DETAIL_QA&&cast==4260353955L&&age>=12&&age<=54&&age%2==0)stageFrame=age;
                if(DETAIL_QA&&(cast==4260353952L||cast==2722573682L||cast==1656118680L)){
                    if(cast==4260353952L){
                        if(age==40)onServer(mc,player->check(NativeRoamingSupers.request(player,6),"raise guard"));
                        if(age==47)onServer(mc,player->check(NativeRoamingSupers.releaseInput(player,6),"lower guard"));
                        if(age==48||age==59||age==70)onServer(mc,player->check(NativeRoamingSupers.request(player,5),"shield strike"));
                        if(age==38)mc.options.keyLeft.setDown(true);
                        if(age==47)mc.options.keyLeft.setDown(false);
                    }
                    if(cast==2722573682L&&age==36)onServer(mc,player->check(NativeRoamingSupers.request(player,5),"second slash"));
                    if(cast==1656118680L){
                        if(age==81)mc.options.keyLeft.setDown(true);
                        if(age==90)onServer(mc,player->check(NativeRoamingSupers.request(player,6),"warp travel"));
                        if(age==93)mc.options.keyLeft.setDown(false);
                        if(age==104)mc.options.keyRight.setDown(true);
                        if(age==115)mc.options.keyRight.setDown(false);
                        if(age==123)mc.options.keyDown.setDown(true);
                        if(age==134)mc.options.keyDown.setDown(false);
                        if(age==142)mc.options.keyUp.setDown(true);
                        if(age==153)mc.options.keyUp.setDown(false);
                        if(age==112||age==131||age==150)onServer(mc,player->check(NativeRoamingSupers.request(player,6),"warp direction"));
                    }
                    if(cast==4260353952L){
                        if(age==84)mc.options.keyJump.setDown(true);
                        if(age==87)mc.options.keyJump.setDown(false);
                        if(age==88)onServer(mc,player->check(NativeRoamingSupers.request(player,5),"air shield strike"));
                    }
                    if((cast==4260353952L&&age>=32&&age<=39)||age==33||age==39||age==44||age==51||age==54||age==60||age==64||age==68||age==73||age==78||age==81||age==86||age==89||age==93||age==97||age==103||age==109||age==115||age==120||age==134||age==139||age==153||age==158||age==169){
                        var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
                        var presented=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(mc.player,0);
                        Destiny2Mod.LOGGER.info(PREFIX+"void state={} tick={} edge={} pose={} speed={} jump={} xyz={}",cast,age,
                            state==null?"end":state.action(),presented==null?"base":presented.time(),
                            mc.player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED),
                            mc.player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH),mc.player.position());
                        stageFrame=age;
                    }
                }
                if(age==29&&cast==4260353952L)onServer(mc,player->check(NativeRoamingSupers.request(player,1),"Shield throw"));
                if(cast==4260353953L&&age==40)onServer(mc,player->player.teleportTo(.5,Y,8.5));
                if(age==35||age==38||age==46||age==52||age==74||cast==4260353952L&&age>=30&&age<=40)stageFrame=age;
                if(cast==1656118680L){
                    if(age==29)onServer(mc,player->check(NativeRoamingSupers.request(player,5),"Nova charge request"));
                    if(age==61)onServer(mc,player->check(NativeRoamingSupers.request(player,5),"Nova tap"));
                    if(age==65)onServer(mc,player->check(NativeRoamingSupers.releaseInput(player,5),"Nova release"));
                    if(age==68||age==72||age==76||age==38||age==41||age==44||age==46||age==49||age==51||age==53||age==55)stageFrame=age;
                }
                boolean extendedVoid=DETAIL_QA&&(cast==4260353952L||cast==1656118680L);
                if(age==(extendedVoid?(cast==1656118680L?165:105):cast==1656118680L?80:70))onServer(mc,NativeRoamingSupers::clear);
                boolean extended=!OVERLAP&&cast==2722573681L||cast==1656118681L;
                if(extended&&(age==96||age==118||age==137||age==145||age==155||age==170||age==185))stageFrame=age;
                if(age<(extended?190:extendedVoid?(cast==1656118680L?175:116):90)||stageFrame!=0)return;
                flush();
                boolean ok=paid&&arc==0&&!nativeRasters.isEmpty();
                Destiny2Mod.LOGGER.info(PREFIX+"super={} paid={} unexpected={} rasters={} ok={}",cast,paid,arc,nativeRasters,ok);
                if(!ok)failures++;
                index++;cast=0;submitted=false;return;
            }
            if(CLASS_QA){
                if(age==4||age==8||age==11||age==14||age==17||age==21||age==27||age==34||age==45||age==60||age==75)stageFrame=age;
                if(!rift(cast)){
                    boolean barrier=index==2||index==3;
                    boolean present=false;
                    if(barrier)for(var entity:mc.level.entitiesForRendering())
                        if(entity instanceof BarricadeEntity wall&&wall.rally()==(index==3)&&!wall.isRemoved())present=true;
                    seen|=present;
                    if(barrier&&age==65)onServer(mc,NativeClassGameplay::clear);
                    if(age<(barrier?105:48)||stageFrame!=0)return;
                    flush();
                    String source=switch(index){case 0 -> "80c32287/20";case 1 -> "80c3227b/20";
                        case 2 -> "80c33171/29";default -> "80c32faf/29";};
                    boolean ok=paid&&arc==0&&classSounds.contains(source+"/start")
                        &&(barrier?seen&&!present:nativeRasters.containsKey(source.substring(0,8)));
                    Destiny2Mod.LOGGER.info(PREFIX+"class={} paid={} unexpected={} seen={} active={} audio={} rasters={} ok={}",
                        cast,paid,arc,seen,present,classSounds,nativeRasters,ok);
                    if(!ok)failures++;
                    index++;cast=0;submitted=false;return;
                }
            }
            if(rift(cast)){
                var result=VoidRiftObservation.read(mc.player.getUUID());
                if(result!=null&&result.inventory()==cast&&result.drawn()){
                    if(fieldId==0)fieldId=result.field();
                    check(fieldId==result.field()&&result.until()-result.start()==300,"rift identity and clock");
                    check(result.material().equals(cast==2209081649L?"80C370D6":"80C3717A"),"wrong projection");
                    fieldFrames++;
                    if(age>=45&&!fieldShot){fieldShot=true;wantFrame=true;detail=result.toString();}
                }
                if(age==65&&cast==2209081648L)onServer(mc,NativeClassGameplay::clear);
                if(age<(cast==2209081649L?322:80)||wantFrame)return;
                flush();
                boolean ok=paid&&arc==0&&fieldFrames>0&&fieldShot&&result==null&&(!CLASS_QA||
                    classSounds.contains("80c32b1d/19/start")&&classSounds.contains((cast==2209081649L?"80c32c70":"80c32bee")+"/0/start"));
                Destiny2Mod.LOGGER.info(PREFIX+"rift={} paid={} arc={} frames={} retired={} {} ok={}",
                    cast,paid,arc,fieldFrames,result==null,detail,ok);
                if(!ok)failures++;
                index++;cast=0;submitted=false;return;
            }
            if(!melee(cast)){
                if(age==16||age==23||age==31||age==90||age==13||age==20||age==26||age==38||age==53||age==75||age==119)stageFrame=age;
                if(COMPLETE&&index==6&&age>=27&&age<=98&&age%4==0)stageFrame=age;
                if(age<(CHARGED_VORTEX?180:130)||stageFrame>0)return;
                Destiny2Mod.LOGGER.info(PREFIX+"native_rasters={} {}",cast,nativeRasters);
            }
            if(MELEE_QA&&melee(cast)){
                if((SIDE_QA||index==6)&&age>=4&&age<=24||age==3||age==6||age==9||age==12||age==15||age==18||age==21||age==26||age==35||age==48)stageFrame=age;
                if(index==4&&age>=140&&age%10==0){
                    stageFrame=age;
                    if(age==170)for(var en:mc.level.entitiesForRendering())
                        if(en.distanceToSqr(mc.player)<225)Destiny2Mod.LOGGER.info(PREFIX+"nearby {} {}",en.getType(),en.position());
                }
                if(age<(cast==1139822081L?185:60)||stageFrame>0)return;
                Destiny2Mod.LOGGER.info(PREFIX+"melee_rasters={} {} audio={}",cast,nativeRasters,phaseClips);
            }
            if(age<38||wantFrame||outerFrame)return;
            flush();
            boolean ok=paid&&arc==0&&(index%CASES.length<5?seen&&best>0:index==5?shield>0&&shieldCapture>=10&&layers.containsKey("-trail"):cast==4220332375L?draws>0&&shieldCapture>0:index==9||seen);
            Destiny2Mod.LOGGER.info(PREFIX+"layers={} pixels={}",cast,layers);
            if(cast==1514173218L||cast==1547656727L||cast==1255073825L||cast==2809141585L||cast==2265076177L)
                ok&=layers.getOrDefault("-body",0)>0;
            if(cast==4220332375L){
                long count=com.atlanticpho.destiny2mod.client.render.NativeVoidShieldMaterial.submissions()-beforeShield;
                Destiny2Mod.LOGGER.info(PREFIX+"shield_surface=80C333C7 submissions={}",count);
                ok&=count>0;
            }
            if(!melee(cast)){
                Destiny2Mod.LOGGER.info(PREFIX+"phase_audio={} sources={}",cast,phaseClips);
                Destiny2Mod.LOGGER.info(PREFIX+"release_audio={} sources={}",cast,clips);
                ok&=clips.size()==1&&!nativeRasters.isEmpty();
            }else ok&=clips.isEmpty();
            if(cast==2299867342L&&index<CASES.length)ok&=layers.keySet().containsAll(java.util.List.of("-80C328F3","-80C328EA","-80C328EE"));
            if(CONTACT_ONLY){
                String contact=cast==1255073825L?"80c3646b":cast==3232422679L?"80c36794":"80c3585c";
                ok=paid&&arc==0&&clips.size()==1&&nativeRasters.containsKey(contact);
            }
            if(COMPLETE&&index>=8){
                ok=paid&&arc==0&&nativeRasters.containsKey(index==8?"80c3652a":"80c3673a");
            }else if(MELEE_QA&&melee(cast)){
                var expected=switch(index){
                    case 3 -> CANCEL_QA?java.util.Set.of("80c39df8"):java.util.Set.of("80c39df8","80a5b9a5");
                    case 4 -> SIDE_QA?java.util.Set.of("80c3dd33","80c3dd74","80c3ddb6"):java.util.Set.of("80c3dd33","80c3ddb6");
                    case 5 -> java.util.Set.of("80c3e1da");
                    case 6 -> java.util.Set.of("80c36022");
                    case 7 -> java.util.Set.of("80d91dd8");
                    default -> throw new AssertionError(index);
                };
                ok=paid&&arc==0&&nativeRasters.keySet().containsAll(expected)
                    && (index!=6||bounces>=(SIDE_QA?1:2))
                    &&(index!=4||SIDE_QA==nativeRasters.containsKey("80c3dd74"))
                    &&(index!=7||com.atlanticpho.destiny2mod.client.render.NativeVoidShieldMaterial.submissions()>beforeShield);
                if(index==4&&!CANCEL_QA){
                    ok &= !nativeRasters.containsKey("80c3dd43")&&startedWorks.contains("80c3dd43/5")
                        &&!startedWorks.contains("80c3dd43/0")&&!startedWorks.contains("80c3dd33/11")
                        &&startedWorks.contains("80c3dd33/4")&&!startedWorks.contains("80c3dd74/1")
                        &&SIDE_QA==startedWorks.contains("80c3dd74/2");
                }
                if(CANCEL_QA&&SIDE_QA&&index==4){
                    // DD43 group 4 owns Work6/5. Its sibling group 1 owns both Work6/0 and the only Work4.
                    ok &= !nativeRasters.containsKey("80c3dd43")
                        &&startedWorks.containsAll(java.util.Set.of("80c3dd33/11","80c3dd43/5","80c3dd74/1"))
                        &&!startedWorks.contains("80c3dd43/0")&&!startedWorks.contains("80c3dd74/2");
                }
            }else if(ACTORS){
                var expected=switch(index){
                    case 0 -> java.util.Set.of(0,1,3,4,5,8,9,12,13,15,16,17,18,20,21,22,23,24);
                    case 1 -> java.util.Set.of(42,44,45,46,47,50,51,54,55,57,58,59,60,61,62,63,65,66,67,69,70,71,72,73);
                    case 2 -> java.util.Set.<Integer>of();
                    default -> java.util.Set.of(2,4,5);
                };
                Destiny2Mod.LOGGER.info(PREFIX+"actor_rasters={} {}",index,actorTags);
                ok=paid&&arc==0&&particleWorks.equals(expected)&&(index==2?!nativeRasters.containsKey("80c34c4b"):nativeRasters.containsKey(index<3?"80c34c4b":"80a5b9a5"));
                Destiny2Mod.LOGGER.info(PREFIX+"actor={} works={} expected={} ok={}",index,particleWorks,expected.size(),ok);
            }
            if(!ACTORS&&!CONTACT_ONLY&&index<5&&!melee(cast)){
                ok&=outerBest>0&&layers.containsKey("-80C3466F")&&layers.containsKey("-80C34671");
                Destiny2Mod.LOGGER.info(PREFIX+"outer={} particle=80C3218F pixels={}",cast,outerBest);
            }
            Destiny2Mod.LOGGER.info(PREFIX+"inventory={} paid={} seen={} arc={} draws={} pixels={} sample={} shield={} {} ok={}",
                cast,paid,seen,arc,draws,best,sampled,shield,detail,ok);
            if(!ok)failures++;
            index++;cast=0;submitted=false;
        }catch(Throwable ex){finish(mc,ex);}
    }
    private VoidFxClientSmoke(){}
}
