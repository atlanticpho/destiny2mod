import com.atlanticpho.destiny2mod.client.animation.GuardianActionSequence;
import com.atlanticpho.destiny2mod.client.animation.GuardianGlideOverlayState;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;

/** Actual production overlay state and Sequence together; no duplicate playback implementation. */
public final class GuardianGlideOverlayChecks {
    private static int checks;
    private record Motion(long start,int duration,String clip){}
    private static final class SameEntityId {
        private final int id;SameEntityId(int id){this.id=id;}
        @Override public boolean equals(Object x){return x instanceof SameEntityId e&&e.id==id;}
        @Override public int hashCode(){return id;}
    }
    private static void check(boolean value,String label){if(!value)throw new AssertionError(label);checks++;}
    private static long id(int cast,int pub){return GuardianActionIdentity.of(cast,pub);}
    private static GuardianGlideOverlayState<Motion> cover(Object owner,Object world,Motion m){var s=new GuardianGlideOverlayState<Motion>();check(s.cover(owner,world,38,false,m.start(),m.duration(),id(2,2),6,id(4,4),m),"known normal glide is covered by independent throw");return s;}
    public static void main(String[] args){
        Object owner=new SameEntityId(8),replacement=new SameEntityId(8),world=new Object(),otherWorld=new Object();var m=new Motion(100,90,"storm_jump");
        var sequence=new GuardianActionSequence();check(sequence.acceptOwned(38,100,90,100,0,id(2,2)),"real Sequence accepts original glide");check(sequence.acceptOwned(6,108,26,108,38,id(4,4)),"real Sequence accepts independent throw");var s=cover(owner,world,m);
        check(s.activeFor(owner,world,134,true),"base survives full throw duration");check(sequence.acceptsOwnedStop(id(4,4),id(4,4)),"valid early/natural top stop targets actual top");var restored=s.take(owner,world,134,true);check(restored==m&&restored.start()==100&&restored.duration()==90&&restored.clip().equals("storm_jump"),"restore exact original motion and deadline at elapsed34");check(!s.present(),"take only once");check(!sequence.acceptOwned(38,100,90,134,38,id(2,2)),"local restoration does not lower wire publication high-water");check(sequence.acceptOwned(6,140,26,140,38,id(5,5)),"new real throw still accepts after restoration");check(!sequence.acceptsOwnedStop(id(4,4),id(5,5)),"old ended top cannot stop a fresh cast");
        s=cover(owner,world,m);s.retireStop(id(2,2));check(s.take(owner,world,125,true)==null,"covered base STOP prevents fallback");
        s=cover(owner,world,m);s.retireStop(id(7,9));check(s.take(owner,world,125,true)==m,"other cast STOP preserves fallback");
        s=cover(owner,world,m);s.retireStop(id(2,8));check(!s.present(),"base later phase STOP retires entire same cast");
        sequence=new GuardianActionSequence();sequence.acceptOwned(38,100,90,100,0,id(2,2));sequence.acceptOwned(6,108,26,108,38,id(4,4));s=cover(owner,world,m);check(!sequence.acceptsClear(id(3,3)),"barrier older than live top cannot end top");s.retireClear(id(3,3));check(!s.present(),"same intermediate barrier does retire covered older base");check(!sequence.acceptsOwnedStop(id(2,2),id(4,4)),"old base stop does not stop current top");
        s=cover(owner,world,m);s.retireClear(id(1,1));check(s.take(owner,world,134,true)==m,"barrier older than base preserves original motion");
        s=cover(owner,world,m);var base=s.take(owner,world,134,true);check(base==m&&!sequence.acceptsClear(id(3,3))&&GuardianGlideOverlayState.retiredBy(id(2,2),id(3,3)),"restored base still clears although ledger remembers newer top");check(!GuardianGlideOverlayState.retiredBy(id(5,5),id(3,3)),"same barrier cannot clear fresh actual visual");
        s=cover(owner,world,m);check(s.activeFor(owner,world,189,true),"original deadline minus one stays live");check(s.take(owner,world,190,true)==null,"original90 deadline never restarts after overlay");
        s=cover(owner,world,m);check(owner.equals(replacement)&&!s.activeFor(replacement,world,120,true),"same entity ID equals does not share retained state");check(s.take(replacement,world,120,true)==null&&s.present(),"retired owner's callback cannot consume replacement state");check(s.take(owner,world,120,true)==m,"legitimate exact owner remains allowed");
        s=cover(owner,world,m);check(s.take(owner,otherWorld,120,true)==null&&!s.present(),"same player changing world retires old-world motion");
        s=cover(owner,world,m);check(s.take(owner,world,120,false)==null&&!s.present(),"lifecycle-ineligible actor never restores or retains motion");
        s=cover(owner,world,m);s.clear();check(s.take(owner,world,120,true)==null,"reset/logout leaves no candidate");
        s=new GuardianGlideOverlayState<>();check(s.cover(owner,world,38,true,100,90,id(2,2),6,id(4,4),m)&&s.take(owner,world,190,true)==null,"independent throw preserves the original super glide deadline");check(s.cover(owner,world,39,false,100,3,id(2,2),6,id(4,4),m)&&s.current(owner,world,102,true)==m&&s.take(owner,world,103,true)==null,"finite exit is covered only through its remaining lifetime");check(s.cover(owner,world,38,false,100,90,id(2,2),14,id(4,4),m)&&s.take(owner,world,120,true)==m,"independent melee can cover the same movement instance");check(!s.cover(owner,world,38,false,100,90,id(2,2),6,id(2,3),m),"same-cast phase must not become independent base fallback");check(!s.cover(owner,world,38,false,100,90,0,6,id(4,4),m),"legacy identity0 cannot enter production overlay");
        System.out.println("PASS GuardianGlideOverlayChecks: "+checks+" assertions; normal38/independent6 lifecycle and actual production Sequence, not all action composition");
    }
}
