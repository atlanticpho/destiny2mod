package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import java.util.Objects;

/** Original AAADA0/AAAF20/AAAC70 request state; no playback or invented socket fallback. */
final class NativeSolarAudioPlacement implements NativeSolarWork6.Placement {
    record WeakOwner(int actualId,long allocation) {}
    interface Scene {
        int originalEntityMainOwner4C(int actualEntity);
        /**278370's actual result, including -1 on an absent attachment. */
        int originalAttachment278370(int actualEntity);
        /**635DF0 index0 fills interface38; null is an actual query miss. */
        Object originalPoseInterface635DF0(int actualEntity);
    }
    final int sourceEntity;
    final int mode13B;
    private WeakOwner owner110;
    final WeakOwner owner118;
    final int attachment120;
    final Object poseInterface38;
    final NativeSolarRoutes.Socket socket20;
    private NativeSolarAudioPlacement(int entity,int mode,WeakOwner owner,int attachment,
                                     Object poseInterface,NativeSolarRoutes.Socket socket) {
        sourceEntity=entity;mode13B=mode;owner118=owner;attachment120=attachment;
        poseInterface38=poseInterface;socket20=socket;
    }
    @Override public void originalAudioOwnerAab000(WeakOwner owner) {
        owner110=Objects.requireNonNull(owner);
    }
    WeakOwner originalAudioOwner110() { return owner110; }
    static NativeSolarAudioPlacement actor(int entity,NativeSolarActorState.Registry actors,Scene scene) {
        Objects.requireNonNull(scene);var owner=actors.require(scene.originalEntityMainOwner4C(entity));
        return new NativeSolarAudioPlacement(entity,3,new WeakOwner(owner.sourceId(),owner.allocation()),
                scene.originalAttachment278370(entity),scene.originalPoseInterface635DF0(entity),null);
    }
    static NativeSolarAudioPlacement socket(int entity,int name,NativeSolarActorState.Registry actors,
                                            Scene scene,NativeSolarSockets sockets) {
        Objects.requireNonNull(scene);var selected=sockets.selectOriginalAudioSocket(entity,name);
        if(selected==null) {
            //AAADA0 defaults remain intact;18C148A deliberately ignores AAAC70's false return.
            return new NativeSolarAudioPlacement(entity,255,null,-1,null,null);
        }
        var owner=actors.require(selected.componentOwner());
        return new NativeSolarAudioPlacement(entity,4,new WeakOwner(owner.sourceId(),owner.allocation()),
                scene.originalAttachment278370(entity),scene.originalPoseInterface635DF0(entity),selected.socket());
    }
    /** A real MC pose adapter selected the authored socket name. This follows the
     * successful source mode4 path; it must not be used as a missing-socket fallback. */
    static NativeSolarAudioPlacement socketFromMc(int entity,int actualComponentOwner,
            NativeSolarActorState.Registry actors,Scene scene,NativeSolarRoutes.Socket actualSocket) {
        var owner=actors.require(actualComponentOwner);
        if(owner.originalEntity2C()!=entity)throw new IllegalArgumentException("MC audio socket owner belongs to another entity");
        return new NativeSolarAudioPlacement(entity,4,new WeakOwner(owner.sourceId(),owner.allocation()),
                scene.originalAttachment278370(entity),scene.originalPoseInterface635DF0(entity),Objects.requireNonNull(actualSocket));
    }
}
