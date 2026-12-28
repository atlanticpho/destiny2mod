import com.atlanticpho.destiny2mod.client.render.ProjectileMuzzleProjection;
import com.atlanticpho.destiny2mod.combat.ProjectileMuzzle;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Actual render matrix -> packet basis -> server spawn -> world screen projection. */
public final class VerifyProjectileMuzzleProjection {
    static void check(boolean b,String reason) {if(!b)throw new AssertionError(reason);}
    static Vector4f clip(Vector3f point,Matrix4f projection,Matrix4f view) {
        var c=new Vector4f(point,1).mul(view).mul(projection);return c.div(c.w);
    }
    public static void main(String[] args) {
        int cases=0,oldMismatch=0;
        for(float yaw:new float[]{0,45,90,180,-90})for(float pitch:new float[]{-60,0,60})
        for(float fov:new float[]{40,70,100})for(boolean bob:new boolean[]{false,true})
        for(float depthScale:new float[]{1f,.125f})for(float barrelDepth:new float[]{.5f,1.1f,1.83f,2.5f}) {
            var forward=Vec3.directionFromRotation(pitch,yaw);
            var right=Vec3.directionFromRotation(0,yaw+90);var up=right.cross(forward).normalize();
            var view=new Matrix4f().lookAt(new Vector3f(),new Vector3f((float)forward.x,(float)forward.y,(float)forward.z),
                new Vector3f((float)up.x,(float)up.y,(float)up.z));
            var worldProjection=new Matrix4f().perspective((float)Math.toRadians(fov),16f/9f,.05f,1000);
            if(bob)worldProjection.rotateZ(.04f).translate(.03f,-.04f,0);
            var handProjection=new Matrix4f().perspective((float)Math.toRadians(70),16f/9f,.05f,1000);
            // Iris hand depth compression is clip-space Z scaling, independent of XY.
            handProjection=new Matrix4f().scaling(1,1,depthScale).mul(handProjection);
            var handLocal=new Matrix4f().translation(.25f,-.21f,-barrelDepth);
            var eventPose=new Matrix4f(view).invert().mul(handLocal);
            var modelToCamera=new Matrix4f(view).mul(eventPose);
            var result=ProjectileMuzzleProjection.worldOffset(modelToCamera,handProjection,worldProjection,view).orElseThrow();
            var packet=ProjectileMuzzle.viewOffset(new Vec3(result),pitch,yaw);
            check(ProjectileMuzzle.valid(packet),"valid muzzle rejected "+packet);
            var spawn=ProjectileMuzzle.worldOffset(packet,pitch,yaw);
            check(spawn.distanceTo(new Vec3(result))<1e-5,"packet/server basis mismatch");
            var physical=new Vector4f(result,1).mul(view);
            check(Math.abs(physical.z+barrelDepth)<1e-4,"hand depth compression leaked into physical barrel distance");
            var actual=clip(new Vector3f((float)spawn.x,(float)spawn.y,(float)spawn.z),worldProjection,view);
            var expected=new Vector4f(0,0,0,1).mul(modelToCamera).mul(handProjection);expected.div(expected.w);
            check(Math.abs(actual.x-expected.x)<1e-5 && Math.abs(actual.y-expected.y)<1e-5,"projectile misses rendered barrel");
            var old=new Vec3(eventPose.transformPosition(new Vector3f()));
            if(!ProjectileMuzzle.valid(old)||ProjectileMuzzle.worldOffset(old,pitch,yaw).distanceTo(spawn)>.01)oldMismatch++;
            cases++;
        }
        check(ProjectileMuzzleProjection.worldOffset(new Matrix4f().translation(0,0,1),new Matrix4f().perspective(1,1,.05f,100),new Matrix4f(),new Matrix4f()).isEmpty(),"behind camera accepted");
        check(ProjectileMuzzleProjection.worldOffset(new Matrix4f(),new Matrix4f(),new Matrix4f().zero(),new Matrix4f()).isEmpty(),"singular projection accepted");
        check(!ProjectileMuzzle.valid(new Vec3(Double.NaN,0,-1)),"nonfinite packet accepted");
        check(ProjectileMuzzle.direction(new Vec3(0,0,2),new Vec3(0,0,1),new Vec3(0,0,1)).z>0,"close target fired backward");
        check(oldMismatch>cases/2,"regression does not exercise the old failure");
        System.out.println("Muzzle render -> packet -> server -> screen passed "+cases+" cases; old path fails "+oldMismatch);
    }
}
