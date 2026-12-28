package com.atlanticpho.destiny2mod.enemy.fallen;

import com.atlanticpho.destiny2mod.patrol.*;
import com.atlanticpho.destiny2mod.patrol.PatrolData.Site;
import com.atlanticpho.destiny2mod.patrol.PublicEvents.*;
import java.util.*;
import java.util.function.BiPredicate;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Mob;

/** Combat formations for defense, extraction guards and supply interception. */
public final class FallenActivity implements PublicEvents.Driver {
    private FallenActivity(){}
    public static void install(PublicEvents events){
        var driver=new FallenActivity();
        for(int type:new int[]{1,2,9})events.register(type,driver);
    }
    @Override public boolean eligible(ServerLevel l,Site s,BiPredicate<ServerLevel,BlockPos> permitted){
        return FallenEncounters.available(l,s)&&s.entrances().size()>=2
                &&(s.event()==1||s.targets().size()==3);
    }
    private static BlockPos surface(ServerLevel l,BlockPos seed){
        // Search the local clearing in two-block increments, keeping the three zones distinct.
        for(int r=0;r<=6;r+=2)for(int x=-r;x<=r;x+=2)for(int z=-r;z<=r;z+=2){
            if(Math.max(Math.abs(x),Math.abs(z))!=r)continue;
            var p=landing(l,seed.offset(x,0,z));
            if(p!=null)return p;
        }
        return null;
    }
    private static BlockPos landing(ServerLevel l,BlockPos seed){
        // Follow the terrain at each search centre, never dig or place a foundation.
        for(int step=0;step<=16;step++){
            var p=seed.above((step&1)==0?-(step/2):(step+1)/2);
            if(!FallenPlacement.footing(l,p)||!PatrolService.clear(l,p))continue;
            boolean ok=true;
            for(int x=-2;x<=2&&ok;x++)for(int z=-2;z<=2;z++){
                boolean supported=false;
                for(int h=-1;h<=1;h++){
                    var foot=p.offset(x,h,z);
                    if(FallenPlacement.allowed(l,foot)&&PatrolService.clear(l,foot)&&FallenPlacement.footing(l,foot)){
                        supported=true;break;
                    }
                }
                if(!supported){ok=false;break;}
            }
            if(ok)return p;
        }
        return null;
    }
    // Loaded walkable cells only. Bound the visit count also when a player has sealed a passage.
    private static boolean approach(ServerLevel l,BlockPos start,BlockPos goal){
        var q=new PriorityQueue<BlockPos>(Comparator.comparingDouble(p->p.distSqr(goal)));
        var visited=new HashSet<BlockPos>();
        visited.add(start);q.add(start);
        for(int n=0;!q.isEmpty()&&n<512;n++){
            var at=q.remove();
            if(at.closerThan(goal,2))return true;
            for(var dir:Direction.Plane.HORIZONTAL)for(int step=0;step<3;step++){
                int dy=step==2?-1:step;
                var p=at.relative(dir).above(dy);
                if(dy==1&&!l.getBlockState(at.above(2)).isAir())continue;
                if(dy==-1&&!l.getBlockState(p.above(2)).isAir())continue;
                if(!visited.add(p)||!FallenPlacement.footing(l,p)||!PatrolService.clear(l,p)||!FallenPlacement.allowed(l,p))continue;
                q.add(p);break;
            }
        }
        return false;
    }
    private static BlockPos entry(ServerLevel l,Site s,BlockPos objective,int wave){
        var units=FallenFormations.wave(s,wave);
        if(s.event()!=1&&!FallenEncounters.plan(l,s,objective,units).isEmpty())return objective;
        if(s.event()==2)return null;
        for(int j=0;j<s.entrances().size();j++){
            var p=s.entrances().get((wave+j)%s.entrances().size());
            if(s.event()==9&&!p.closerThan(objective,16))continue;
            if(approach(l,p,objective)&&!FallenEncounters.plan(l,s,p,units).isEmpty())return p;
        }
        return null;
    }
    @Override public boolean prepare(ServerLevel l,Site s,Session run){
        var previous=s.beacon();
        for(int i=0;i<3;i++){
            var objective=s.event()==1?s.beacon():s.targets().get(i);
            if(s.event()==2)objective=surface(l,objective);
            if(objective==null||!FallenPlacement.allowed(l,objective)
                    ||s.event()!=1&&!approach(l,previous,objective))return false;
            var spawn=entry(l,s,objective,i);
            if(spawn==null)return false;
            run.state.putLong("Entry"+i,spawn.asLong());
            run.state.putLong("Objective"+i,objective.asLong());
            previous=objective;
        }
        return true;
    }
    @Override public Result step(ServerLevel l,Site s,Session run){
        var data=FallenEncounters.get(l);
        var f=data.active.get(run.id);
        int wave=run.state.getInt("Wave");
        if(f!=null){
            if(f.failed)return Result.ABORT;
            if(!f.living.isEmpty()){
                if(f.bar==null)f.bar=new ServerBossEvent(Component.empty(),BossEvent.BossBarColor.BLUE,BossEvent.BossBarOverlay.PROGRESS);
                String title=s.event()==1?"守住巡逻信标":s.event()==2?"清除采集护卫":"以太补给拦截";
                if(s.event()==1){
                    boolean pressure=false;
                    for(var id:f.living)if(l.getEntity(id) instanceof Mob m&&s.beacon().closerToCenterThan(m.position(),4)){pressure=true;break;}
                    int occupied=pressure&&!FallenPlacement.nearby(l,s.beacon(),6)?run.state.getInt("Breach")+1:0;
                    run.state.putInt("Breach",occupied);
                    if(occupied>=15)return Result.LOSS;
                    if(occupied>0)title+=" · 失守倒计时 "+(15-occupied);
                }
                f.bar.setName(Component.literal(title+"  "+wave+"/3 · 剩余 "+f.living.size()+" · "+run.remainingSeconds()+"s"));
                f.bar.setProgress((float)f.living.size()/f.initial);
                FallenEncounters.viewers(l,f);
                return Result.RUNNING;
            }
            if(f.kills!=f.initial)return Result.ABORT;
            if(wave==3)return Result.WIN;
            if(l.getGameTime()<f.next)return Result.RUNNING;
            data.release(l,f);
            run.state.putBoolean("Between",true);
        }else if(wave!=0&&!run.state.getBoolean("Between"))return Result.ABORT;
        if(!FallenPlacement.nearby(l,s.beacon(),96))return Result.RUNNING;
        var entry=BlockPos.of(run.state.getLong("Entry"+wave));
        var home=BlockPos.of(run.state.getLong("Objective"+wave));
        var next=new FallenEncounters.Fight(run.id,s.id(),FallenSquads.Order.EVENT,home,0);
        var from=s.event()==1?entry:wave==0?s.beacon():BlockPos.of(run.state.getLong("Objective"+(wave-1)));
        if(!FallenPlacement.allowed(l,home)||!approach(l,from,home)
                ||s.event()==9&&!entry.equals(home)&&!approach(l,entry,home))return Result.ABORT;
        if(!data.deploy(l,next,s,entry,FallenFormations.wave(s,wave),List.of())){
            int failures=run.state.getInt("Failures")+1;run.state.putInt("Failures",failures);
            return failures>=5?Result.ABORT:Result.RUNNING;
        }
        run.state.putInt("Failures",0);run.state.putInt("Breach",0);
        run.state.putBoolean("Between",false);run.state.putInt("Wave",wave+1);
        String announcement="第 "+(wave+1)+" 波 · 目标 "+home.toShortString();
        for(var player:l.players())if(s.beacon().closerToCenterThan(player.position(),96)&&!player.isSpectator())
            player.sendSystemMessage(Component.literal(announcement));
        return Result.RUNNING;
    }
    @Override public void cleanup(ServerLevel l,Site s,Session run){
        var data=FallenEncounters.get(l);
        var f=data.active.get(run.id);
        if(f!=null)data.release(l,f);
    }
    @Override public int glimmer(Session run,UUID player,int score){return score>0?120:0;}
}
