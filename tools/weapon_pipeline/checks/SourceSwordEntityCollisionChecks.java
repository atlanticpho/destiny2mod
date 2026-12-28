import com.atlanticpho.destiny2mod.combat.SourceSwordEntityCollision;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Independent geometry audit of the production sword actor obstruction helper.
 * The reference solves the six moving-box edge inequalities directly; it does
 * not expand the target around the actor centre as the production code does.
 * A second oracle locates first overlap by time sampling and binary search. */
public final class SourceSwordEntityCollisionChecks {
    private static final long SEED = 0x53574F5244434F4CL;
    private static final List<String> FAILURES = new ArrayList<>();
    private static int namedCases, randomCases, sampledCases, finiteContacts, misses;
    private static double worstFractionError, worstDisplacementError;

    private static AABB box(double x, double y, double z, double w, double h, double d) {
        return new AABB(x,y,z,x+w,y+h,z+d);
    }

    private static void compare(String label,AABB actor,Vec3 delta,AABB target,double expected) {
        double actual = SourceSwordEntityCollision.firstContact(actor,delta,target);
        if (Double.isFinite(expected) != Double.isFinite(actual)) {
            fail(label + " finite mismatch: expected=" + expected + " actual=" + actual
                + " actor=" + actor + " delta=" + delta + " target=" + target);
            return;
        }
        if (!Double.isFinite(expected)) { misses++; return; }
        finiteContacts++;
        double error = Math.abs(expected-actual), metres = error*delta.length();
        worstFractionError = Math.max(worstFractionError,error);
        worstDisplacementError = Math.max(worstDisplacementError,metres);
        if (actual < 0 || actual > 1 || metres > 2e-8 && error > 2e-10)
            fail(label + " contact mismatch: expected=" + expected + " actual=" + actual
                + " errorMetres=" + metres + " actor=" + actor + " delta=" + delta + " target=" + target);
        if (!actor.intersects(target)) {
            AABB stopped=actor.move(delta.scale(actual));
            double penetration = Math.min(stopped.maxX,target.maxX)-Math.max(stopped.minX,target.minX);
            penetration=Math.min(penetration,Math.min(stopped.maxY,target.maxY)-Math.max(stopped.minY,target.minY));
            penetration=Math.min(penetration,Math.min(stopped.maxZ,target.maxZ)-Math.max(stopped.minZ,target.minZ));
            if (penetration > 2e-8) fail(label+" leaves actor penetrating target by "+penetration+"m");
        }
    }

    private static void fail(String value) { if (FAILURES.size()<20) FAILURES.add(value); }

    private static void named(String label,AABB actor,Vec3 delta,AABB target,double expected) {
        namedCases++;
        compare(label,actor,delta,target,expected);
    }

    private static double reference(AABB actor,Vec3 delta,AABB target) {
        if (delta.lengthSqr()<1e-20) return Double.POSITIVE_INFINITY;
        if (actor.intersects(target)) {
            Vec3 away=actor.getCenter().subtract(target.getCenter());
            return away.lengthSqr()<1e-20 || away.dot(delta)>=0 ? Double.POSITIVE_INFINITY : 0;
        }
        // Every box intersection requires these six strict edge inequalities:
        // actor.max + velocity*t > target.min, target.max > actor.min + velocity*t.
        double[] values={actor.maxX-target.minX,target.maxX-actor.minX,
            actor.maxY-target.minY,target.maxY-actor.minY,actor.maxZ-target.minZ,target.maxZ-actor.minZ};
        double[] derivatives={delta.x,-delta.x,delta.y,-delta.y,delta.z,-delta.z};
        double lower=Double.NEGATIVE_INFINITY,upper=Double.POSITIVE_INFINITY;
        for(int constraint=0;constraint<6;constraint++) {
            double v=values[constraint],d=derivatives[constraint];
            if(d==0) { if(v<=0)return Double.POSITIVE_INFINITY; }
            else if(d>0)lower=Math.max(lower,-v/d);
            else upper=Math.min(upper,-v/d);
        }
        return lower>1 || upper<=Math.max(0,lower) ? Double.POSITIVE_INFINITY : Math.max(0,lower);
    }

    private static void namedCases() {
        AABB unit=box(0,0,0,1,1,1);
        named("positive X",unit,new Vec3(4,0,0),box(2,0,0,1,1,1),.25);
        named("negative X",unit,new Vec3(-4,0,0),box(-2,0,0,1,1,1),.25);
        named("positive Y",unit,new Vec3(0,4,0),box(0,2,0,1,1,1),.25);
        named("negative Y",unit,new Vec3(0,-4,0),box(0,-2,0,1,1,1),.25);
        named("positive Z",unit,new Vec3(0,0,4),box(0,0,2,1,1,1),.25);
        named("negative Z",unit,new Vec3(0,0,-4),box(0,0,-2,1,1,1),.25);
        named("diagonal edge contact",unit,new Vec3(4,0,4),box(2,0,3,1,1,1),.5);
        named("3D diagonal contact",unit,new Vec3(4,4,4),box(2,3,2,1,1,1),.5);
        named("high speed crosses narrow target",box(0,0,0,.1,1,1),new Vec3(100,0,0),box(.7,0,0,.01,1,1),.006);
        named("target beyond endpoint",unit,new Vec3(.5,0,0),box(2,0,0,1,1,1),Double.POSITIVE_INFINITY);
        named("endpoint is first contact",unit,new Vec3(1,0,0),box(2,0,0,1,1,1),1);
        named("touching moves toward",unit,new Vec3(1,0,0),box(1,0,0,1,1,1),0);
        named("touching moves away",unit,new Vec3(-1,0,0),box(1,0,0,1,1,1),Double.POSITIVE_INFINITY);
        named("touching moves along side",unit,new Vec3(0,0,1),box(1,0,0,1,1,1),Double.POSITIVE_INFINITY);
        named("side tangent is not obstacle",unit,new Vec3(4,0,0),box(2,1,0,1,1,1),Double.POSITIVE_INFINITY);
        named("corner-only graze",box(0,0,2,1,1,1),new Vec3(4,0,-4),box(2,0,2,1,1,1),Double.POSITIVE_INFINITY);
        named("existing overlap moves outward",unit,new Vec3(-1,0,0),box(.8,0,0,1,1,1),Double.POSITIVE_INFINITY);
        named("existing overlap moves inward",unit,new Vec3(1,0,0),box(.8,0,0,1,1,1),0);
        named("existing overlap escapes sideways",unit,new Vec3(0,0,1),box(.8,0,0,1,1,1),Double.POSITIVE_INFINITY);
        named("coincident centres can escape",unit,new Vec3(1,0,0),unit,Double.POSITIVE_INFINITY);
        named("zero movement",unit,Vec3.ZERO,box(1,0,0,1,1,1),Double.POSITIVE_INFINITY);
        named("subthreshold source movement",unit,new Vec3(1e-11,0,0),box(1,0,0,1,1,1),Double.POSITIVE_INFINITY);
        named("original micro movement clips",unit,new Vec3(5e-7,0,0),box(1+1e-7,0,0,1,1,1),.2);
        named("micro movement misses parallel side",unit,new Vec3(5e-7,0,0),box(1,1,0,1,1,1),Double.POSITIVE_INFINITY);
        named("slim target with player width",box(-.3,0,-.3,.6,1.8,.6),new Vec3(0,0,10),box(-.05,0,2,.1,1.8,.1),.17);
        double first=Double.POSITIVE_INFINITY;
        for(AABB target:List.of(box(5,0,0,1,1,1),box(2,0,0,1,1,1),box(3,0,0,1,1,1)))
            first=Math.min(first,SourceSwordEntityCollision.firstContact(unit,new Vec3(10,0,0),target));
        namedCases++;
        if(Math.abs(first-.1)>1e-12)fail("multi target did not select nearest contact: "+first);
    }

    private static void randomCases() {
        Random random=new Random(SEED);
        for(int i=0;i<150_000;i++) {
            double large=i%71==0?29_999_000:0;
            double x=large+random.nextDouble()*20-10,y=random.nextDouble()*20-10,z=random.nextDouble()*20-10;
            AABB actor=box(x,y,z,.1+random.nextDouble()*4,.1+random.nextDouble()*4,.1+random.nextDouble()*4);
            AABB target=box(x+random.nextDouble()*16-8,y+random.nextDouble()*16-8,z+random.nextDouble()*16-8,
                .05+random.nextDouble()*5,.05+random.nextDouble()*5,.05+random.nextDouble()*5);
            double scale=i%19==0?1e-6:50;
            Vec3 delta=new Vec3(i%7==0?0:(random.nextDouble()*2-1)*scale,
                i%5==0?0:(random.nextDouble()*2-1)*scale,i%3==0?0:(random.nextDouble()*2-1)*scale);
            if(i%4==0) {
                double gap=.001+random.nextDouble()*4;
                target=box(actor.maxX+gap,y,z,.05+random.nextDouble()*3,actor.getYsize(),actor.getZsize());
                delta=new Vec3(gap+actor.getXsize()+random.nextDouble()*5,0,0);
            }
            compare("random "+i,actor,delta,target,reference(actor,delta,target));
            randomCases++;
        }
    }

    private static void sampledCases() {
        Random random=new Random(SEED^0xA5A5);
        AABB actor=box(0,0,0,1,1,1);
        for(int i=0;i<2048;i++) {
            double gap=.05+random.nextDouble()*4;
            AABB target=box(1+gap,.25,.25,2,1,1);
            Vec3 delta=new Vec3(gap+1+random.nextDouble()*4,(random.nextDouble()-.5)*.25,(random.nextDouble()-.5)*.25);
            double first=Double.POSITIVE_INFINITY,last=0;
            for(int sample=1;sample<=512;sample++) {
                double time=sample/512.0;
                if(actor.move(delta.scale(time)).intersects(target)) {
                    double low=last,high=time;
                    for(int step=0;step<52;step++) {
                        double mid=(low+high)*.5;
                        if(actor.move(delta.scale(mid)).intersects(target))high=mid;else low=mid;
                    }
                    first=(low+high)*.5;break;
                }
                last=time;
            }
            compare("sampled oracle "+i,actor,delta,target,first);sampledCases++;
        }
    }

    public static void main(String[] arguments)throws Exception {
        Path output=Path.of(arguments[0]);Files.createDirectories(output);
        namedCases();randomCases();sampledCases();
        var result=new LinkedHashMap<String,Object>();
        result.put("status",FAILURES.isEmpty()?"PASS":"FAIL");result.put("production_helper",SourceSwordEntityCollision.class.getName());
        result.put("seed",Long.toHexString(SEED));result.put("named_cases",namedCases);result.put("random_edge_inequality_cases",randomCases);
        result.put("sampled_binary_search_cases",sampledCases);result.put("finite_contacts",finiteContacts);result.put("misses",misses);
        result.put("worst_contact_fraction_error",worstFractionError);result.put("worst_displacement_error_metres",worstDisplacementError);
        result.put("failures",FAILURES);result.put("server_contact_eligibility_and_multipart_verified",false);
        result.put("actual_client_verified",false);
        Files.writeString(output.resolve("geometry-audit.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));
        System.out.println(result);
        if(!FAILURES.isEmpty())throw new AssertionError("Sword entity collision audit failed; see geometry-audit.json");
    }
}
