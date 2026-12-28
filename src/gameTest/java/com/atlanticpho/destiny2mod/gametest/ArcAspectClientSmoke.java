package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.*;
import com.atlanticpho.destiny2mod.client.gui.GuardianClassScreen;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.atlanticpho.destiny2mod.perk.SharedPerkEffects;
import java.nio.file.*;
import com.atlanticpho.destiny2mod.client.render.ArcAspectView;
import com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases;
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

/** Isolated dev save only. Server actions plus fixed-view recipient fixtures and real throws. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class ArcAspectClientSmoke {
    private static final String OUTPUT=System.getProperty("destiny2mod.arcAspectOutput");
    private static final String[] cases={"soul","sentry","trace","ascend","shield","tempest","surge","shock",
        "caster","recipient","observer","turned","falloff","outside","immune","actual"};
    private static final boolean SIDE=Boolean.getBoolean("destiny2mod.arcAspectSide");
    private static final boolean LANDINGS=Boolean.getBoolean("destiny2mod.arcAspectLandings");
    private static final boolean TERRAIN=Boolean.getBoolean("destiny2mod.arcSurgeTerrain");
    private static final int LIMIT=TERRAIN?7:SIDE?8:cases.length;
    private static final net.minecraft.world.level.block.Block[] grounds={Blocks.SMOOTH_STONE,Blocks.IRON_BLOCK,Blocks.DIRT,
            Blocks.SNOW_BLOCK,Blocks.PACKED_MUD,Blocks.OAK_PLANKS,Blocks.WATER,Blocks.POWDER_SNOW,Blocks.AIR,Blocks.SMOOTH_STONE,Blocks.SMOOTH_STONE};
    private static final java.util.Map<BlockPos,net.minecraft.world.level.block.state.BlockState> original=new java.util.HashMap<>();
    private static int terrain;
    private static void terrain(net.minecraft.server.level.ServerLevel level,boolean create){
        original.forEach((pos,state)->level.setBlock(pos,state,2));
        original.clear();
        if(!create)return;
        for(int x=24;x<=36;x++)for(int z=2;z<=14;z++){
            var pos=new BlockPos(x,281,z);
            original.put(pos,level.getBlockState(pos));
            var block=grounds[terrain];
            if(block==Blocks.WATER||block==Blocks.POWDER_SNOW||block==Blocks.AIR){
                var under=pos.below(block==Blocks.AIR?3:1);
                original.put(under,level.getBlockState(under));
                level.setBlock(under,Blocks.STONE.defaultBlockState(),2);
            }
            if(block==Blocks.WATER&&(x==24||x==36||z==2||z==14))block=Blocks.STONE;
            level.setBlock(pos,block.defaultBlockState(),2);
            if(terrain<8&&terrain!=5){
                if(x==30&&z==11||(x==26||x==34)&&(z==3||z==9)){
                    var pad=pos.above(2);
                    original.put(pad,level.getBlockState(pad));
                    level.setBlock(pad,terrain==6?Blocks.MANGROVE_ROOTS.defaultBlockState()
                            .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED,true)
                            :block.defaultBlockState(),2);
                }
            }
        }
        cases[6]="surge-"+terrain;
    }
    private static final java.util.List<BlockPos> pads=new java.util.ArrayList<>();
    private static void landingPads(net.minecraft.server.level.ServerLevel level,boolean create){
        for(var pos:pads)if(level.getBlockState(pos).is(Blocks.SMOOTH_STONE))level.removeBlock(pos,false);
        pads.clear();
        if(create)for(int x=16;x<=44;x++)for(int z=11;z<=22;z++){
            var pos=new BlockPos(x,281,z);
            if(level.isEmptyBlock(pos)&&level.setBlock(pos,Blocks.SMOOTH_STONE.defaultBlockState(),2))pads.add(pos);
        }
    }
    private static void landingView(Minecraft mc){
        var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,30.5,286,4);
        camera.setPos(30.5,286-camera.getEyeHeight(),4);
        camera.setYRot(0);camera.setYHeadRot(0);camera.yHeadRotO=0;
        camera.setXRot(12);camera.setOldPosAndRot();mc.setCameraEntity(camera);
    }
    private static int index=TERRAIN?6:0,tick,phase,age;
    private static void sideView(Minecraft mc){
        // A stationary, client-only observer keeps the full ground path in view.
        double z=switch(index){case 2,5->4.6;case 6->6.0;case 4,3->0;default->2;};
        double x=switch(index){case 2,5->5.6;case 6->7.8;case 4->3.5;case 3->5;default->4;};
        var eye=new net.minecraft.world.phys.Vec3(30.5+x,index==3?285.8:284.2,.5+z);
        var camera=new net.minecraft.world.entity.decoration.ArmorStand(mc.level,eye.x,eye.y,eye.z);
        camera.setPos(eye.x,eye.y-camera.getEyeHeight(),eye.z);
        camera.setYRot(90);camera.setYHeadRot(90);camera.yHeadRotO=90;
        camera.setXRot(index==3?8:15);camera.setOldPosAndRot();
        mc.setCameraEntity(camera);mc.options.setCameraType(CameraType.FIRST_PERSON);
    }
    private static String capture;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static boolean done;
    private static ArcPassiveChecks fixture;
    private static volatile int target,other;
    private static int frames,samples;
    private static final java.util.Set<String> draws=new java.util.TreeSet<>();
    private static void check(boolean ok,String why){if(!ok)throw new IllegalStateException(why);}
    private static void step(){phase++;tick=0;}
    // Receive-only cases use the same packet consumer with a local remote-player
    // fixture. No test packets or synthetic victim damage go to a live server.
    private static net.minecraft.client.player.RemotePlayer attacker;
    private static void receiveSurge(Minecraft mc){
        var profile=new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"SurgeFixture");
        attacker=new net.minecraft.client.player.RemotePlayer(mc.level,profile);
        attacker.setPos(mc.player.position().add(0,0,3));
        attacker.setOldPosAndRot();
        mc.level.addEntity(attacker);
        var kind=terrain==9?com.atlanticpho.destiny2mod.network.ArcAspectEvent.Kind.SURGE_HIT:
                com.atlanticpho.destiny2mod.network.ArcAspectEvent.Kind.SURGE_ABSORBED;
        long cast=Long.MAX_VALUE-terrain;
        var anchor=mc.player.position();
        ArcAspectView.receive(new com.atlanticpho.destiny2mod.network.ArcAspectEvent(cast,attacker.getId(),attacker.getUUID(),
                com.atlanticpho.destiny2mod.network.ArcAspectEvent.Kind.SURGE_RELEASE,mc.level.getGameTime(),anchor,-1,attacker.getUUID(),anchor));
        ArcAspectView.receive(new com.atlanticpho.destiny2mod.network.ArcAspectEvent(cast,attacker.getId(),attacker.getUUID(),
                kind,mc.level.getGameTime(),mc.player.getBoundingBox().getCenter(),mc.player.getId(),mc.player.getUUID(),anchor));
    }
    private static void server(Minecraft mc,boolean start){
        ready=false;
        var id=mc.player.getUUID();var server=mc.getSingleplayerServer();int i=index;
        server.execute(()->{
            try{
                var p=server.getPlayerList().getPlayer(id);var level=p.serverLevel();
                if(start){fixture.fire(i);return;}
                if(fixture!=null)fixture.finish();
                if(LANDINGS)landingPads(level,i==5);
                for(var e:level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,p.getBoundingBox().inflate(60),
                        e->e.getTags().contains("arc_aspect_qa")||e.getTags().contains("arc_repair_qa")))e.discard();
                if(TERRAIN)terrain(level,i<LIMIT);
                if(i>=LIMIT)return;
                p.setGameMode(GameType.SURVIVAL);
                p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getFoodData().setFoodLevel(20);
                level.setDayTime(6000);
                for(int x=24;x<=36;x++)for(int z=-5;z<=19;z++){
                    var pos=new BlockPos(x,281,z);
                    if((!TERRAIN||z<2)&&level.isEmptyBlock(pos))level.setBlock(pos,Blocks.SMOOTH_STONE.defaultBlockState(),2);
                }
                p.teleportTo(level,30.5,282,.5,i==11?180:0,i>=14?20:6);
                fixture=new ArcPassiveChecks(p);fixture.prepare(i);
                if(TERRAIN&&i==6)fixture.surgeFixture(terrain);
                if(i>=8){
                    var a=EntityType.IRON_GOLEM.create(level);a.setNoAi(true);a.setInvulnerable(i==14);
                    a.setPos(30.5,282,i==13?16:i==12?8:i>=14?5.5:3.5);a.addTag("arc_aspect_qa");
                    level.addFreshEntity(a);target=a.getId();
                    if(i<14){
                        var b=EntityType.IRON_GOLEM.create(level);b.setNoAi(true);
                        b.setPos(35,282,4);b.addTag("arc_aspect_qa");level.addFreshEntity(b);other=b.getId();
                    }
                    p.teleportTo(level,30.5,282,.5,i==11?180:0,i>=14?20:6);
                    NativeArcSuperTests.learn(p,"grenade",1713935764L);GuardianSkillSelection.select(p,4,0);
                }
                GuardianMovementEvents.sync(p,"");GuardianSkillSelection.sync(p);GuardianAbilities.sync(p);
            }catch(Throwable e){failure=e;}finally{ready=true;}
        });
    }
    private static final java.util.Set<Integer> audio=java.util.concurrent.ConcurrentHashMap.newKeySet();
    private static void observe(){
        var layers=new java.util.HashSet<String>();
        if(TERRAIN){
            com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=name->{
                if(phase!=3||tick<9||tick>38||!name.endsWith("80D8DBFE"))return null;
                return layers.add(terrain+"/"+name)?Path.of(OUTPUT,terrain==0?"decal":"decal-"+terrain):null;
            };
            NativeArcGrenadePhases.surgeProbe=(seq,work,tag,value)->{
                if(tag!=0x80C37670||layers.add("fov/"+terrain+"/"+tick))
                    System.out.printf(java.util.Locale.ROOT,"[Surge] input %d %d %08X %d %08X %.5f%n",terrain,tick,seq,work,tag,value);
            };
            NativeArcGrenadePhases.surfaceProbe=(seq,wrapper,receipt)->System.out.printf(
                "[Surge] surface %d %d %08X %s %08X %s%n",terrain,tick,seq,receipt.get("source_material_key"),wrapper,receipt.get("actual_collision"));
            NativeArcGrenadePhases.projectionRasterProbe=(seq,material)->{
                if(layers.add(terrain+"/"+tick+"/"+material))
                    System.out.printf("[Surge] draw %d %d %08X %s%n",terrain,tick,seq,material);
            };
        }
        ArcAspectView.glareProbe=detail->{
            if(phase==3&&layers.add("detail/"+index+"/"+detail))
                System.out.println("[Aspect] local glare "+index+" "+detail+" tick="+tick);
        };
        if(Boolean.getBoolean("destiny2mod.arcLayers"))com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=name->{
            if(phase!=3||index>=8||tick!=switch(index){
                case 0,1 -> 14;
                case 2,4 -> 9;
                case 3,5 -> 3;
                case 6 -> 7;
                default -> 5;
            })return null;
            if(!switch(name){
                case "01_world","03_mesh_translucent","03b_thermite_surface_projection","04_particles",
                        "05_flares","05b_mc_hdr_glare","06b_screen_effects","06_final_composition" -> true;
                default -> false;
            })return null;
            String key=cases[index]+"-"+tick;
            return layers.add(key+"-"+name)?Path.of(OUTPUT,"layers",key):null;
        };
        ArcAspectView.probe=e->System.out.println("[Aspect] "+index+" "+e.kind()+" id="+e.id()+" tick="+tick);
        NativeArcGrenadePhases.rasterProbe=(inv,seq,material)->draws.add(Integer.toHexString(seq));
        NativeArcGrenadePhases.targetEndProbe=(seq,work,pos)->System.out.println(
            "[Aspect] terminal "+index+" "+Integer.toHexString(seq)+"/"+work+" t="+tick+" at="+pos);
        NativeArcGrenadePhases.projectionWorkProbe=(inv,seq,work)->{
            if(index<8)System.out.println("[Aspect] projection "+index+" "+Integer.toHexString(seq)+"/"+work+" t="+tick);
        };
        NativeArcGrenadePhases.particleWorkProbe=(inv,seq,work)->{
            if(index<8&&draws.add("work-"+Integer.toHexString(seq)+"-"+work))System.out.println("[Aspect] work "+index+" "+Integer.toHexString(seq)+"/"+work+" t="+tick);
        };
        com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.sourceEventProbe=x->{
            if(TERRAIN)System.out.printf("[Surge] sound %d %d %08X %s%n",terrain,tick,x.sequence(),x.phase());
            if(index<8)System.out.println("[Aspect] sound "+index+" "+Integer.toHexString(x.sequence())+"/"+x.work()+" "+x.phase());
        };
        com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio.sampleProbe=(seq,work,sound,channels,bytes)->{
            if(index>=8||audio.contains(sound))return;
            for(int j=bytes.position();j<bytes.limit();j++)if(bytes.get(j)!=0){
                if(audio.add(sound))System.out.println("[Aspect] nonzero audio "+Integer.toHexString(seq)+" "+Integer.toHexString(sound));
                break;
            }
        };
        NativeArcGrenadePhases.pulseViewProbe=new NativeArcGrenadePhases.PulseViewProbe(){
            public void sample(int selected,int viewer,float d,float f,float t,float w,float radial){
                if(++samples<=6)System.out.println("[Pulse] "+index+" selected="+selected+" viewer="+viewer+" distance="+d+" facing="+f+" age="+t+" weight="+w+" radial="+radial);
            }
            public void composed(int selected,float strength){
                if(++frames==1)System.out.println("[Pulse] "+index+" composed="+strength);
                if(!TERRAIN&&frames==2)capture=cases[index]+"-composite";
            }
        };
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e){
        if(OUTPUT==null||done)return;
        var mc=Minecraft.getInstance();mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof GuardianClassScreen||mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen)mc.setScreen(null);
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null||mc.getOverlay()!=null||capture!=null)return;
        try{
            check(mc.getSingleplayerServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).normalize().getFileName().toString().equals("ghost-preview"),"unexpected save");
            if(failure!=null)throw new IllegalStateException("server",failure);
            check(++age<2400&&++tick<(TERRAIN&&terrain==2?360:215),"timeout");
            switch(phase){
                case 0->{
                    if(tick<(SIDE?45:12))return;
                    if(index==0||TERRAIN&&terrain==0)observe();
                    mc.player.getInventory().selected=8;
                    server(mc,false);step();
                }
                case 1->{
                    if(!ready||tick<20)return;
                    if(index==LIMIT){NativeArcGrenadePhases.surgeProbe=null;NativeArcGrenadePhases.surfaceProbe=null;NativeArcGrenadePhases.projectionWorkProbe=null;NativeArcGrenadePhases.projectionRasterProbe=null;ArcAspectView.glareProbe=null;com.atlanticpho.destiny2mod.client.render.NativeSolarMcRenderer.layerProbe=null;done=true;System.out.println("[Aspect] END");mc.stop();return;}
                    mc.options.setCameraType(index>=8?CameraType.FIRST_PERSON:CameraType.THIRD_PERSON_BACK);
                    if(TERRAIN&&terrain>=9){
                        mc.options.setCameraType(CameraType.FIRST_PERSON);
                        mc.player.setXRot(68);
                    }
                    else if(SIDE&&(!TERRAIN||terrain!=2))sideView(mc);
                    frames=samples=0;draws.clear();step();
                }
                case 2->{
                    if(tick==6)capture=cases[index]+"-before";
                    if(tick<10)return;
                    if(TERRAIN&&terrain>=9)receiveSurge(mc);
                    else if(index<8)server(mc,true);
                    else if(index<14){
                        var owner=index==8?mc.player:mc.level.getEntity(other);
                        var subject=index==9?mc.player:mc.level.getEntity(target);
                        check(owner!=null&&subject!=null,"actor sync");
                        NativeArcGrenadePhases.contact(new ArcGrenadeContactPacket(owner.getId(),owner.getUUID(),(1L<<32)+index,
                            1713935764L,subject.position(),ArcGrenadeContactPacket.Kind.RECIPIENT,subject.getUUID(),
                            net.minecraft.world.phys.Vec3.ZERO,subject.getId(),-1,0,1));
                    }else NetworkHandler.sendToServer(new AbilityRequestPacket(1));
                    step();
                }
                case 3->{
                    if(!ready)return;
                    if(TERRAIN&&(tick==2||tick==6||tick==12||tick==30||tick==46||tick==82)){
                        var props=com.atlanticpho.destiny2mod.client.render.NativeFistsHudOwnership.activeSettings(mc.player);
                        System.out.printf("[Surge] hud %d %d %s%n",terrain,tick,props);
                    }
                    if(LANDINGS&&index==5&&tick==17)landingView(mc);
                    if(LANDINGS&&index==5&&(tick==30||tick==36||tick==38||tick==40||tick==42||tick==45||tick==50||tick==60))
                        capture="tempest-"+tick;
                    if(!SIDE&&index==4&&tick==5)mc.options.setCameraType(CameraType.FIRST_PERSON);
                    if(!SIDE&&index==4&&tick==12)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                    if(index==4&&tick==19)mc.getSingleplayerServer().execute(()->fixture.lowerShield());
                    if(!SIDE&&index==4&&tick==26)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    if(index==4&&tick==30)mc.getSingleplayerServer().execute(()->{
                        try{fixture.breakShield();}catch(Throwable error){failure=error;}
                    });
                    if(!SIDE&&index==1&&tick==17)mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                    if(!SIDE&&index==1&&tick==26)mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                    if(index==7&&tick==22)mc.getSingleplayerServer().execute(()->fixture.again());
                    if(index<8&&(tick==1||tick==5||tick==9||tick==14||tick==20)||tick==3||tick==7||tick==12||tick==17||tick==25||tick==34)capture=cases[index]+"-"+tick;
                    if(index==0&&tick==4)mc.getSingleplayerServer().execute(()->fixture.amplifySoul());
                    if(index==0&&tick==26)mc.getSingleplayerServer().execute(()->fixture.endSoul());
                    if(index==0&&tick==29)capture="soul-exit";
                    if((tick==3||tick==7||tick==12)&&index<8)System.out.println("[Aspect] body "+index+" "+(ArcAspectView.sample(mc.player,0)!=null));
                    if(TERRAIN&&(tick==6||tick==8||tick==10||tick==30||tick==46||tick==65||tick==82))capture=cases[index]+"-"+tick;
                    if(TERRAIN&&terrain==2&&(tick==180||tick==225||tick==320))
                        capture=cases[index]+"-"+tick;
                    if(tick<(TERRAIN?(terrain==2?325:86):LANDINGS&&index==5?75:index>=14?145:index>=8?24:42))return;
                    System.out.println("[Aspect] ENDCASE "+cases[index]+" draws="+draws+" samples="+samples+" frames="+frames);
                    if(attacker!=null){
                        mc.level.removeEntity(attacker.getId(),net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
                        attacker=null;
                    }
                    if(SIDE)mc.setCameraEntity(mc.player);
                    if(!TERRAIN||++terrain>=grounds.length)index++;
                    phase=0;tick=0;
                }
            }
        }catch(Throwable ex){done=true;ex.printStackTrace();System.out.println("[Aspect] FAIL "+index);mc.stop();}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e){
        if(OUTPUT==null||capture==null||done)return;
        var mc=Minecraft.getInstance();
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            var out=Files.createDirectories(Path.of(OUTPUT));image.writeToFile(out.resolve(capture+".png"));

            System.out.println("[Aspect] frame "+capture);capture=null;
        }catch(Throwable error){error.printStackTrace();done=true;mc.stop();}
    }
}
