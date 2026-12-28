package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.patrol.PatrolData;
import com.mojang.authlib.GameProfile;
import com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity;
import com.atlanticpho.destiny2mod.enemy.skiff.SkiffFlightPlan;
import com.atlanticpho.destiny2mod.world.quarry.FallenPosts;
import com.atlanticpho.destiny2mod.world.quarry.FallenPosts.Mount;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;
import static com.atlanticpho.destiny2mod.enemy.fallen.FallenSquads.Order.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class FallenSceneTests {
    public static FakePlayer arena(ServerLevel l,BlockPos center){
        for(int x=-30;x<=30;x++)for(int z=-18;z<=18;z++)
            l.setBlock(center.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
        var p=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"SceneTest")){
            @Override public boolean hasDisconnected(){return false;}
        };
        p.setGameMode(GameType.SURVIVAL);p.setPos(Vec3.atBottomCenterOf(center.south(23)));l.addNewPlayer(p);
        return p;
    }
    public static PatrolData.Site venue(BlockPos c,String variant,int type){
        return new PatrolData.Site(UUID.randomUUID(),c,c.east(5),c.west(6),c.south(3),c.west(17),
                variant,type,List.of(c.west(14),c.north(13),c.east(14)),List.of(c.west(17),c.south(12),c.east(17)));
    }
    public static void allowNextWave(ServerLevel l,UUID id){FallenEncounters.get(l).active.get(id).next=l.getGameTime();}
    private static void kill(ServerLevel l,UUID id){
        var mob=(Mob)l.getEntity(id);
        mob.setHealth(0);mob.remove(Entity.RemovalReason.KILLED);
    }
    @GameTest(template="empty",timeoutTicks=200)
    public static void watchRotation(GameTestHelper h){
        var l=h.getLevel();var c=h.absolutePos(new BlockPos(1,104,1));var p=arena(l,c);
        for(int x=-64;x<=64;x+=16)for(int z=-64;z<=64;z+=16)l.getChunkAt(c.offset(x,0,z));
        var d=FallenEncounters.get(l);var patrol=PatrolData.get(l);
        var rule=l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING);
        boolean saved=rule.get();
        try{
            for(int size=1;size<=2;size++){
                var site=venue(c,size==2?"7A":"5A",9);patrol.sites.put(site.id(),site);
                var posts=List.of(c.offset(-10,0,-7),c.offset(-10,0,7),c.offset(10,0,-7),c.offset(10,0,7));
                var guns=List.of(new Mount(c.west(22),c,false),new Mount(c.east(22),c,true));
                var layout=new FallenPosts(posts.subList(0,size*2),guns.subList(0,size));
                long now=l.getGameTime();
                try{
                    rule.set(false,l.getServer());d.populate(l,site,size,layout,now);
                    h.assertTrue(!d.occupied(site.id()),"disabled spawning");
                    rule.set(true,l.getServer());d.populate(l,site,size,layout,now);
                    var g=d.find(site.id(),GARRISON);
                    h.assertTrue(g!=null&&g.initial==size*11,"standing guard including fixed mounts");
                    h.assertTrue(count(d,site,PATROL)==size*5,"five-member patrols");
                    h.assertTrue(count(d,site,REINFORCEMENT)==0,"no early wave");
                    h.assertTrue(checkShanks(l,d,site,size),"shank teams");
                    var victim=(Mob)l.getEntity(g.leader);
                    victim.hurt(l.damageSources().playerAttack(p),1);
                    d.populate(l,site,size,layout,now+99);
                    h.assertTrue(g.kills==0&&count(d,site,REINFORCEMENT)==0,"no death or premature wave");
                    d.populate(l,site,size,layout,now+100);
                    h.assertTrue(count(d,site,REINFORCEMENT)==5,"first wave without deaths");
                    var copy=FallenEncounters.load(d.save(new CompoundTag(),l.registryAccess()),l.registryAccess());
                    h.assertTrue(count(copy,site,PATROL)==size*5&&copy.find(site.id(),GARRISON).living.equals(g.living),"persist exact squads");
                    FallenEncounters.engage(l,g.id,g.home);
                    d.populate(l,site,size,layout,now+399);
                    h.assertTrue(count(d,site,REINFORCEMENT)==5,"no instant second wave");
                    d.populate(l,site,size,layout,now+400);
                    d.populate(l,site,size,layout,now+600);
                    h.assertTrue(count(d,site,REINFORCEMENT)==5*size,"bounded waves");
                    System.out.println("[Roster] "+site.variant()+" guard="+g.initial+" patrol="+count(d,site,PATROL)+" relief="+count(d,site,REINFORCEMENT));
                    for(var fight:List.copyOf(d.active.values()))if(site.id().equals(fight.site)&&fight.order==REINFORCEMENT){
                        h.assertTrue(fight.carrier!=null&&l.getEntity(fight.carrier) instanceof FallenSkiffEntity,"carrier");
                        var ship=(FallenSkiffEntity)l.getEntity(fight.carrier);
                        var cargo=fight.living.stream().map(id->(FallenInfantryEntity)l.getEntity(id)).toList();
                        h.assertTrue(cargo.stream().allMatch(u->u.deliveryPhase()==1&&u.isNoGravity()&&!u.combatReady()&&u.distanceTo(ship)<12),"initially seated");
                        for(int i=0;i<=SkiffFlightPlan.LAST_EXIT;i++)ship.tick();
                        h.assertTrue(ship.hasReleasedCargo()&&cargo.stream().allMatch(u->u.deliveryPhase()==2&&!u.isNoGravity()),"physical exits");
                        h.assertTrue(touchdown(l,cargo),"physical touchdown");
                        for(int i=0;i<=SkiffFlightPlan.DEPART_TICKS;i++)ship.tick();
                        h.assertTrue(ship.isRemoved(),"carrier departed");
                        System.out.println("[Flight] "+site.variant()+" flight="+fight.lane+" landed="+cargo.size());
                    }
                    for(var fight:List.copyOf(d.active.values()))if(site.id().equals(fight.site)){
                        for(var id:List.copyOf(fight.living))kill(l,id);
                        d.update(l,fight,now+800);
                    }
                    d.populate(l,site,size,layout,now+820);
                    h.assertTrue(!d.occupied(site.id()),"clear cooldown");
                    d.populate(l,site,size,layout,now+3300);g=d.find(site.id(),GARRISON);
                    h.assertTrue(g!=null,"second watch");
                    for(var id:List.copyOf(g.living))kill(l,id);
                    d.update(l,g,now+3500);
                    for(var f:List.copyOf(d.active.values()))if(site.id().equals(f.site))d.release(l,f);
                    d.populate(l,site,size,layout,now+6000);
                    var elite=d.find(site.id(),ELITE);
                    h.assertTrue(elite!=null&&elite.initial==size*11,"elite replaces one mobile slot");
                    kill(l,elite.leader);d.update(l,elite,now+6100);
                    h.assertTrue(count(d,site,ELITE)==size*11-1&&count(d,site,BOSS)==0,"surviving defenders and no boss");
                }finally{
                    for(var f:List.copyOf(d.active.values()))if(site.id().equals(f.site))d.release(l,f);
                    patrol.sites.remove(site.id());
                }
            }
            h.assertTrue(FallenEncounters.start(l,Vec3.atCenterOf(c),BOSS)==3,"admin-only boss");
            var boss=d.active.values().stream().filter(f->f.site==null&&f.order==BOSS&&f.home.equals(c)).findFirst().orElseThrow();
            for(int i=0;i<3;i++)FallenEncounters.rally(l,boss.id,(Mob)l.getEntity(boss.leader));
            h.assertTrue(boss.initial==7,"two boss summons");
            d.release(l,boss);
        }finally{rule.set(saved,l.getServer());p.discard();}
        h.succeed();
    }
    private static boolean touchdown(ServerLevel l,List<FallenInfantryEntity> cargo){
        for(var unit:cargo){
            for(int tick=0;tick<80&&unit.deliveryPhase()==2;tick++)unit.tick();
            if(!unit.onGround()||unit.isInWater()||unit.deliveryPhase()==2||!unit.isAlive()
                    ||!l.noCollision(unit,unit.getBoundingBox().deflate(.001))){
                System.out.println("[LandingError] "+unit.species()+" "+unit.position()+" phase="+unit.deliveryPhase()+" ground="+unit.onGround());
                return false;
            }
        }
        return true;
    }
    private static boolean checkShanks(ServerLevel l,FallenEncounters d,PatrolData.Site s,int size){
        var groups=d.active.values().stream().filter(f->s.id().equals(f.site)&&f.order==EXPLODERS).toList();
        return size==0?groups.isEmpty():groups.size()>=1&&groups.size()<=2&&groups.stream().allMatch(f->
                f.living.size()>=2*size&&f.living.size()<=3*size&&f.living.stream().allMatch(id->
                l.getEntity(id) instanceof ShankEntity shank&&shank.kind==ShankEntity.Kind.EXPLODER));
    }
    @GameTest(template="empty")
    public static void shankRange(GameTestHelper h){
        var random=net.minecraft.util.RandomSource.create(173L);
        for(int scale=1;scale<=2;scale++){
            Set<Integer> roster=new HashSet<>();
            for(int i=0;i<512;i++){
                var values=FallenEncounters.rollShanks(random,scale);
                h.assertTrue(values[0]>=scale*2&&values[0]<=scale*3&&
                        (values[1]==0||values[1]>=scale*2&&values[1]<=scale*3),"invalid roll");
                roster.add(values[0]*10+values[1]);
            }
            h.assertTrue(roster.size()==(scale+1)*(scale+2),"missing roster combinations");
        }
        h.succeed();
    }
    private static int count(FallenEncounters d,PatrolData.Site site,FallenSquads.Order order){
        return d.active.values().stream().filter(f->site.id().equals(f.site)&&f.order==order).mapToInt(f->f.living.size()).sum();
    }
    @GameTest(template="empty")
    public static void failedLandingDoesNotDowngradeBoss(GameTestHelper h){
        var l=h.getLevel();var c=h.absolutePos(new BlockPos(1,155,1));
        l.setBlock(c.below(),Blocks.STONE.defaultBlockState(),2);
        h.assertTrue(FallenEncounters.plan(l,null,c,FallenFormations.BOSS_PARTY).isEmpty(),"one pillar cannot support the boss");
        h.assertTrue(FallenEncounters.start(l,Vec3.atBottomCenterOf(c),EVENT)==0,"no independent event");
        h.succeed();
    }
    public static boolean verifyLayout(ServerLevel l,PatrolData.Site s,int size,FallenPosts positions){
        int expected=5*positions.posts().size()+positions.mounts().size();
        var batch=FallenEncounters.defenders(l,s,size,positions,null);
        int patrols=0,relief=0;
        for(var anchor:s.entrances()){
            if(!FallenEncounters.plan(l,s,anchor,FallenFormations.patrol(size)).isEmpty())patrols++;
            if(!FallenEncounters.plan(l,s,anchor,FallenFormations.relief(size)).isEmpty())relief++;
        }
        int elite=size==0?expected:FallenEncounters.defenders(l,s,size,positions,FallenFormations.Unit.BARRIER_SERVITOR).size();
        int visible=0;
        for(var mount:positions.mounts()){
            var a=Vec3.atBottomCenterOf(mount.anchor()).add(mount.rotary()?0:-.5,1.4,mount.rotary()?0:-.5);
            var end=Vec3.atBottomCenterOf(mount.aim()).add(0,1,0);
            var ray=l.clip(new net.minecraft.world.level.ClipContext(a,end,net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty()));
            if(ray.getType()==net.minecraft.world.phys.HitResult.Type.MISS)visible++;
            else System.out.println("[Obstruction] "+s.variant()+" "+mount+" hit="+ray.getBlockPos()+" "+l.getBlockState(ray.getBlockPos()));
        }
        // Reserve all real formations concurrently on the template, without waiting for AI to leave the entrances.
        var d=FallenEncounters.get(l);
        boolean simultaneous=true;
        var dummy=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"DefenseProbe"));
        dummy.setPos(Vec3.atBottomCenterOf(s.beacon().south(30)));l.addNewPlayer(dummy);
        try{
            long now=l.getGameTime();
            d.populate(l,s,size,positions,now);
            var g=d.find(s.id(),GARRISON);
            simultaneous=checkShanks(l,d,s,size)&&g!=null&&g.initial==expected&&count(d,s,PATROL)==(size==0?2:5*size);
            if(g!=null&&size>0){
                FallenEncounters.engage(l,g.id,g.home);
                d.populate(l,s,size,positions,now+101);
                d.populate(l,s,size,positions,now+405);
                simultaneous&=count(d,s,REINFORCEMENT)==5*size;
                for(var wave:List.copyOf(d.active.values()))if(s.id().equals(wave.site)&&wave.order==REINFORCEMENT){
                    var ship=(FallenSkiffEntity)l.getEntity(wave.carrier);
                    var cargo=wave.living.stream().map(id->(FallenInfantryEntity)l.getEntity(id)).toList();
                    for(int t=0;t<=SkiffFlightPlan.LAST_EXIT;t++)ship.tick();
                    boolean landed=ship.hasReleasedCargo()&&touchdown(l,cargo);
                    simultaneous&=landed;
                    System.out.println("[Touchdown] "+s.variant()+" turn="+(s.id().getLeastSignificantBits()&3)+" wave="+wave.lane+" landed="+(landed?cargo.size():0));
                    for(int t=0;t<=SkiffFlightPlan.DEPART_TICKS;t++)ship.tick();
                    simultaneous&=ship.isRemoved();
                }
            }
            System.out.println("[Field] "+s.variant()+" turn="+(s.id().getLeastSignificantBits()&3)+" guards="+count(d,s,GARRISON)+" scouts="+count(d,s,PATROL)+" relief="+count(d,s,REINFORCEMENT)+" shanks="+count(d,s,EXPLODERS)+" ok="+simultaneous);
        }finally{
            for(var f:List.copyOf(d.active.values()))if(s.id().equals(f.site))d.release(l,f);
            dummy.discard();
        }
        System.out.println("[Layout] "+s.variant()+" guard="+batch.size()+" scoutEntries="+patrols+" reliefEntries="+relief+" elite="+elite+" sight="+visible);
        return simultaneous&&batch.size()==expected&&patrols>=(size==2?2:1)&&relief>0&&elite==expected&&visible==size;
    }
}
