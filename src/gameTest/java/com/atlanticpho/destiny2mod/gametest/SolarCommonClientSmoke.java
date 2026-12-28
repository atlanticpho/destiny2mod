package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.gui.GuardianClassScreen;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import java.nio.file.*;
import java.util.*;

/** Dedicated QA save only. Server input, frame captures and outcomes are separate evidence. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SolarCommonClientSmoke {
    private static final String OUTPUT=System.getProperty("destiny2mod.solarCheck");
    private static final boolean MATRIX=Boolean.getBoolean("destiny2mod.abilityMatrix");
    private static volatile boolean skipped;
    // Optional observation for gaps between client ticks. No GL calls, file IO
    // or preparation on the render thread; only this test creates the sampler.
    private static volatile long lastClientTick;
    private static volatile Thread observer;
    private static final boolean SAMPLE=MATRIX&&Boolean.getBoolean("destiny2mod.abilityStalls");
    private static void stopObserving(){
        if(observer!=null){observer.interrupt();observer=null;}
    }
    private static void observe(Thread render){
        lastClientTick=System.nanoTime();
        observer=Thread.ofPlatform().daemon().name("Ability matrix render observer").start(()->{
            while(!Thread.currentThread().isInterrupted()&&render.isAlive()){
                try{Thread.sleep(35);}catch(InterruptedException stop){return;}
                long gap=(System.nanoTime()-lastClientTick)/1_000_000;
                if(gap<95)continue;
                var trace=render.getStackTrace();
                if(trace.length==0)continue;
                var stack=new StringBuilder();
                for(int i=0;i<Math.min(28,trace.length);i++){
                    var frame=trace[i];String cls=frame.getClassName();
                    stack.append(cls.substring(cls.lastIndexOf('.')+1)).append('.').append(frame.getMethodName())
                        .append('@').append(frame.getLineNumber()).append(' ');
                }
                System.out.println("[GapQA] case="+index+" age="+age+" ms="+gap+" "+stack);
            }
        });
    }
    private static final boolean CONTINUITY=Boolean.getBoolean("destiny2mod.continuityReview");
    // Only the readback runs on the render thread. Each frame is owned by
    // exactly one encoder. Drain the bounded queue before stopping the world.
    private static final java.util.concurrent.ThreadPoolExecutor ENCODERS=CONTINUITY?
        new java.util.concurrent.ThreadPoolExecutor(3,3,0,java.util.concurrent.TimeUnit.SECONDS,
            new java.util.concurrent.ArrayBlockingQueue<>(12),r->{Thread t=new Thread(r,"Ability frame encoder");t.setDaemon(true);return t;},
            (job,pool)->{
                // QA only. The render thread is the sole producer and owns shutdown.
                // Bound native image memory even when encoding falls behind. Keep
                // the enqueue delay distinct from game rendering in the trace.
                if(pool.isShutdown())throw new java.util.concurrent.RejectedExecutionException("Capture after drain");
                long start=System.nanoTime();
                try{pool.getQueue().put(job);}
                catch(InterruptedException error){
                    Thread.currentThread().interrupt();
                    throw new java.util.concurrent.RejectedExecutionException("Capture interrupted",error);
                }
                System.out.println("[CaptureWaitQA] case="+SolarCommonClientSmoke.index+" age="+SolarCommonClientSmoke.age+" ns="+(System.nanoTime()-start));
            }):null;
    private static int capturedAge;
    private static final Set<String> rasters=new LinkedHashSet<>();
    private static boolean repeated(){return index>0&&rows.get(index-1)==rows.get(index);}
    private static int sameSkillIndex(){
        int first=index;
        while(first>0&&rows.get(first-1).inventoryHash()==rows.get(index).inventoryHash())first--;
        return index-first;
    }
    private static boolean lightning(long item){return item==1232050831L||item==1232050830L;}
    private static final boolean CHECK_MOTION=Boolean.getBoolean("destiny2mod.castMotionReview");
    private static final boolean ICE_VIEW=Boolean.getBoolean("destiny2mod.iceCameraReview");
    private static final boolean TEAM=Boolean.getBoolean("destiny2mod.solarTeam");
    private static final boolean PEER=Boolean.getBoolean("destiny2mod.solarPeer");
    private static boolean listening,connected,connecting;
    private static int dead;
    private static final List<GuardianSkillDefinitions.Entry> rows=new ArrayList<>();
    private static final List<Mob> targets=new ArrayList<>();
    private static int previousSlot=-1;
    private static final boolean BRANCHES=Boolean.getBoolean("destiny2mod.solarBranches");
    private static final List<String> TOUCH_VARIANTS=List.of("fusion","healing","firebolt","solar");
    private static int dodgeCase(int at){
        int n=0;
        while(at>0&&rows.get(at-1).inventoryHash()==3066103997L){n++;at--;}
        return n;
    }
    private static final String WATCH=System.getProperty("destiny2mod.solarWatch");
    private static final int[] RECHECK={6,11,15,6,11,15};
    private static long lastBody,lastPhoto;
    private static void recordDodge(net.minecraft.world.entity.player.Player player){
        var m=com.atlanticpho.destiny2mod.client.GuardianActionClient.motion(player);
        if(m==null||!HunterActionRules.nativeDodge(m.definition().action()))return;
        long id=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(player);
        com.atlanticpho.destiny2mod.client.render.SolarDodgeProbe.sample(id);
        if(lastBody==id)return;
        lastBody=id;
        System.out.println("[DodgeBody] id="+id+" kind="+m.definition().action()+" clip="+m.definition().clip()+" ready="+(m.clip()!=null));
    }
    private static boolean baseline(int at){
        return TEAM&&at>=0&&at+1<rows.size()&&rows.get(at).inventoryHash()!=3066103997L&&rows.get(at)==rows.get(at+1);
    }
    private static String variant(int at){
        return TOUCH_VARIANTS.get((int)rows.subList(0,at).stream().filter(x->x.inventoryHash()==83039193L).count());
    }
    @SubscribeEvent public static void actor(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event){
        if(OUTPUT!=null&&Boolean.getBoolean("destiny2mod.iceStride")&&age>=31&&age<51
                &&event.getEntity().level().isClientSide&&event.getEntity()==Minecraft.getInstance().player
                &&index>=0&&index<rows.size()&&rows.get(index).inventoryHash()==2021620139L){
            // Move on the platform before the client samples the completed movement tick.
            var player=event.getEntity();
            double step=com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(8.5/20);
            boolean right=CHECK_MOTION?(player.tickCount%8<4):age<41;
            player.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(right?step:-step,-.01,0));
            System.out.println("[IceStride] age="+age+" dx="+(player.getX()-player.xo)+" ground="+player.onGround());
        }
        if(!BRANCHES||OUTPUT==null||!(event.getEntity() instanceof GuardianSkillProjectileEntity projectile)
                ||projectile.level().isClientSide||projectile.isRemoved()||!(projectile.getOwner() instanceof ServerPlayer player))return;
        if(projectile.tickCount==1&&projectile.inventoryHash()==2274196886L)
            System.out.println("[SolarBeams] radius="+projectile.payload().trackingRadius()+" turn="+projectile.payload().trackingTurn());
        if(projectile.tickCount==3&&projectile.inventoryHash()==3066103996L&&projectile.getDeltaMovement().y>0){
            if(Boolean.getBoolean("destiny2mod.solarBullet")){
                var bullet=new com.atlanticpho.destiny2mod.entity.DestinyBullet(player.level(),player,1,1,0,8);
                var heading=projectile.getDeltaMovement().normalize();
                bullet.setPos(projectile.getBoundingBox().getCenter().subtract(heading.scale(1.5)));
                bullet.setDeltaMovement(heading.scale(4));
                player.level().addFreshEntity(bullet);
                System.out.println("[SolarBullet] id="+bullet.getId()+" target="+projectile.getId());
                return;
            }
            System.out.println("[SolarProbe] airborne="+projectile.position()+" detonation="+projectile.shootGamble(player)+" duplicate="+projectile.shootGamble(player));
        }
    }
    private static volatile Throwable fail;
    private static volatile boolean ready;
    private static boolean sideHud;
    private static volatile String capture;
    private static int index=-1,age;
    private static boolean done;
    private static final Map<BlockPos,net.minecraft.world.level.block.state.BlockState> blocks=new HashMap<>();
    private static void learn(ServerPlayer p,GuardianSkillDefinitions.Entry e){
        if(IkoraLearning.learned(p,e.guardianClass(),e.element(),e.category(),e.inventoryHash()))return;
        PlayerWallet.setGlimmer(p,30000);
        var result=IkoraLearning.learn(p,IkoraLearning.id(e));
        if(!result.accepted())throw new IllegalStateException(e.name()+" "+result);
    }
    @SubscribeEvent public static void position(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!CHECK_MOTION||OUTPUT==null||!(event.getEntity() instanceof ServerPlayer p)
                ||index<0||index>=rows.size()||age<13||age>174)return;
        var cast=NativeBladeRootMotionServer.snapshot(p);
        System.out.println("[ActualBody] case="+index+" age="+age+" tick="+p.level().getGameTime()
                +" pos="+p.position()+" grounded="+p.onGround()+" root="+cast.get("actual_consumed_source_height")
                +" source="+cast.get("elapsed")+" active="+cast.get("active")+" blocked="+cast.get("collision"));
    }
    // Drive follow-ups on the authoritative attack phase clock. Capturing PNGs
    // can skip an entire input window if a client-side age is used instead.
    private static final boolean ATTACK_REVIEW=Boolean.getBoolean("destiny2mod.weaponSteps");
    private static boolean weapon(long hash){return ATTACK_REVIEW&&(hash==3769507633L||hash==2747500760L);}
    @SubscribeEvent public static void weaponStep(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!ATTACK_REVIEW||!CHECK_MOTION||OUTPUT==null||!(event.getEntity() instanceof ServerPlayer p)
                ||index<0||index>=rows.size()||age<46||age>150)return;
        long hash=rows.get(index).inventoryHash();
        if(!weapon(hash))return;
        int variant=sameSkillIndex();
        var packet=GuardianActionAuthority.tracking(p,hash==3769507633L?
            GuardianActionAuthority.Channel.CLASS:GuardianActionAuthority.Channel.HUNTER_THROW);
        if(packet==null)return;
        long elapsed=p.level().getGameTime()-packet.start();
        if(elapsed<0||elapsed>packet.duration())return;
        System.out.println("[WeaponQA] case="+index+" age="+age+" action="+packet.action()
                +" t="+elapsed+" z="+p.getZ()+" y="+p.getY()+" hp="+targets.stream().map(t->t.getHealth()).toList());
        if(hash!=3769507633L||elapsed!=7)return;
        if((variant==3||variant==4)&&(packet.action()==29||packet.action()==46))
            GuardianAbilities.request(p,packet.action()==46&&variant==4?4:5);
        if(variant==5&&packet.action()==192)GuardianAbilities.request(p,4);
    }
    private static boolean needsRunUp(long hash){
        return hash==4220332375L||hash==2708585277L||hash==852252788L;
    }
    private static ServerPlayer runner;
    private static int runningCase;
    private static long runningHash;
    private static int runningTicks;
    // The sprint gates sample consecutive server positions. Client render stalls
    // must neither skip a movement sample nor award charge while stationary.
    @SubscribeEvent public static void runUp(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre event){
        if(runner==null||event.getEntity()!=runner)return;
        if(index!=runningCase||runner.isRemoved()){runner=null;return;}
        var p=runner;
        p.setSprinting(true);
        if(++runningTicks<=(runningHash==2708585277L?34:15)){
            p.move(net.minecraft.world.entity.MoverType.SELF,new Vec3(0,0,.08));
            // The local camera does not drive this bot. Publish the run-up before
            // its vanilla 20-tick stationary position report can undo the sprint.
            if(runningTicks%12==0)p.connection.teleport(p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot());
            else p.connection.resetPosition();
        }else{
            runner=null;
            p.connection.teleport(p.getX(),p.getY(),p.getZ(),p.getYRot(),p.getXRot());
            System.out.println("[SprintQA] case="+runningCase+" age="+age+" tick="+p.level().getGameTime()+" start="+p.position());
            GuardianAbilities.request(p,2);
        }
    }
    private static void setup(ServerPlayer p){
        runner=null;
        var level=p.serverLevel();GuardianAbilities.cancel(p);
        if(MATRIX){
            skipped=false;
            p.setSprinting(false);
            if(index<rows.size()){
                var row=rows.get(index);
                System.out.println("[Matrix] "+index+" "+row.element()+" "+row.guardianClass()+" "+row.category()+" "+row.inventoryHash());
            }
        }
        if(previousSlot>=0){
            var operator=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p);
            operator.aim(false);p.getInventory().selected=previousSlot;
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(previousSlot));
            operator.draw(p::getMainHandItem);previousSlot=-1;
        }
        for(var mob:targets)mob.discard();targets.clear();
        // A terminated capture may have left targets saved in the isolated test world.
        if(index==0)for(var mob:level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,
                new net.minecraft.world.phys.AABB(10,275,-20,52,300,36),m->m.getTags().contains("solar_common_qa")))mob.discard();
        if(index==rows.size()){
            if(TEAM)SolarTeamProbe.finish(p);
            blocks.forEach((pos,state)->level.setBlock(pos,state,2));blocks.clear();return;
        }
        var e=rows.get(index);var kind=e.guardianClass();var solar=e.element();
        p.setGameMode(GameType.SURVIVAL);p.setHealth(p.getMaxHealth());p.getFoodData().setFoodLevel(20);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
        var loadout=GuardianLoadout.empty(kind,solar);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),loadout);
        var hash=e.inventoryHash();
        IkoraLearning.initialize(p);IkoraLearning.grantBranchDefaults(p,loadout);
        learn(p,e);
        boolean passive=Set.of("aspect","fragment").contains(e.category());
        if(hash==3066103997L&&Boolean.getBoolean("destiny2mod.solarExtended")
                ||e.category().equals("super")&&Boolean.getBoolean("destiny2mod.solarHeld")){
            for(int slot=0;slot<9;slot++){
                var item=p.getInventory().getItem(slot);
                if(!(item.getItem() instanceof com.atlanticpho.destiny2mod.api.item.IGun))continue;
                previousSlot=p.getInventory().selected;p.getInventory().selected=slot;
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(slot));
                com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).draw(p::getMainHandItem);
                System.out.println("[SolarProbe] equip slot="+slot+" item="+item);
                break;
            }
        }
        if(passive){
            boolean aspect=e.category().equals("aspect");
            var first=GuardianSkillDefinitions.entries().stream().filter(q->q.guardianClass()==kind&&q.element()==solar&&q.category().equals("aspect")
                &&q.inventoryHash()!=83039194L&&q.inventoryHash()!=3066103996L).findFirst().orElseThrow();
            if(!aspect)learn(p,first);
            if(hash==4180586737L)learn(p,GuardianSkillDefinitions.entry(kind,solar,1051276351L).orElseThrow());
            long extra=hash==83039195L&&Boolean.getBoolean("destiny2mod.solarExtended")?83039194L:0;
            if(extra!=0)learn(p,GuardianSkillDefinitions.entry(kind,solar,extra).orElseThrow());
            var l=new GuardianLoadout(kind,solar,List.of(aspect?hash:first.inventoryHash(),extra),
                aspect?List.of():hash==4180586737L?List.of(hash,1051276351L):List.of(hash));
            if(!GuardianSkillDefinitions.valid(l))throw new IllegalStateException("loadout "+l);
            p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),l);
            if(hash==2984351207L){
                var opts=NativeClassAnimations.options(kind,solar);
                for(int i=0;i<opts.size();i++)if(opts.get(i).entry()!=null&&opts.get(i).entry().inventoryHash()==2495523340L){
                    learn(p,GuardianSkillDefinitions.entries().stream().filter(entry->entry.inventoryHash()==2495523340L
                        &&entry.guardianClass()==kind&&entry.element()==solar).findFirst().orElseThrow());
                    NativeClassAnimations.select(p,i);
                }
            }
            if(hash==83039193L){
                var opts=NativeGrenadeAnimations.options(kind,solar);
                for(int i=0;i<opts.size();i++){
                    long option=opts.get(i).inventoryHash();
                    if(BRANCHES?NativeGrenadeGameplay.profile(option).behaviour().equals(variant(index)):option==1013086087L){
                        learn(p,opts.get(i));NativeGrenadeAnimations.select(p,i);
                        System.out.println("[SolarTouch] "+option+" "+NativeGrenadeGameplay.profile(option).behaviour());
                        break;
                    }
                }
            }
        }else{
        if(CONTINUITY&&solar==GuardianElement.ARC&&e.category().equals("super")
                &&(hash==3769507633L||hash==1081893460L||hash==119041298L||hash==119041299L)){
            if(kind==GuardianClass.TITAN)ArcSuperSelection.select(p,hash==119041298L?1:0);
            else NativeSuperAnimations.select(p,0);
        }else if(CONTINUITY&&solar==GuardianElement.ARC&&e.category().equals("melee")&&kind==GuardianClass.TITAN){
            ArcLoadout.select(p,false,hash==2708585277L?0:hash==2708585279L?1:2);
        }else if(CONTINUITY&&e.category().equals("class")&&kind==GuardianClass.HUNTER&&hash!=3636300852L){
            int variant=e.nameZh().equals("射手闪身")?0:1;
            if(NativeClassAnimations.available(p))NativeClassAnimations.select(p,variant);
            else ArcClassAbilities.choose(p,"class",variant);
        }else if(CONTINUITY&&e.category().equals("class")&&hash==489583098L){
            NativeClassAnimations.select(p,2);
        }else{
        List<Long> choices=lightning(hash)?List.of(1232050830L,1232050831L):switch(e.category()){
            case "super"->NativeSuperAnimations.options(kind,solar).stream().map(x->x.inventoryHash()).toList();
            case "class"->NativeClassAnimations.options(kind,solar).stream().map(x->x.entry()==null?
                (x.title().equals("射手闪身")?3636300854L:3636300855L):x.entry().inventoryHash()).toList();
            case "movement"->GuardianMobility.options(kind,solar).stream().map(x->x.inventoryHash()).toList();
            case "grenade"->NativeGrenadeAnimations.options(kind,solar).stream().map(x->x.inventoryHash()).toList();
            case "melee"->NativeMeleeAnimations.options(kind,solar).stream().map(x->x.inventoryHash()).toList();
            default->throw new IllegalStateException();
        };
        int choice=choices.indexOf(hash);if(choice<0)throw new IllegalStateException("missing choice "+hash);
        switch(e.category()){
            case "super"->NativeSuperAnimations.select(p,choice+NativeSuperAnimations.offset(kind,solar));
            case "class"->NativeClassAnimations.select(p,choice);
            case "movement"->GuardianMobility.select(p,choice);
            case "grenade"->NativeGrenadeAnimations.select(p,choice);
            case "melee"->{if(lightning(hash))ArcClassAbilities.choose(p,"melee",choice);else NativeMeleeAnimations.select(p,choice);}
        }
        }
        }
        p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),hash==3636300855L?600:0);
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
        p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
        if(index==0){
            for(int x=23;x<=37;x++)for(int z=-6;z<=21;z++){
                var pos=new BlockPos(x,281,z);blocks.put(pos,level.getBlockState(pos));
                level.setBlock(pos,Blocks.SMOOTH_STONE.defaultBlockState(),2);
            }
            level.setDayTime(6000);
        }
        if(ATTACK_REVIEW){
            for(int y=282;y<286;y++){
                var wall=new BlockPos(30,y,3);
                blocks.putIfAbsent(wall,level.getBlockState(wall));
                level.setBlock(wall,weapon(hash)&&sameSkillIndex()==7?Blocks.SMOOTH_STONE.defaultBlockState():blocks.get(wall),2);
            }
        }
        p.teleportTo(level,30.5,282,.5,Boolean.getBoolean("destiny2mod.solarExpire")&&passive?-14:0,hash==1841016428L?89:hash==2581086849L?20:hash==83039193L?10:3);
        // Steering starts above the training targets. A level flight exits
        // the platform without hitting them. Aim across it and then repeat
        // toward the first target to cover terrain and entity contact.
        if(MATRIX&&hash==119041298L)p.teleportTo(level,30.5,282,.5,0,repeated()?34:19);
        if(BRANCHES&&hash==83039193L&&variant(index).equals("healing")){
            p.teleportTo(level,30.5,282,.5,0,89);p.setHealth(8);
        }
        p.setDeltaMovement(Vec3.ZERO);p.setOnGround(true);
        if(!e.category().equals("movement")){
            for(int i=0;i<(hash==3066103997L?3:2);i++){
                var mob=EntityType.IRON_GOLEM.create(level);mob.setNoAi(true);
                if(weapon(hash)&&sameSkillIndex()>0)
                    mob.setPos(30.5+i*3,282,(sameSkillIndex()==8?2.5:14)+i);
                else if(CONTINUITY&&hash==1139822080L&&sameSkillIndex()!=0&&sameSkillIndex()!=2)
                    mob.setPos(30.5,282,2.5+i*1.9);
                else if(MATRIX&&hash==2708585277L)mob.setPos(30.5+i*2.6,282,5.8+i);
                else if(CONTINUITY&&lightning(hash))mob.setPos(30.5+i*2.6,282,3.3+i);
                else mob.setPos(30.5+i*3,282,(hash==852252788L||hash==2984351206L||hash==2747500760L?3.6:7)+i);
                mob.addTag("solar_common_qa");level.addFreshEntity(mob);targets.add(mob);
            }
        }
        if(TEAM&&hash==3066103997L){
            int d=dodgeCase(index);
            if(Boolean.getBoolean("destiny2mod.solarRecheck"))d=RECHECK[d];
            learn(p,GuardianSkillDefinitions.entry(kind,solar,d<8?3636300855L:3636300854L).orElseThrow());
            NativeClassAnimations.select(p,d<8?1:0);
            SolarPassiveProbe.dodgeCase=d;
        }
        if(CHECK_MOTION)StasisProbe.variant=0;
        if(solar==GuardianElement.STASIS){
            p.setInvulnerable(true);
            if(e.category().equals("grenade")||hash==4184589900L)p.teleportTo(level,30.5,282,.5,0,10);
            StasisProbe.variant=Boolean.getBoolean("destiny2mod.iceBranches")
                ?(int)rows.subList(0,index).stream().filter(prev->prev.inventoryHash()==hash).count():0;
            if(hash==1399217L&&StasisProbe.variant==1&&Boolean.getBoolean("destiny2mod.iceCrystalTest"))p.teleportTo(level,30.5,282,.5,35,10);
            if(hash==4184589900L||hash==3866705246L)System.out.println("[IceBranch] "+hash+" v="+StasisProbe.variant);
            if(hash==2028772231L)targets.getFirst().setPos(p.position().add(0,0,2));
            if(hash==668903197L||hash==2934767477L){
                var opts=NativeClassAnimations.options(kind,solar);
                for(int i=0;i<opts.size();i++)if(opts.get(i).entry()!=null){
                    learn(p,GuardianSkillDefinitions.entry(kind,solar,opts.get(i).entry().inventoryHash()).orElseThrow());
                    NativeClassAnimations.select(p,i);
                    break;
                }
            }
            if(hash==4184589900L||hash==2642597904L){
                var opts=NativeGrenadeAnimations.options(kind,solar);
                for(int i=0;i<opts.size();i++)if(opts.get(i).inventoryHash()==(hash==4184589900L?StasisProbe.variant>=4?1399218L:1399216L+(StasisProbe.variant+1)%4:1399217L)){learn(p,opts.get(i));NativeGrenadeAnimations.select(p,i);}
            }
        }
        if(TEAM)SolarTeamProbe.prepare(p,e,SolarCommonClientSmoke::learn,targets,baseline(index));
        GuardianMovementEvents.sync(p,"");GuardianSkillSelection.sync(p);GuardianAbilities.sync(p);
        if(MATRIX&&needsRunUp(hash)){
            runner=p;runningTicks=0;runningCase=index;runningHash=hash;
        }
        System.out.println("[SolarQA] setup "+index+" "+e.name()+" "+hash);
    }
    private static void action(ServerPlayer p,int tick){
        var e=rows.get(index);var hash=e.inventoryHash();
        boolean passive=Set.of("aspect","fragment").contains(e.category());
        if(MATRIX){
            // Three consecutive entries exercise a tap, a sustained press and cancellation.
            if(hash==StasisActions.SHIVER&&Boolean.getBoolean("destiny2mod.strikeInputs")&&repeated()){
                boolean cancel=index>1&&rows.get(index-2).inventoryHash()==hash;
                if(tick==16)GuardianAbilities.request(p,StasisActions.STRIKE_HOLD);
                if(tick==36)GuardianAbilities.request(p,cancel?StasisActions.STRIKE_CANCEL:StasisActions.STRIKE_RELEASE);
                if(tick==16||tick==36)System.out.println("[StrikeGesture] "+index+" "+tick+" server="+p.level().getGameTime()+" pos="+p.position());
                if(tick==16)return;
            }
            if(hash==TrappersAmbush.INVENTORY){
                if(tick==16){
                    p.teleportTo(p.serverLevel(),30.5,286,.5,0,4);p.setOnGround(false);
                    GuardianAbilities.request(p,TrappersAmbush.REQUEST);
                }
                return;
            }
            if(hash==2708585276L&&tick==16){
                p.teleportTo(p.serverLevel(),30.5,286,.5,0,47);p.setOnGround(false);
            }
            if(hash==2708585279L&&tick==36)GuardianAbilities.request(p,8);
            if(needsRunUp(hash)&&tick==16)return;
        }
        if(e.element()==GuardianElement.STASIS){
            if(!e.category().equals("movement"))StasisProbe.test(p,e,tick,targets);
            if(hash==2021620139L&&tick==160&&Boolean.getBoolean("destiny2mod.iceBodyReview"))NativeRoamingSupers.cancel(p);
            if(passive)return;
        }
        if(TEAM)SolarTeamProbe.exercise(p,hash,tick,targets);
        if(passive&&(!TEAM||!SolarTeamProbe.handles(hash))&&!(hash==2984351206L&&TEAM&&tick==20))SolarPassiveProbe.input(p,hash,tick,targets);
        if(!MATRIX&&hash==852252788L&&tick<16){p.setSprinting(true);p.setPos(p.position().add(0,0,.04));}
        if(tick==114&&Boolean.getBoolean("destiny2mod.solarStop")&&(hash==2274196886L||hash==2747500761L))NativeRoamingSupers.cancel(p);
        if(tick==16&&!passive){
            if(hash==1841016428L||hash==2979486803L)p.setHealth(8);
            if(hash==2979486801L||e.category().equals("movement")){
                p.teleportTo(p.serverLevel(),30.5,286,.5,0,4);p.setOnGround(false);
            }
            if(Boolean.getBoolean("destiny2mod.iceAirCasts")&&(hash==2021620139L||hash==3683904166L)
                    &&StasisProbe.variant>0){
                // Test an unsupported cast and a cast about to land using the normal slot.
                p.teleportTo(p.serverLevel(),30.5,StasisProbe.variant==1?286:282.04,.5,0,4);
                p.setDeltaMovement(Vec3.ZERO);
                p.setOnGround(false);
            }
            if(CONTINUITY&&hash==1139822080L&&sameSkillIndex()>=2){
                // Cast while unsupported. Include a landing between acceptance
                // and release and keep the actual player camera for both.
                p.teleportTo(p.serverLevel(),30.5,sameSkillIndex()==3?282.12:sameSkillIndex()==5?283.10:284.6,.5,0,3);
                p.setDeltaMovement(Vec3.ZERO);
                p.setOnGround(false);
            }
            if(hash==852252788L)p.setSprinting(true);
            if(e.category().equals("movement"))GuardianMobility.request(p);
            else GuardianAbilities.request(p,switch(e.category()){case "super"->3;case "melee"->2;case "grenade"->1;default->0;});
            if(CONTINUITY&&hash==1139822080L||Boolean.getBoolean("destiny2mod.iceAirCasts")&&(hash==2021620139L||hash==3683904166L)){
                var packet=GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.HUNTER_THROW);
                System.out.println("[IceCast] inventory="+hash+" variant="+StasisProbe.variant+" action="+(packet==null?-1:packet.action())
                        +" identity="+(packet==null?0:packet.instance())+" y="+p.getY()+" grounded="+p.onGround()+" motion="+p.getKnownMovement());
            }
        }
        if(weapon(hash)&&sameSkillIndex()>0){
            if(tick==54){
                int variant=sameSkillIndex();
                boolean staff=hash==3769507633L;
                if(staff?(variant==5||variant==6):(variant==3||variant==4)){
                    p.teleportTo(p.serverLevel(),30.5,staff?291:286,.5,0,3);
                    p.setOnGround(false);
                }
                GuardianAbilities.request(p,staff?(variant==2?4:5):(variant==2||variant==4?6:5));
            }
        }else if(e.category().equals("super")&&(!TEAM||hash!=375052468L)){
            if(tick==54)GuardianAbilities.request(p,hash==2274196884L?1:5);
            boolean airTest=hash==2021620139L&&Boolean.getBoolean("destiny2mod.iceSide")&&(tick==106||tick==132);
            if(airTest){
                p.teleportTo(p.serverLevel(),30.5,286,.5,0,4);
                p.setOnGround(false);
            }
            if((tick==82||tick==106||tick==132)&&hash!=2274196884L)GuardianAbilities.request(p,airTest&&tick==132?6:5);
            if(tick==74)GuardianAbilities.request(p,hash==2274196884L?2:6);
        }
        if(tick==20||tick==36||tick==58||tick==88||tick==114||tick==142){
            var casts=p.getData(ModAttachmentTypes.ABILITY_CAST.get());
            var flights=p.level().getEntitiesOfClass(GuardianSkillProjectileEntity.class,p.getBoundingBox().inflate(48));
            if(CONTINUITY)System.out.println("[HitQA] case="+index+" age="+tick+" hp="+targets.stream().map(v->v.getHealth()).toList());
            System.out.println("[SolarQA] "+hash+" tick="+tick+" cast="+casts+" super="+p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())
                +" hp="+p.getHealth()+" roaming="+NativeRoamingSupers.trackingState(p)+" grenade="+p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())+" melee="+p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())
                +" class="+p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())+" pos="+p.position()+" targets="+targets.stream().map(m->m.getHealth()).toList()
                +" flights="+flights.stream().map(f->f.inventoryHash()).toList());
        }
    }
    private static void step(Minecraft mc,int tick){
        var id=mc.player.getUUID();var server=mc.getSingleplayerServer();ready=false;
        server.execute(()->{
            try{var p=server.getPlayerList().getPlayer(id);if(tick<0)setup(p);else action(p,tick);}
            catch(Throwable t){
                if(MATRIX&&index<rows.size()&&tick<0&&t instanceof IllegalStateException){
                    skipped=true;System.out.println("[MatrixRejected] "+index+" "+t);
                }else fail=t;
            }finally{ready=true;}
        });
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(PEER){
            var view=Minecraft.getInstance();
            view.options.pauseOnLostFocus=false;
            if(view.screen instanceof GuardianClassScreen||view.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)view.setScreen(null);
            if(!connecting&&view.screen instanceof net.minecraft.client.gui.screens.TitleScreen&&view.getOverlay()==null){
                connecting=true;
                String address="127.0.0.1:25579";
                net.minecraft.client.gui.screens.ConnectScreen.startConnecting(view.screen,view,
                    net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(address),
                    new net.minecraft.client.multiplayer.ServerData("Solar QA",address,net.minecraft.client.multiplayer.ServerData.Type.OTHER),false,null);
            }
            if(view.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen){
                System.out.println("[PeerQA] disconnected "+connected);view.stop();
            }
            if(view.player!=null){
                connected=true;
                for(var actor:view.level.players())if(actor!=view.player){
                    recordDodge(actor);
                    if(WATCH!=null){
                        view.options.setCameraType(CameraType.FIRST_PERSON);
                        var delta=actor.getBoundingBox().getCenter().subtract(view.player.getEyePosition());
                        view.player.setYRot((float)Math.toDegrees(Math.atan2(-delta.x,delta.z)));
                        view.player.setXRot((float)-Math.toDegrees(Math.atan2(delta.y,delta.horizontalDistance())));
                    }
                }
                if(view.player.isDeadOrDying()){
                    if(++dead==44)view.player.respawn();
                }else dead=0;
            }else if(connected&&view.level==null)view.stop();
            return;
        }
        if(OUTPUT==null||done)return;
        var mc=Minecraft.getInstance();mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof GuardianClassScreen||mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)mc.setScreen(null);
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null||capture!=null)return;
        try{
            if(!mc.getSingleplayerServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).normalize().getFileName().toString().equals("ghost-preview"))throw new IllegalStateException("Wrong QA world");
            if(fail!=null)throw new IllegalStateException(fail);
            if(index<0){
                if(TEAM){
                    var server=mc.getSingleplayerServer();
                    if(!listening){
                        if(!server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).toAbsolutePath().normalize()
                                .startsWith(Path.of("E:/destiny2mod-workspace/validation/runs")))throw new IllegalStateException("test world required");
                        listening=true;
                        server.execute(()->{
                            try{
                                server.setUsesAuthentication(false);
                                server.setPvpAllowed(true);
                                server.getConnection().startTcpServerListener(java.net.InetAddress.getByName("127.0.0.1"),25579);
                                System.out.println("[TeamQA] loopback ready");
                            }catch(Throwable ex){fail=ex;}
                        });
                    }
                    if(server.getPlayerList().getPlayerByName("GuardianObserver")==null)return;
                }
                if(++age<45)return;
                var seen=new HashSet<Long>();
                GuardianSkillDefinitions.entries().stream().filter(e->e.element()==GuardianElement.SOLAR
                    &&!Set.of("aspect","fragment").contains(e.category())).sorted(Comparator.comparing(GuardianSkillDefinitions.Entry::category)
                    .thenComparingLong(GuardianSkillDefinitions.Entry::inventoryHash)).filter(e->seen.add(e.inventoryHash())).forEach(rows::add);
                if(rows.size()!=41)throw new IllegalStateException("count "+rows.size());
                String filter=System.getProperty("destiny2mod.solarCases","");
                if(Boolean.getBoolean("destiny2mod.solarPassives"))GuardianSkillDefinitions.entries().stream()
                    .filter(e->e.element()==GuardianElement.SOLAR&&Set.of("aspect","fragment").contains(e.category()))
                    .filter(e->seen.add(e.inventoryHash())).forEach(rows::add);
                if(CHECK_MOTION)GuardianSkillDefinitions.entries().stream()
                    .filter(e->e.inventoryHash()==1139822080L||e.inventoryHash()==4260353955L||e.inventoryHash()==3769507635L||e.inventoryHash()==3769507632L)
                    .filter(e->seen.add(e.inventoryHash())).forEach(rows::add);
                if(Boolean.getBoolean("destiny2mod.iceCases")){
                GuardianSkillDefinitions.entries().stream().filter(e->e.element()==GuardianElement.STASIS
                    &&!Set.of("class","movement").contains(e.category())).filter(e->seen.add(e.inventoryHash())).forEach(rows::add);
            }
            if(CONTINUITY){
                    GuardianSkillDefinitions.entries().stream()
                        .filter(e->lightning(e.inventoryHash())||Set.of("super","melee","grenade","movement","class").contains(e.category()))
                        .filter(e->seen.add(e.inventoryHash())).forEach(rows::add);
                    if(MATRIX&&CONTINUITY)
                        com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer.armCameraProbe=sample->{
                            if(index>=0&&index<rows.size()&&lightning(rows.get(index).inventoryHash()))
                                System.out.println("[HandQA] case="+index+" age="+capturedAge+" action="+sample.action()
                                        +" clip="+sample.sourceClip()+" t="+sample.sourceTick()+" left="+sample.left()
                                        +" geometry="+sample.geometry()+" texture="+sample.actualDrawTexture());
                        };
                    com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.rasterProbe=(inv,seq,mat)->{
                        if(index>=0&&index<rows.size()&&inv==rows.get(index).inventoryHash())rasters.add(Integer.toHexString(seq)+"/"+mat);
                    };
                }
                if(MATRIX){
                    rows.clear();
                    var all=GuardianSkillDefinitions.entries();
                    for(String token:System.getProperty("destiny2mod.matrixRows").split(",")){
                        String[] keys=token.split("/");
                        long key=Long.parseLong(keys[2]);
                        rows.add(all.stream().filter(row->row.inventoryHash()==key
                            &&row.guardianClass().name().equalsIgnoreCase(keys[1])
                            &&row.element().name().equalsIgnoreCase(keys[0])).findFirst().orElseThrow());
                    }
                }
                if(!filter.isEmpty())rows.removeIf(e->!Arrays.asList(filter.split(",")).contains(""+e.inventoryHash()));
                if(!MATRIX&&CHECK_MOTION&&Boolean.getBoolean("destiny2mod.repeatMotionCasts"))
                    for(int i=rows.size()-1;i>=0;i--){
                        var entry=rows.get(i);
                        if(CONTINUITY&&(lightning(entry.inventoryHash())||entry.inventoryHash()==1341767667L||entry.inventoryHash()==2625980631L)||entry.inventoryHash()==1139822080L||entry.inventoryHash()==2543177538L||entry.inventoryHash()==375052471L
                                ||entry.inventoryHash()==3769507632L||entry.inventoryHash()==4260353955L)
                            rows.add(i,entry);
                    }
                if(!MATRIX&&Boolean.getBoolean("destiny2mod.iceBranches"))for(int i=rows.size()-1;i>=0;i--){
                    var entry=rows.get(i);
                    int copies=Boolean.getBoolean("destiny2mod.iceAirCasts")
                            &&(entry.inventoryHash()==2021620139L||entry.inventoryHash()==3683904166L)?2:entry.inventoryHash()==2625980631L?1:entry.inventoryHash()==4184589900L?5:entry.inventoryHash()==1399218L?2:entry.inventoryHash()==2028772231L?1:entry.inventoryHash()==1399217L&&Boolean.getBoolean("destiny2mod.iceCrystalTest")?2:entry.inventoryHash()==3866705246L?1:0;
                    for(int n=0;n<copies;n++)rows.add(i,entry);
                }
                if(TEAM)for(int i=rows.size()-1;i>=0;i--){
                    var entry=rows.get(i);
                    if(entry.inventoryHash()==83039192L)rows.add(i,entry);
                    if(entry.inventoryHash()==3066103997L)for(int d=1;d<(Boolean.getBoolean("destiny2mod.solarRecheck")?RECHECK.length:17);d++)rows.add(i,entry);
                    if(Set.of(375052468L,375052469L,375052471L,2984351206L).contains(entry.inventoryHash()))rows.add(i,entry);
                }
                if(BRANCHES){
                    var touch=rows.stream().filter(t->t.inventoryHash()==83039193L).findFirst();
                    touch.ifPresent(row->{rows.remove(row);for(var name:TOUCH_VARIANTS)rows.add(row);});
                }
                com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.actionProbe=(sequence,target,elapsed)->{
                    if(sequence==0x80C31717)System.out.println("[IceStrikeAction] age="+age+" target="+target+" elapsed="+elapsed);
                };
                com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.mixProbe=(tag,host,leaf,elapsed,fade,volume)->{
                    if(tag==0x80D4ACE9)System.out.println("[IceStrikeMix] age="+age+" leaf="+leaf+" elapsed="+elapsed+" fade="+fade+" volume="+volume);
                    if(tag==0x80D4B49F||tag==0x80D4B4A2||tag==0x80D4B4A5||tag==0x80D4B20C||tag==0x80D4B1FB||tag==0x80D4B142||tag==0x80D4B16D||tag==0x80D4B478)System.out.println("[SolarMix] "+Integer.toHexString(tag)+" host="+host+" leaf="+leaf+" elapsed="+elapsed+" gain="+volume);
                };
                com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.particleWorkProbe=(inv,seq,work)->{
                    if(Boolean.getBoolean("destiny2mod.iceCases")||inv>=1399216&&inv<=1399219||inv==2984351206L||inv==3066103997L)
                        System.out.println("[NativeW4] "+inv+" "+Integer.toHexString(seq)+" "+work+" age="+age);
                };
                com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio.sourceEventProbe=cue->{
                    if(cue.phase().equals("stop")){
                        if(Boolean.getBoolean("destiny2mod.iceCases"))
                            System.out.println("[IceStop] inventory="+cue.inventory()+" sequence="+Integer.toHexString(cue.sequence())+" work="+cue.work()+" tick="+age);
                        return;
                    }
                    if(Boolean.getBoolean("destiny2mod.iceCases")||cue.inventory()==2021620139L||cue.inventory()==3683904166L||cue.inventory()>=1399216L&&cue.inventory()<=1399219L||cue.inventory()==2984351206L||cue.inventory()==3066103997L||cue.inventory()==3066103996L)
                        System.out.println("[HunterCue] inventory="+cue.inventory()+" sequence="+Integer.toHexString(cue.sequence())+" work="+cue.work()+" tick="+age);
                };
                var mixed=java.util.concurrent.ConcurrentHashMap.<Long>newKeySet();
                com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.sampleProbe=(seq,work,sound,channels,bytes)->{
                    if(!Boolean.getBoolean("destiny2mod.iceCases")&&!Boolean.getBoolean("destiny2mod.iceCrystalTest")&&sound!=0x80D4AC83&&sound!=0x80D4AC7A&&sound!=0x80D48779&&sound!=0x80D4802F&&sound!=0x80D652D8&&sound!=0x80A60F51&&sound!=0x80D4AF66&&sound!=0x80D4AD57&&sound!=0x80D4B301&&sound!=0x80D7A4AF&&sound!=0x80D4AC75&&sound!=0x80D4AC80&&sound!=0x80D4AC8F&&sound!=0x80D4AE1C&&sound!=0x80D4AF1B&&sound!=0x80D4B529&&sound!=0x80D4AE1F&&sound!=0x80D4B434&&sound!=0x80D652D1&&sound!=0x80D652CE&&sound!=0x80D4B86F&&sound!=0x80D4B86C&&sound!=0x80D4B49F&&sound!=0x80D4B4A2&&sound!=0x80D4B4A5&&sound!=0x80D4B20C&&sound!=0x80D4B1FB&&sound!=0x80D4B142&&sound!=0x80D4B16D&&sound!=0x80D4B478)return;
                    int caseIndex=index;
                    long key=(long)caseIndex<<48|(long)(work&0xffff)<<32|Integer.toUnsignedLong(sound);
                    if(sound==0x80D4B529&&Boolean.getBoolean("destiny2mod.solarAudioTail"))
                        key^=(long)age<<32;
                    if((ICE_VIEW||CHECK_MOTION)&&work==57&&sound==0x80D4AC89)key^=(long)age<<32;
                    if(mixed.contains(key))return;
                    for(int i=bytes.position();i<bytes.limit();i++)if(bytes.get(i)!=0){
                        if(mixed.add(key))System.out.println("[SolarPCM] sound="+Integer.toHexString(sound)+" case="+caseIndex+" channels="+channels+" bytes="+bytes.remaining()+" age="+age+" work="+work);
                        break;
                    }
                };
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);mc.player.getInventory().selected=8;
                if(SAMPLE&&observer==null)observe(Thread.currentThread());
                index=0;age=0;step(mc,-1);return;
            }
            if(SAMPLE)lastClientTick=System.nanoTime();
            if(!ready)return;
            if(index==rows.size()){
                stopObserving();
                if(CONTINUITY){
                    if(MATRIX&&CONTINUITY)com.atlanticpho.destiny2mod.client.render.armor.NativeGuardianFirstPersonRenderer.armCameraProbe=null;
                    com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.rasterProbe=null;
                    ENCODERS.shutdown();
                    if(!ENCODERS.isTerminated())return;
                }
                done=true;com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.mixProbe=null;
                com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.actionProbe=null;
                com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio.sourceEventProbe=null;
                com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.particleWorkProbe=null;
                com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.sampleProbe=null;System.out.println("[SolarQA] END "+index);mc.stop();return;}
            if(skipped){index++;age=0;step(mc,-1);return;}
            var e=rows.get(index);
            if(MATRIX&&age==0){
                mc.setCameraEntity(mc.player);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                mc.options.hideGui=false;capture=null;rasters.clear();
            }
            int end=e.category().equals("super")||e.inventoryHash()==2581086849L?148:e.category().equals("movement")?42:68;
            if((e.inventoryHash()==3066103997L||e.inventoryHash()==83039195L)&&Boolean.getBoolean("destiny2mod.solarExtended"))end=96;
            if(e.category().equals("super")&&Boolean.getBoolean("destiny2mod.solarHeld"))end=180;
            if(Boolean.getBoolean("destiny2mod.solarExpire")){
                if(e.inventoryHash()==1051276351L||e.inventoryHash()==362132289L)end=565;
                if(e.inventoryHash()==4180586737L)end=100;
                if(e.inventoryHash()==83039192L)end=Boolean.getBoolean("destiny2mod.solarControlled")?134:Boolean.getBoolean("destiny2mod.solarSide")?628:565;
            }
            boolean fieldReview=Boolean.getBoolean("destiny2mod.solarFieldReview");
            if(e.inventoryHash()==3066103996L&&Boolean.getBoolean("destiny2mod.solarBothThrows"))end=Boolean.getBoolean("destiny2mod.solarAudioTail")?340:121;
            if(BRANCHES&&(e.inventoryHash()==83039193L||e.inventoryHash()==2984351205L||e.inventoryHash()==362132295L))end=180;
            if(fieldReview&&e.category().equals("class"))end=136;
            if(TEAM){
                end=e.category().equals("super")?147:99;
                if(e.inventoryHash()==375052468L)end=410;
                if(e.inventoryHash()==4180586737L)end=170;
            }
            if(Boolean.getBoolean("destiny2mod.iceSide")&&e.inventoryHash()==1341767667L)end=96;
            if(!ICE_VIEW&&!CHECK_MOTION&&Boolean.getBoolean("destiny2mod.iceBodyReview")&&e.element()==GuardianElement.STASIS
                    &&(e.category().equals("super")||e.category().equals("melee")||e.inventoryHash()==2934767476L)){
                if(age==16||age==17||age==18||age==19||age==20||age==22||age==24||age==27||age==30||age==34||age==39||age==47){
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    capture=e.inventoryHash()+"-"+age;
                }
                if(age==50)mc.options.setCameraType(CameraType.FIRST_PERSON);
            }
            if(e.inventoryHash()==3683904166L&&Boolean.getBoolean("destiny2mod.iceBodyReview")&&age>=50&&age<=136){
                var pose=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(mc.player,0);
                for(String label:new String[]{"80a8ab55","80a8ab57"}){
                    if(pose!=null&&pose.clip()==com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.get("stasis/"+label)){
                        System.out.println("[IcePose] "+label+" age="+age+" time="+pose.time());
                        if(age%3==0)capture=e.inventoryHash()+"-"+age;
                    }
                }
            }
            if(e.inventoryHash()==2625980631L&&Boolean.getBoolean("destiny2mod.iceBodyReview")){
                if(age>=26&&age<=52&&age!=36||age==92||age==248)step(mc,age);
                if(Boolean.getBoolean("destiny2mod.iceVictims")&&(age>=77&&age<=100||age>=113&&age<=131||age>=140&&age<=205))
                    capture=(StasisProbe.variant>0?"v"+StasisProbe.variant+"-":"")+e.inventoryHash()+"-"+age;
                if(age>=26&&age<=56||age==110||age==172||age==222||age==251)capture=(StasisProbe.variant>0?"v1-":"")+e.inventoryHash()+"-"+age;
            }
            if(e.inventoryHash()==2021620139L&&Boolean.getBoolean("destiny2mod.iceBodyReview")&&age>=54){
                var body=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(mc.player,0);
                for(String label:new String[]{"80a8ab8c","80a8ab8d","80a8ab8e","80a8ab8f","80a8ab91"}){
                    if(body!=null&&body.clip()==com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips.get("stasis/"+label)){
                        System.out.println("[IcePose] "+label+" age="+age+" time="+body.time());
                        capture=e.inventoryHash()+"-"+age;
                    }
                }
            }
            if(Boolean.getBoolean("destiny2mod.iceCrystalTest")&&age==17){
                mc.options.setCameraType(CameraType.FIRST_PERSON);
            }
            if(e.inventoryHash()==3866705246L){
                if(age==16||age==27)mc.options.setCameraType(CameraType.FIRST_PERSON);
                if(age==21||age==32)mc.options.setCameraType(StasisProbe.variant==0?CameraType.THIRD_PERSON_BACK:CameraType.THIRD_PERSON_FRONT);
                if(age==40)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
            if(Boolean.getBoolean("destiny2mod.iceBodyReview")&&(e.inventoryHash()==668903196L||e.inventoryHash()==2483898429L)){
                if(age==15){
                    var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,mc.player.getX()+5,mc.player.getY()+.5,mc.player.getZ()+3);
                    camera.setYRot(90);camera.setXRot(12);camera.setOldPosAndRot();
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    mc.setCameraEntity(camera);
                }
                if(age==44){
                    mc.setCameraEntity(mc.player);
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                }
            }
            if(Boolean.getBoolean("destiny2mod.icePickupReview")){
                if(e.category().equals("super")&&e.element()==GuardianElement.STASIS&&age>=50){
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    if(age==76||age==85||age==90||age==110||age==123||age==137)capture=(e.inventoryHash()==2625980631L&&StasisProbe.variant>0?"v1-":"")+e.inventoryHash()+"-"+age;
                }
                if(e.inventoryHash()==2642597904L&&age==34)mc.options.setCameraType(CameraType.FIRST_PERSON);
                if(e.inventoryHash()==2031919264L&&age==15)mc.options.setCameraType(CameraType.FIRST_PERSON);
                if(e.inventoryHash()==3866705246L&&age==50)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                if(age>=16&&age<=39||age>=51&&age<=70||age>=365&&age<=390||age==170||age==310
                    ||age>=40&&age<=50&&(e.category().equals("grenade")||e.inventoryHash()==4184589900L||e.inventoryHash()==2642597904L))
                    capture=(StasisProbe.variant>0?"v"+StasisProbe.variant+"-":"")+e.inventoryHash()+"-"+age;
            }
            if(Boolean.getBoolean("destiny2mod.iceSide")){
                boolean lance=e.inventoryHash()==3866705246L;
                boolean throwLance=lance&&StasisProbe.variant==0;
                boolean blade=CONTINUITY&&repeated()&&(lightning(e.inventoryHash())&&sameSkillIndex()==1||e.inventoryHash()==1139822080L&&(sameSkillIndex()==1||sameSkillIndex()==5))
                        ||e.inventoryHash()==1341767667L&&(!CONTINUITY||repeated())
                        ||CHECK_MOTION&&e.inventoryHash()==2543177538L&&index>0&&rows.get(index-1).inventoryHash()==2543177538L;
                if(MATRIX&&CONTINUITY&&lightning(e.inventoryHash())&&sameSkillIndex()==2){
                    if(age==12)mc.options.setCameraType(CameraType.FIRST_PERSON);
                    if(age==49)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                }
                boolean aerial=MATRIX&&CONTINUITY&&e.inventoryHash()==3769507635L&&sameSkillIndex()==2;
                boolean reviewSide=aerial||MATRIX&&Boolean.getBoolean("destiny2mod.compareCasts")&&
                    (e.inventoryHash()==375052471L||e.inventoryHash()==3769507632L||e.inventoryHash()==4260353955L
                     ||e.inventoryHash()==3769507635L||e.inventoryHash()==2028772231L)&&(!repeated()
                        ||e.inventoryHash()==3769507635L&&sameSkillIndex()==3);
                // A detached camera stops LocalPlayer's normal movement packets. Keep the
                // real viewpoint for casts whose phase change depends on floor contact.
                boolean wave=e.inventoryHash()==668903197L||e.inventoryHash()==2934767477L;
                boolean howl=e.inventoryHash()==1563930741L;
                boolean staff=e.inventoryHash()==3683904166L;
                boolean sickles=e.inventoryHash()==2625980631L&&(!CONTINUITY||!repeated());
                if(staff&&age>=51&&age<=104){
                    capture=e.inventoryHash()+"-"+age;
                    if(age>=54&&age!=54&&age!=58&&age!=74&&age!=82&&age!=88)step(mc,age);
                }
                if(reviewSide&&age==15||sickles&&age==15||staff&&age==51||lance&&age==50||howl&&age==19||(blade||wave)&&age==15){
                    sideHud=mc.options.hideGui;
                    var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,mc.player.getX()+(reviewSide?8:sickles?9:staff?6:wave?10:throwLance?5:blade?4:5),mc.player.getY()+(aerial?10:reviewSide?1.9:sickles?2.7:staff?1.9:wave?3.25:blade?1.8:1),mc.player.getZ()+(aerial?5:reviewSide?3.2:sickles?5:staff?2:throwLance?12:blade?5:1.5));
                    camera.setYRot(90);
                    camera.yHeadRot=camera.yHeadRotO=camera.yBodyRot=camera.yBodyRotO=90;
                    camera.setXRot(aerial?51:wave?18:blade?24:12);camera.setOldPosAndRot();
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    mc.setCameraEntity(camera);
                    mc.options.hideGui=true;
                }
                if((reviewSide&&age>=15&&age<84)||(sickles&&age>=15&&age<55)||(blade&&age>=15&&age<43)||(wave&&age>=15&&age<62)){
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    if(sickles)capture=(StasisProbe.variant>0?"v1-":"")+e.inventoryHash()+"-"+age;
                    if(wave&&age>=40)capture=e.inventoryHash()+"-"+age;
                }
                if(reviewSide&&age==84||sickles&&age==55||staff&&age==105||lance&&age==73||howl&&age==50||blade&&age==43||wave&&age==62){
                    mc.options.hideGui=sideHud;
                    mc.setCameraEntity(mc.player);
                    mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                }
            }
            if(e.element()==GuardianElement.STASIS&&e.category().equals("grenade")&&Boolean.getBoolean("destiny2mod.iceFirst")&&age>=19&&age<=34)
                mc.options.setCameraType(CameraType.FIRST_PERSON);
            if(TEAM&&e.inventoryHash()==3066103997L){
                if(age==51&&Boolean.getBoolean("destiny2mod.solarFront"))mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                if(age==82)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                recordDodge(mc.player);
            }
            if(e.element()==GuardianElement.STASIS)end=e.category().equals("super")?148:e.category().equals("fragment")?62:119;
            if(Boolean.getBoolean("destiny2mod.iceBodyReview")&&e.inventoryHash()==2625980631L){
                boolean receiverReview=Boolean.getBoolean("destiny2mod.iceVictims")&&StasisProbe.variant>0;
                end=receiverReview?(CHECK_MOTION?1044:756):260;
                if(receiverReview&&age>=264&&age<end-12){
                    if((age-264)%12==0||CHECK_MOTION&&(age-264)%12==4)step(mc,age);
                    if((age-264)%12>=4)capture="v1-"+e.inventoryHash()+"-"+age;
                }
                if(!receiverReview&&age>=75&&age<158)capture=e.inventoryHash()+"-"+age;
                if(age>=218&&age<=255)capture=(StasisProbe.variant>0?"v1-":"")+e.inventoryHash()+"-"+age;
            }
            if(Boolean.getBoolean("destiny2mod.iceBodyReview")&&e.inventoryHash()==2021620139L){
                end=196;
                if(age==160)step(mc,age);
            }
            if((e.inventoryHash()==1399218L||e.inventoryHash()==4184589900L&&(StasisProbe.variant==1||StasisProbe.variant>=4))&&age>=25&&age<=57){
                if(age!=36&&age!=54)step(mc,age);
                capture=(StasisProbe.variant>0?"v"+StasisProbe.variant+"-":"")+e.inventoryHash()+"-"+age;
            }
            if(Boolean.getBoolean("destiny2mod.iceBodyReview")&&e.inventoryHash()==1399216L){
                end=168;
                if(age==125||age==146||age==157)capture=e.inventoryHash()+"-"+age;
            }
            if(Boolean.getBoolean("destiny2mod.iceCrystalTest")&&e.inventoryHash()==1399217L&&StasisProbe.variant==2)end=255;
            if(Boolean.getBoolean("destiny2mod.icePickupReview")&&e.inventoryHash()==2031919264L)end=395;
            if(Boolean.getBoolean("destiny2mod.iceStride")&&e.inventoryHash()==3683904166L){
                end=394;
                if(age>=140&&age%10==0)capture=e.inventoryHash()+"-"+age;
            }
            if(ICE_VIEW&&(e.inventoryHash()==2021620139L||e.inventoryHash()==3683904166L)){
                if(age==10)mc.options.setCameraType(StasisProbe.variant==2?CameraType.THIRD_PERSON_FRONT:CameraType.FIRST_PERSON);
                var state=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
                System.out.println("[IceView] age="+age+" camera="+mc.options.getCameraType()+" cast="+(state==null?0:state.castId()));
                if(age==14||age==end-6||age==115||age==155)capture=e.inventoryHash()+"-camera-"+age;
            }
            if(CHECK_MOTION&&age>=13&&age<174&&(MATRIX||e.category().equals("super")||e.category().equals("melee"))){
                var body=com.atlanticpho.destiny2mod.client.mobility.EmoteClient.presentation(mc.player,0);
                var motion=com.atlanticpho.destiny2mod.client.GuardianActionClient.motion(mc.player);
                var live=com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.state(mc.player);
                boolean first=mc.getCameraEntity()==mc.player&&mc.options.getCameraType().isFirstPerson();
                var base=body==null?com.atlanticpho.destiny2mod.client.animation.NativeGuardianGroundPose.presentation(mc.player,0):null;
                var root=com.atlanticpho.destiny2mod.client.NativeBladeRootMotionClient.snapshot(mc.player);
                System.out.println("[PoseReview] case="+index+" age="+age+" y="+mc.player.getY()+" ground="+mc.player.onGround()
                        +" action="+(motion==null?"none":motion.definition().clip())+" roaming="+(live==null?"none":live.action())
                        +" pose="+(first?"first":body!=null?"body":base!=null?"travel":motion!=null?"action":"none")
                        +" root="+root.get("active")+" t="+root.get("elapsed")+" view="+mc.options.getCameraType());
                if(age<=72||age%3==0)capture=(StasisProbe.variant>0?"v"+StasisProbe.variant+"-":"")+e.inventoryHash()+"-"+age;
            }
            if(CONTINUITY){
                if(MATRIX&&!e.category().equals("super")&&!e.category().equals("aspect")){
                    end=switch(e.category()){
                        case "class" -> 66;
                        case "movement" -> 45;
                        case "grenade" -> 63;
                        default -> 85;
                    };
                }
                capturedAge=age;
                if(age==13)rasters.clear();
                if(age>=13&&age<=72||weapon(e.inventoryHash())&&age>=73&&age<=112)capture=e.inventoryHash()+"-"+age;
                if(ATTACK_REVIEW&&e.inventoryHash()==1139822080L&&sameSkillIndex()==2&&age>=18&&age<=23){
                    var folder=Path.of(OUTPUT,"surge-layers-"+age);
                    com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=layer->
                        Set.of("01_world","03_mesh_translucent","04_particles","05_flares","05b_mc_hdr_glare","06b_screen_effects","06_final_composition").contains(layer)?folder:null;
                }
                if(age>=16&&age<=25&&e.inventoryHash()==2625980631L&&!repeated()&&Boolean.getBoolean("destiny2mod.traceSquall")){
                    var folder=Path.of(OUTPUT,"layers-"+age);
                    com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=layer->
                        Set.of("01_world","04_particles","05_flares","05b_mc_hdr_glare","06_final_composition").contains(layer)?folder:null;
                }
            }
            if(++age>=end){capture=null;age=0;index++;step(mc,-1);return;}
            if(e.inventoryHash()==2028772231L&&Boolean.getBoolean("destiny2mod.iceBranches")){
                if(age==14||age==18||age==22||age==26||age==30||age==34)step(mc,age);
                if(age>=16&&age<=36)System.out.println("[IceStrikeView] age="+age+" airborne="+!mc.player.onGround());
            }
            boolean stackInput=Boolean.getBoolean("destiny2mod.solarMaxStacks")&&(
                    (e.inventoryHash()==2984351204L||e.inventoryHash()==362132290L)&&age==24||
                    e.inventoryHash()==3066103999L&&(age>=26&&age<36||age==38));
            boolean iceVictimStep=e.inventoryHash()==2625980631L&&Boolean.getBoolean("destiny2mod.iceVictims")&&switch(age){
                case 76,78,94,113,140,143,150,158,166,172,183,188 -> true;
                default -> false;
            };
            if(iceVictimStep||TEAM&&(age==315||age==365||age==403||age==159||age==45||age==24&&e.inventoryHash()==2984351206L&&!baseline(index))||stackInput||age==16||age==20||age==36||e.inventoryHash()==3066103997L&&(age==30||age==42||(age==55||age==62)&&Boolean.getBoolean("destiny2mod.solarReacquire"))||e.inventoryHash()==3066103996L&&(age==42||age==46)||age==54||age==58||age==74||age==88||age==82||age==106||age==114||age==132||age==142||age==480||age==492||age==505||age==461||age==513||age==526||age==559||age==579||age==619||!MATRIX&&e.inventoryHash()==852252788L&&age<16)step(mc,age);
            if(e.inventoryHash()==83039192L&&(TEAM||Boolean.getBoolean("destiny2mod.solarControlled")))
                com.atlanticpho.destiny2mod.client.render.SolarMortarInputsProbe.sample(age,!TEAM||!baseline(index));
            if(e.inventoryHash()==83039192L&&Boolean.getBoolean("destiny2mod.solarSide")){
                if(age==50||age==187)mc.options.setCameraType(CameraType.FIRST_PERSON);
                if(age==70||age==221)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            }
            if(e.inventoryHash()==2984351205L&&Boolean.getBoolean("destiny2mod.sunspotLayers")){
                if(age==29||age==65||age==109||age==124||age==129||age==133||age==136){
                    var folder=Path.of(OUTPUT,"ground-"+age);
                    com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=layer->
                        layer.endsWith("_80C2F3D4")?folder:null;
                }
            }
            if(Boolean.getBoolean("destiny2mod.iceStride")&&e.inventoryHash()==2021620139L&&age>=31&&age<51)
                capture=e.inventoryHash()+"-"+age;
            if(!CONTINUITY&&Boolean.getBoolean("destiny2mod.iceBodyReview")&&e.inventoryHash()==2543177538L&&age==18
                    ||Boolean.getBoolean("destiny2mod.iceCrystalTest")&&StasisProbe.variant==0
                    &&(e.inventoryHash()==1399217L&&(age==27||age==28||age==59||age==60||age==61)||e.inventoryHash()==1399216L&&age==57)){
                var folder=Path.of(OUTPUT,e.inventoryHash()+"-layers-"+age);
                com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=layer->
                    layer.startsWith("impact_")||layer.equals("05b_mc_hdr_glare")||layer.equals("06_final_composition")||layer.equals("01_world")?folder:null;
            }
            if(fieldReview&&(age==57||age==109||age==199||age==236)){
                var folder=Path.of(OUTPUT,e.inventoryHash()+"-layers-"+age);
                com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=layer->
                    switch(layer){
                        case "01_world","03_mesh_translucent","03b_thermite_surface_projection",
                            "03c_field_display","04_particles","05_flares","05b_mc_hdr_glare","05c_field_display","06_final_composition" -> folder;
                        default -> null;
                    };
            }
            if(age==12||age==39||age==79||age==109||age==136||age==170)
                System.out.println("[SolarDown] "+e.inventoryHash()+" tick="+age+" item="+mc.player.getMainHandItem()+" down="+com.atlanticpho.destiny2mod.client.render.NativeSolarSuperSustain.suppressesEquipment(mc.player)+" hidden="+com.atlanticpho.destiny2mod.client.GuardianActionClient.hideHeld(mc.player)+" "+com.atlanticpho.destiny2mod.client.render.NativeSolarSuperSustain.diagnostic(mc.player));
            if(TEAM&&(age==315||age==365||age==403||age==45||age==159||e.inventoryHash()==2984351206L&&age>=16&&age<=44&&age%2==0)||(Boolean.getBoolean("destiny2mod.sunspotLayers")&&e.inventoryHash()==2984351205L&&(age==124||age==129||age==133))||(Boolean.getBoolean("destiny2mod.solarAudioTail")&&e.inventoryHash()==3066103996L&&(age==130||age==180||age==220||age==315))||((age==54||age==61||age==480||age==492||age==505||age==461||age==513||age==518||age==521||age==526||age==535||age==559||age==199||age==214||age==236||age==544||age==579||age==619)&&Boolean.getBoolean("destiny2mod.solarExpire"))||(age==12||age==170)&&Boolean.getBoolean("destiny2mod.solarHeld")||Boolean.getBoolean("destiny2mod.iceCrystalTest")&&(age==201||age==220||age==236||age==249||age>=30&&age<=36||age>=54&&age<=67||e.inventoryHash()==2021620139L&&(age>=74&&age<=85||age>=105&&age<=116))||(e.inventoryHash()==668903196L||e.inventoryHash()==2483898429L)&&age>=16&&age<=42||age==20||e.inventoryHash()==3866705246L&&age>=17&&age<=47||e.element()==GuardianElement.STASIS&&age>=21&&age<=28||e.inventoryHash()==2984351206L&&age>=16&&age<=25||age==29||age==39||age==57||e.inventoryHash()==3066103997L&&(age==63||age==70||age==73||age==25||age==35||age==49||age==55||age==60||age==68)||e.inventoryHash()==3066103996L&&(age>=43&&age<=50||age==52||age>=89&&age<=98||age==103)||age==65||age==79||age==91||age==109||age==136)capture=(e.element()==GuardianElement.STASIS&&StasisProbe.variant>0?"v"+StasisProbe.variant+"-":baseline(index)?"base-":TEAM&&e.inventoryHash()==3066103997L?"d"+dodgeCase(index)+"-":"")+e.inventoryHash()+"-"+(BRANCHES&&e.inventoryHash()==83039193L?variant(index)+"-":"")+age;
            if(Boolean.getBoolean("destiny2mod.iceAirCasts")&&(e.inventoryHash()==2021620139L||e.inventoryHash()==3683904166L)){
                if(age>=17&&age<=49){
                    capture=e.inventoryHash()+"-"+age;
                    var motion=com.atlanticpho.destiny2mod.client.GuardianActionClient.motion(mc.player);
                    if(motion!=null)System.out.println("[IceCastView] age="+age+" grounded="+mc.player.onGround()+" clip="+motion.definition().clip());
                }
                if(capture!=null&&StasisProbe.variant>0&&capture.startsWith(e.inventoryHash()+"-"))
                    capture="v"+StasisProbe.variant+"-"+capture;
            }
            if(CONTINUITY&&capture!=null)capture="case"+index+"-"+e.inventoryHash()+"-"+capturedAge;
            if(CHECK_MOTION&&Boolean.getBoolean("destiny2mod.repeatMotionCasts")&&capture!=null
                    &&index>0&&rows.get(index-1)==e&&capture.startsWith(e.inventoryHash()+"-"))
                capture="v1-"+capture;
        }catch(Throwable error){stopObserving();error.printStackTrace();done=true;mc.stop();}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post event){
        if(PEER&&WATCH!=null){
            var mc=Minecraft.getInstance();
            if(mc.level==null||mc.player==null)return;
            for(var actor:mc.level.players())if(actor!=mc.player){
                recordDodge(actor);
                long id=com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(actor);
                if(id<=0||lastPhoto==id||id!=lastBody||com.atlanticpho.destiny2mod.client.GuardianActionClient.actionTime(actor,0)<5)continue;
                try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
                    var file=Path.of(WATCH,id+".png");java.nio.file.Files.createDirectories(file.getParent());
                    image.writeToFile(file);lastPhoto=id;
                }catch(java.io.IOException exception){throw new IllegalStateException(exception);}
            }
            return;
        }
        if(OUTPUT==null||capture==null||done)return;
        if(Boolean.getBoolean("destiny2mod.solarFieldReview")||Boolean.getBoolean("destiny2mod.sunspotLayers")||Boolean.getBoolean("destiny2mod.iceCrystalTest")||Boolean.getBoolean("destiny2mod.iceBodyReview"))
            com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=null;
        if(CONTINUITY){
            var mc=Minecraft.getInstance();
            var path=Path.of(OUTPUT,capture+".png");
            var image=Screenshot.takeScreenshot(mc.getMainRenderTarget());
            var actual=com.atlanticpho.destiny2mod.client.GuardianActionClient.motionFrame(mc.player,0);
            if(MATRIX&&CONTINUITY&&rows.get(index).inventoryHash()==1139822080L&&capturedAge>=16&&capturedAge<40)
                for(var born:com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.nativeEvents(1139822080L))
                    System.out.println("[SurgeQA] "+capture+" id="+born.eventId()+" phase="+born.phase()
                            +" start="+born.serverStart()+" origin="+born.position()+" sweep="+born.direction());
            if(MATRIX&&rows.get(index).inventoryHash()==3769507635L&&capturedAge>=16&&capturedAge<=62)
                System.out.println("[EdgeQA] "+capture+" "+com.atlanticpho.destiny2mod.client.render.NativeStormsEdgeParticlePresentation.snapshot(mc.player));
            if(actual!=null)System.out.println("[RenderedMotion] "+capture+" clip="+actual.definition().clip()+" time="+actual.sample().time()+" weight="+actual.sample().weight());
            System.out.println("[FrameQA] "+capture+" tick="+mc.level.getGameTime()+" raster="+String.join(",",rasters));
            rasters.clear();capture=null;
            try{
                ENCODERS.execute(()->{
                    try(image){Files.createDirectories(path.getParent());image.writeToFile(path);}
                    catch(Throwable error){fail=error;}
                });
            }catch(java.util.concurrent.RejectedExecutionException full){
                image.close();
                throw new IllegalStateException("Capture not queued at "+path,full);
            }
            return;
        }
        try(var image=Screenshot.takeScreenshot(Minecraft.getInstance().getMainRenderTarget())){
            var file=Path.of(OUTPUT,capture+".png");
            java.nio.file.Files.createDirectories(file.getParent());
            image.writeToFile(file);capture=null;
        }catch(Throwable error){stopObserving();error.printStackTrace();done=true;Minecraft.getInstance().stop();}
    }
}
