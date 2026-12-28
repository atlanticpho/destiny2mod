package com.atlanticpho.destiny2mod.ability;

import java.util.*;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** C3D664 W7/8492: count1116A30, sample142DD80->8A1090,
 * motion1435B90. MC supplies one collision frame and a per-contact seed;
 * JVM float trigonometry is an explicit MC math bridge, not original CRT bits. */
public final class NativeHammerOfSolFragmentSource {
 public static final int COUNT=4;
 public static final float CONTACT_ELAPSED_THRESHOLD=Float.intBitsToFloat(0x3F332CA5);
 public static final float SPEED_MIN=6f,SPEED_MAX=10f,GRAVITY_SCALE=1f,LIFETIME_SECONDS=10f;
 public static final double MC_HOST_GRAVITY=NativeHammerOfSolSourceMotion.hostAccelerationInSourceUnitsPerSecondSquared();
 private static final float OUTER=Float.intBitsToFloat(0x3FA78D36),JITTER=.25f;
 public static float parentElapsed(long release,long contact){if(release<0||contact<release)throw new IllegalArgumentException("Actual ordered same-parent server ticks required");return(contact-release)/20f;}
 public static int selectedWork(long release,long contact){return parentElapsed(release,contact)<CONTACT_ELAPSED_THRESHOLD?7:8;}
 public static float creationF4b(int work){if(work!=7&&work!=8)throw new IllegalArgumentException("Only original basic mutually exclusive Work7/8 admitted");return work==7?2:3;}
 public record Birth(int ordinal,Vec3 velocitySource,Vec3 perpendicularMc,Vec3 displacementMc){}
 private static final class Random {
  int state;Random(int seed){state=seed;}
  float range(float lo,float hi){state=state*0x19660d+0x3c6ef35f;float sample=(state>>>16)*Float.intBitsToFloat(0x37800080);return sample*(hi-lo)+lo;}
 }
 public static List<Birth> births(Vec3 incomingMc,int mcSeed){
  if(!finite(incomingMc)||incomingMc.lengthSqr()<1e-10)throw new IllegalArgumentException("Actual nonzero HOS parent incoming direction required");
  Vec3 incoming=source(incomingMc.normalize());var q=new Quaternionf().rotationTo(1,0,0,(float)incoming.x,(float)incoming.y,(float)incoming.z);
  var y=q.transform(new Vector3f(0,1,0));var x=q.transform(new Vector3f(1,0,0));
  // E26649..6FE kind11: original first axis is world source+Z;
  // retain the actual second axis, or the first only at the parallel pole.
  Vec3 forward=new Vec3(0,0,1),second=Math.abs(1-Math.abs(y.z))<=Float.intBitsToFloat(0x38D1B717)?new Vec3(x.x,x.y,x.z):new Vec3(y.x,y.y,y.z);
  Vec3 perpendicular=forward.cross(second).normalize();if(perpendicular.lengthSqr()<.5)throw new IllegalStateException("Original selected route11 basis is degenerate");
  Random random=new Random(mcSeed);List<Birth> result=new ArrayList<>();
  for(int ordinal=0;ordinal<COUNT;ordinal++){
   float radial=(random.range(0,1)-.5f)*JITTER+.5f;
   float angular=(random.range(0,1)-.5f)*JITTER+.5f;
   float radius=radial*OUTER,angle=((ordinal+angular)/COUNT)*Float.intBitsToFloat(0x40C90FDB)-Float.intBitsToFloat(0x40490FDB);
   Vec3 axis=rotate(perpendicular,forward,(float)Math.sin(angle),(float)Math.cos(angle));
   Vec3 direction=rotate(forward,axis,(float)Math.sin(radius),(float)Math.cos(radius)).normalize();
   random.range(1,1); // Source scaleBC/C0 draw is consumed even for1..1.
   float amplitude=random.range(SPEED_MIN,SPEED_MAX);
   // W7 local30=(0,0,.25,0), transformed before distribution. Scale is1.
   result.add(new Birth(ordinal,direction.scale(amplitude),mc(perpendicular),mc(perpendicular).scale(NativeSkillMetric.blocks(.25))));
  }
  return List.copyOf(result);
 }
 private static Vec3 rotate(Vec3 value,Vec3 axis,float sine,float cosine){return axis.scale(value.dot(axis)*(1-cosine)).add(value.scale(cosine)).add(axis.cross(value).scale(sine));}
 public static Vec3 source(Vec3 v){return new Vec3(v.x,-v.z,v.y);}
 public static Vec3 mc(Vec3 v){return new Vec3(v.x,v.z,-v.y);}
 private static boolean finite(Vec3 v){return Double.isFinite(v.x)&&Double.isFinite(v.y)&&Double.isFinite(v.z);}
 private NativeHammerOfSolFragmentSource(){}
}
