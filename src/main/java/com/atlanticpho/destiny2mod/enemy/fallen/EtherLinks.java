package com.atlanticpho.destiny2mod.enemy.fallen;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;

/** Transient world entity IDs. No save data or global entity references. */
final class EtherLinks {
    private final FallenUnitEntity eye;
    final int[] target=new int[3];

    EtherLinks(FallenUnitEntity eye){this.eye=eye;}

    private static int owner(Mob ally){
        if(ally instanceof FallenInfantryEntity a)return a.etherId;
        if(ally instanceof ShankEntity a)return a.etherId;
        if(ally instanceof FallenUnitEntity a&&a.kind.role==FallenUnitEntity.Role.OVERLOAD)return a.etherId;
        return -1;
    }
    private static void owner(Mob ally,int id){
        if(ally instanceof FallenInfantryEntity a){a.etherId=id;a.syncWard();}
        if(ally instanceof ShankEntity a){a.etherId=id;a.syncWard();}
        if(ally instanceof FallenUnitEntity a){a.etherId=id;a.syncWard();}
    }
    private boolean holds(Mob ally){
        for(int id:target)if(id==ally.getId())return true;
        return false;
    }
    static boolean protectedFrom(Mob ally,DamageSource hit){
        int id=owner(ally);
        if(id<=0||hit.getEntity()==null||hit.is(DamageTypeTags.BYPASSES_INVULNERABILITY))return false;
        return ally.level().getEntity(id) instanceof FallenUnitEntity src&&src.links!=null
                &&src.isAlive()&&!src.isNoAi()&&src.links.holds(ally)&&src.distanceToSqr(ally)<=100
                &&(src.champion==null||!src.champion.stunned())&&src.getSensing().hasLineOfSight(ally);
    }
    void clear(){
        for(int i=0;i<target.length;i++)if(target[i]!=0)release(i);
    }
    private void release(int i){
        if(eye.level().getEntity(target[i]) instanceof Mob a&&owner(a)==eye.getId())owner(a,0);
        eye.link(i,target[i]=0);
    }
    private boolean available(Mob a){
        int id=owner(a);
        if(id<0||!a.isAlive()||eye.distanceToSqr(a)>81)return false;
        if(id!=0&&eye.level().getEntity(id) instanceof FallenUnitEntity u&&u.isAlive()&&u.links!=null&&u.links.holds(a))return false;
        return eye.getSensing().hasLineOfSight(a);
    }
    void update(){
        int phase=eye.tickCount+eye.getId();
        if(phase%5!=0)return;
        int empty=0;
        for(int i=0;i<target.length;i++){
            if(target[i]!=0&&(!(eye.level().getEntity(target[i]) instanceof Mob ally)
                    ||!ally.isAlive()||eye.distanceToSqr(ally)>100||!eye.getSensing().hasLineOfSight(ally)))release(i);
            if(target[i]==0)empty++;
        }
        if(empty==0||phase%20!=0)return;
        for(var a:eye.level().getEntitiesOfClass(Mob.class,eye.getBoundingBox().inflate(9),this::available)){
            for(int i=0;i<target.length;i++)if(target[i]==0){
                owner(a,eye.getId());
                eye.link(i,target[i]=a.getId());
                break;
            }
            if(--empty==0)break;
        }
    }
}