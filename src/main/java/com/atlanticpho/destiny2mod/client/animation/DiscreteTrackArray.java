package com.atlanticpho.destiny2mod.client.animation;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import javax.annotation.Nonnull;

/** Ordered animation tracks. Runtime update order is rebuilt only when tracks change. */
public class DiscreteTrackArray implements Iterable<Integer> {
    private int top = 0;
    private final ArrayList<IntArrayList> tracks = new ArrayList<>();
    private int modCount = 0;
    private UpdateOrder updateOrder;

    /** A fixed order for one update, including callbacks which add tracks. */
    static final class UpdateOrder {
        final int[] tracks;
        private final IntOpenHashSet included;

        private UpdateOrder(int[] tracks,boolean dense) {
            this.tracks = tracks;
            this.included = dense ? null : new IntOpenHashSet(tracks);
        }

        static UpdateOrder copyOf(Iterable<Integer> source) {
            var tracks = new IntArrayList();
            for (int track : source) tracks.add(track);
            return new UpdateOrder(tracks.toIntArray(),false);
        }

        boolean contains(int track) {
            return included==null ? track>=0 && track<tracks.length : included.contains(track);
        }
    }

    UpdateOrder updateOrder() {
        if (updateOrder == null) {
            // IDs are append-only and dense even when line order differs from
            // allocation order. Keep this snapshot independent of callbacks.
            int[] order = new int[top];
            int at = 0;
            for (var line : tracks) if (line != null) {
                    line.getElements(0,order,at,line.size());
                    at+=line.size();
                }
            updateOrder = new UpdateOrder(order,true);
        }
        return updateOrder;
    }

    public void ensureCapacity(int size) {
        int cap;
        for (int i = cap = this.tracks.size(); i < size; ++i) {
            ++this.modCount;
            this.tracks.add(null);
            this.updateOrder = null;
        }
    }

    public void ensureTrackAmount(int index, int amount) {
        int oldSize;
        if (index >= this.tracks.size()) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + this.tracks.size());
        }
        IntArrayList list = this.tracks.get(index);
        for (int i = oldSize = list == null ? 0 : list.size(); i < amount; ++i) {
            this.assignNewTrack(index);
        }
    }

    public int addTrackLine() {
        ++this.modCount;
        this.tracks.add(null);
        this.updateOrder = null;
        return this.tracks.size() - 1;
    }

    public int assignNewTrack(int index) {
        if (this.top == Integer.MAX_VALUE) {
            throw new RuntimeException("Can't assign new track due to overflow");
        }
        ++this.modCount;
        this.updateOrder = null;
        var line=tracks.get(index);
        if(line==null)tracks.set(index,line=new IntArrayList(1));
        line.add(top);
        return top++;
    }

    public int getTrackLineSize() {
        return this.tracks.size();
    }

    @Nonnull
    public List<Integer> getByIndex(int index) {
        IntArrayList list = this.tracks.get(index);
        if (list == null) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(list);
    }

    @Override
    @Nonnull
    public Iterator<Integer> iterator() {
        return new MyIterator(this.modCount);
    }

    private final class MyIterator implements Iterator<Integer> {
        private final int expected;
        private final int[] order;
        private int cursor;

        MyIterator(int version) {
            expected=version;
            order=updateOrder().tracks;
        }

        @Override public boolean hasNext() {
            if(modCount!=expected)throw new ConcurrentModificationException("Container modified during iteration");
            return cursor<order.length;
        }

        @Override public Integer next() {
            if(!hasNext())throw new NoSuchElementException("No more tracks");
            return order[cursor++];
        }
    }
}
