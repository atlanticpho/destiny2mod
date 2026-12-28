import com.atlanticpho.destiny2mod.client.render.ProjectileVisualGeometry;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Exercise the production helper with render-FPS/packet-Hz separation. */
public final class ProjectileFrameGeometryCheck {
    public static void main(String[] args){
        double currentError=0,oldPacketLag=0,sideError=0;int frames=0;
        Vec3 eye=new Vec3(10,82,-3),lastPacket=Vec3.ZERO;
        for(int fps:new int[]{30,60,144,240})for(int hz:new int[]{10,20}){
            int packet=-1;
            for(int frame=0;frame<fps*3;frame++){
                double seconds=(double)frame/fps;
                var view=new Matrix4f().rotationXYZ((float)(.15*Math.cos(seconds*2)),(float)(.6*Math.sin(seconds*3)),.03f);
                var projection=new Matrix4f().setPerspective((float)Math.toRadians(70),16f/9,.05f,256f);
                var expected=new Vector3f(0,0,-1).mulDirection(new Matrix4f(view).invert()).normalize();
                var forward=ProjectileVisualGeometry.frameForward(projection,view,new Vec3(0,0,1));
                var endpoint=ProjectileVisualGeometry.frameTarget(eye,forward,64);
                var wanted=eye.add(new Vec3(expected).scale(64));
                currentError=Math.max(currentError,endpoint.distanceTo(wanted));
                int next=(int)Math.floor(seconds*hz);if(next!=packet){packet=next;lastPacket=wanted;}
                oldPacketLag=Math.max(oldPacketLag,lastPacket.distanceTo(wanted));
                var side=ProjectileVisualGeometry.ribbonSide(eye,eye.add(forward.scale(2)),eye.add(forward.scale(10)));
                sideError=Math.max(sideError,Math.max(Math.abs(side.length()-1),Math.abs(side.dot(forward))));frames++;
            }
        }
        // Exact axis, including the vertical fallback, must remain finite.
        for(Vec3 axis:new Vec3[]{new Vec3(0,0,1),new Vec3(0,1,0),new Vec3(1,0,0)}){
            var side=ProjectileVisualGeometry.ribbonSide(Vec3.ZERO,axis.scale(2),axis.scale(8));
            if(!Double.isFinite(side.lengthSqr())||Math.abs(side.length()-1)>1e-10||Math.abs(side.dot(axis))>1e-10)throw new AssertionError("Degenerate ribbon basis");
        }
        for(double degrees:new double[]{0,.5,1,1.5,2,3}){
            var view=new Vec3(Math.sin(Math.toRadians(degrees)),0,-Math.cos(Math.toRadians(degrees)));
            double expected=Math.clamp((Math.abs(view.z)-Math.cos(Math.toRadians(1)))/(Math.cos(Math.toRadians(2))-Math.cos(Math.toRadians(1))),0,1);
            double actual=ProjectileVisualGeometry.angularFade(view,Vec3.ZERO,new Vec3(0,0,1),1,1);
            if(Math.abs(expected-actual)>1e-6)throw new AssertionError("Original angular gate changed");
        }
        // 160 blocks/sec creates an eight-block 20-Hz strip. Its near endpoint
        // is camera-faded, while its farther world vertices must remain visible.
        int steps=ProjectileVisualGeometry.subdivisions(8),visiblePieces=0;
        for(int i=0;i<steps;i++){double centre=8*(i+.5)/steps;if(Math.clamp(centre*4-2,0,1)>0)visiblePieces++;}
        if(steps!=16||visiblePieces<12||currentError>2e-5||sideError>1e-6||oldPacketLag<1)throw new AssertionError("Frame geometry regression: "+currentError+" / "+sideError+" / "+oldPacketLag);
        System.out.printf(java.util.Locale.ROOT,"{\"status\":\"passed\",\"frames\":%d,\"max_current_ray_world_error\":%.10f,\"old_packet_ray_max_lag_blocks\":%.8f,\"max_basis_error\":%.10f,\"eight_block_visible_pieces\":%d,\"original_angular_gate_unchanged\":true}%n",frames,currentError,oldPacketLag,sideError,visiblePieces);
    }
}
