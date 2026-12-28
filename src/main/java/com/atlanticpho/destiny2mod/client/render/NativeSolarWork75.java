package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarLocalEvent;
import java.nio.ByteBuffer;
import java.util.Objects;

/** Original B7BD start18486A0. Typed publication is queued; no synchronous event53 assumption. */
final class NativeSolarWork75 extends NativeSolarSequenceOwner.Callbacks {
    record Definition(int sequence,int workIndex,int sourceOffset,int eventId) {}
    /** EDA6F0 reads sequence24;10F12A0 resolves B0, then falls back to sequence2C. */
    record Owner(int actor24,int resolvedActorB0,int actor2C) {}
    interface Scene extends NativeSolarLocalEvent.Scene {
        Owner originalSequenceOwner(Definition source);
    }
    private final Definition definition;
    private final Scene scene;
    NativeSolarWork75(Definition source,Scene actualScene) {
        definition=Objects.requireNonNull(source);scene=Objects.requireNonNull(actualScene);
    }
    boolean start() {
        Owner owner=Objects.requireNonNull(scene.originalSequenceOwner(definition));
        return NativeSolarLocalEvent.start(definition.eventId(),owner.actor24(),
                NativeSolarLocalEvent.selectedActor(owner.resolvedActorB0(),owner.actor2C()),scene);
    }
    @Override int slots(){return START;}
    NativeSolarSequenceOwner.Callbacks callbacks(){return this;}
    @Override void start08(int i,NativeSolarWorkClock.State s,float v){start();}
}
