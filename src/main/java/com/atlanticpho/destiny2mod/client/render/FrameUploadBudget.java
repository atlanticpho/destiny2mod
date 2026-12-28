package com.atlanticpho.destiny2mod.client.render;

import java.util.function.LongSupplier;

/** A render-thread budget, with no ownership of textures, meshes or jobs.
 * One indivisible submission may cross a limit. Start the next frame with
 * the first owner that missed its turn. No waiting on background futures. */
public final class FrameUploadBudget {
    public interface Work { void advance(FrameUploadBudget slice); }
    private final LongSupplier clock, submitted;
    private final Work[] pending;
    private int next, count, fps;
    private long until, byteStart, byteLimit, chargedNs, chargedBytes;
    private long turns, overruns, maxFrameNs, lastBytes;

    FrameUploadBudget(int lanes, LongSupplier clock, LongSupplier submitted) {
        this.clock=clock;
        this.submitted=submitted;
        pending=new Work[lanes];
    }

    void offer(int lane, Work work) {
        if(pending[lane]==null) count++;
        pending[lane]=work;
    }

    // Mandatory visible base levels are kept atomic. Deduct their cost before
    // granting time to refinements. No owner is retained across frames.
    void charge(long ns,long bytes) {
        chargedNs+=ns;
        chargedBytes+=bytes;
    }

    boolean active(){return count!=0||chargedNs!=0||chargedBytes!=0;}
    public int fps(){return fps;}
    public boolean more(){return clock.getAsLong()-until<0 && submitted.getAsLong()-byteStart<byteLimit;}
    long turns(){return turns;}
    long overruns(){return overruns;}
    long maxFrameNs(){return maxFrameNs;}
    long lastBytes(){return lastBytes;}

    void drain(int target) {
        fps=Math.max(1,target);
        long budget=250_000_000L/fps, quota=Math.max(512L<<10,(240L<<20)/fps);
        long start=clock.getAsLong(), initial=submitted.getAsLong();
        int first=next;
        try {
            for(int i=0;i<pending.length && count>0;i++){
                int lane=(first+i)%pending.length;
                Work work=pending[lane];
                if(work==null)continue;
                long now=clock.getAsLong();
                long remaining=budget-chargedNs-(now-start);
                byteStart=submitted.getAsLong();
                long bytes=quota-chargedBytes-(byteStart-initial);
                if(remaining<=0 || bytes<=0){next=lane;break;}
                until=now+Math.max(1,remaining/count);
                byteLimit=Math.max(1,bytes/count);
                count--;
                next=(lane+1)%pending.length;
                turns++;
                work.advance(this);
            }
        } finally {
            long spent=chargedNs+(clock.getAsLong()-start);
            lastBytes=chargedBytes+submitted.getAsLong()-initial;
            if(spent>budget||lastBytes>quota)overruns++;
            maxFrameNs=Math.max(maxFrameNs,spent);
            reset();
        }
    }

    void reset(){
        java.util.Arrays.fill(pending,null);
        count=0;
        chargedNs=chargedBytes=0;
    }
}
