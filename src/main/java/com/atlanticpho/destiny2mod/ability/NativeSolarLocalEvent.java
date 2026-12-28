package com.atlanticpho.destiny2mod.ability;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

/** Original work75/B7BD start18486A0, message schemaB789. Unregistered. */
public final class NativeSolarLocalEvent {
    public static final int ORIGINAL_MESSAGE_SCHEMA = 0x8080b789;

    public record Message(int originalHandle, ByteBuffer originalPayload) {
        public Message {
            if (originalHandle == -1 || originalPayload == null || originalPayload.isReadOnly() || originalPayload.limit() < 48)
                throw new IllegalArgumentException("Actual allocated48-byte B789 message required");
            originalPayload=originalPayload.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        }
    }

    /** Actual entity header consumed by3BA780; weakIdentity is294BE0(entity+C). */
    public record Recipient(int originalEntity, int flags4, int mainOwner4C, long weakIdentity) {}

    public interface Scene {
        /**16124C0 active local player lookup; source absent handle is -1. */
        int localPlayer();
        /**Actual local-player record+78; source absent recipient is -1. */
        int messageRecipient(int originalLocalPlayer);
        Recipient originalRecipientEntity(int originalRecipient);
        /**644880 ->DD570 ->DD0E0: query actual admitted component message declarations. */
        boolean originalTypedReceiverAvailable(int originalMainOwner4C, int originalMessageSchema);
        /**144D2E0 mode0: allocate/clear the declared payload, then original typed constructor when required.
         * The arena also stores144D710(owner), recipient kind2/weak identity, flags0 and the B789 type. */
        Message allocateOriginal144d2e0(Recipient actualRecipient, int originalOwnerActor,
                int originalMessageSchema, int originalInitializationMode, int originalRecipientKind,
                int originalFlags);
        /**3BA780's concrete source admission. Missing support produces no queued message. */
        default Message allocate(int originalRecipient, int originalOwnerActor) {
            Recipient recipient=Objects.requireNonNull(originalRecipientEntity(originalRecipient));
            if(recipient.originalEntity()!=originalRecipient)
                throw new IllegalArgumentException("Typed message recipient identity changed");
            if((recipient.flags4()&0x01000000)==0||recipient.mainOwner4C()==-1
                    ||!originalTypedReceiverAvailable(recipient.mainOwner4C(),ORIGINAL_MESSAGE_SCHEMA))return null;
            return allocateOriginal144d2e0(recipient,originalOwnerActor,ORIGINAL_MESSAGE_SCHEMA,0,2,0);
        }
        /**D6A30(owner) then294BE0. Preserve all8 original weak-reference bytes. */
        long ownerWeakReference(int originalOwnerActor);
        /**294BE0(selected actor). */
        long actorWeakReference(int originalActor);
        /**1453920 actual actor world position float4, including its absent-actor branch. */
        float[] actorPosition(int originalActor);
        /**144D900 typed publication to the allocated recipient. */
        void publish(Message originalMessage);
    }

    private NativeSolarLocalEvent() {}

    /**10F12A0's owned selectorFF: resolve ownerB0 weak ref, else owner2C. */
    public static int selectedActor(int resolvedOriginalOwnerB0, int originalOwner2C) {
        return resolvedOriginalOwnerB0 != -1 ? resolvedOriginalOwnerB0 : originalOwner2C;
    }

    /**
     * Current three declarations have selectorFF and hashes61F76DE3/7C8F92B8.
     * Source event fields are hashes, not resource tags. The original allocator
     * owns payload initialization; this method writes exactly the source fields.
     */
    public static boolean start(int eventId, int originalOwnerActor,
                                int originalSelectedActor, Scene scene) {
        Objects.requireNonNull(scene);
        int localPlayer = scene.localPlayer();
        if (localPlayer == -1) return false;
        int recipient = scene.messageRecipient(localPlayer);
        if (recipient == -1) return false;
        Message message = scene.allocate(recipient, originalOwnerActor);
        if (message == null) return false; //Original3BA780 returned handle-1.
        ByteBuffer payload = message.originalPayload();
        long owner=scene.ownerWeakReference(originalOwnerActor),actor=scene.actorWeakReference(originalSelectedActor);
        float[] position = scene.actorPosition(originalSelectedActor);
        if (position == null || position.length != 4)
            throw new IllegalArgumentException("Original actor position float4 required");
        payload.putInt(0, eventId);
        payload.putLong(4, owner);
        payload.putLong(0x0c, actor);
        for (int lane = 0; lane < 4; lane++) payload.putFloat(0x20 + lane * 4, position[lane]);
        scene.publish(message);
        return true;
    }
}
