package com.atlanticpho.destiny2mod.patrol;

import com.atlanticpho.destiny2mod.enemy.fallen.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class FallenPublicTests {
    public static boolean probe(net.minecraft.server.level.ServerLevel l,PatrolData.Site s){
        var player=new net.neoforged.neoforge.common.util.FakePlayer(l,new com.mojang.authlib.GameProfile(UUID.randomUUID(),"Probe"));
        player.setPos(Vec3.atBottomCenterOf(s.beacon()));
        var data=new PatrolData();
        data.sites.put(s.id(),s);data.loadedSites.put(new ChunkPos(s.beacon()).toLong(),s);
        FallenActivity.install(data.events);
        l.addNewPlayer(player);
        boolean eligible;
        try{eligible=data.events.request(l,data,player,s);}
        finally{player.discard();}
        System.out.println("[LayoutEvent] "+s.variant()+" E"+s.event()+" "+eligible);
        return eligible;
    }
    @GameTest(template="empty",timeoutTicks=200)
    public static void threeCombatSchedules(GameTestHelper h){
        var l=h.getLevel();var c=h.absolutePos(new BlockPos(1,195,1));
        var p=FallenSceneTests.arena(l,c);
        var d=PatrolData.get(l);var events=d.events;
        var cp=new ChunkPos(c).toLong();
        var rule=l.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING);
        boolean saved=rule.get();
        rule.set(true,l.getServer());
        try{
            for(int type:new int[]{1,2,9}){
                var site=FallenSceneTests.venue(c,switch(type){case 1->"5B";case 2->"1B";default->"7A";},type);
                d.sites.put(site.id(),site);d.loadedSites.put(cp,site);
                h.assertTrue(events.request(l,d,p,site),"valid approach "+type);
                var run=events.at(site.id());
                h.assertTrue(events.request(l,d,p,site)&&run==events.at(site.id()),"repeat request shares notice");
                for(int i=0;i<30;i++)events.tick(l,d);
                h.assertTrue(run.state.getInt("Wave")==0,"no deployment during notice");
                for(int wave=1;wave<=3;wave++){
                    events.tick(l,d);
                    h.assertTrue(run.state.getInt("Wave")==wave,"wave missing "+type+"/"+wave);
                    var mobs=l.getEntitiesOfClass(Mob.class,new AABB(c).inflate(32,6,32),
                            m->m.getPersistentData().getCompound("D2Squad").hasUUID("Id")&&run.id.equals(m.getPersistentData().getCompound("D2Squad").getUUID("Id")));
                    int expected=switch(type){case 1->wave==3?5:4;case 2->wave+2;default->wave==3?4:5;};
                    h.assertTrue(mobs.size()==expected,"composition "+type+"/"+wave);
                    for(var m:mobs){
                        m.setLastHurtByPlayer(p);m.setHealth(0);m.remove(Entity.RemovalReason.KILLED);
                    }
                    h.assertTrue(run.contribution(p.getUUID())>0,"credit linked to confirmed deaths");
                    if(wave<3){
                        events.tick(l,d);
                        h.assertTrue(run.state.getInt("Wave")==wave,"no instant respawn");
                        // Advance only this test's ledger time, without changing world time.
                        FallenSceneTests.allowNextWave(l,run.id);
                    }
                }
                events.tick(l,d);
                h.assertTrue(events.at(site.id())==null&&!events.request(l,d,p,site),"win releases venue with cooldown");
                d.sites.remove(site.id());d.loadedSites.remove(cp);
            }
        }finally{rule.set(saved,l.getServer());p.discard();d.loadedSites.remove(cp);}
        h.succeed();
    }
}
