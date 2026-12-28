package com.atlanticpho.destiny2mod.client.animation;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.NoSuchElementException;

/** Pure collection-contract checks; no model, animation clock or game is started. */
public final class DiscreteTrackArrayChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void expect(Class<? extends RuntimeException> type,Runnable work,String message){
        try{work.run();}catch(RuntimeException error){check(type.isInstance(error),message+": "+error);return;}
        throw new AssertionError(message+": no exception");
    }
    private static List<Integer> values(DiscreteTrackArray tracks){var values=new ArrayList<Integer>();tracks.forEach(values::add);return values;}
    public static void main(String[] args){
        var tracks=new DiscreteTrackArray();var empty=tracks.iterator();
        check(!empty.hasNext(),"Empty track array has no element");
        expect(NoSuchElementException.class,empty::next,"Empty iterator follows the Iterator exhaustion contract");
        tracks.ensureCapacity(3);
        check(tracks.assignNewTrack(1)==0&&tracks.assignNewTrack(0)==1&&tracks.assignNewTrack(2)==2,"Track identities follow allocation order");
        check(tracks.assignNewTrack(1)==3,"A second track retains its independent identity");
        check(values(tracks).equals(List.of(1,0,3,2)),"Iteration follows track-line order and insertion order within a line");
        var iterator=tracks.iterator();while(iterator.hasNext())iterator.next();
        expect(NoSuchElementException.class,iterator::next,"Exhausted iterator follows the same contract");
        expect(UnsupportedOperationException.class,()->tracks.getByIndex(1).add(9),"Public track lines cannot bypass allocation");
        var changed=tracks.iterator();tracks.assignNewTrack(2);
        expect(ConcurrentModificationException.class,changed::hasNext,"hasNext rejects a structurally changed track array");
        expect(ConcurrentModificationException.class,changed::next,"next rejects a structurally changed track array");
        tracks.ensureTrackAmount(1,3);
        check(tracks.getByIndex(1).equals(List.of(0,3,5)),"ensureTrackAmount adds only the missing independent track");
        var stable=tracks.iterator();tracks.ensureTrackAmount(1,3);
        check(stable.hasNext(),"An already satisfied amount does not invalidate the iterator");
        System.out.println("PASS DiscreteTrackArrayChecks: "+checks+" checks");
    }
}
