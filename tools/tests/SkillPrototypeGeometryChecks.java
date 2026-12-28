import com.atlanticpho.destiny2mod.ability.ArcExpansionRules;
import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Point;
import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Tint;
import com.atlanticpho.destiny2mod.client.effects.SkillPrototypeGeometry;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Actual generated vertices against server cone rules, bounded paths, deterministic lifetimes. */
public final class SkillPrototypeGeometryChecks {
    private record Quad(Point a, Point b, Point c, Point d, Tint color) {}
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    private static List<Quad> wave(double age, long seed, int detail) {
        List<Quad> out = new ArrayList<>();
        SkillPrototypeGeometry.thunderWave(age, seed, detail, (a,b,c,d,color) -> out.add(new Quad(a,b,c,d,color)));
        return out;
    }
    private static double distance(Point a, Point b) {
        return Math.sqrt(Math.pow(a.x()-b.x(),2)+Math.pow(a.y()-b.y(),2)+Math.pow(a.z()-b.z(),2));
    }
    private static void finite(Point p) {
        check(Double.isFinite(p.x()) && Double.isFinite(p.y()) && Double.isFinite(p.z()), "Nonfinite emitted point");
    }
    private static void checkCone(Point p, double range) {
        finite(p);
        double length = distance(new Point(0,0,0), p);
        check(length <= range, "Wave exceeds server radial range: " + length);
        check(p.y() >= 0, "Wave points behind emitter");
        check(length == 0 || p.y()/length >= Math.cos(Math.PI/4)-1e-12, "Wave exceeds 45-degree half angle");
        check(ArcExpansionRules.inCone(length, length == 0 ? 1 : p.y()/length, range), "Wave outside real inCone rule");
    }
    private static Point scale(Point p, double scale) { return new Point(p.x()*scale,p.y()*scale,p.z()*scale); }

    public static void main(String[] args) throws Exception {
        for (double age : new double[]{-1,0,14,15,Double.NaN,Double.POSITIVE_INFINITY})
            check(wave(age,1,24).isEmpty(), "Inactive thunder wave retains geometry");
        double[] ages = {.01,.25,.5,1,2,4,7,10,13,13.99};
        for (double age : ages) for (int detail : new int[]{Integer.MIN_VALUE,12,24,32,Integer.MAX_VALUE}) {
            var mesh = wave(age,777,detail);
            check(mesh.size() <= SkillPrototypeGeometry.THUNDER_MAX_QUADS && mesh.size() <= 512, "Thunder quad budget exceeded");
            check(!mesh.isEmpty(), "Active thunder frame has no geometry");
            for (var q : mesh) {
                for (float c : new float[]{q.color.r(),q.color.g(),q.color.b(),q.color.alpha()})
                    check(Float.isFinite(c) && c >= 0 && c <= 1, "Invalid thunder tint");
                for (Point p : new Point[]{q.a,q.b,q.c,q.d}) {
                    checkCone(p,7);
                    for (int charge : new int[]{0,10,20,40,100}) {
                        double range = ArcExpansionRules.thunderRange(charge);
                        checkCone(scale(p,range/7),range);
                    }
                }
                // Interior points matter too: the renderer triangulates these quads.
                checkCone(new Point((q.a.x()+q.b.x()+q.c.x())/3,(q.a.y()+q.b.y()+q.c.y())/3,(q.a.z()+q.b.z()+q.c.z())/3),7);
            }
        }
        check(wave(4,42,24).equals(wave(4,42,24)), "Thunder is not deterministic");
        check(!wave(4,42,24).equals(wave(4,43,24)), "Thunder seed has no effect");
        double early = wave(.5,42,24).stream().mapToDouble(q -> distance(q.c,new Point(0,0,0))).max().orElse(0);
        double expanded = wave(4,42,24).stream().mapToDouble(q -> distance(q.c,new Point(0,0,0))).max().orElse(0);
        check(early > 0 && early < expanded && Math.abs(expanded-7)<1e-8, "Wave expansion does not reach intended range");
        Point start = new Point(-1,1,.5), end = new Point(4,3,-2);
        var first = SkillPrototypeGeometry.lightningPath(start,end,91,1.25,8,12);
        check(first.size()==13, "Requested lightning segment count differs");
        check(first.getFirst().equals(start) && first.getLast().equals(end), "Lightning endpoints moved");
        check(first.equals(SkillPrototypeGeometry.lightningPath(start,end,91,1.25,8,12)), "Lightning not deterministic");
        check(!first.equals(SkillPrototypeGeometry.lightningPath(start,end,92,1.25,8,12)), "Lightning ignores seed");
        check(!first.equals(SkillPrototypeGeometry.lightningPath(start,end,91,1.75,8,12)), "Lightning does not vary with age");
        for (int i=0;i<100;i++) SkillPrototypeGeometry.lightningPath(start,end,91,i/20.,8,12);
        check(first.equals(SkillPrototypeGeometry.lightningPath(start,end,91,1.25,8,12)), "Frame sampling mutates lightning");
        for (int detail : new int[]{Integer.MIN_VALUE,2,12,24,Integer.MAX_VALUE}) {
            var points=SkillPrototypeGeometry.lightningPath(start,end,91,0,8,detail);
            check(points.size()>=3 && points.size()<=25,"Lightning segment budget escaped");
            for(var p:points)finite(p);
        }
        for(double age:new double[]{-1,8,9,Double.NaN,Double.POSITIVE_INFINITY})
            check(SkillPrototypeGeometry.lightningPath(start,end,1,age,8,12).isEmpty(),"Inactive lightning retains path");
        for(double lifetime:new double[]{0,-1,Double.NaN,Double.POSITIVE_INFINITY,61})
            check(SkillPrototypeGeometry.lightningPath(start,end,1,0,lifetime,12).isEmpty(),"Invalid lightning lifetime accepted");
        for(Point invalid:new Point[]{null,new Point(Double.NaN,0,0),new Point(0,Double.POSITIVE_INFINITY,0),new Point(0,0,Double.NaN)}) {
            check(SkillPrototypeGeometry.lightningPath(invalid,end,1,0,8,12).isEmpty(),"Invalid start accepted");
            check(SkillPrototypeGeometry.lightningPath(start,invalid,1,0,8,12).isEmpty(),"Invalid end accepted");
        }
        Point zero=new Point(0,0,0);
        for(Point invalid:new Point[]{zero,new Point(.0009,0,0),new Point(32.0001,0,0)})
            check(SkillPrototypeGeometry.lightningPath(zero,invalid,1,0,8,12).isEmpty(),"Invalid lightning length accepted");
        check(!SkillPrototypeGeometry.lightningPath(zero,new Point(32,0,0),1,0,8,12).isEmpty(),"Exact maximum lightning range rejected");
        check(!SkillPrototypeGeometry.lightningPath(zero,new Point(0,8,0),1,0,8,12).isEmpty(),"Vertical lightning basis failed");
        var immutable=SkillPrototypeGeometry.lightningPath(start,end,1,0,8,12);
        boolean immutablePath=false;try{immutable.add(zero);}catch(UnsupportedOperationException expected){immutablePath=true;}
        check(immutablePath,"Lightning exposes mutable path");
        var before=SkillPrototypeGeometry.lightningPath(start,end,91,1.5-1e-7,8,12);
        var after=SkillPrototypeGeometry.lightningPath(start,end,91,1.5+1e-7,8,12);
        for(int i=0;i<before.size();i++)check(distance(before.get(i),after.get(i))<1e-6,"Lightning pops at half-tick boundary");
        export(start,end);
        System.out.println("PASS: "+checks+" prototype geometry checks; real cone bounds, scaled ranges, vertices, endpoints, lifetimes, budgets, determinism");
    }

    private static void export(Point start, Point end) throws Exception {
        StringBuilder json=new StringBuilder("{\"thunder\":{\"range\":7,\"halfAngleDegrees\":45,\"durationTicks\":14,\"frames\":[");
        boolean firstFrame=true;
        for(double age:new double[]{0,.5,1,2,4,8,13.9,14}) {
            if(!firstFrame)json.append(',');firstFrame=false;
            json.append("{\"ticks\":").append(age).append(",\"quads\":[");boolean firstQuad=true;
            for(var q:wave(age,42,24)) {
                if(!firstQuad)json.append(',');firstQuad=false;
                json.append("{\"points\":[");point(json,q.a);json.append(',');point(json,q.b);json.append(',');point(json,q.c);json.append(',');point(json,q.d);
                json.append("],\"color\":[").append(q.color.r()).append(',').append(q.color.g()).append(',').append(q.color.b()).append(',').append(q.color.alpha()).append("]}");
            }
            json.append("]}");
        }
        json.append("]},\"lightning\":{\"durationTicks\":8,\"start\":");point(json,start);json.append(",\"end\":");point(json,end);json.append(",\"frames\":[");firstFrame=true;
        for(double age:new double[]{0,.25,.5,1,4,7.99,8}) {
            if(!firstFrame)json.append(',');firstFrame=false;
            json.append("{\"ticks\":").append(age).append(",\"points\":[");boolean firstPoint=true;
            for(var p:SkillPrototypeGeometry.lightningPath(start,end,91,age,8,12)) {
                if(!firstPoint)json.append(',');firstPoint=false;point(json,p);
            }
            json.append("]}");
        }
        json.append("]}}");
        Path output=Path.of("build/animation-system-checks/prototype-geometry.json");
        Files.createDirectories(output.getParent());Files.writeString(output,json);
        System.out.println("Geometry snapshot: "+output.toAbsolutePath());
    }
    private static void point(StringBuilder out,Point p){out.append('[').append(p.x()).append(',').append(p.y()).append(',').append(p.z()).append(']');}
}
