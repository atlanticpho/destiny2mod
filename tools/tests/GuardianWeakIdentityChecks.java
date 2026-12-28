import com.atlanticpho.destiny2mod.ability.WeakIdentitySet;
import com.atlanticpho.destiny2mod.ability.WeakIdentityMap;
import com.atlanticpho.destiny2mod.client.animation.GuardianActionSequence;

/** Same equality semantics as Entity: reused IDs must not retire a different player object. */
public final class GuardianWeakIdentityChecks {
    private static final class Actor {
        int id;Actor(int id){this.id=id;}
        @Override public int hashCode(){return id;}
        @Override public boolean equals(Object other){return other instanceof Actor actor&&actor.id==id;}
    }
    private static int checks;
    private static void check(boolean value,String why){checks++;if(!value)throw new AssertionError(why);}
    public static void main(String[] args){
        var retired=new WeakIdentitySet<Actor>();var old=new Actor(42);var respawn=new Actor(42);
        check(old.equals(respawn),"fixture reproduces Minecraft entity equality");
        check(!retired.contains(old),"new set starts empty");retired.add(old);
        check(retired.contains(old),"retired original object is remembered");
        check(!retired.contains(respawn),"same-ID respawn stays legal");retired.add(old);
        check(retired.contains(old)&&!retired.contains(respawn),"repeat retirement does not merge equal actors");
        old.id=99;
        check(retired.contains(old),"changing an entity ID cannot lose its retirement marker");
        retired.add(respawn);check(retired.contains(respawn),"replacement can later be retired independently");
        retired.clear();check(!retired.contains(old)&&!retired.contains(respawn),"server stop resets both identities");
        check(!retired.contains(null),"null is never a retired actor");
        var records=new WeakIdentityMap<Actor,GuardianActionSequence>();
        old.id=respawn.id;
        var first=records.computeIfAbsent(old,ignored->new GuardianActionSequence());
        var second=records.computeIfAbsent(respawn,ignored->new GuardianActionSequence());
        check(first!=second,"same-ID client respawn receives a fresh sequence");
        check(records.computeIfAbsent(old,ignored->{throw new AssertionError("existing factory called");})==first,"original sequence stays stable");
        check(first.accept(22,10,8,10,0),"old object accepts its first action");
        check(second.accept(22,10,8,10,0),"respawn accepts equal-ID equal-time action independently");
        check(!first.accept(22,10,8,10,0),"duplicate protection remains on original object");
        old.id=77;
        check(records.get(old)==first&&records.get(respawn)==second,"entity ID changes cannot move client records");
        records.removeIf((actor,value)->actor==old);
        check(records.get(old)==null&&records.get(respawn)==second,"old cleanup retains replacement sequence");
        var fade=new WeakIdentityMap<Actor,String>();fade.put(old,"old fade");fade.put(respawn,"new fade");
        check(fade.remove(old).equals("old fade")&&fade.get(respawn).equals("new fade"),"old fade removal leaves new equal-ID object intact");
        var recovery=new WeakIdentityMap<Actor,Long>();recovery.put(old,16L);
        check(recovery.getOrDefault(respawn,Long.MIN_VALUE)==Long.MIN_VALUE,"respawn does not inherit old slide recovery");
        recovery.put(respawn,21L);recovery.removeIf((actor,until)->until<=16);
        check(recovery.get(old)==null&&recovery.get(respawn)==21L,"expiry removes only the matching recovery");
        final int[] visited={0};records.forEach((actor,value)->{check(actor==respawn&&value==second,"iteration retains key identity");visited[0]++;});
        check(visited[0]==1,"iteration visits each live entry once");
        records.clear();check(records.get(respawn)==null,"logout clears client records");
        check(fade.get(null)==null&&fade.remove(null)==null,"absent null lookups remain safe");
        System.out.println("PASS GuardianWeakIdentityChecks: "+checks+" checks; equal-ID actors stay distinct");
    }
}
