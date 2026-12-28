package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.BarricadeGeometry;
import com.atlanticpho.destiny2mod.ability.NativeBarricadeGeometry;
import com.atlanticpho.destiny2mod.ability.NativeSkillMetric;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

/** Actual indexed-source boundary checks. Also executed before the paid client fixture. */
@GameTestHolder("destiny2mod_barricade_geometry") @PrefixGameTestTemplate(false)
public final class NativeBarricadeStableGeometryTests {
    private static final long T=NativeBarricadeGeometry.TOWER,R=NativeBarricadeGeometry.RALLY;
    private static boolean verified;
    public static void verify(){if(verified)return;towerSurface();rallyOpening();bodySweeps();legacyUnchanged();verified=true;}
    @GameTest(template="empty") public static void stableTowerHasSourceDepthAndDoubleSidedNearestHit(GameTestHelper h){towerSurface();h.succeed();}
    @GameTest(template="empty") public static void stableRallyRetainsActualNotchAndOuterTips(GameTestHelper h){rallyOpening();h.succeed();}
    @GameTest(template="empty") public static void sourceBodySweepNeverFillsRallyNotch(GameTestHelper h){bodySweeps();legacyUnchanged();h.succeed();}
    private static void towerSurface(){
        var front=ray(T,0,1.25,false).orElseThrow(()->new GameTestAssertException("Tower source front face missing"));
        var back=ray(T,0,1.25,true).orElseThrow(()->new GameTestAssertException("Tower source back face missing"));
        check(Math.abs(NativeSkillMetric.sourceUnits(front.z)-1.7092214863)<1e-5&&Math.abs(NativeSkillMetric.sourceUnits(back.z)-1.8992339108)<1e-5,"Nearest actual source face must depend on ray direction, with both windings accepted");
        check(ray(T,2.5,1,false).isEmpty()&&ray(T,0,3.1,false).isEmpty(),"Tower rays outside actual width/height must miss");
        var origin=new Vec3(8,80,-3);float yaw=43;
        var from=BarricadeGeometry.world(point(0,1.25,-3),origin,yaw);var to=BarricadeGeometry.world(point(0,1.25,4),origin,yaw);
        var rotated=NativeBarricadeGeometry.clip(T,origin,yaw,from,to).orElseThrow();
        check(BarricadeGeometry.local(rotated,origin,yaw).distanceTo(front)<1e-7,"Rotating and translating the real surface must preserve the same nearest source triangle");
        var bounds=NativeBarricadeGeometry.bounds(T,Vec3.ZERO,0);
        check(Math.abs(NativeSkillMetric.sourceUnits(bounds.getZsize())-1.3074970702)<1e-5,"Source broad phase must contain full curved depth, independently of the old thin plane");
        check(Math.abs(NativeSkillMetric.sourceUnits(bounds.minY)+.5013775707)<1e-5&&Math.abs(NativeSkillMetric.sourceUnits(bounds.maxY)-2.9746229309)<1e-5,"Source negative ground portion and original top must not be fitted or lifted");
        check(!NativeBarricadeGeometry.groundContacts(T,Vec3.ZERO,0).isEmpty(),"Original surface must provide real ground support intersections");
        check(NativeBarricadeGeometry.closestPoint(T,Vec3.ZERO,0,front).distanceTo(front)<1e-7,"Closest point must retain the actual same triangle contact");
        var query=point(0,1.25,-1);var nearest=NativeBarricadeGeometry.closestPoint(T,Vec3.ZERO,0,query);
        var rotatedNearest=NativeBarricadeGeometry.closestPoint(T,origin,yaw,BarricadeGeometry.world(query,origin,yaw));
        check(BarricadeGeometry.local(rotatedNearest,origin,yaw).distanceTo(nearest)<1e-7,"Closest surface distance must preserve the actual yaw/origin transform");
        check(NativeBarricadeGeometry.clip(T,Vec3.ZERO,0,front,front).isPresent(),"A zero-length ray on an actual triangle must retain contact");
    }
    private static void rallyOpening(){
        check(ray(R,0,1.1,false).isPresent(),"Rally original central source face remains cover");
        check(ray(R,0,1.34,false).isEmpty(),"Rally actual central firing opening stays empty");
        check(ray(R,1.7,1.34,false).isPresent(),"Rally actual raised shoulder remains cover");
        check(ray(R,2.24,1.34,false).isEmpty(),"Rally outer tip does not become a filled rectangular shoulder");
        check(ray(R,2.4,.5,false).isEmpty(),"Rally outside-width ray must miss");
        var bounds=NativeBarricadeGeometry.localBounds(R);
        check(bounds.minY<0&&Math.abs(NativeSkillMetric.sourceUnits(bounds.maxY)-1.4292999229)<1e-5,"Rally original origin and maximum height must remain independent of its full span");
    }
    private static void bodySweeps(){
        check(sweep(R,0,1.1,.005),"A fast small body crossing the actual rally center face must touch");
        check(!sweep(R,0,1.34,.005),"Swept broad-phase overlap cannot fill the actual rally firing opening");
        check(sweep(R,1.7,1.34,.005),"A fast body crossing the actual rally shoulder must touch");
        check(!sweep(R,2.24,1.34,.002),"Swept contact cannot fill the rally empty outer tip");
        var touch=box(ray(R,0,1.1,false).orElseThrow(),NativeSkillMetric.blocks(.01));
        check(NativeBarricadeGeometry.touches(R,Vec3.ZERO,0,touch,touch.getCenter()),"Static body intersecting the real curved face must touch");
        var empty=box(point(0,1.34,.8),NativeSkillMetric.blocks(.005));
        check(!NativeBarricadeGeometry.touches(R,Vec3.ZERO,0,empty,empty.getCenter()),"Static body inside broad AABB but above center face must miss");
    }
    private static void legacyUnchanged(){
        check(BarricadeGeometry.clipRally(Vec3.ZERO,0,new Vec3(0,.85,-2),new Vec3(0,.85,2),3.6).isEmpty(),"Legacy rally geometry remains unchanged for unbound/non-Solar constructs");
        var old=BarricadeGeometry.clip(Vec3.ZERO,0,new Vec3(0,1,-2),new Vec3(0,1,2)).orElseThrow();
        check(Math.abs(old.z+.02)<1e-8,"Legacy tower plane remains unchanged");
    }
    private static Vec3 point(double lateral,double up,double forward){return new Vec3(NativeSkillMetric.blocks(lateral),NativeSkillMetric.blocks(up),NativeSkillMetric.blocks(forward));}
    private static java.util.Optional<Vec3> ray(long hash,double x,double y,boolean reverse){return NativeBarricadeGeometry.clip(hash,Vec3.ZERO,0,point(x,y,reverse?4:-3),point(x,y,reverse?-3:4));}
    private static boolean sweep(long hash,double x,double y,double radius){var now=point(x,y,4);return NativeBarricadeGeometry.touches(hash,Vec3.ZERO,0,box(now,NativeSkillMetric.blocks(radius)),point(x,y,-3));}
    private static AABB box(Vec3 center,double radius){return new AABB(center.subtract(radius,radius,radius),center.add(radius,radius,radius));}
    private static void check(boolean value,String why){if(!value)throw new GameTestAssertException(why);}
    private NativeBarricadeStableGeometryTests(){}
}
