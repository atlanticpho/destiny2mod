package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarLocalEvent;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

/** MC typed message arena for the three Work75 declarations. Does not attach the
 * unrelated C2FF3C candidate to the player or reinterpret selector17 as selector16.
 * A recipient exists only while an actual MC B789 consumer is registered. */
final class NativeSolarMcLocalEvents {
    private record Pending(int recipient,long allocation,NativeSolarLocalEvent.Message message) {}
    private final NativeSolarActorScene actors;
    private final IntSupplier localPlayer;
    private final Map<Integer,Consumer<NativeSolarLocalEvent.Message>> receivers=new HashMap<>();
    private final Map<Integer,Pending> allocated=new HashMap<>();
    private final ArrayDeque<Pending> published=new ArrayDeque<>();
    private int nextHandle=1;
    NativeSolarMcLocalEvents(NativeSolarActorScene actualActors,IntSupplier actualLocalSourcePlayer) {
        actors=Objects.requireNonNull(actualActors);localPlayer=Objects.requireNonNull(actualLocalSourcePlayer);
    }
    void bindMcReceiver(int entity,Consumer<NativeSolarLocalEvent.Message> receiver) {
        var actor=actors.actors().require(entity);
        if(receivers.putIfAbsent(entity,Objects.requireNonNull(receiver))!=null)throw new IllegalArgumentException("B789 receiver already published");
        actor.storeOriginalFlags4(actor.flags4()|0x01000000);
    }
    void retireMcReceiver(int entity) {
        receivers.remove(entity);var actor=actors.actors().require(entity);
        actor.storeOriginalFlags4(actor.flags4()&~0x01000000);
        published.removeIf(p->p.recipient==entity);allocated.values().removeIf(p->p.recipient==entity);
    }
    NativeSolarWork75.Scene forSequence(NativeSolarChildActors.Node node,NativeSolarActorScene.Sequence routes) {
        return new NativeSolarWork75.Scene() {
            @Override public NativeSolarWork75.Owner originalSequenceOwner(NativeSolarWork75.Definition source) {
                if(source.sequence()!=routes.originalSequence())throw new IllegalArgumentException("Work75 crossed sequence");
                return new NativeSolarWork75.Owner(node.actor().sourceId(),routes.originalSelectedEntity(),node.originalEntity2C());
            }
            @Override public int localPlayer(){return localPlayer.getAsInt();}
            @Override public int messageRecipient(int player){return receivers.containsKey(player)?player:-1;}
            @Override public NativeSolarLocalEvent.Recipient originalRecipientEntity(int entity) {
                var actor=actors.actors().require(entity);
                return new NativeSolarLocalEvent.Recipient(entity,actor.flags4(),actors.originalEntityMainOwner4C(entity),weak(entity));
            }
            @Override public boolean originalTypedReceiverAvailable(int owner,int schema) {
                return schema==NativeSolarLocalEvent.ORIGINAL_MESSAGE_SCHEMA
                        &&receivers.containsKey(actors.actors().require(owner).originalEntity2C());
            }
            @Override public NativeSolarLocalEvent.Message allocateOriginal144d2e0(NativeSolarLocalEvent.Recipient recipient,
                    int owner,int schema,int mode,int kind,int flags) {
                if(schema!=NativeSolarLocalEvent.ORIGINAL_MESSAGE_SCHEMA||mode!=0||kind!=2||flags!=0)
                    throw new IllegalArgumentException("Unexpected source B789 allocation");
                actors.actors().require(owner);
                var message=new NativeSolarLocalEvent.Message(nextHandle++,ByteBuffer.allocate(48).order(ByteOrder.LITTLE_ENDIAN));
                allocated.put(message.originalHandle(),new Pending(recipient.originalEntity(),
                        actors.actors().require(recipient.originalEntity()).allocation(),message));
                return message;
            }
            @Override public long ownerWeakReference(int owner){return weak(actors.actors().require(owner).originalEntity2C());}
            @Override public long actorWeakReference(int entity){return weak(entity);}
            @Override public float[] actorPosition(int entity) {
                if(entity==-1)return new float[]{0,0,0,1};
                return actors.originalEntityPose(entity).positionScale();
            }
            @Override public void publish(NativeSolarLocalEvent.Message message) {
                var entry=Objects.requireNonNull(allocated.remove(message.originalHandle()),"Unallocated MC typed message");
                if(entry.message!=message)throw new IllegalArgumentException("Message handle changed");published.add(entry);
            }
        };
    }
    /** Called once by the whole owner after sequence callbacks, preserving publication order. */
    void frame() {
        int snapshot=published.size();
        for(int i=0;i<snapshot;i++) {
            var entry=published.removeFirst();var receiver=receivers.get(entry.recipient);
            if(receiver!=null&&actors.actors().resolveOriginal(entry.recipient,entry.allocation)!=null)receiver.accept(entry.message);
        }
    }
    private long weak(int entity) {
        if(entity==-1)return -1L;
        var actor=actors.actors().require(entity);
        return Integer.toUnsignedLong(entity)|(actor.allocation()&0xffffffffL)<<32;
    }
    void close(){allocated.clear();published.clear();receivers.clear();}
}
