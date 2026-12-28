import com.atlanticpho.destiny2mod.client.animation.GuardianActionSequence;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Exercises the actual packet acceptance state, without Minecraft or a renderer. */
public final class GuardianActionOrderingChecks {
    private static int checks;
    private static void check(boolean value,String message){
        checks++;
        if(!value)throw new AssertionError(message);
    }

    public static void main(String[] args){
        var sequence=new GuardianActionSequence();
        check(sequence.accept(6,100,26,100,0),"positive control: original action begins");
        check(sequence.accept(7,100,22,100,6),"positive control: distinct same-tick transition begins");
        check(!sequence.accept(6,100,26,101,7),"replayed earlier same-tick action cannot replace its successor");
        check(!sequence.accept(7,100,22,101,7),"tracking duplicate cannot restart the successor");
        check(sequence.accept(6,101,26,101,7),"positive control: genuinely new instance of the first kind begins");
        check(!sequence.accept(7,100,22,102,6),"older instance cannot replace a new-tick action");

        var timestampedStop=new GuardianActionSequence();
        check(timestampedStop.accept(38,200,90,200,0),"positive control: glide starts");
        check(timestampedStop.acceptsStop(201),"existing event-time stop remains accepted");
        check(timestampedStop.accept(39,201,3,201,0),"positive control: transition in stop event tick remains legal");
        check(!timestampedStop.accept(38,200,90,201,39),"stopped older glide cannot replay");
        check(timestampedStop.acceptsStop(0),"legacy unconditional stop API remains compatible");

        var slide=new GuardianActionSequence();
        check(!slide.acceptsSlideStop(300,0,Long.MIN_VALUE),"early stop has no current pose to end");
        check(!slide.accept(SLIDE,300,18,301,0),"stop-before-start rejects the ended slide");
        check(slide.accept(6,300,26,301,0),"positive control: slide-only stop does not reject a same-tick cast");
        check(slide.accept(SLIDE,302,18,302,6),"positive control: a genuinely later slide starts");
        check(!slide.acceptsSlideStop(300,SLIDE,302),"old slide stop cannot end the new slide");
        check(slide.acceptsSlideStop(302,SLIDE,302),"positive control: exact slide stop ends its own instance");
        check(!slide.accept(SLIDE,302,18,303,0),"tracking resend cannot revive the exactly stopped slide");
        check(!slide.acceptsSlideStop(302,0,Long.MIN_VALUE),"duplicate stop cannot restart a fade");
        check(slide.accept(7,302,22,303,0),"positive control: successor in stopped slide's tick stays legal");
        check(!slide.acceptsSlideStop(302,7,302),"matching tick alone cannot stop a different action");
        check(slide.accept(SLIDE,303,18,303,7),"positive control: fresh instance is accepted after repeated stops");

        // Sequence ownership belongs to a client player instance; a new instance gets a fresh guard.
        var replacement=new GuardianActionSequence();
        check(replacement.accept(SLIDE,300,18,301,0),"positive control: prior actor tombstones do not leak into replacement actors");
        System.out.println("PASS GuardianActionOrderingChecks: "+checks+" checks; actual sequence and instance ordering");
    }
}
