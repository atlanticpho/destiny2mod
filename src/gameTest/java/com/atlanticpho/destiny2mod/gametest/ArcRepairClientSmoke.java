package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.gui.GuardianClassScreen;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import java.nio.file.*;
import net.minecraft.client.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;

/** Isolated dev save only. Real client inputs, no test-side visual effect. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class ArcRepairClientSmoke {
    private static final String OUTPUT=System.getProperty("destiny2mod.arcRepairOutput");
    private static final boolean FIELDS=Boolean.getBoolean("destiny2mod.arcFields");
    private static final GuardianClass[] CLASSES=FIELDS
        ?new GuardianClass[]{GuardianClass.TITAN,GuardianClass.TITAN,GuardianClass.WARLOCK,GuardianClass.TITAN,GuardianClass.TITAN,GuardianClass.WARLOCK,GuardianClass.WARLOCK,
            GuardianClass.TITAN,GuardianClass.TITAN,GuardianClass.TITAN,GuardianClass.TITAN}
        :new GuardianClass[]{GuardianClass.HUNTER,GuardianClass.WARLOCK,GuardianClass.TITAN};
    private static final ArcLoadout.Grenade[] ENHANCED={ArcLoadout.Grenade.STORM,ArcLoadout.Grenade.FLASHBANG,
        ArcLoadout.Grenade.PULSE,ArcLoadout.Grenade.LIGHTNING};
    private static int index,tick,phase,age;
    private static net.minecraft.world.phys.Vec3 firstPoint;
    private static double distance;
    private static int observedAge;
    private static volatile boolean ready;
    private static String capture;
    private static boolean done;
    private static volatile Throwable passiveError;
    private static double z;
    private static void step(){phase++;tick=0;}
    private static void check(boolean ok,String detail){if(!ok)throw new IllegalStateException(detail);}
    private static void setup(Minecraft mc){
        var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();var kind=CLASSES[index];
        ready=false;
        server.execute(()->{
            var p=server.getPlayerList().getPlayer(uuid);var level=p.serverLevel();
            GuardianAbilities.cancel(p);p.setGameMode(GameType.SURVIVAL);
            p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
            p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);
            p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,GuardianElement.ARC));
            NativeSuperAnimations.select(p,0);
            if(kind==GuardianClass.TITAN)ArcSuperSelection.select(p,0);
            p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
            p.setData(ModAttachmentTypes.MELEE_COOLDOWN.get(),0);
            p.getFoodData().setFoodLevel(20);
            level.setDayTime(6000);
            for(int x=24;x<=36;x++)for(int row=-5;row<=16;row++){
                var pos=new BlockPos(x,281,row);
                if(level.isEmptyBlock(pos))level.setBlock(pos,Blocks.SMOOTH_STONE.defaultBlockState(),2);
            }
            p.teleportTo(level,30.5,282,.5,0,6);
            if(FIELDS){
                p.setData(ModAttachmentTypes.ABILITY_COOLDOWN.get(),0);
                if(index<3){
                    NativeArcSuperTests.learn(p,"class",index==2?25156514L:489583096L+index);
                    GuardianSkillSelection.select(p,1,index==0?0:1);
                }else if(index<5){
                    NativeArcSuperTests.learn(p,"melee",2708585276L);
                    GuardianSkillSelection.select(p,3,ArcLoadout.Melee.BALLISTIC.ordinal());
                }else if(index>=7){
                    var selected=ENHANCED[index-7];
                    p.teleportTo(level,30.5,282,.5,0,20);
                    p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),new GuardianLoadout(kind,GuardianElement.ARC,
                            java.util.List.of(ArcPassives.TOUCH,0L),java.util.List.of(1727069374L)));
                    NativeArcSuperTests.learn(p,"grenade",NativeGrenadeAnimations.inventory(selected));
                    GuardianSkillSelection.select(p,4,selected.ordinal());
                    p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
                    var target=EntityType.IRON_GOLEM.create(level);
                    target.setNoAi(true);target.setPos(30.5,282,index==7?10:5.5);
                    target.addTag("arc_repair_qa");level.addFreshEntity(target);
                }
            }else if(kind==GuardianClass.WARLOCK){
                var golem=EntityType.IRON_GOLEM.create(level);
                golem.setNoAi(true);golem.setPos(30.5,282,9.5);golem.addTag("arc_repair_qa");
                level.addFreshEntity(golem);
            }
            GuardianMovementEvents.sync(p,"");GuardianSkillSelection.sync(p);GuardianAbilities.sync(p);ready=true;
        });
    }
    private static volatile boolean fieldConfirmed;
    private static int landingTick;
    private static int selectedSequence,starts,entries,selectedPlay;
    private static float elapsed;
    private static final java.util.concurrent.atomic.AtomicInteger nonzero=new java.util.concurrent.atomic.AtomicInteger();
    private static void stormAudio(Minecraft mc,int action){
        int expected=index==5?0x80C36154:0x80C36177;
        switch(phase){
            case 1->{
                if(!ready||tick<32||!mc.player.onGround())return;
                starts=selectedSequence=entries=selectedPlay=0;elapsed=-1;nonzero.set(0);
                com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.actionProbe=(seq,target,age)->{
                    if(seq!=expected)return;
                    entries++;
                    if(target.equals("1806F0BC")){selectedPlay++;elapsed=age;}
                    System.out.printf(java.util.Locale.ROOT,"[ArcRepair] entry %08X target=%s elapsed=%.4f%n",seq,target,age);
                };
                com.atlanticpho.destiny2mod.client.render.NativeArcSuperAudio.sourceEventProbe=e->{
                    if(e.inventory()==1081893460L&&e.phase().equals("start")){starts++;selectedSequence=e.sequence();}
                };
                com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.sampleProbe=(seq,work,sound,channels,bytes)->{
                    if(seq!=expected)return;
                    int n=0;while(bytes.hasRemaining())if(bytes.get()!=0)n++;
                    nonzero.addAndGet(n);
                };
                if(index==6)mc.options.keyJump.setDown(true);
                step();
            }
            case 2->{
                if(index==6&&(mc.player.onGround()||mc.player.getY()<282.65))return;
                mc.options.keyJump.setDown(false);
                NetworkHandler.sendToServer(new AbilityRequestPacket(3));step();
            }
            case 3->{
                if(tick<14||action!=31&&action!=32)return;
                capture=index==5?"storm-ground":"storm-air";step();
            }
            case 4->{
                if(tick<32)return;
                System.out.printf("[ArcRepair] Storm start=%08X count=%d PCM nonzero=%d%n",selectedSequence,starts,nonzero.get());
                com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.sampleProbe=null;
                com.atlanticpho.destiny2mod.client.render.NativeArcSuperAudio.sourceEventProbe=null;
                com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.actionProbe=null;
                check(selectedPlay==1&&entries==4&&(index==5?elapsed>=.3499f&&elapsed<.65f:elapsed==0),"Stormtrance delayed action "+entries+" at "+elapsed);
                check(selectedSequence==expected&&starts==1&&nonzero.get()>0,"Stormtrance entry "+index);
                step();
            }
        }
    }
    private static void enhanced(Minecraft mc){
        var kind=ENHANCED[index-7];
        if(phase==1){
            if(!ready||tick<32||!mc.player.onGround())return;
            firstPoint=null;distance=0;observedAge=-1;
            if(index==7)com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.movingFieldProbe=(seq,point)->{
                if(seq!=0x80C36C9E)return;
                if(firstPoint==null)firstPoint=point;
                distance=Math.max(distance,firstPoint.distanceTo(point));
            };
            NetworkHandler.sendToServer(new AbilityRequestPacket(1));step();return;
        }
        var list=mc.level.getEntitiesOfClass(PulseGrenadeEntity.class,mc.player.getBoundingBox().inflate(28),
            e->e.ownerId()==mc.player.getId()&&e.inventoryHash()==NativeGrenadeAnimations.inventory(kind)&&e.detonated());
        if(!list.isEmpty()){
            observedAge=Math.max(observedAge,(int)list.getFirst().pulseAge(0));
            if(phase==2&&observedAge>=(index==7?14:3)){capture="enhanced-"+kind.name();step();}
            else if(phase==3&&index!=8&&observedAge>=(index==7?34:110)){capture="late-"+kind.name();step();}
            return;
        }
        if(phase==2)return;
        System.out.println("[ArcRepair] enhanced "+kind+" lastAge="+observedAge+" main travel="+distance);
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.movingFieldProbe=null;
        if(index==7)check(distance>.4&&observedAge>80,"storm tracking and duration");
        if(index>=9)check(observedAge>125,"magnitude duration");
        phase=5;tick=0;
    }
    private static void fields(Minecraft mc,int action){
        if(index>=7){enhanced(mc);return;}
        if(index>=5){stormAudio(mc,action);return;}
        switch(phase){
            case 1->{
                if(!ready||tick<32||!mc.player.onGround())return;
                if(index<3){
                    KeyMapping.click(AbilityClient.KEY.getKey());
                }else if(index==3)mc.options.keyJump.setDown(true);
                else{
                    mc.options.keyUp.setDown(true);
                    mc.options.keySprint.setDown(true);
                }
                step();
            }
            case 2->{
                if(index<3){
                    if(tick<33)return;
                    var server=mc.getSingleplayerServer();var id=mc.player.getUUID();ready=false;
                    int scenario=index;
                    server.execute(()->{
                        var p=server.getPlayerList().getPlayer(id);
                        var gun=p.getMainHandItem();
                        System.out.println("[ArcRepair] field="+scenario+" held="+gun.getItem()
                            +" reload="+SharedPerkEffects.stat(gun,"4188031367")+" stability="+SharedPerkEffects.stat(gun,"155624089")
                            +" range="+SharedPerkEffects.stat(gun,"1240592695"));
                        fieldConfirmed=scenario==2?p.getPersistentData().getLong("d2_empowered_until")>p.level().getGameTime()
                            :!p.level().getEntitiesOfClass(BarricadeEntity.class,p.getBoundingBox().inflate(5),
                                b->id.equals(b.owner)&&b.rally()==(scenario==1)).isEmpty()
                                &&BarricadeEntity.rallyCover(p)==(scenario==1);
                        ready=true;
                    });
                }else{
                    if(index==3?mc.player.onGround():!mc.player.isSprinting()||tick<6||!mc.player.onGround())return;
                    mc.options.keyJump.setDown(false);
                    System.out.println("[ArcRepair] slam request grounded="+mc.player.onGround()+" sprint="+mc.player.isSprinting());
                    KeyMapping.click(AbilityClient.MELEE.getKey());
                    landingTick=0;
                }
                step();
            }
            case 3->{
                if(index<3){
                    if(!ready)return;
                    check(fieldConfirmed,"field state "+index);
                    capture=switch(index){case 0->"tower";case 1->"rally";default->"empowering";};
                }else{
                    if(action!=20||mc.player.onGround())return;
                    mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);
                    capture=index==3?"air-slam":"sprint-slam";
                }
                step();
            }
            case 4->{
                if(index==2){
                    if(tick<25)return;
                    capture="empowering-steady";
                }
                if(index>=3){
                    if(landingTick==0){
                        if(action!=21||!mc.player.onGround())return;
                        landingTick=tick;
                    }
                    int elapsed=tick-landingTick;
                    String name=index==3?"air-impact":"sprint-impact";
                    if(elapsed==0)capture=name;
                    if(elapsed==3||elapsed==7||elapsed==14)capture=name+"-"+elapsed;
                    if(elapsed<14)return;
                }
                step();
            }
        }
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(OUTPUT==null||done)return;
        var mc=Minecraft.getInstance();mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof GuardianClassScreen||mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)mc.setScreen(null);
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null||capture!=null)return;
        try{
            check(mc.getSingleplayerServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).normalize().getFileName().toString().equals("ghost-preview"),"unexpected save");
            int action=GuardianActionClient.actionKind(mc.player);
            check(++age<2600&&++tick<260,"timeout phase="+phase+" action="+action);
            if(FIELDS&&phase>=1&&phase<=4){
                fields(mc,action);
                if(Boolean.getBoolean("destiny2mod.arcLayers")){
                    var label=capture;
                    com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=name->
                        label!=null&&(label.equals("empowering-steady")||label.equals("air-impact")||label.equals("sprint-impact-3"))
                        &&java.util.Set.of("03_mesh_translucent","03b_thermite_surface_projection","04_particles","05_flares","05b_mc_hdr_glare","06_final_composition").contains(name)
                            ?Path.of(OUTPUT,label):null;
                }
                return;
            }
            switch(phase){
                case 0->{if(tick<10)return;mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);setup(mc);step();}
                case 1->{if(!ready||tick<32||!mc.player.onGround())return;
                    NetworkHandler.sendToServer(new AbilityRequestPacket(3));step();}
                case 2->{
                    if(index==0&&action==28){mc.options.keyUse.setDown(true);step();}
                    if(index==1&&action==32){z=mc.player.getZ();mc.options.keySprint.setDown(true);step();}
                    if(index==2&&action==13){mc.options.keyAttack.setDown(true);step();}
                }
                case 3->{
                    if(index==0&&action==GuardianActionPacket.ARC_STAFF_GUARD&&tick>8){capture="staff-guard";step();}
                    if(index==1){
                        mc.options.keySprint.setDown(false);
                        if(mc.player.getZ()-z>4){
                            System.out.println("[ArcRepair] blink displacement="+(mc.player.getZ()-z));
                            mc.options.keyAttack.setDown(true);step();
                        }
                    }
                    if(index==2&&action==11){capture="fists-shoulder";step();}
                }
                case 4->{
                    if(index==0){mc.options.keyUse.setDown(false);if(action!=28)return;}
                    if(index==1){if(action!=36||tick<15)return;capture="storm-channel";}
                    mc.options.keyAttack.setDown(false);step();
                }
                case 5->{
                    if(tick<18)return;
                    var server=mc.getSingleplayerServer();var uuid=mc.player.getUUID();ready=false;
                    server.execute(()->{
                        var p=server.getPlayerList().getPlayer(uuid);
                        if(FIELDS)for(var b:p.level().getEntitiesOfClass(BarricadeEntity.class,p.getBoundingBox().inflate(5),e->uuid.equals(e.owner)))b.discard();
                        for(var t:p.level().getEntitiesOfClass(net.minecraft.world.entity.animal.IronGolem.class,p.getBoundingBox().inflate(20),e->e.getTags().contains("arc_repair_qa"))){
                            System.out.println("[ArcRepair] target HP="+t.getHealth());t.discard();
                        }
                        GuardianAbilities.cancel(p);
                        if(FIELDS&&index==CLASSES.length-1&&Boolean.getBoolean("destiny2mod.arcPassiveChecks")){
                            var hand=p.getMainHandItem();var loadout=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
                            float hp=p.getHealth(),shield=p.getData(ModAttachmentTypes.PLAYER_SHIELD.get());
                            var difficulty=p.level().getDifficulty();boolean invulnerable=p.isInvulnerable();
                            try{
                                server.setDifficulty(net.minecraft.world.Difficulty.NORMAL,true);p.setInvulnerable(false);
                                p.setPos(30.5,282,.5);
                                new ArcPassiveChecks(p).run();
                            }catch(Throwable error){passiveError=error;}
                            finally{
                                p.setInvulnerable(invulnerable);server.setDifficulty(difficulty,true);
                                p.getInventory().setItem(p.getInventory().selected,hand);
                                p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),loadout.guardianClass());
                                p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),loadout);
                                p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),shield);
                                p.setHealth(hp);p.teleportTo(p.serverLevel(),30.5,282,.5,0,0);
                                GuardianSkillSelection.sync(p);
                            }
                        }
                        GuardianAbilities.sync(p);ready=true;
                    });
                    step();
                }
                case 6->{if(!ready||tick<10)return;if(passiveError!=null)throw new IllegalStateException("integrated server",passiveError);check(!SuperClient.active(mc.player),"stale active super");
                    if(++index<CLASSES.length){phase=0;tick=0;}
                    else{done=true;System.out.println("[ArcRepair] PASS");mc.stop();}
                }
            }
        }catch(Throwable e){done=true;System.out.println("[ArcRepair] FAIL "+index+" "+e);e.printStackTrace();mc.stop();}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){
        if(OUTPUT==null||capture==null||done)return;
        var mc=Minecraft.getInstance();
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            var out=Files.createDirectories(Path.of(OUTPUT));image.writeToFile(out.resolve(capture+".png"));
            if(Boolean.getBoolean("destiny2mod.arcLayers"))com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=null;
            System.out.println("[ArcRepair] frame "+capture);capture=null;
        }catch(Throwable error){error.printStackTrace();done=true;mc.stop();}
    }
}
