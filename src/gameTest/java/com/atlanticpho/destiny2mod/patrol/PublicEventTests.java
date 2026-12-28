package com.atlanticpho.destiny2mod.patrol;

import com.mojang.authlib.GameProfile;
import java.util.*;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class PublicEventTests {
    static final class Script implements PublicEvents.Driver {
        int cleaned;
        public boolean eligible(ServerLevel l,PatrolData.Site s,BiPredicate<ServerLevel,BlockPos> allowed){return true;}
        public PublicEvents.Result step(ServerLevel l,PatrolData.Site s,PublicEvents.Session session){
            return PublicEvents.Result.WIN;
        }
        public void cleanup(ServerLevel l,PatrolData.Site s,PublicEvents.Session session){cleaned++;}
        public int glimmer(PublicEvents.Session session,UUID player,int score){return score;}
    }
    static PatrolData.Site install(PatrolData data,ServerLevel l,BlockPos pos){
        var site=new PatrolData.Site(UUID.randomUUID(),pos,pos.east(),pos.west(),pos.south(),pos.north(),
                "fixture",1,List.of(pos.east(2)),List.of(pos.north(),pos.south(2)));
        for(var a:site.entrances()){
            l.setBlock(a.below(),Blocks.STONE.defaultBlockState(),2);
            l.setBlock(a,Blocks.AIR.defaultBlockState(),2);l.setBlock(a.above(),Blocks.AIR.defaultBlockState(),2);l.setBlock(a.above(2),Blocks.AIR.defaultBlockState(),2);
        }
        data.loadedSites.put(new ChunkPos(pos).toLong(),site);data.sites.put(site.id(),site);
        return site;
    }
    @GameTest(template="empty")
    public static void sharedNoticeResumeAndClaim(GameTestHelper h){
        var l=h.getLevel();var data=new PatrolData();var events=data.events;
        var pos=h.absolutePos(new BlockPos(1,6,1));
        var site=install(data,l,pos);
        var p=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"EventTest"));
        p.setPos(Vec3.atBottomCenterOf(pos));
        if(events.request(l,data,p,site))throw new AssertionError("missing driver started");
        var script=new Script();events.register(1,script);
        events.opportunities(l,data,List.of(p));
        int start=events.save().getCompound("Clocks").getInt(p.getUUID().toString());
        if(start<719||start>1079)throw new AssertionError("12–18 minute active clock");
        events.opportunities(l,data,List.of());
        if(events.save().getCompound("Clocks").getInt(p.getUUID().toString())!=start)throw new AssertionError("offline opportunity drift");
        if(!events.request(l,data,p,site))throw new AssertionError("valid notice rejected "+pos+" spawn "+l.getSharedSpawnPos());
        var run=events.at(site.id());
        if(!events.request(l,data,p,site)||run!=events.at(site.id())||events.credit(data,p,run,1))
            throw new AssertionError("notice must merge without early credit");
        var neighbor=install(data,l,pos.east(16));
        if(events.request(l,data,p,neighbor))throw new AssertionError("overlapping venues");
        for(int i=0;i<30;i++)events.tick(l,data);
        if(!events.credit(data,p,run,17))throw new AssertionError("missing contribution");
        run.state.putInt("Wave",2);
        var restored=PatrolData.load(data.save(new CompoundTag(),l.registryAccess()),l.registryAccess());
        var copy=restored.events.at(site.id());
        if(!copy.id.equals(run.id)||copy.contribution(p.getUUID())!=17||copy.state.getInt("Wave")!=2)
            throw new AssertionError("restore");
        restored.events.register(1,script);
        restored.events.tick(l,restored);restored.events.tick(l,restored);
        var awards=restored.events.save().getList("Awards",Tag.TAG_COMPOUND);
        if(awards.size()!=1||awards.getCompound(0).getInt("Amount")!=17||script.cleaned!=1)
            throw new AssertionError("one pending award per contributor");
        events.exclude("test",(level,point)->point.equals(site.targets().getFirst()));
        events.tick(l,data);
        if(events.at(site.id())!=null||!events.save().getList("Awards",Tag.TAG_COMPOUND).isEmpty()||script.cleaned!=2)
            throw new AssertionError("claim must abort without success reward");
        h.succeed();
    }
}
