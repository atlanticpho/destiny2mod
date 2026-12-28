import com.atlanticpho.destiny2mod.client.animation.GuardianActionSequence;

/** Frozen pre-fix evidence using the real production acceptance state. */
public final class GuardianGlobalStopBaselineChecks {
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
    public static void main(String[] args){
        var oldStop=new GuardianActionSequence();
        require(oldStop.accept(6,100,26,100,0),"positive: A begins");
        require(oldStop.accept(3,101,28,101,6),"positive: B replaces A");
        boolean staleStopEndsB=oldStop.acceptsStop(0);
        require(staleStopEndsB,"baseline reproduces old unowned stop ending replacement");
        var sameTick=new GuardianActionSequence();
        require(sameTick.accept(6,200,26,200,0)&&sameTick.accept(3,200,28,200,6),"positive: same-tick transition");
        boolean sameTickStopEndsB=sameTick.acceptsStop(200);
        require(sameTickStopEndsB,"baseline reproduces same-tick unowned stop ending B");
        var delayed=new GuardianActionSequence();
        require(delayed.acceptsStop(0),"baseline receives cancel first");
        boolean canceledStartRevives=delayed.accept(6,300,26,301,0);
        require(canceledStartRevives,"baseline reproduces canceled delayed START resurrection");
        var sameKind=new GuardianActionSequence();
        require(sameKind.accept(6,400,26,400,0),"positive: first same-kind instance");
        boolean secondSameTickKindRejected=!sameKind.accept(6,400,26,400,6);
        require(secondSameTickKindRejected,"baseline cannot distinguish a legitimate second instance from a duplicate");
        System.out.println("BASELINE stale_stop_ends_replacement="+staleStopEndsB+" same_tick_stop_ends_replacement="+sameTickStopEndsB
            +" canceled_late_start_revives="+canceledStartRevives+" distinct_same_tick_same_kind_unrepresentable="+secondSameTickKindRejected);
        System.out.println("PASS GuardianGlobalStopBaselineChecks: 4 reproduced pre-fix defects and positive starts; not a fixed-behavior PASS");
    }
}
