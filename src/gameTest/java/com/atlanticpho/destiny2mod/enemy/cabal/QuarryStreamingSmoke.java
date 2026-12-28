package com.atlanticpho.destiny2mod.enemy.cabal;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.world.quarry.CabalPosts;
import java.util.*;
import com.atlanticpho.destiny2mod.world.quarry.*;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import static com.atlanticpho.destiny2mod.enemy.cabal.CabalDuty.Role.*;

/** Player-driven chunk loads, vanilla noise overworld. No direct structure or defender placement. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class QuarryStreamingSmoke {

    static final String option=System.getProperty("destiny2mod.quarryStream","");
    static final boolean enabled=!option.isEmpty();
    static volatile boolean ready,done;
    static volatile String capture;
    static int startup,age,turn,stage,step,attack;
    static BlockPos center;
    static final CabalPosts[] sectors=new CabalPosts[5];
    static final List<String> errors=new ArrayList<>();
    static final Set<UUID> vehicles=new HashSet<>(),landed=new HashSet<>();
    static final Map<UUID,String> baseline=new TreeMap<>();
    static final Set<UUID> dispatched=new HashSet<>();
    static final int[][] approaches={{-96,30,-17,-54,-31,-16},{-30,30,-92,-40,-18,-47},
            {93,14,-38,66,-13,-39},{23,30,89,42,-20,46}};
    static final int[][] inner={{-49,-18,-17,-60,-32,-16},{-26,-4,-66,-40,-19,-47},
            {69,3,-51,64,-13,-39},{19,-6,52,42,-20,46}};
    static final String[] direction={"W","N","E","S"};
    static final int[] pick={3,2,0,4};
    static final int[] expected={11,11,10,5,17};
    static java.util.concurrent.CompletableFuture<List<QuarryDensity.Site>> survey;
    static int owners,unloaded,visited=1,arrive;
    static boolean detached;
    static long cleared;
    static void camera(ServerPlayer p,int[] q){look(p,q[0],q[1],q[2],q[3],q[4],q[5]);}
    static void next(){stage++;step=0;}
    static CabalDefense.Watch watch(ServerLevel l,int i){
        return sectors[i]==null?null:CabalDefense.get(l).watches.get(sectors[i].watchId());
    }
    static boolean live(ServerLevel l,BlockPos b){
        return l.getChunkSource().getChunkNow(b.getX()>>4,b.getZ()>>4)!=null;
    }
    static void scan(ServerLevel l){
        owners=0;
        for(var s:CabalDefense.get(l).loaded.values())if(s.sector()!=null&&BlockPos.of(s.site().id().getMostSignificantBits()).equals(center)){
            sectors[s.sector().index()]=s;owners++;
        }
        for(int i=0;i<5;i++)if(sectors[i]!=null){
            for(var m:members(l,i,CARRIER))if(vehicles.add(m.getUUID()))log("transport "+i+" "+m.profile.kind()+" "+m.getUUID()+" t="+age);
            for(var m:members(l,i,RELIEF))if(!m.duty.descending&&m.onGround()&&landed.add(m.getUUID()))log("landed "+i+" "+m.getUUID()+" t="+age);
        }
    }
    static int starts(ServerLevel l){return starts(l,center);}
    static int starts(ServerLevel l,BlockPos center){
        int n=0;
        for(int i:new int[]{-5,5})for(int j:new int[]{-5,5}){
            var k=l.getChunkSource().getChunkNow((center.getX()>>4)+i,(center.getZ()>>4)+j);
            if(k==null)continue;
            for(var s:k.getAllStarts().values())if(s.isValid()&&s.getStructure() instanceof QuarryStructure)n++;
        }
        return n;
    }
    static int count(ServerLevel l,int i){
        if(sectors[i]==null)return 0;
        return members(l,i,GUARD).size()+members(l,i,GUN).size()+members(l,i,PATROL).size();
    }
    static Map<UUID,String> current(ServerLevel l){
        var out=new TreeMap<UUID,String>();
        for(int i=0;i<5;i++)if(sectors[i]!=null)
            for(var role:List.of(GUARD,GUN,PATROL))for(var m:members(l,i,role))out.put(m.getUUID(),i+"-"+role);
        return out;
    }
    static void overview(ServerLevel l,boolean after){
        var now=current(l);
        if(!after)baseline.putAll(now);
        var missing=new TreeSet<>(baseline.keySet());missing.removeAll(now.keySet());
        var added=new TreeSet<>(now.keySet());added.removeAll(baseline.keySet());
        log("overview after="+after+" parts="+starts(l)+" owners="+owners+" present="+now.size()+" missing="+missing+" added="+added+" roles="+now);
        check(starts(l)==4&&owners==5,"incomplete natural mine");
        check(now.size()==54&&baseline.equals(now),"guard UUIDs or roles changed");
        for(int i=0;i<5;i++){
            var w=watch(l,i);
            check(count(l,i)==expected[i],"sector "+i+" count="+count(l,i));
            if(w!=null)log("defense "+i+" loaded="+count(l,i)+" registered="+w.members.size()+" waves="+w.waves+" bits="+w.deployed);
        }
    }
    static void depart(ServerPlayer p,ServerLevel l){
        p.setGameMode(GameType.CREATIVE);
        p.teleportTo(l,.5,220,.5,0,50);
        p.getAbilities().mayfly=true;p.getAbilities().flying=true;p.onUpdateAbilities();p.setDeltaMovement(Vec3.ZERO);
        detached=false;log("depart t="+age+" game="+l.getGameTime());
    }
    static boolean away(ServerLevel l){
        if(detached)return true;
        if(step%10!=0)return false;
        int n=0;
        for(int i=-11;i<=11;i++)for(int j=-11;j<=11;j++)if(live(l,center.offset(i*16,0,j*16)))n++;
        int entities=0;
        for(var s:sectors)if(s!=null){
            var w=watch(l,s.sector().index());
            if(w!=null)for(UUID id:w.members)if(l.getEntity(id)!=null)entities++;
        }
        if((n==0&&owners==0&&entities==0)||step%100==0)log("away ticks="+step+" chunks="+n+" owners="+owners+" entities="+entities+" forced="+l.getForcedChunks().size());
        detached=n==0&&owners==0&&entities==0;
        if(detached)unloaded++;
        return detached;
    }
    // The player visits every positive region. No /place, /locate, ticket or direct chunk acquisition.
    static boolean visitOthers(ServerPlayer p,ServerLevel l){
        var sites=survey.join();
        if(visited>=sites.size())return true;
        var b=sites.get(visited).center();
        if(arrive==0){
            p.teleportTo(l,b.getX()+.5,b.getY()+139,b.getZ()+.5,0,89);
            p.getAbilities().mayfly=true;p.getAbilities().flying=true;p.onUpdateAbilities();p.setDeltaMovement(Vec3.ZERO);
            arrive=age;return false;
        }
        if(age-arrive<40||(age-arrive)%10!=0)return false;
        int n=starts(l,b),posts=0;
        for(var s:CabalDefense.get(l).loaded.values())if(s.sector()!=null&&BlockPos.of(s.site().id().getMostSignificantBits()).equals(b))posts++;
        if(age-arrive<650&&(n!=4||posts!=5))return false;
        log("visit "+b+" parts="+n+" sectors="+posts+" ticks="+(age-arrive));
        check(n==4&&posts==5,"incomplete live site "+b);
        visited++;arrive=0;return false;
    }
    static void engage(ServerPlayer p){
        switch(attack){
            case 1->combat(p,1,19,-13,-58,34,-5,-47);
            case 2->combat(p,2,-28,-14,-48,-12,-19,-54);
            case 4->combat(p,4,-27,-13,46,-12,-19,54);
        }
    }
    static void tick(ServerPlayer p,ServerLevel l){
        step++;age++;
        if(!l.getForcedChunks().isEmpty())throw new IllegalStateException("Forced chunks "+l.getForcedChunks());
        if(step>12000)throw new IllegalStateException("Timeout "+stage);
        if(survey==null){
            p.setGameMode(GameType.CREATIVE);
            p.setData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.CLASS_CHOSEN.get(),true);
            p.getAbilities().mayfly=true;p.getAbilities().flying=true;p.onUpdateAbilities();
            p.teleportTo(l,.5,220,.5,0,50);
            log("start seed="+l.getSeed()+" difficulty="+l.getDifficulty()+" spawning="+l.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
                    +" view="+l.getServer().getPlayerList().getViewDistance()+" simulation="+l.getServer().getPlayerList().getSimulationDistance());
            survey=QuarryDensity.run(l);return;
        }
        if(center==null){
            if(!survey.isDone())return;
            var list=survey.join();
            log("density seed="+l.getSeed()+" sites="+list.size()+" area=67108864 "+list);
            if(list.isEmpty()){log("no site");done=true;return;}
            var target=list.getFirst();center=target.center();turn=target.turn();
            attack=switch(option){case "1"->1;case "2"->4;default->2;};
            log("selected "+center+" turn="+turn+" combat="+attack);
            next();return;
        }
        scan(l);
        if(stage<=4||stage>=9&&stage<=12){
            int k=stage<=4?stage-1:stage-9;
            int side=(k+switch(option){case "1"->0;case "2"->3;default->1;}+(stage>4?2:0))%4;
            int i=pick[side];
            if(step==1){camera(p,approaches[side]);log("approach local="+direction[side]+" world="+direction[(side+turn)%4]+" step="+stage+" pos="+p.position());}
            if(step>=55&&(l.isPositionEntityTicking(at(inner[side][0],inner[side][1],inner[side][2]))||step>=400)){
                if(!inward){
                    log("outer "+direction[side]+" owners="+owners+" guards+patrol+guns="+count(l,i)+" beacon="+(sectors[i]!=null&&live(l,sectors[i].site().beacon())));
                    camera(p,inner[side]);inward=true;entry=step;
                }
                if(step-entry>=65&&(count(l,i)>=expected[i]||step-entry>=510)){
                    log("inside "+stage+" "+direction[side]+" posts="+count(l,i)+" beacon="+(sectors[i]!=null&&live(l,sectors[i].site().beacon()))+" owners="+owners);
                    check(count(l,i)==expected[i],"approach "+stage+" sector="+i+" count="+count(l,i));
                    capture="entry-"+stage+"-"+direction[side];inward=false;next();
                }
            }
            return;
        }
        switch(stage){
            case 5,13->{
                if(step==1)look(p,-8,60,18,5,-24,53);
                if(step>=90&&(starts(l)==4&&current(l).size()>=54||step>=380)){
                    overview(l,stage==13);capture="center-"+stage;
                    if(stage==13){
                        var restored=new HashSet<UUID>();
                        for(var m:members(l,attack,RELIEF))restored.add(m.getUUID());
                        log("relief restored="+restored+" original="+dispatched+" waves="+watch(l,attack).waves);
                        check(dispatched.equals(restored)&&!restored.isEmpty(),"relief mismatch");
                    }
                    next();
                }
            }
            case 6,14->{
                if(step==15)engage(p);
                if(step>=15)p.setDeltaMovement(Vec3.ZERO);
                if(step==140){
                    if(attack==1)look(p,10,4,-74,34,-7,-47);
                    else if(attack==2)look(p,-25,-14,-59,-12,-19,-54);
                    else look(p,-23,-13,58,-12,-19,54);
                }
                if(step==155)capture="combat-"+stage;
                if(step==240){
                    var w=watch(l,attack);
                    var units=members(l,attack,RELIEF);
                    log("combat "+stage+" waves="+w.waves+" vehicles="+vehicles+" landed="+landed.size()+" alive="+units.size());
                    check(w.waves==1&&vehicles.size()==1,"unexpected dispatch");
                    check(landed.size()==(attack==1?4:3),"missing landing");
                    if(stage==6)for(var m:units)dispatched.add(m.getUUID());
                    next();
                }
            }
            case 7,15->{depart(p,l);next();}
            case 8,16->{
                if(!away(l))return;
                if(stage==16&&!option.equals("1")){if(visitOthers(p,l))finish();return;}
                next();
            }
            case 17,19,21->{
                if(step==1)camera(p,inner[0]);
                if(step<120||!l.isPositionEntityTicking(at(-50,-28,-15)))return;
                var group=members(l,3,GUARD);var w=watch(l,3);
                if(stage==17){
                    check(group.size()==5,"west clear expected five");
                    for(var m:group)m.kill();
                    log("cleared west "+group.size()+" t="+age);next();
                }else if(stage==19){
                    log("early revisit west="+group.size()+" remaining="+(w.reset-l.getGameTime()));
                    check(w.reset>l.getGameTime()&&group.isEmpty(),"early respawn");next();
                }else if(group.size()==5||step>500){
                    log("late revisit west="+group.size()+" elapsed="+(l.getGameTime()-cleared)+" uuids="+group.stream().map(Entity::getUUID).toList());
                    check(group.size()==5&&group.stream().noneMatch(m->baseline.containsKey(m.getUUID())),"west cooldown replacement");
                    capture="reset-west";next();
                }
            }
            case 18,20->{
                if(step==40){
                    cleared=l.getGameTime();
                    log("west deadline="+watch(l,3).reset+" now="+cleared);depart(p,l);
                }
                if(step<=40||!away(l))return;
                if(stage==18||visitOthers(p,l)&&l.getGameTime()-cleared>=2420)next();
            }
            case 22->{if(step==30)finish();}
        }
    }
    static boolean inward;
    static int entry;
    static void finish(){log("result "+(errors.isEmpty()?"PASS":errors)+" visited="+visited+" forced=0 unloads="+unloaded+" ticks="+age);done=true;}
    static void log(String msg){Destiny2Mod.LOGGER.info("[StreamQA] {}",msg);}
    static void check(boolean ok,String msg){if(!ok){errors.add(msg);log("FAIL "+msg);}}
    static BlockPos at(int x,int y,int z){
        return center.offset(switch(turn){case 1->-z;case 2->-x;case 3->z;default->x;},y,
                switch(turn){case 1->x;case 2->-z;case 3->-x;default->z;});
    }
    @SubscribeEvent public static void client(ClientTickEvent.Post e){
        if(!enabled)return;
        var m=Minecraft.getInstance();
        m.options.pauseOnLostFocus=false;m.noRender=false;
        if(m.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){m.screen.onClose();return;}
        if(done||++startup>18000){m.stop();return;}
        if(!ready&&startup%100==1)log("startup "+startup+" screen="+m.screen);
        if(m.player==null||m.level==null||m.getSingleplayerServer()==null)return;
        m.options.hideGui=true;
        if(!ready){log("client ready");m.options.fov().set(70);m.options.setCameraType(CameraType.FIRST_PERSON);ready=true;}
        String shot=capture;
        if(shot!=null){
            capture=null;
            Screenshot.grab(m.gameDirectory,shot+".png",m.getMainRenderTarget(),msg->log("capture "+shot));
        }
    }
    static void look(ServerPlayer p,int x,int y,int z,int u,int h,int v){
        var a=Vec3.atBottomCenterOf(at(x,y,z));var b=Vec3.atCenterOf(at(u,h,v));
        var d=b.subtract(a.add(0,p.getEyeHeight(),0));
        p.teleportTo(p.serverLevel(),a.x,a.y,a.z,(float)Math.toDegrees(Math.atan2(-d.x,d.z)),
                (float)Math.toDegrees(Math.atan2(-d.y,d.horizontalDistance())));
        p.getAbilities().mayfly=true;p.getAbilities().flying=true;p.onUpdateAbilities();
        p.setDeltaMovement(Vec3.ZERO);
    }
    static List<CabalEntity> members(ServerLevel l,int i,CabalDuty.Role role){
        return l.getEntitiesOfClass(CabalEntity.class,new AABB(center).inflate(130),
                m->m.duty!=null&&m.duty.site.equals(sectors[i].watchId())&&m.duty.role==role);
    }
    static void combat(ServerPlayer p,int i,int x,int y,int z,int a,int b,int c){
        p.setGameMode(GameType.SURVIVAL);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE,1800,5,false,false));
        look(p,x,y,z,a,b,c);
        var l=p.serverLevel();
        var units=members(l,i,GUARD);
        if(!units.isEmpty()){
            var m=units.stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElseThrow();
            log("attack sector="+i+" tick="+age+" hit="+m.hurt(l.damageSources().playerAttack(p),1));
        }
    }
    @SubscribeEvent public static void server(ServerTickEvent.Post e){
        if(!enabled||!ready||done)return;
        var l=e.getServer().overworld();
        if(l.players().isEmpty())return;
        try{tick(l.players().getFirst(),l);}
        catch(Throwable ex){Destiny2Mod.LOGGER.error("[StreamQA] failed",ex);done=true;}
    }
}
