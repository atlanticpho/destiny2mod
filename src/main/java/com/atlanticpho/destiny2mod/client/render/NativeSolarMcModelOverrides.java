package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarOwnedWorkCallbacks;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** MC allocations for the three source Work5 instances and their four-slot
 * model consumers. Source selection/priority/material ids remain unchanged.
 * An MC model must be explicitly bound; sharing an Entity carrier does not
 * manufacture a9436 provider for every virtual component owner. */
final class NativeSolarMcModelOverrides implements NativeSolarOwnedWorkCallbacks.Bridge5,NativeSolarModelOverrides.Pool {
    record Model(int entity,int componentOwner,int componentTag,NativeSolarModelOverrides.State state) {
        Model { Objects.requireNonNull(state); }
    }
    private final NativeSolarActorScene actors;
    private final Map<Integer,NativeSolarModelOverrides.Entry> entries=new LinkedHashMap<>();
    private final Map<Integer,List<Model>> models=new LinkedHashMap<>();
    private int nextHandle=1;
    NativeSolarMcModelOverrides(NativeSolarActorScene actualActors) { actors=Objects.requireNonNull(actualActors); }
    void bindMcModel(int entity,int owner,int componentTag) {
        if(actors.actors().require(owner).originalEntity2C()!=entity)throw new IllegalArgumentException("MC model owner differs");
        var rows=models.computeIfAbsent(entity,x->new ArrayList<>());
        for(var row:rows)if(row.componentOwner()==owner&&row.componentTag()==componentTag)
            throw new IllegalArgumentException("MC model provider is already bound");
        //These are MC adapter slots, initially empty by construction. They are
        //not claimed as reconstructed native9432 constructor bytes.
        rows.add(new Model(entity,owner,componentTag,new NativeSolarModelOverrides.State(
                new int[4],new int[]{-1,-1,-1,-1})));
    }
    List<Model> models(int entity,boolean attachments) {
        if(!attachments)return models.getOrDefault(entity,List.of());
        List<Model> result=new ArrayList<>(models.getOrDefault(entity,List.of()));
        for(var attached:models.entrySet())if(attached.getKey()!=entity)
                for(var model:attached.getValue())if(actors.actors().require(model.entity()).parent3C()==entity)result.add(model);
        return result;
    }
    java.util.Collection<List<Model>> modelGroups() { return models.values(); }
    private void bindActualMcSurface(int entity) {
        var carrier=actors.originalMcColliderForEntity(entity);
        if(!(carrier instanceof net.minecraft.client.player.AbstractClientPlayer))return;
        int owner=actors.originalEntityMainOwner4C(entity);
        for(var row:models.getOrDefault(entity,List.of()))if(row.componentTag()==0)return;
        bindMcModel(entity,owner,0); // Explicit MC posed-surface provider, not an extracted9436 component.
    }
    boolean hasActiveMcSurface(net.minecraft.world.entity.Entity carrier) {
        Integer entity=actors.originalEntityForMcCollider(carrier);if(entity==null)return false;
        for(var row:models.getOrDefault(entity,List.of()))
            if(row.componentTag()==0&&row.state().hasOccupiedSlot())return true;
        return false;
    }
    @Override public int allocateOriginalPoolEntry() {
        if(nextHandle==Integer.MAX_VALUE)throw new IllegalStateException("MC model effect identity exhausted");
        return nextHandle++;
    }
    @Override public void storeOriginalPoolEntry(int handle,int resource,int owner,int work) {
        actors.actors().require(owner);
        if(entries.putIfAbsent(handle,new NativeSolarModelOverrides.Entry(handle,
                NativeSolarModelOverrideSources.source(resource),owner,work))!=null)
            throw new IllegalArgumentException("MC material effect identity was stored twice");
    }
    @Override public NativeSolarModelOverrides.Entry originalEntry(int handle) {
        return Objects.requireNonNull(entries.get(handle),"MC material effect was retired or never stored");
    }
    @Override public void original344010(int handle,int entity,boolean attachments) {
        if(handle==-1)return;
        originalEntry(handle);
        bindActualMcSurface(entity);
        for(Model model:models(entity,attachments))model.state().appendOriginal(handle,0,0,this);
    }
    @Override public void original3442D0(int handle,int entity,boolean attachments) {
        for(Model model:models(entity,attachments))model.state().removeOriginal(handle);
    }
    @Override public void original294000(int handle) { entries.remove(handle); }
    void retireMcOwner(int owner) {
        for(var iterator=models.values().iterator();iterator.hasNext();){
            var rows=iterator.next();
            int kept=0;
            for(int i=0;i<rows.size();i++){
                var model=rows.get(i);
                if(model.componentOwner()!=owner)rows.set(kept++,model);
            }
            for(int i=rows.size()-1;i>=kept;i--)rows.remove(i);
            if(rows.isEmpty())iterator.remove();
        }
        for(var it=entries.values().iterator();it.hasNext();)if(it.next().componentOwner24()==owner)it.remove();
    }
    void clear() { models.clear();entries.clear(); }
}
