package com.atlanticpho.destiny2mod.ability;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Common source actor state, separate from a Minecraft carrier or graph resource identity. */
public final class NativeSolarActorState {
    private NativeSolarActorState() {}

    /** Actual9779 storage;0940F0 combines these two runtime buffers with its definition. */
    public static final class TagComponent {
        private final int resourceTag;
        private final int[] runtime30;
        private final int[] runtime68;
        private final int[] definition68;

        public TagComponent(int originalResourceTag, int[] originalRuntime30,
                            int[] originalRuntime68, int[] originalDefinition68) {
            resourceTag = originalResourceTag;
            runtime30 = words(originalRuntime30);
            runtime68 = words(originalRuntime68);
            definition68 = words(originalDefinition68);
        }

        public int resourceTag() { return resourceTag; }
        public int[] runtime30() { return runtime30.clone(); }
        public int[] runtime68() { return runtime68.clone(); }
        public int[] definition68() { return definition68.clone(); }
        /** Actual original callback writes; the registry never manufactures new tags. */
        public void storeOriginalRuntime30(int word, int value) { runtime30[word] = value; }
        public void storeOriginalRuntime68(int word, int value) { runtime68[word] = value; }

        private static int[] words(int[] original) {
            Objects.requireNonNull(original);
            if (original.length != 14) throw new IllegalArgumentException("Original tags require14 words");
            return original.clone();
        }
    }

    public static final class Actor {
        private final int sourceId;
        private final long allocation;
        private final int wrapperTag;
        private final TagComponent tags9779;
        private int flags4;
        private int parent3C;
        private int originalEntity2C;
        private boolean retired;

        private Actor(int actualSourceId, long actualAllocation, int originalFlags4,
                      int originalParent3C, int originalWrapper, TagComponent actualTags, int actualEntity2C) {
            sourceId = actualSourceId; allocation = actualAllocation; flags4 = originalFlags4;
            parent3C = originalParent3C; wrapperTag = originalWrapper; tags9779 = actualTags;
            originalEntity2C = actualEntity2C;
        }
        public int sourceId() { return sourceId; }
        public long allocation() { return allocation; }
        public int wrapperTag() { return wrapperTag; }
        public int flags4() { return flags4; }
        public int parent3C() { return parent3C; }
        public int originalEntity2C() { return originalEntity2C; }
        public boolean retired() { return retired; }
        public TagComponent tags9779() { return tags9779; }
        public void storeOriginalFlags4(int flags) { flags4 = flags; }
        public void storeOriginalParent3C(int parent) { parent3C = parent; }
        public void storeOriginalEntity2C(int entity) { originalEntity2C = entity; }
    }

    /** Shared by actual whole-skill child creation, graph owners and client frame bridges. */
    public static final class Registry {
        private final Map<Integer, Actor> actors = new HashMap<>();

        public Actor publish(int actualSourceId, long actualAllocation, int originalFlags4,
                             int originalParent3C, int originalWrapper, TagComponent actualTags9779) {
            return publish(actualSourceId, actualAllocation, originalFlags4, originalParent3C,
                    originalWrapper, actualTags9779, actualSourceId);
        }
        /** Related component owners keep their separate allocation but target another actual entity2C. */
        public Actor publish(int actualSourceId, long actualAllocation, int originalFlags4,
                             int originalParent3C, int originalWrapper, TagComponent actualTags9779,
                             int actualEntity2C) {
            if (actualSourceId == -1 || actors.containsKey(actualSourceId))
                throw new IllegalArgumentException("Original actor ID must identify a new allocation");
            for (Actor actor : actors.values())
                if (actor.allocation() == actualAllocation)
                    throw new IllegalArgumentException("Source actor allocation is already live");
            Actor actor = new Actor(actualSourceId, actualAllocation, originalFlags4,
                    originalParent3C, originalWrapper, actualTags9779, actualEntity2C);
            actors.put(actualSourceId, actor);
            return actor;
        }

        public Actor require(int actualSourceId) {
            Actor actor = actors.get(actualSourceId);
            if (actor == null || actor.retired())
                throw new IllegalArgumentException("Original actor allocation is not live");
            return actor;
        }

        /** Actual weak identity resolution, including live entities outside the virtual-child container. */
        public Actor resolveOriginal(int actualSourceId,long actualAllocation) {
            Actor actor=actors.get(actualSourceId);
            return actor==null||actor.retired()||actor.allocation()!=actualAllocation?null:actor;
        }

        /**644930: inspect bits10/7/2 on this actor and its actual3C parent chain. */
        public boolean actor644930(int actualSourceId) {
            Actor actor = require(actualSourceId);
            for (int left=actors.size();left>0;left--) {
                if ((actor.flags4() & ((1 << 10) | (1 << 7) | (1 << 2))) != 0) return true;
                if (actor.parent3C() == -1) return false;
                actor = require(actor.parent3C());
            }
            return false;
        }

        /** Null is the proven local977A-query miss; no automatic parent tag inheritance. */
        public TagComponent tags977A(int actualSourceId) { return require(actualSourceId).tags9779(); }

        /** The whole-skill owner retires graph/child links at this same destruction event. */
        public Actor retire(int actualSourceId) {
            Actor actor = require(actualSourceId);
            // MC continuations (notably C304 impact lights) can outlive their moving
            // parent. Preserve their viewer ancestry while the retiring allocation
            // still owns its ID. Both the entity and component rows carry parent3C.
            for (Actor child : actors.values()) {
                if (child.parent3C() == actualSourceId)
                    child.storeOriginalParent3C(actor.parent3C());
            }
            actor.retired = true;
            actors.remove(actualSourceId);
            return actor;
        }
    }
}
