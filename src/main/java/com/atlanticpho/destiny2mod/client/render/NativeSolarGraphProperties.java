package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.List;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;

/** Actual95AF/98D2 getter instances for one component-owner allocation. Unregistered. */
final class NativeSolarGraphProperties {
    /** Original875C/8768 native runtime+20, initialized by1649C30/1649BD0. */
    final class Parameter {
        private final NativeSolarGraphPropertySources.Row source;
        private final NativeSolarNamedGraph.Vec4 originalDefault;
        private NativeSolarNamedGraph.Vec4 value20;

        private Parameter(NativeSolarGraphPropertySources.Row actualSource) {
            source=actualSource;
            originalDefault=source.defaultValue();
            value20=originalDefault;
        }
        NativeSolarNamedGraph.Vec4 originalValue20() { return value20; }
        /** Actual local parameter writer. Publication enables the matching property; it does not sample early. */
        void storeOriginal20(NativeSolarNamedGraph.Vec4 value) {
            Objects.requireNonNull(value);
            if(source.runtimeSchema()==0x80808768)
                value=NativeSolarNamedGraph.Vec4.broadcastBits(value.xBits());
            value20=value;
            if(!bridge.activateOriginalPort(source.port(),true))
                throw new IllegalStateException("Actual local parameter publication port was lost");
        }
        void restoreOriginalDefault20() { storeOriginal20(originalDefault); }
        private NativeSolarMcActorGraphBridge.Sample readOriginal() {
            // Both16CADA0 and16CAD70 copy their value and returnfalse, even after a write.
            return new NativeSolarMcActorGraphBridge.Sample(value20,false);
        }
    }

    private final NativeSolarMcActorGraphBridge bridge;
    private final Map<NativeSolarMcActorGraphBridge.SourcePort,NativeSolarGraphPropertySources.Row> sources;
    private final Map<NativeSolarMcActorGraphBridge.SourcePort,Parameter> parameters=new LinkedHashMap<>();
    private final Map<NativeSolarMcActorGraphBridge.SourcePort,NativeSolarComponentGetters.TeamState> teams=new LinkedHashMap<>();
    private final Map<NativeSolarMcActorGraphBridge.SourcePort,NativeSolarComponentGetters.PlayerContext> playerContexts=new LinkedHashMap<>();
    private final int entity2C;

    NativeSolarGraphProperties(NativeSolarGraphOwner owner) {
        Objects.requireNonNull(owner);bridge=owner.bridge();entity2C=owner.actor().originalEntity2C();
        sources=NativeSolarGraphPropertySources.ports(owner.actor().wrapperTag());
        for(var source:sources.values()) {
            if(source.hasDefault()) {
                Parameter parameter=new Parameter(source);parameters.put(source.port(),parameter);
                bridge.bindOriginalProperty(source.port(),source.channel(),parameter::readOriginal);
            }
        }
    }

    /** Actual32A9 source50 starts-1; the real local-player/team queries remain mandatory. */
    void bindOriginalTeamQueries(NativeSolarComponentGetters.TeamQueries actualQueries) {
        for(var source:sources.values())if(source.runtimeSchema()==0x808032A9) {
            var state=new NativeSolarComponentGetters.TeamState(entity2C,
                    Objects.requireNonNull(source.teamCached50Bits()),actualQueries);
            if(teams.putIfAbsent(source.port(),state)!=null)
                throw new IllegalArgumentException("Original team getter already exists");
            bridge.bindOriginalProperty(source.port(),source.channel(),state::original082BD0);
        }
    }

    /**852490/854AA0 includes reflected initialization; consume the actual completed context8C. */
    void bindOriginalPlayerRecords(Supplier<List<NativeSolarComponentGetters.PlayerRecord>> actualPoolOrder,
                                  ToLongFunction<NativeSolarMcActorGraphBridge.SourcePort> actualInitialized8C) {
        Objects.requireNonNull(actualInitialized8C);
        for(var source:sources.values())if(source.runtimeSchema()==0x808040FF) {
            var state=new NativeSolarComponentGetters.PlayerContext(actualInitialized8C.applyAsLong(source.port()),actualPoolOrder);
            if(playerContexts.putIfAbsent(source.port(),state)!=null)
                throw new IllegalArgumentException("Original player-context getter already exists");
            bridge.bindOriginalProperty(source.port(),source.channel(),state::original851E80);
        }
    }

    NativeSolarComponentGetters.PlayerContext originalPlayerContext(int componentResource,int runtimeOffset) {
        for(var entry:playerContexts.entrySet())
            if(entry.getKey().componentResource()==componentResource&&entry.getKey().runtimeOffset()==runtimeOffset)
                return entry.getValue();
        throw new IllegalArgumentException("Actual player-context component is not assembled");
    }

    NativeSolarComponentGetters.TeamState originalTeamState(int componentResource,int runtimeOffset) {
        for(var entry:teams.entrySet())
            if(entry.getKey().componentResource()==componentResource&&entry.getKey().runtimeOffset()==runtimeOffset)
                return entry.getValue();
        throw new IllegalArgumentException("Actual team component is not assembled");
    }

    Parameter originalParameter(int componentResource,int runtimeOffset) {
        for(var entry:parameters.entrySet())
            if(entry.getKey().componentResource()==componentResource&&entry.getKey().runtimeOffset()==runtimeOffset)
                return entry.getValue();
        throw new IllegalArgumentException("Parameter is not an actual owned875C/8768 instance");
    }

    /** The actual component state owns this getter; source identity is checked before publication. */
    void bindOriginalComponentGetter(int componentResource,int runtimeOffset,int actualGetterRva,
                                     NativeSolarMcActorGraphBridge.Getter actualRuntimeGetter) {
        NativeSolarGraphPropertySources.Row match=null;
        for(var source:sources.values())
            if(source.port().componentResource()==componentResource&&source.port().runtimeOffset()==runtimeOffset
                    &&source.originalGetter()==actualGetterRva) {
                if(match!=null)throw new IllegalArgumentException("Ambiguous original component getter");
                match=source;
            }
        if(match==null||match.originalGetter()!=actualGetterRva||match.hasDefault())
            throw new IllegalArgumentException("Getter does not match the actual native component port");
        bridge.bindOriginalProperty(match.port(),match.channel(),Objects.requireNonNull(actualRuntimeGetter));
    }
}
