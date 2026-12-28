package com.atlanticpho.destiny2mod.ability;
/** One press yields exactly one gesture, including clicks wholly between two ticks. */
public final class MeleeInput {
    public static final int HOLD_TICKS=6,NONE=0,TAP=4,HOLD=2;
    private int ticks;
    public int update(boolean down,boolean clicked,boolean enabled){
        if(!enabled){ticks=0;return NONE;}
        if(down){ticks++;return ticks==HOLD_TICKS?HOLD:NONE;}
        boolean tap=ticks>0&&ticks<HOLD_TICKS||ticks==0&&clicked;ticks=0;return tap?TAP:NONE;
    }
}
