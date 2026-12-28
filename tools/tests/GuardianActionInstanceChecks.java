import com.atlanticpho.destiny2mod.client.animation.GuardianActionSequence;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;

/** Checks the production receiver state machine. No alternate acceptance implementation. */
public final class GuardianActionInstanceChecks {
    private static int checks;
    private static long id(long cast,long publication){return GuardianActionIdentity.of(cast,publication);}
    private static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
    private static boolean start(GuardianActionSequence s,int action,long identity){return s.acceptOwned(action,100,30,105,0,identity);}
    public static void main(String[] args){
        var s=new GuardianActionSequence();
        check(start(s,6,id(1,1)),"positive old throw");
        check(start(s,6,id(2,2)),"same-tick same-kind fresh throw is distinct");
        check(!s.acceptsOwnedStop(id(1,1),id(2,2)),"old STOP must not end fresh same-kind action");
        check(s.acceptsOwnedStop(id(2,2),id(2,2)),"positive matching STOP remains effective");
        check(!start(s,6,id(2,2)),"canceled duplicate cannot revive");
        s=new GuardianActionSequence();
        check(!s.acceptsOwnedStop(id(3,5),0),"STOP first has no current model to end");
        check(!start(s,6,id(3,5)),"STOP first retires delayed START");
        check(!start(s,15,id(3,4)),"STOP first also retires earlier stage");
        check(start(s,6,id(4,6)),"positive independent fresh cast after cancel");
        s=new GuardianActionSequence();
        check(start(s,38,id(10,10)),"positive older glide");
        check(start(s,6,id(11,11)),"positive newer throw");
        check(s.acceptsOwnedStop(id(11,11),id(11,11)),"throw stop ends its own visual");
        check(start(s,39,id(10,12)),"older glide can legally publish landing after newer throw stops");
        check(!start(s,38,id(10,10)),"older glide stage cannot roll landing backward");
        s=new GuardianActionSequence();
        check(start(s,5,id(12,20)),"positive lift");
        check(s.acceptsOwnedStop(id(12,20),id(12,20)),"positive lift stop");
        check(start(s,6,id(13,21)),"unrelated already-published START delayed behind lift STOP is accepted");
        check(!s.acceptsOwnedStop(id(12,20),id(13,21)),"duplicate lift STOP cannot cancel unrelated action");
        s=new GuardianActionSequence();
        check(start(s,14,id(20,30)),"positive charge");
        check(start(s,15,id(20,31)),"same cast release advances");
        check(!start(s,14,id(20,30)),"late charge must not roll back release");
        check(!start(s,15,id(20,31)),"duplicate release must not replay");
        check(s.acceptsOwnedStop(id(20,31),id(20,31)),"positive cancel entire staged cast");
        check(!start(s,15,id(20,31)),"late release cannot resurrect cancel");
        s=new GuardianActionSequence();
        check(s.acceptsClear(id(30,40)),"positive force clear before any START");
        check(!start(s,6,id(29,39)),"clear-before-START retires pre-barrier cast");
        check(!start(s,15,id(29,41)),"clear retires old cast regardless of hypothetical later stage publication");
        check(start(s,6,id(31,42)),"positive post-barrier fresh cast");
        check(!s.acceptsClear(id(30,40)),"late old lifecycle clear cannot end newer cast");
        check(s.resumeOwned(6,100,30,110,id(31,42)),"new tracking entity resumes original unexpired packet/time");
        check(!s.resumeOwned(6,100,30,130,id(31,42)),"expired tracking packet cannot restart");
        check(s.acceptsOwnedStop(id(31,42),id(31,42)),"tracking packet remains cancelable");
        check(!s.resumeOwned(6,100,30,110,id(31,42)),"tracking replacement cannot bypass STOP tombstone");
        check(!start(new GuardianActionSequence(),6,0),"identity-zero historical Java fixture is refused by production receiver");
        check(!start(new GuardianActionSequence(),6,-1),"negative identity is invalid");
        s=new GuardianActionSequence();
        check(s.acceptOwned(33,100,5,102,0,id(40,50)),"positive server-authorized storm attack");
        check(s.acceptsClear(id(41,51)),"positive lifecycle clear after storm attack");
        check(s.acceptOwned(33,0,5,2,36,id(42,52)),"fresh server-authorized storm attack survives world-clock reset and previous hold kind");
        check(!s.acceptOwned(33,0,5,2,33,id(42,52)),"duplicate storm attack still rejected by publication identity");
        s=new GuardianActionSequence();
        check(s.acceptOwned(10,100,30,100,0,id(50,60)),"actual Fists startup accepted");
        check(s.acceptOwned(13,130,330,130,10,id(50,61)),"remaining paid lifetime is accepted without a receiver-side duration cap");
        check(s.resumeOwned(13,130,330,459,id(50,61)),"long-lived idle resumes before its original expiry");
        check(!s.resumeOwned(13,130,330,460,id(50,61)),"long-lived idle still expires at the published boundary");
        check(s.acceptsOwnedStop(id(50,61),id(50,61)),"long-lived idle retains normal STOP ownership");
        check(!s.resumeOwned(13,130,330,150,id(50,61)),"long-lived idle cannot revive after STOP");
        check(!s.acceptOwned(13,150,0,150,0,id(51,62)),"zero lifetime is still invalid");
        check(!s.acceptOwned(13,150,-1,150,0,id(51,62)),"negative lifetime is still invalid");
        s=new GuardianActionSequence();
        long putAway=id(64,70);
        check(s.awaitingStart(putAway,false),"held parent can arrive before its put-away START");
        check(s.acceptOwned(262,100,4,103,0,putAway),"late observer accepts the last published tick");
        check(!s.awaitingStart(putAway,false),"same actor cannot await a second copy");
        check(s.awaitingStart(putAway,true)&&s.resumeOwned(262,100,4,103,putAway),"replacement actor can join the same parent and publication");
        check(!s.resumeOwned(262,100,4,104,putAway),"tracking replay expires at the original duration");
        check(s.acceptsOwnedStop(putAway,putAway)&&!s.awaitingStart(putAway,true),"STOP retires pending replay too");
        s=new GuardianActionSequence();
        s.acceptsOwnedStop(putAway,0);
        check(!s.awaitingStart(putAway,false),"parent arriving after an early STOP cannot await matching START");
        s=new GuardianActionSequence();
        s.acceptsClear(id(65,71));
        check(!s.awaitingStart(putAway,true),"world or paid lifecycle CLEAR rejects a delayed parent");
        s=new GuardianActionSequence();
        check(start(s,38,id(66,72))&&s.awaitingStart(id(63,73),false),"a newer publication can belong to an older cast");
        long max=id(GuardianActionIdentity.MAX_CAST,GuardianActionIdentity.MAX_PUBLICATION);
        check(max==Long.MAX_VALUE&&GuardianActionIdentity.valid(max),"positive VAR_LONG maximum has no signed overflow");
        check(GuardianActionIdentity.cast(max)==GuardianActionIdentity.MAX_CAST&&GuardianActionIdentity.publication(max)==GuardianActionIdentity.MAX_PUBLICATION,"maximum components roundtrip");
        for(long[] bad:new long[][]{{0,1},{1,0},{GuardianActionIdentity.MAX_CAST+1,1},{1,GuardianActionIdentity.MAX_PUBLICATION+1}}){
            boolean refused=false;try{id(bad[0],bad[1]);}catch(IllegalArgumentException expected){refused=true;}
            check(refused,"overflow/zero cannot alias a valid identity");
        }
        System.out.println("PASS GuardianActionInstanceChecks: "+checks+" production state-machine assertions");
    }
}
