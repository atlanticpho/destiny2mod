package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.difficulty.*;
import com.atlanticpho.destiny2mod.ghost.*;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import java.util.*;

final class GearNativeProbe {
    private static void require(boolean value,String msg){if(!value)throw new AssertionError(msg);}
    private static ResourceLocation key(long hash){return ResourceLocation.parse("destiny2mod:source_"+hash);}
    static ItemStack mind(ServerPlayer p,long origin){
        var gun=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());
        ((GunItem)gun.getItem()).initializeStoredComponents(gun);
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(key(3983457027L),null,null,
            List.of(),0,List.of(),0,List.of(key(origin)),0,0,0,0,WeaponPerkData.MasterworkStat.RANGE,List.of()));
        p.getInventory().selected=0;p.getInventory().setItem(0,gun);
        return gun;
    }
    static void origins(ServerPlayer p){
        var enemy=new Zombie(p.serverLevel());
        long now=p.level().getGameTime();
        for(boolean enhanced:new boolean[]{false,true}){
            var gun=mind(p,enhanced?2223800157L:3454102905L);
            require(com.atlanticpho.destiny2mod.item.GunDataAccess.fireRateTicks(gun)==22,"55 RPM base");
            enemy.getPersistentData().remove("d2_x_exhaust_until");
            EnemyAttachmentTypes.setRank(enemy,EnemyRank.BOSS);
            for(int i=0;i<3;i++){
                var shot=ShotContext.capture(p,gun);
                for(int pellet=0;pellet<9;pellet++)SourceExpandedPerks.hit(p,shot.nextProjectile(),enemy,false);
                require((enemy.getPersistentData().getLong("d2_x_exhaust_until")>now)==(i==2),"pellet counting "+i);
            }
            var state=SharedPerkEffects.state(gun);
            require(state.getLong("batch_r_problem_solver")==now+(enhanced?250:200),"solver duration");
            require(SourceExpandedPerks.stat(gun,state,now,"943549884")>=50&&
                SourceExpandedPerks.stat(gun,state,now,"4188031367")>=50,"solver stats");
            require(SourceExpandedPerks.time(gun,state,"reload",now)<1,"legacy timing path");
            gun=mind(p,enhanced?1621842933L:3846229553L);
            var tag=p.getPersistentData();
            tag.remove("d2_x_vanguard_window");tag.remove("d2_x_vanguard_until");tag.remove("d2_x_vanguard_stacks");
            SourceExpandedPerks.kill(p,ShotContext.capture(p,gun),enemy,false);
            require(SharedPerkEffects.fireInterval(gun)<1 && tag.getInt("d2_x_vanguard_stacks")==0,"frame and no class window");
            SourceExpandedPerks.abilityUsed(p,"class",WeaponElement.SOLAR);
            require(tag.getLong("d2_x_vanguard_window")==now+400,"class payment");
            for(int i=1;i<=4;i++){
                var shot=ShotContext.capture(p,gun);
                SourceExpandedPerks.kill(p,shot,enemy,false);SourceExpandedPerks.kill(p,shot,enemy,false);
                require(tag.getInt("d2_x_vanguard_stacks")==Math.min(i,3),"resistance stacks");
            }
            require(tag.getLong("d2_x_vanguard_until")==now+(enhanced?240:200),"resistance expiry");
            tag.putLong("d2_x_vanguard_window",now);tag.putLong("d2_x_vanguard_until",now);
            tag.remove("d2_x_vanguard_stacks");
            SourceExpandedPerks.kill(p,ShotContext.capture(p,gun),enemy,false);
            require(tag.getInt("d2_x_vanguard_stacks")==0,"expired class window");
        }
        enemy.discard();
    }
    private static void pellet(ServerPlayer p,ShotContext shot,Zombie target,double height){
        var bullet=new com.atlanticpho.destiny2mod.entity.DestinyBullet(p.level(),p,1,3,0,10);
        bullet.setShotContext(shot.nextProjectile());
        bullet.setPos(target.position().add(0,target.getBbHeight()*height,-2));
        bullet.setDeltaMovement(0,0,3);
        p.serverLevel().addFreshEntity(bullet);bullet.tick();
        require(bullet.isRemoved(),"pellet contact");
    }
    static void groups(ServerPlayer p){
        var a=new Zombie(p.serverLevel());var b=new Zombie(p.serverLevel());
        var gun=mind(p,3454102905L);
        require(SharedPerkEffects.type(gun)==WeaponType.SHOTGUN,"weapon index must resolve shotgun");
        var shot=ShotContext.capture(p,gun);
        for(var e:List.of(a,b)){
            e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);
            e.setHealth(1024);e.setNoAi(true);e.setBaby(false);
            e.setPos(p.position().add(e==a?2:-2,1,5));
            require(p.serverLevel().addFreshEntity(e),"target spawn");
            EnemyAttachmentTypes.setRank(e,EnemyRank.BOSS);
        }
        for(int i=0;i<12;i++)pellet(p,shot,a,.35);
        pellet(p,shot,b,.35);pellet(p,shot,a,.92);
        require(a.getHealth()<1024&&b.getHealth()<1024,"accepted physical pellet damage");
        WeaponPerkEvents.onImpact(p,shot.nextProjectile(),a,false,-1,ShotContext.Impact.SPLASH);
        var rows=SharedPerkEffects.state(gun).getList("batch_solver_records",10);
        require(rows.size()==2&&rows.getCompound(0).getInt("hits")==2&&rows.getCompound(1).getInt("hits")==1,
            "12+1+1 grouped contacts "+rows);
        var next=ShotContext.capture(p,gun);
        pellet(p,next,a,.35);
        require(a.getPersistentData().getLong("d2_x_exhaust_until")==p.level().getGameTime()+100&&
            !b.getPersistentData().contains("d2_x_exhaust_until")&&!SharedPerkEffects.state(gun).contains("batch_solver_records"),
            "per-target reset "+SharedPerkEffects.type(gun)+" "+SharedPerkEffects.state(gun).get("batch_solver_records"));
        var source=a.damageSources().mobAttack(a);
        var incoming=new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(b,
            new net.neoforged.neoforge.common.damagesource.DamageContainer(source,20));
        RollWorld.incoming(incoming);
        require(Math.abs(incoming.getAmount()-15)<.001,"combatant output");
        EnemyAttachmentTypes.setRank(a,EnemyRank.MINOR);
        WeaponPerkEvents.onHit(p,ShotContext.capture(p,gun),a,false);
        require(!SharedPerkEffects.state(gun).contains("batch_solver_records"),"minor excluded");
        a.discard();b.discard();
    }

    static void shatter(ServerPlayer p){
        var world=p.serverLevel();
        var start=p.position().add(0,8,0);
        var box=new net.minecraft.world.phys.AABB(start,start.add(0,0,17)).inflate(2);
        var type=com.atlanticpho.destiny2mod.entity.DestinyBullet.class;
        for(long id:new long[]{720351794L,3388655311L,3710082365L,1094998581L}){
            var gun=EquipmentPlugTests.withMod(CollectionPerkProbe.gun(p,0,id,0,0,0),1285109627L);
            p.getInventory().setItem(0,gun);
            var arrow=new com.atlanticpho.destiny2mod.entity.DestinyBullet(world,p,10,12,0,20);
            arrow.markBowArrow();arrow.setShotContext(ShotContext.capture(p,gun));arrow.setPos(start);
            arrow.setDeltaMovement(0,0,12);
            world.addFreshEntity(arrow);
            arrow.tick();
            var children=world.getEntitiesOfClass(type,box,e->!e.isRemoved()&&e.isBowArrow());
            require(arrow.isRemoved()&&children.size()==7,"seven sub-projectiles "+id+" count="+children.size());
            int[] rings=new int[3];
            for(var child:children){
                var dir=child.getDeltaMovement().normalize();
                double angle=Math.toDegrees(Math.acos(Math.clamp(dir.z,-1,1)));
                int ring=angle<.01?0:angle<1.5?1:2;
                rings[ring]++;
                require(Math.abs(angle-new double[]{0,1.125,2.4}[ring])<.001,"ring angle");
                require(child.position().distanceTo(start.add(0,0,10).add(dir.scale(2)))<.0001,"residual sweep");
                child.tick();
                require(!child.isRemoved(),"no recursive split");
                child.discard();
            }
            require(Arrays.equals(rings,new int[]{1,3,3}),"ring counts");
            var wall=BlockPos.containing(start.add(0,0,9));
            var previous=world.getBlockState(wall);
            try{
                world.setBlockAndUpdate(wall,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
                var blocked=new com.atlanticpho.destiny2mod.entity.DestinyBullet(world,p,10,12,0,20);
                blocked.markBowArrow();blocked.setShotContext(ShotContext.capture(p,gun));blocked.setPos(start.add(0,.35,0));
                blocked.setDeltaMovement(0,0,12);world.addFreshEntity(blocked);blocked.tick();
                require(blocked.isRemoved()&&world.getEntitiesOfClass(type,box,e->!e.isRemoved()).isEmpty(),"blocked before split");
            }finally{world.setBlockAndUpdate(wall,previous);}
        }
    }
    static void launchVisibleSplit(ServerPlayer p){
        var gun=EquipmentPlugTests.withMod(CollectionPerkProbe.gun(p,0,720351794L,0,0,0),1285109627L);
        p.getInventory().setItem(0,gun);
        var arrow=new com.atlanticpho.destiny2mod.entity.DestinyBullet(p.level(),p,10,1,0,70);
        arrow.markBowArrow();arrow.setShotContext(ShotContext.capture(p,gun));
        arrow.setPos(p.getEyePosition().add(-17,1,10));
        arrow.setDeltaMovement(.75,0,0);
        require(p.serverLevel().addFreshEntity(arrow),"synchronized arrow");
    }
    private static ItemStack stowed;
    private static int capacity;
    private static long began=-1;
    static volatile boolean holsterDone;
    static void holster(ServerPlayer p){
        stowed=EquipmentPlugTests.withMod(CollectionPerkProbe.gun(p,5,1851777734L,0,0,0),2483028033L);
        p.getInventory().setItem(5,stowed);
        capacity=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stowed);
        require(capacity>0,"launcher magazine");
        stowed.set(ModDataComponents.GUN_AMMO.get(),capacity);
        stowed.set(ModDataComponents.GUN_RESERVE.get(),capacity*2);
    }
    static void observeHolster(long time){
        if(stowed==null)return;
        var state=SharedPerkEffects.state(stowed);
        if(!state.contains("socket_holster"))return;
        if(began<0)began=state.getLong("socket_holster");
        long elapsed=time-began;
        int turns=(int)Math.min(2,elapsed/75);
        int loaded=stowed.getOrDefault(ModDataComponents.GUN_AMMO.get(),0);
        int reserve=stowed.getOrDefault(ModDataComponents.GUN_RESERVE.get(),0);
        require(loaded==capacity*(1+turns)&&reserve==capacity*(2-turns),
                "holster tick="+elapsed+" ammo="+loaded+" reserve="+reserve+" capacity="+capacity);
        if(elapsed==75||elapsed==150)com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[Gear] t={} ammo={} reserve={}",elapsed,loaded,reserve);
        if(elapsed>=151){stowed=null;holsterDone=true;}
    }
    static void blade(ServerPlayer p){
        var enemy=new Zombie(p.serverLevel());long now=p.level().getGameTime();
        for(boolean enhanced:new boolean[]{false,true}){
            var gun=CollectionPerkProbe.gun(p,0,2302346155L,enhanced?639190697L:31345821L,0,0);
            double base=SourceExpandedPerks.damage(ShotContext.capture(p,gun),enemy,false,now);
            int index=0;
            for(var rank:List.of(EnemyRank.MINOR,EnemyRank.MAJOR,EnemyRank.ULTRA,EnemyRank.BOSS)){
                EnemyAttachmentTypes.setRank(enemy,rank);
                SourceExpandedPerks.kill(p,ShotContext.capture(p,gun),enemy,false);
                var state=SharedPerkEffects.state(gun);
                int expected=new int[]{110,150,210,310}[index]+(enhanced?20:0);
                require(state.getLong("batch_r_blade")==now+expected,"blade expiry "+rank);
                double mult=SourceExpandedPerks.damage(ShotContext.capture(p,gun),enemy,false,now)/base;
                require(Math.abs(mult-new double[]{1.15,1.25,1.35,1.50}[index])<.001,"blade multiplier "+rank+" "+mult);
                index++;
            }
            EnemyAttachmentTypes.setRank(enemy,EnemyRank.MINOR);
            var stored=SharedPerkEffects.state(gun);stored.putLong("batch_r_blade",now+1);gun.set(ModDataComponents.PERK_ACTIVE.get(),stored);
            SourceExpandedPerks.kill(p,ShotContext.capture(p,gun),enemy,false);
            require(SharedPerkEffects.state(gun).getLong("batch_r_blade")==now+(enhanced?330:310),"refresh high tier");
        }
        enemy.discard();
    }
    static int detectors(ServerPlayer p){
        var level=p.serverLevel();var base=p.blockPosition();int count=0;
        p.getPersistentData().putString("destiny2mod.collection.ghost","collectible_573576346");
        var positions=new ArrayList<BlockPos>();
        try{
            for(int i=1;i<=9;i++){
                var at=base.offset(0,i,0);positions.add(at);
                GhostDetectors.registerSite(level.getChunkAt(at),at,i%2==0?GhostDetectors.Kind.CACHE:GhostDetectors.Kind.RESOURCE,x->x==p);
            }
            var denied=base.offset(1,0,0);positions.add(denied);
            GhostDetectors.registerSite(level.getChunkAt(denied),denied,GhostDetectors.Kind.CACHE,x->false);
            for(var plug:GhostMods.options(2)){
                GhostMods.apply(p,GhostMods.state(p).getFirst(),2,plug.key());
                GhostDetectors.refresh(p,true);
                var list=GhostDetectors.targets(p);
                boolean combo=plug.kind()==GhostMods.Kind.COMBO;
                require(list.size()==(combo?4:3),"detector "+plug.name()+" "+list);
                require(list.stream().noneMatch(x->x.at().equals(denied)),"private marker");
                for(var target:list)require(target.distanceSquared()<=plug.amount()*plug.amount()&&
                    (combo||target.kind().name().equals(plug.kind().name())),"detector type or range");
                if(combo)require(list.stream().filter(x->x.kind()==GhostDetectors.Kind.CACHE).count()==2,"combo quota");
                count++;
            }
            require(count==12,"12 detectors");
        }finally{
            for(var at:positions)GhostDetectors.unregisterSite(level.getChunkAt(at),at);
            GhostMods.apply(p,GhostMods.state(p).getFirst(),2,0);
        }
        require(GhostDetectors.targets(p).isEmpty(),"detector cleanup");
        return count;
    }
    static ShotContext sticky(ServerPlayer p){
        var gun=CollectionPerkProbe.gun(p,0,3885259140L,3252937884L,0,0);
        RollEffects.collected(p,AmmoType.HEAVY);
        SourceExpandedPerks.fired(p,gun);
        var shot=ShotContext.capture(p,gun);
        require(SharedPerkEffects.state(shot.weaponSnapshot()).getBoolean("batch_sticky_shot"),"loaded");
        SourceExpandedPerks.fired(p,gun);
        require(!SharedPerkEffects.state(gun).getBoolean("batch_sticky_shot"),"consumed");
        return shot;
    }
    static Zombie liveAdhesive(ServerPlayer p){
        var shot=sticky(p);
        var marker=new Zombie(p.serverLevel());
        marker.setPos(p.position().add(0,1,9));
        marker.setNoAi(true);marker.setNoGravity(true);
        marker.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1024);
        marker.setHealth(1024);marker.setPersistenceRequired();
        marker.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
        p.serverLevel().addFreshEntity(marker);
        RollWorld.impact(p,shot,marker.getBoundingBox().getCenter(),marker);
        marker.setPos(marker.position().add(0,1,0));
        return marker;
    }
    static void verifyLiveAdhesive(Zombie host,long fired){
        require(host.getHealth()<1024&&host.getPersistentData().getLong("d2_x_exhaust_until")==fired+116,
            "live detonation hp="+host.getHealth()+" end="+host.getPersistentData().getLong("d2_x_exhaust_until")+" fire="+fired);
        host.discard();
    }
    static void oreIndex(ServerPlayer p){
        p.getPersistentData().putString("destiny2mod.collection.ghost","collectible_573576346");
        var world=p.serverLevel();var at=p.blockPosition().above(3);var other=at.above();
        var chunk=world.getChunkAt(at);
        var stone=net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        var diamond=net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState();
        world.setBlockAndUpdate(at,diamond);
        world.setBlockAndUpdate(other,diamond);
        GhostDetectors.generated(new net.neoforged.neoforge.event.level.ChunkEvent.Load(chunk,true));
        GhostMods.apply(p,GhostMods.state(p).getFirst(),2,(int)782611302L);
        require(GhostDetectors.targets(p).size()==1&&GhostDetectors.targets(p).getFirst().at().equals(at),"exposed natural vein");
        for(var pos:List.of(at,other))for(var direction:net.minecraft.core.Direction.values()){
            var near=pos.relative(direction);if(!near.equals(at)&&!near.equals(other))world.setBlockAndUpdate(near,stone);
        }
        GhostDetectors.refresh(p,true);
        require(GhostDetectors.targets(p).isEmpty(),"buried ore");
        GhostDetectors.mined(new net.neoforged.neoforge.event.level.BlockEvent.BreakEvent(world,at,diamond,p));
        world.removeBlock(at,false);
        world.setBlockAndUpdate(at,diamond);
        world.removeBlock(at.west(),false);
        GhostDetectors.refresh(p,true);
        require(GhostDetectors.targets(p).isEmpty(),"replaced ore cannot restore provenance");
        var chest=at.below(2);
        world.setBlockAndUpdate(chest,net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        var box=(net.minecraft.world.level.block.entity.ChestBlockEntity)world.getBlockEntity(chest);
        box.setLootTable(net.minecraft.world.level.storage.loot.BuiltInLootTables.SIMPLE_DUNGEON,5L);
        GhostMods.apply(p,GhostMods.state(p).getFirst(),2,(int)1718784636L);
        require(GhostDetectors.targets(p).size()==1&&box.getLootTable()!=null,"unopened chest without loot roll");
        box.setLootTable(null);
        GhostDetectors.refresh(p,true);require(GhostDetectors.targets(p).isEmpty(),"open chest removed");
        world.removeBlock(chest,false);
        for(var pos:List.of(at,other)){
            for(var direction:net.minecraft.core.Direction.values())world.removeBlock(pos.relative(direction),false);
            world.removeBlock(pos,false);
        }
        GhostMods.apply(p,GhostMods.state(p).getFirst(),2,0);
    }
}
