package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarB11FAdmission;
import com.atlanticpho.destiny2mod.ability.NativeSolarB11FLifecycle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Actual B11F preadmission against the same live child allocation set. Unregistered. */
final class NativeSolarChildAdmission implements NativeSolarChildActors.Admission {
    interface Queries {
        boolean originalInterface9RejectsKey(int target,int sourceEffectKey);
        boolean original952000OnlyBranch(int target,NativeSolarChildActors.Prepared context);
        boolean original1743860(int target);
        void dirtyOriginalPendingOwner(int actualPendingOwner);
        /** One remaining component at its actual DA1F0 position, with its real rejection result. */
        boolean originalOtherPreinitializer(NativeSolarChildActors.ComponentAllocation actualComponent);
    }
    private final NativeSolarChildActors children;
    private final NativeSolarCreationAuthority authority;
    private final Queries queries;
    private final Map<Integer,List<NativeSolarB11FAdmission.Existing>> external=new LinkedHashMap<>();
    NativeSolarChildAdmission(NativeSolarChildActors actualChildren,NativeSolarCreationAuthority actualAuthority,Queries actualQueries) {
        children=Objects.requireNonNull(actualChildren);authority=Objects.requireNonNull(actualAuthority);
        queries=Objects.requireNonNull(actualQueries);
    }
    void retireExternal(int entity){external.remove(entity);}
    void publishOriginalExternalEffects(int entity,List<NativeSolarB11FAdmission.Existing> actualDbb40Order) {
        children.registry().require(entity);external.put(entity,List.copyOf(actualDbb40Order));
    }
    @Override public boolean admitOriginal(NativeSolarChildActors.Prepared request,int entity,int pendingOwner) {
        request.b11fAdmission.clear();
        for(var component:request.source.components()) {
            if(component.definitionSchema()!=0x8080B11F) {
                if(!queries.originalOtherPreinitializer(new NativeSolarChildActors.ComponentAllocation(
                        request,component,entity,pendingOwner)))return false;
                continue;
            }
            int selected=request.relation20;
            var source=NativeSolarB11FLifecycle.source(component.tag());
            //95B630's invalid selected-actor return precedes its remaining scene queries.
            if(selected==-1)return false;
            boolean reject=queries.originalInterface9RejectsKey(selected,source.effectKey());
            if(reject)return false;
            var input=new NativeSolarB11FAdmission.Input(selected,pendingOwner,children.registry().require(selected).flags4(),
                    false,queries.original952000OnlyBranch(selected,request),queries.original1743860(selected));
            var result=NativeSolarB11FAdmission.preinitialize(component.tag(),input,new NativeSolarB11FAdmission.Scene() {
                @Override public List<NativeSolarB11FAdmission.Existing> orderedOriginalEffects(int target) { return ordered(target); }
                @Override public boolean originalAuthority799720(int owner) { return authority.original799720(owner); }
                @Override public void removeOriginal63C100(int target,int owner) {
                    var node=children.require(owner);
                    if(node.originalEntity2C()!=target)throw new IllegalArgumentException("Effect owner crossed its actual entity");
                    children.retireOriginalComponentOwner(owner);authority.forgetOriginalOwner(owner);
                }
                @Override public void dirtyPendingComponentOwner() { queries.dirtyOriginalPendingOwner(pendingOwner); }
            });
            if(!result.admitted())return false;
            request.admittedOriginalB11F(component.tag(),result);
        }
        return true;
    }
    private List<NativeSolarB11FAdmission.Existing> ordered(int entity) {
        List<NativeSolarB11FAdmission.Existing> result=new ArrayList<>();
        var prior=external.get(entity);
        if(prior!=null)result.addAll(prior);
        for(var owner:children.originalOwnersOfEntity(entity))for(var component:owner.sourceComponents())
            if(component.definitionSchema()==0x8080B11F) {
                var source=NativeSolarB11FLifecycle.source(component.tag());
                result.add(new NativeSolarB11FAdmission.Existing(source.effectKey(),0,owner.actor().sourceId()));
            }
        return result;
    }
}
