package com.atlanticpho.destiny2mod.client.animation;

/** Exercises shared ADS progress, stalled frames and reversal without a GPU. */
public final class AdsTransitionCheck {
    static float rendered;
    static ObjectAnimationRunner pose(float x) {
        var animation=new ObjectAnimation("fixture");
        var channel=new ObjectAnimationChannel(ObjectAnimationChannel.ChannelType.TRANSLATION) {
            @Override public float[] getResult(float time) { return new float[]{x,0,0}; }
        };
        channel.node="gun";channel.content.keyframeTimeS=new float[]{0};
        channel.addListener(new AnimationListener() {
            public void update(float[] value,boolean blend){rendered=value[0];}
            public float[] initialValue(){return new float[]{0,0,0};}
            public ObjectAnimationChannel.ChannelType getType(){return channel.type;}
        });
        animation.addChannel(channel);return new ObjectAnimationRunner(animation);
    }
    static void near(float expected){if(Math.abs(rendered-expected)>.00001)throw new AssertionError(rendered+" != "+expected);}
    public static void main(String[] args)throws Exception {
        var hip=pose(0);var ads=pose(10);double[] clock={.25};
        hip.transition(ads,1_000_000_000);hip.setTransitionClock(()->clock[0]);hip.update(false);near(2.5f);
        hip.setTransitionProgressNs(900_000_000);hip.update(false);near(2.5f);
        clock[0]=.6;hip.update(false);near(6);
        hip.transition(pose(0),1_000_000_000);clock[0]=0;hip.setTransitionClock(()->clock[0]);hip.update(false);near(6);
        clock[0]=.5;hip.update(false);near(3);
        clock[0]=1;hip.update(false);if(hip.isTransitioning())throw new AssertionError("ADS did not finish");
        hip=pose(0);hip.transition(ads,1_000_000_000);hip.setTransitionProgressNs(500_000_000);
        var fraction=ObjectAnimationRunner.class.getDeclaredMethod("transitionFraction");fraction.setAccessible(true);
        if(Math.abs((float)fraction.invoke(hip)-.9375f)>1e-6)throw new AssertionError("Legacy easing changed");
        hip.setTransitionProgressNs(1_100_000_000);hip.update(false);
        if(hip.isTransitioning())throw new AssertionError("A late render frame must finish the transition");
        System.out.println("ADS_TRANSITION_PASS shared clock, frame stalls, reversal continuity, legacy easing");
    }
}
