package com.atlanticpho.destiny2mod.client.render;

import java.util.Arrays;

/**
 * Original sorted uint16 active-node list from1647D70/16480D0 and10EA430.
 * Unregistered. Capacity and cursor come from the source sequence owner;
 * this class does not start work, render effects, or admit a skill to testing.
 */
final class NativeSolarActiveNodes {
    private final int[] indices;
    private int count;
    private int cursor;

    NativeSolarActiveNodes(int originalCapacity, int originalCursor) {
        this(originalCapacity, originalCursor, new int[0]);
    }

    /** Restore the actual owner list; clocks do not determine list membership. */
    NativeSolarActiveNodes(int originalCapacity, int originalCursor, int[] originalActiveIndices) {
        if (originalCapacity < 0 || originalCapacity > 0xffff) {
            throw new IllegalArgumentException("Original node capacity must fit uint16");
        }
        requireUint16(originalCursor);
        if (originalActiveIndices.length > originalCapacity) {
            throw new IllegalArgumentException("Original active list exceeds its allocation");
        }
        indices = new int[originalCapacity];
        Arrays.fill(indices, 0xffff);
        int previous = -1;
        for (int index : originalActiveIndices) {
            requireIndex(index);
            if (index <= previous) {
                throw new IllegalArgumentException("Original active indices must be unique and ascending");
            }
            indices[count++] = index;
            previous = index;
        }
        cursor = originalCursor;
    }

    /** 1647D70 keeps unique ascending indices and adjusts the live cursor. */
    void insert(int originalIndex) {
        requireIndex(originalIndex);
        int position = lowerBound(originalIndex);
        if (position < count && indices[position] == originalIndex) return;
        if (count == indices.length) {
            throw new IllegalStateException("Source active-node allocation is exhausted");
        }
        System.arraycopy(indices, position, indices, position + 1, count - position);
        indices[position] = originalIndex;
        count++;
        if (cursor != 0xffff && cursor >= position) cursor = (cursor + 1) & 0xffff;
    }

    /** 16480D0 compacts the list and retains the original uint16 cursor rule. */
    void remove(int originalIndex) {
        requireIndex(originalIndex);
        int position = lowerBound(originalIndex);
        if (position == count || indices[position] != originalIndex) return;
        System.arraycopy(indices, position + 1, indices, position, count - position - 1);
        indices[--count] = 0xffff;
        // The original removal path checks zero, not the insertion sentinel.
        if (cursor != 0 && cursor >= position) cursor = (cursor - 1) & 0xffff;
    }

    /** 10EA430 resets the work cursor, then separately resets the group cursor. */
    void beginFrame() {
        cursor = 0;
    }

    boolean hasCurrent() {
        return cursor < count;
    }

    int current() {
        if (!hasCurrent()) throw new IllegalStateException("No active source node at cursor");
        return indices[cursor];
    }

    /**
     * Advance after callbacks have inserted/removed nodes. Original10EA430
     * skips every remaining index <= the index processed, preventing a newly
     * inserted earlier node from receiving a second update in the same pass.
     */
    void advanceAfter(int processedOriginalIndex) {
        requireIndex(processedOriginalIndex);
        while (cursor < count && indices[cursor] <= processedOriginalIndex) cursor++;
    }

    int count() { return count; }
    int originalCursor() { return cursor; }

    private int lowerBound(int originalIndex) {
        int low = 0;
        int high = count;
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (indices[middle] < originalIndex) low = middle + 1;
            else high = middle;
        }
        return low;
    }

    private static void requireIndex(int value) {
        requireUint16(value);
        if (value == 0xffff) throw new IllegalArgumentException("Source node index is the sentinel");
    }

    private static void requireUint16(int value) {
        if (value < 0 || value > 0xffff) {
            throw new IllegalArgumentException("Source value must be uint16");
        }
    }
}
