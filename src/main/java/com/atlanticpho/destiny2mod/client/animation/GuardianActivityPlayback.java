package com.atlanticpho.destiny2mod.client.animation;

/** Two live request slots from 245114 715C70 -> 713BD0/7176F0 -> 714050.
 * The previous request's weight starts at one and decreases by 5*dt. Request
 * class (108C550/B83450), not slot age, selects the primary/secondary group.
 * The caller owns request selection and each request's independent clip clock. */
public final class GuardianActivityPlayback<T> {
    private T current,previous;
    private int currentClass,previousClass;
    private float previousWeight;
    private double observed=Double.NaN;
    public void select(T request,int activityClass,double seconds){
        advance(seconds);
        previous=current;previousClass=currentClass;previousWeight=current==null?0:1;
        current=request;currentClass=activityClass;
    }
    public void advance(double seconds){
        if(!Double.isNaN(observed)&&seconds>observed&&previous!=null){
            previousWeight=Math.max(0,previousWeight-5*(float)(seconds-observed));
            if(previousWeight<=0.0001f){previous=null;previousWeight=0;previousClass=0;}
        }
        if(Double.isNaN(observed)||seconds>observed)observed=seconds;
    }
    public T current(){return current;}
    public T previous(){return previous;}
    public int currentClass(){return currentClass;}
    public int previousClass(){return previousClass;}
    public float currentWeight(){return current==null?0:1-previousWeight;}
    public float previousWeight(){return previousWeight;}
    /** B5E740 uses secondary weight before per-group normalization. */
    public float secondaryWeight(){return Math.clamp((currentClass==2?currentWeight():0)+(previousClass==2?previousWeight:0),0,1);}
}
