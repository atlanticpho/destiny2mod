package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarActorSelection;
import java.util.List;
import java.util.Objects;

/** Original17291B0/17296B0 typed children after the actual Work29 target query. Unregistered. */
final class NativeSolarWork29Dispatch {
    record Nested(int definitionOffset,int selector,int condition91b3Offset) {}
    record Component(int tag,int selector,int originalDefinitionOffset) {}
    record Child(int rowOffset,int childOffset,int schema,List<Nested> ancestors,
                 int actorSelector,NativeSolarWork29Actor.Source actor,Component component) {
        Child { ancestors=List.copyOf(ancestors); }
    }
    record Work(int sequence,int workIndex,int definitionOffset,List<Child> children) {
        Work { children=List.copyOf(children); }
    }
    /** Four independent scalars supplied by original17291B0; none is a guessed MC damage value. */
    record Contact(NativeSolarWork29Actor.Contact actor,int sequenceEntity2C,
                   float scalar188,float scalar190,float scalar198,boolean requestFlag1a0) {}
    record ComponentRequest(int sequence,int workIndex,Component source,Contact contact,
                            float scalar118,float scalar120,float scalar130,float scalar138) {}
    interface Scene extends NativeSolarWork29Actor.Scene,NativeSolarWork29Conditions.Queries,
            NativeSolarActorSelection.Queries {
        NativeSolarActorSelection.Context actualSelectionContext();
        float originalSelectorRange10fb30();
        default boolean rejectsSelector1723270(int actualTarget,int selector) {
            return NativeSolarActorSelection.rejects(selector,actualTarget,actualSelectionContext(),
                    originalSelectorRange10fb30(),this);
        }
        default boolean admitsConditionBa38e0(int sequence,int originalDefinitionOffset,
                                             int actualTarget,int sequenceEntity2C) {
            // These three actual91B3 programs address only their first selected entity.
            return NativeSolarWork29Conditions.admits(NativeSolarWork29Sources.condition(sequence,
                    originalDefinitionOffset),actualTarget,this);
        }
        /**172C6B0 ->EDAE80 ->1743100, with original resource/4099 query semantics. */
        void activateOriginalComponent(ComponentRequest request);
    }
    private NativeSolarWork29Dispatch() {}

    static void selectedContact(Work source,Contact contact,NativeSolarWorkClock.SharedRandom random,
                                NativeSolarFloatMath math,Scene scene) {
        Objects.requireNonNull(source);Objects.requireNonNull(contact);Objects.requireNonNull(scene);
        int target=contact.actor().selectedTarget();
        for(var child:source.children()) {
            boolean admitted=true;
            for(var gate:child.ancestors()) {
                // BA38E0 is called even if1723270 rejects; keep that original sampling order.
                boolean rejected=scene.rejectsSelector1723270(target,gate.selector());
                boolean condition=scene.admitsConditionBa38e0(source.sequence(),gate.condition91b3Offset(),
                        target,contact.sequenceEntity2C());
                if(rejected||!condition) { admitted=false;break; }
            }
            if(!admitted)continue;
            if(child.actor()!=null) {
                if(child.actorSelector()!=-1&&scene.rejectsSelector1723270(target,child.actorSelector()))continue;
                NativeSolarWork29Actor.create(child.actor(),contact.actor(),random,math,scene);
            } else {
                Component component=Objects.requireNonNull(child.component());
                if(component.selector()!=-1&&scene.rejectsSelector1723270(target,component.selector()))continue;
                if(component.tag()==-1)continue;
                // All seven frozen component children have30=1,70=1,B0=0. Preserve MULSS by1.
                scene.activateOriginalComponent(new ComponentRequest(source.sequence(),source.workIndex(),
                        component,contact,1.0f*contact.scalar190(),contact.scalar198(),
                        1.0f*contact.actor().scalar(),0.0f));
                //1729D34 passes source+1C8 to EDB040. All six frozen arrays have count0,
                //so EDB080..084 returns before allocating or publishing anything.
            }
        }
    }
}
