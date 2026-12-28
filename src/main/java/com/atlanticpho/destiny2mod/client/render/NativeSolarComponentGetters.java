package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/** Actual root/player/phase float4 getter business rules. Unregistered. */
final class NativeSolarComponentGetters {
    private NativeSolarComponentGetters() {}

    private static NativeSolarMcActorGraphBridge.Sample scalar(float value,boolean polling) {
        return new NativeSolarMcActorGraphBridge.Sample(
                NativeSolarNamedGraph.Vec4.broadcastBits(Float.floatToRawIntBits(value)),polling);
    }

    /** 2E05 logical fields, supplied after its real initializer/protected-value decoding. */
    static final class AbilityState {
        private float logical2C0;
        private int signedMode6F0;
        private boolean polling963;
        AbilityState(float actualLogical2C0,int actualSignedMode6F0,boolean actual963) {
            storeOriginal2C0(actualLogical2C0);storeOriginal6F0(actualSignedMode6F0);polling963=actual963;
        }
        void storeOriginal2C0(float decodedOriginalValue) { logical2C0=decodedOriginalValue; }
        void storeOriginal6F0(int originalByte) { signedMode6F0=(byte)originalByte; }
        void storeOriginal963(boolean value) { polling963=value; }
        NativeSolarMcActorGraphBridge.Sample originalB049B0() { return scalar(logical2C0,polling963); }
        NativeSolarMcActorGraphBridge.Sample originalB05580() { return scalar((float)signedMode6F0,false); }
        void bind(NativeSolarGraphProperties properties,int component,int runtime) {
            properties.bindOriginalComponentGetter(component,runtime,0xB049B0,this::originalB049B0);
            properties.bindOriginalComponentGetter(component,runtime,0xB05580,this::originalB05580);
        }
    }

    /** 661A10 resolves the actual selected365B/365E definition; a failed type/query returnsnull. */
    record ResolvedPhase(float duration124) {}
    static NativeSolarMcActorGraphBridge.Getter original6646F0(Supplier<ResolvedPhase> actual661A10) {
        Objects.requireNonNull(actual661A10);
        return () -> {
            ResolvedPhase phase=actual661A10.get();
            if(phase==null)return scalar(0.0f,false);
            return scalar(phase.duration124(),phase.duration124()>0.0f);
        };
    }

    /** Original active player-pool row identity18 and flags40, in its actual bit-iterator order. */
    record PlayerRecord(long identity18,int flags40) {}
    static final class PlayerContext {
        private long token8C;
        private final Supplier<List<PlayerRecord>> actualActivePlayers;
        PlayerContext(long actualToken8C,Supplier<List<PlayerRecord>> originalPoolOrder) {
            token8C=actualToken8C;actualActivePlayers=Objects.requireNonNull(originalPoolOrder);
        }
        /** Actual16EA8D0/context publication, never a Minecraft UUID-derived replacement. */
        void storeOriginal8C(long actualToken) { token8C=actualToken; }
        NativeSolarMcActorGraphBridge.Sample original851E80() {
            if(token8C==0)return scalar(0.0f,false); //16119F0 tests the zero token before querying the pool.
            for(PlayerRecord player:actualActivePlayers.get())
                if(player.identity18()==token8C)return scalar((float)(player.flags40()&1),false);
            return scalar(0.0f,false); // Actual16119F0 miss, not an absent graph getter.
        }
    }

    interface TeamQueries {
        /** Actual55AEE0 logical local-player identity; -1 is its original invalid branch. */
        int actualLocalPlayer();
        int original848090(int ownerEntity2C);
        int originalPlayerEntity4(int localPlayer);
        int originalCD0F70(int localPlayerEntity);
        int original1650210(int ownerTeam,int localTeam);
    }
    static final class TeamState {
        private final int entity2C;
        private float cached50;
        private final TeamQueries queries;
        TeamState(int actualEntity2C,int originalCached50Bits,TeamQueries actualQueries) {
            entity2C=actualEntity2C;cached50=Float.intBitsToFloat(originalCached50Bits);
            queries=Objects.requireNonNull(actualQueries);
        }
        void storeOriginal50(float value) { cached50=value; }
        NativeSolarMcActorGraphBridge.Sample original082BD0() {
            float value=cached50;
            if(value==-1.0f) {
                int player=queries.actualLocalPlayer();
                if(player==-1)value=2.0f;
                else {
                    //82550 calls848090 before resolving the player's entity/team.
                    int ownerTeam=queries.original848090(entity2C);
                    int playerEntity=queries.originalPlayerEntity4(player);
                    int localTeam=queries.originalCD0F70(playerEntity);
                    value=(float)queries.original1650210(ownerTeam,localTeam);
                }
            }
            return scalar(value,false);
        }
    }

    /** BDE350 reads only the first actually present target record. */
    record TargetRecord(int flags160,float value30Z,float value19C) {}
    static NativeSolarMcActorGraphBridge.Getter originalBDE350(Supplier<List<TargetRecord>> actualTargets220) {
        Objects.requireNonNull(actualTargets220);
        return () -> {
            List<TargetRecord> targets=List.copyOf(actualTargets220.get());
            if(targets.isEmpty())return scalar(0.0f,false);
            TargetRecord first=targets.getFirst();
            boolean positive=(first.flags160()&(1<<13))!=0&&first.value19C()>first.value30Z();
            // The current immutable XYZ mask isFFFFFFFF and w=0; no packed-float approximation is used.
            return scalar(positive?1.0f:0.0f,positive);
        };
    }
}
