package com.atlanticpho.destiny2mod.patrol;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** Persisted task membership and transient loaded stations have different lifetimes. */
public final class PatrolMembershipChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    public static void main(String[] args){
        var data=new PatrolData();var owner=UUID.randomUUID();var site=UUID.randomUUID();
        data.sites.put(site,new PatrolData.Site(site,BlockPos.ZERO,BlockPos.ZERO,BlockPos.ZERO,BlockPos.ZERO,BlockPos.ZERO));
        var task=new PatrolData.Task(owner,site,0);data.tasks.put(owner,task);
        var member=UUID.randomUUID();var station=UUID.randomUUID();task.members.add(member);task.portal=UUID.randomUUID();data.loadedStations.add(station);
        var tag=new CompoundTag();tag.putUUID(PatrolService.TASK_TAG,task.id);tag.putUUID("D2PatrolOwner",owner);
        check(PatrolService.task(data,tag)==task,"Actual owner and task identity must resolve the same authoritative task");
        var wrongOwner=tag.copy();wrongOwner.putUUID("D2PatrolOwner",UUID.randomUUID());
        check(PatrolService.task(data,wrongOwner)==null,"Task tag cannot transfer membership to another owner");
        var replacement=tag.copy();replacement.putUUID(PatrolService.TASK_TAG,UUID.randomUUID());
        check(PatrolService.task(data,replacement)==null,"An old task identity cannot join its owner's replacement task");
        var missingOwner=tag.copy();missingOwner.remove("D2PatrolOwner");
        check(PatrolService.task(data,missingOwner)==null,"Task identity alone is not ownership");
        var saved=data.save(new CompoundTag(),null);var loaded=PatrolData.load(saved,null);
        var restored=loaded.tasks.get(owner);
        check(restored!=null&&restored.members.equals(java.util.Set.of(member)),"Unloaded member UUIDs must survive save/load");
        check(restored.portal.equals(task.portal),"Actual portal UUID must remain authoritative");
        check(loaded.loadedStations.isEmpty(),"Loaded station lookup must be rebuilt from joins, not persistent stale UUIDs");
        check(!saved.contains("LoadedStations"),"Transient lookup must not change the persistent format");
        check(PatrolService.task(loaded,tag)==restored,"Reloaded membership must use the same owner/task association");
        for(var reason:java.util.List.of(Entity.RemovalReason.UNLOADED_TO_CHUNK,Entity.RemovalReason.UNLOADED_WITH_PLAYER,Entity.RemovalReason.CHANGED_DIMENSION)){
            loaded.setDirty(false);
            check(!PatrolService.retireMember(loaded,tag,member,reason)&&restored.members.contains(member),"Non-destroy removal must retain authoritative membership: "+reason);
            check(!loaded.isDirty(),"An unload or dimension transfer must not publish a membership mutation");
        }
        check(!PatrolService.retireMember(loaded,wrongOwner,member,Entity.RemovalReason.DISCARDED)&&restored.members.contains(member),"Permanent removal cannot retire another owner's member");
        check(!PatrolService.retireMember(loaded,replacement,member,Entity.RemovalReason.KILLED)&&restored.members.contains(member),"A stale task cannot retire a replacement task's member");
        check(!PatrolService.retireMember(loaded,tag,UUID.randomUUID(),Entity.RemovalReason.DISCARDED),"A tagged nonmember must not mutate the task");
        check(PatrolService.retireMember(loaded,tag,member,Entity.RemovalReason.DISCARDED)&&restored.members.isEmpty()&&loaded.isDirty(),"A permanently discarded final member must release the wave's membership gate");
        loaded.setDirty(false);
        check(!PatrolService.retireMember(loaded,tag,member,Entity.RemovalReason.KILLED)&&!loaded.isDirty(),"A subsequent death/removal callback must not retire or dirty the same member twice");
        restored.members.add(member);
        check(PatrolService.retireMember(loaded,tag,member,Entity.RemovalReason.KILLED)&&restored.members.isEmpty(),"Confirmed death must use the same permanent membership retirement");
        var afterRemoval=PatrolData.load(loaded.save(new CompoundTag(),null),null);
        check(afterRemoval.tasks.get(owner).members.isEmpty(),"Permanent retirement must survive save/load without resurrecting the member");
        System.out.println("PASS: patrol membership/loaded lookup "+checks+" checks; world=false entities=false");
    }
}
