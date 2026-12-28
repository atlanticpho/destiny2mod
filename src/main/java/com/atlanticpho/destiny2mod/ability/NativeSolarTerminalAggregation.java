package com.atlanticpho.destiny2mod.ability;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/** Unregistered source port of BD4870's per-update grouping and BD1E80's flush order. */
public final class NativeSolarTerminalAggregation<C, R> {
    public static final int ORIGINAL_GROUP_CAPACITY = 6;
    public static final int ORIGINAL_CONTACT_CAPACITY = 12;

    /**
     * C is the original position/direction/contact geometry; R is the complete
     * 64-byte receiver result from 8480D0. Bridges must preserve these values.
     * scaledAmount is BDE2D0's result, not an invented damage amount.
     */
    public record Contact<C, R>(int actorArgument, int materialName, int resourceHandle,
                                R receiver, C geometry, float scaledAmount,
                                float scalar60, boolean admitted50,
                                int originalTag54, int originalSurface58) {
    }

    public record Flush<C, R>(Contact<C, R> first, C representativeGeometry,
                              float summedAmount4C, boolean admitted50,
                              int contactCount64, int groupIndex) {
    }

    public record StoredContact<C, R>(Contact<C, R> contact, int groupIndex) {
    }

    private static final class Group<C, R> {
        private final Contact<C, R> first;

        private float sum;
        private boolean admitted = true;
        private int count;

        private Group(Contact<C, R> first) {
            this.first = first;

        }
    }

    private final List<Group<C, R>> groups = new ArrayList<>(ORIGINAL_GROUP_CAPACITY);
    private final List<StoredContact<C, R>> contacts = new ArrayList<>(ORIGINAL_CONTACT_CAPACITY);

    /**
     * 84DBC0 queries 3FF7 on the contact actor, then parent+3C until a valid
     * definition+24 handle is found. Absent interfaces return -1 from the bridge.
     * The engine actor hierarchy is an input; no default actor/provider is made.
     */
    public static int selectOriginalReceiver(int actor, IntUnaryOperator receiver3FF7,
                                              IntUnaryOperator parent3C) {
        int current = actor;
        var visited = new java.util.HashSet<Integer>();
        while (current != -1 && visited.add(current)) {
            int receiver = receiver3FF7.applyAsInt(current);
            if (receiver != -1) {
                return receiver;
            }
            current = parent3C.applyAsInt(current);
        }
        return -1;
    }

    /**
     * Returns false only for a new seventh group: BD49CC then BD4BBD processes
     * that contact immediately. Existing groups still accumulate at capacity.
     */
    public boolean appendOriginal(Contact<C, R> contact) {
        int index = 0;
        while (index < groups.size()) {
            Contact<C, R> first = groups.get(index).first;
            if (first.actorArgument() == contact.actorArgument()
                    && first.materialName() == contact.materialName()
                    && first.resourceHandle() == contact.resourceHandle()) {
                break;
            }
            index++;
        }
        if (index == groups.size()) {
            if (groups.size() == ORIGINAL_GROUP_CAPACITY) {
                return false;
            }
            groups.add(new Group<>(contact));
        }
        Group<C, R> group = groups.get(index);
        group.sum += contact.scaledAmount();
        group.count++;
        group.admitted &= contact.admitted50();
        if (contacts.size() < ORIGINAL_CONTACT_CAPACITY) {
            contacts.add(new StoredContact<>(contact, index));
        }
        return true;
    }

    /** BD1E80 calls BD4D30 in insertion order after every target update completes. */
    public List<Flush<C, R>> originalFlushRequests() {
        List<Flush<C, R>> result = new ArrayList<>(groups.size());
        for (int i = 0; i < groups.size(); i++) {
            Group<C, R> group = groups.get(i);
            result.add(new Flush<>(group.first, group.first.geometry(),
                    group.sum, group.admitted, group.count, i));
        }
        return List.copyOf(result);
    }

    /** BD2140's subsequent BDA4A0 pass uses the separately retained contacts. */
    public List<StoredContact<C, R>> originalStoredContacts() {
        return List.copyOf(contacts);
    }
}
