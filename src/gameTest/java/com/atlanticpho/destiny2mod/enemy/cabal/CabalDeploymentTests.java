package com.atlanticpho.destiny2mod.enemy.cabal;

import com.atlanticpho.destiny2mod.world.quarry.CabalPosts;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.FakePlayer;
import static com.atlanticpho.destiny2mod.enemy.cabal.CabalDuty.Role.*;

public final class CabalDeploymentTests {
    private static List<CabalEntity> units(ServerLevel l,CabalPosts p,CabalDuty.Role role){
        return l.getEntitiesOfClass(CabalEntity.class,new AABB(p.site().beacon()).inflate(180),
                e->e.duty!=null&&e.duty.site.equals(p.site().id())&&(role==null||e.duty.role==role));
    }
    public static boolean check(ServerLevel l,CabalPosts p){
        var s=p.site();var d=CabalDefense.get(l);
        var dummy=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"CabalProbe"));
        dummy.setPos(Vec3.atBottomCenterOf(s.beacon().above(31)));l.addNewPlayer(dummy);
        try{
            long now=l.getGameTime();
            d.populate(l,p,now);
            var w=d.watches.get(s.id());
            int n=p.size();
            var guards=units(l,p,GUARD);
            int guns=units(l,p,GUN).size(),patrol=units(l,p,PATROL).size();
            boolean ok=w!=null&&guards.size()==(5<<n)&&guns==n&&patrol==(n==0?2:n*5);
            int landed=0,flights=0;
            var checked=new HashSet<UUID>();
            if(w!=null&&!guards.isEmpty()){
                guards.getFirst().hurt(l.damageSources().playerAttack(dummy),1);
                d.populate(l,p,now+99);
                ok&=w.enemy!=null;
                ok&=w.waves==0&&units(l,p,CARRIER).isEmpty();
                for(int i=0;i<n;i++){
                    d.populate(l,p,now+100+300*i);
                    var ships=units(l,p,CARRIER);
                    if(ships.size()!=1){ok=false;continue;}
                    var ship=ships.getFirst();
                    ok&=ship.profile.kind()==(n==1?CabalRegistry.Kind.DROP_POD:CabalRegistry.Kind.HARVESTER);
                    System.out.println("[CabalArrival] "+s.variant()+" wave="+i+" landing="+ship.blockPosition().subtract(BlockPos.of(s.id().getMostSignificantBits())));
                    flights++;
                    if(n==1)for(int tick=1;tick<=70;tick++)ship.dropStep(tick);
                    else for(int tick=0;tick<170&&!ship.isRemoved();tick++){
                        ship.customServerAiStep();ship.move(MoverType.SELF,ship.getDeltaMovement());
                    }
                    ok&=ship.isRemoved();
                    for(var unit:units(l,p,RELIEF)){
                        if(!checked.add(unit.getUUID()))continue;
                        for(int t=0;t<60&&unit.duty.descending;t++){
                            unit.customServerAiStep();unit.move(MoverType.SELF,unit.getDeltaMovement());
                        }
                        if(unit.isAlive()&&!unit.duty.descending&&l.noCollision(unit,unit.getBoundingBox())
                            &&l.getBlockCollisions(unit,unit.getBoundingBox().move(0,-.1,0)).iterator().hasNext())landed++;
                    }
                    if(i==0&&n==2){
                        d.populate(l,p,now+399);
                        ok&=w.waves==1&&units(l,p,CARRIER).isEmpty();
                    }
                }
                ok&=landed==(n==0?0:n==1?3:8);
                var restored=CabalDefense.load(d.save(new CompoundTag(),l.registryAccess()),l.registryAccess());
                restored.populate(l,p,now+800);
                ok&=restored.watches.get(s.id()).members.equals(w.members)&&units(l,p,CARRIER).isEmpty()
                    &&units(l,p,null).size()==w.members.size()+(n==0?0:n==1?3:8);
            }
            System.out.printf("[CabalSite] %s/%d guards=%d guns=%d patrol=%d flights=%d relief=%d checks=%d mask=%d ok=%s%n",
                s.variant(),s.id().getLeastSignificantBits()&3,guards.size(),guns,patrol,flights,
                units(l,p,RELIEF).size(),landed,w==null?0:w.deployed,ok);
            return ok;
        }finally{
            for(var mob:units(l,p,null))mob.discard();
            d.watches.remove(s.id());dummy.discard();
        }
    }
}
