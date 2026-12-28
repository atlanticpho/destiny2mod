package com.atlanticpho.destiny2mod.client.render;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;


/**
 * Called on ClientTickEvent.Post in the isolated flat singleplayer fixture after the
 * reload and idle probes. Include destiny2mod.skill-target-stress.mixins.json only in
 * this run. Counts a cast after rigidSource returns a submitted pass, not on request.
 * The disposable test player must stand on a free platform at (0,149,0).
 */
public final class SkillTargetStress {
 private static Object read(Object instance,String name)throws ReflectiveOperationException {
    var field=(instance instanceof Class<?> type?type:instance.getClass()).getDeclaredField(name);
    field.setAccessible(true);
    return field.get(instance);
 }
 static int kind=-1,wait,count,sent,attempt,settle;
 static CompletableFuture<Void> ready;
 static final Set<Long> seen=new HashSet<>();
 static long sentTick,current,start;
 static boolean snap, retryReady;
 public static void enter(int k,Object cast){
    if(kind!=k)return;
    current=switch(k){
        case 0 -> ((NativeThrowingHammerPresentation.Cast)cast).id.cast();
        case 1 -> ((NativeHunterSolarKnifePresentation.Cast)cast).id.cast();
        default -> ((NativeBarricadePresentation.Cast)cast).id.cast();
    };
 }
 public static void exit(){current=0;}
 public static void drawn(){
    if(current!=0&&seen.add(current)){
        ++count; snap=count==1;
        System.out.println("[DrawProof] "+kind+" "+count+" "+current+" "+System.currentTimeMillis()+" "+(System.nanoTime()-start)/1e6);
    }
 }
 static void prepare(ServerPlayer p,int stage,boolean first) {
    var clazz=stage==1?GuardianClass.HUNTER:GuardianClass.TITAN;
    var element=stage==2?GuardianElement.ARC:GuardianElement.SOLAR;
    if(first){

        GuardianAbilities.cancel(p);
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),clazz);
        var branch=GuardianLoadout.empty(clazz,element);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),branch);
        IkoraLearning.initialize(p);IkoraLearning.grantBranchDefaults(p,branch);
        int choice=0;
        if(stage==2)NativeClassAnimations.select(p,0);
        else {
            long hash=stage==0?852252789L:4016776974L;
            var entries=NativeMeleeAnimations.options(clazz,element);choice=-1;
            for(int i=0;i<entries.size();i++)if(entries.get(i).inventoryHash()==hash)choice=i;
            if(choice<0)throw new AssertionError("selection "+hash);
            NativeMeleeAnimations.select(p,choice);
        }
        try {
            var unlock=IkoraLearning.class.getDeclaredMethod("grantChoice",ServerPlayer.class,GuardianClass.class,GuardianElement.class,int.class,int.class);
            unlock.setAccessible(true);unlock.invoke(null,p,clazz,element,stage==2?1:3,choice);
        }catch(Exception ex){throw new IllegalStateException(ex);}
        if(!IkoraLearning.allowAbilityRequest(p,stage==2?0:2))throw new AssertionError("not learned");
        p.teleportTo(p.serverLevel(),.5,149,.5,0,stage==2?0:9);
        p.setHealth(p.getMaxHealth());p.setInvulnerable(true);
        GuardianSkillSelection.sync(p);
    }
    if(stage==2)for(var wall:p.serverLevel().getEntitiesOfClass(BarricadeEntity.class,p.getBoundingBox().inflate(12)))
        if(p.getUUID().equals(wall.owner))wall.discard();
    p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
    p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
    GuardianAbilities.sync(p);
 }
 static void sample(String label)throws Exception{
    var session=read(NativeSolarMcRenderer.class,"session");
    var t=read(session,"targets");
    var map=(Map<String,NativeSolarMcFrameTargets.Target>)read(t,"targets");
    long texels=0;for(var e:map.values())texels+=(long)e.width()*e.height();
    var keys=new TreeSet<>(map.keySet());
    int gl=org.lwjgl.opengl.GL11.glGetError();
    System.out.println("[Scratch] "+label+" k="+kind+" n="+count+" requests="+sent+" tex="+keys.size()+" tuples="+((Map<?,?>)read(t,"combinations")).size()+" pixels="+texels+" gl="+gl+" ms="+System.currentTimeMillis()+" keys="+keys);
    int combinations=((Map<?,?>)read(t,"combinations")).size();
    if(count==20){warmKeys=Set.copyOf(keys);warmCombinations=combinations;}
    if(count>20){
        if(combinations>warmCombinations)throw new AssertionError("Additional framebuffers after warmup");
        var newKeys=new TreeSet<>(keys);
        newKeys.removeAll(warmKeys);
        // Particle attractor slots are indexed by simultaneous live owners.
        newKeys.removeIf(k->k.startsWith("particle_attraction_local_"));
        if(!newKeys.isEmpty())throw new AssertionError("Additional render targets after warmup "+newKeys);
    }
    if(gl!=0)throw new AssertionError("GL "+gl);
 }
 static void reset(Minecraft mc,boolean first){
    var server=mc.getSingleplayerServer();var id=mc.player.getUUID();int stage=kind;
    ready=server.submit(()->prepare(server.getPlayerList().getPlayer(id),stage,first));
    wait=first?18:((int)Math.max(1,(stage==2?34:20)-(mc.level.getGameTime()-sentTick)));
 }
 public static boolean step(Minecraft mc)throws Exception{
    if(kind<0){
        if(!Boolean.getBoolean("destiny2mod.isolatedAbilitySmoke")||mc.getSingleplayerServer()==null
                ||!java.nio.file.Files.isRegularFile(mc.gameDirectory.toPath().resolve("captain-test-only")))
            throw new IllegalStateException("Skill target stress requires the isolated fixture");
        kind=0;sample("start");reset(mc,true);return false;}
    if(ready!=null){if(!ready.isDone())return false;ready.join();ready=null;}
    if(kind==3){if(++settle<100)return false;sample("settled");return true;}
    if(snap){
        snap=false;
        try(var img=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            img.writeToFile(java.nio.file.Path.of("repeat-"+kind+".png"));
        }
    }
    if(count>0&&count>reported){
        reported=count;attempt=0;retryReady=false;
        if(count==1||count%10==0)sample("draw");
        if(count==100){
            kind++;seen.clear();reported=count=sent=0;
            if(kind==3){var server=mc.getSingleplayerServer();var id=mc.player.getUUID();
                ready=server.submit(()->{prepare(server.getPlayerList().getPlayer(id),2,false);});}
            else reset(mc,true);
        }else {

            reset(mc,false);
        }
        return false;
    }
    if(--wait<=0){
        if(attempt>0&&!retryReady){
            // A paid projectile can already have expired before the client renders it.
            // Keep the timeout in the evidence and reset the fixture just as after a draw.
            System.out.println("[NoDraw] "+kind+" "+count+" "+sent+" "+System.currentTimeMillis());
            retryReady=true;
            reset(mc,false);
            return false;
        }
        retryReady=false;
        if(++attempt>10)throw new AssertionError("No real draw k="+kind+" n="+count);
        if(attempt>1)System.out.println("[Retry] "+kind+" "+count+" "+attempt);
        sentTick=mc.level.getGameTime();start=System.nanoTime();sent++;
        NetworkHandler.sendToServer(new AbilityRequestPacket(kind==2?0:2));
        wait=45;
    }
    return false;
 }
 static int reported,warmCombinations;
 static Set<String> warmKeys=Set.of();
}
