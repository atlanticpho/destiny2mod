package com.atlanticpho.destiny2mod.combat;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Current authored Work21 camera track, explicitly selected by the MC adapter.
 * The original creator/override selection and original world anchor remain
 * separate from the recovered positions and view quaternion. No client types. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class NativeThirdPersonCameraProfile {
    // Client eye placement and authoritative shot rays use the same bundled MC metric.
    @net.neoforged.bus.api.SubscribeEvent
    public static void commonSetup(net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent event){prepared();}
    public static final String SOURCE_TAG="80CEBA7F";
    public static final String SELECTION="MC_adapter_original_Work21_track";
    public record Sample(double forward,double left,double up,
                         double orientationW,double orientationX,
                         double orientationY,double orientationZ) {
        /** Original inverse view quaternion rotates source +X to world forward. */
        public double directionForward(){return 1-2*(orientationY*orientationY+orientationZ*orientationZ);}
        public double directionLeft(){return 2*(orientationX*orientationY-orientationW*orientationZ);}
        public double directionUp(){return 2*(orientationX*orientationZ+orientationW*orientationY);}
    }
    /** Current native remaining-time quintic shared by position and rotation.
     * Values/derivatives remain in each channel's own units. */
    private static final class TransitionVector {
        final float[] delta=new float[3],increment=new float[3],velocity=new float[3],acceleration=new float[3];
        private final float[] nextVelocity=new float[3],nextAcceleration=new float[3];
        private final float limit;
        float remaining;
        TransitionVector(float limit){this.limit=limit;}
        void clear(){remaining=0;java.util.Arrays.fill(velocity,0);java.util.Arrays.fill(acceleration,0);}
        void advance(float dt,boolean changed,float seconds){
            if(changed)remaining=seconds;
            java.util.Arrays.fill(increment,0);
            if(dt<=0){if(changed&&seconds==0)System.arraycopy(delta,0,increment,0,3);return;}
            float next=Math.max(0,remaining-dt);boolean cut=next==0;
            if(!cut){
                float inverse=1/remaining,t2=inverse*inverse,t3=t2*inverse,t4=t3*inverse,t5=t4*inverse;
                float s2=next*next,s3=s2*next,s4=s3*next,s5=s4*next;
                for(int i=0;i<3;i++){
                    float d=delta[i],v=velocity[i],a=acceleration[i];
                    float c5=(-3*t4)*v-(6*t5)*d+(.5f*t3)*a;
                    float c4=(15*t4)*d+(7*t3)*v-t2*a;
                    float c3=(-4*t2)*v-(10*t3)*d+(.5f*inverse)*a;
                    nextAcceleration[i]=((20*c5)*s3+(12*c4)*s2)+(6*c3)*next;
                    nextVelocity[i]=((5*c5)*s4+(4*c4)*s3)+(3*c3)*s2;
                    increment[i]=((s5*c5+s4*c4)+s3*c3)+d;
                    if(Math.abs(nextAcceleration[i])>limit)cut=true;
                }
            }
            if(cut){
                for(int i=0;i<3;i++){velocity[i]=-delta[i]/dt;increment[i]=delta[i];acceleration[i]=0;}
                remaining=0;
            }else{
                System.arraycopy(nextVelocity,0,velocity,0,3);
                System.arraycopy(nextAcceleration,0,acceleration,0,3);remaining=next;
            }
        }
    }
    /** 19398E0/1939060/193A530/1939D10 position channel. MC supplies
     * eye-relative source offsets, not the native world anchor. */
    public static final class PositionTransition {
        private final TransitionVector channel=new TransitionVector(1500);
        private final float[] position=new float[3],target=new float[3];
        private boolean initialized;
        public void clear(){initialized=false;channel.clear();}
        public float remainingSeconds(){return channel.remaining;}
        public Sample step(Sample desired,float dt,boolean changed,float seconds){
            target[0]=(float)com.atlanticpho.destiny2mod.ability.NativeSkillMetric.sourceUnits(desired.forward());
            target[1]=(float)com.atlanticpho.destiny2mod.ability.NativeSkillMetric.sourceUnits(desired.left());
            target[2]=(float)com.atlanticpho.destiny2mod.ability.NativeSkillMetric.sourceUnits(desired.up());
            if(!initialized){System.arraycopy(target,0,position,0,3);channel.clear();initialized=true;}
            else{
                for(int i=0;i<3;i++)channel.delta[i]=target[i]-position[i];
                channel.advance(dt,changed,seconds);
                for(int i=0;i<3;i++)position[i]+=channel.increment[i];
            }
            return new Sample(com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(position[0]),
                com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(position[1]),
                com.atlanticpho.destiny2mod.ability.NativeSkillMetric.blocks(position[2]),
                desired.orientationW(),desired.orientationX(),desired.orientationY(),desired.orientationZ());
        }
    }
    /** Native 9B808B/4207D0 rotation-vector error and 1936CE0 basis update.
     * Its own remaining time and angular derivatives survive request changes;
     * position-channel acceleration cancellation cannot cut this channel.
     * Source samples store inverse-view quaternions; state stores the basis
     * rotation. No Euler interpolation or invented blend duration. */
    public static final class RotationTransition {
        private final TransitionVector channel=new TransitionVector(100000);
        private double w=1,x,y,z;
        private boolean initialized;
        public void clear(){initialized=false;channel.clear();}
        public float remainingSeconds(){return channel.remaining;}
        public Sample step(Sample desired,float dt,boolean changed,float seconds){
            double tw=desired.orientationW(),tx=-desired.orientationX(),ty=-desired.orientationY(),tz=-desired.orientationZ();
            if(!initialized){w=tw;x=tx;y=ty;z=tz;initialized=true;channel.clear();}
            else{
                // Desired basis * inverse(previous basis), as 4207D0.
                double rw=tw*w+tx*x+ty*y+tz*z;
                double rx=-tw*x+tx*w-ty*z+tz*y;
                double ry=-tw*y+tx*z+ty*w-tz*x;
                double rz=-tw*z-tx*y+ty*x+tz*w;
                double length=Math.sqrt(rx*rx+ry*ry+rz*rz);
                // 55AB90 original normalization tolerance, not an MC smoothing threshold.
                double angle=length<1.e-4?0:2*Math.atan2(length,rw);
                double scale=length<1.e-4?0:angle/length;
                if(angle>Math.PI)scale=-(2*Math.PI-angle)/length;
                channel.delta[0]=(float)(rx*scale);channel.delta[1]=(float)(ry*scale);channel.delta[2]=(float)(rz*scale);
                channel.advance(dt,changed,seconds);
                if(channel.remaining==0&&(dt>0||changed&&seconds==0)){
                    w=tw;x=tx;y=ty;z=tz;
                }else{
                    double a=channel.increment[0],b=channel.increment[1],c=channel.increment[2];
                    double magnitude=Math.sqrt(a*a+b*b+c*c);
                    if(magnitude>=1.e-4){
                        double factor=Math.sin(magnitude/2)/magnitude,sw=Math.cos(magnitude/2);
                        double sx=a*factor,sy=b*factor,sz=c*factor;
                        double nw=sw*w-sx*x-sy*y-sz*z,nx=sw*x+sx*w+sy*z-sz*y;
                        double ny=sw*y-sx*z+sy*w+sz*x,nz=sw*z+sx*y-sy*x+sz*w;
                        double norm=Math.sqrt(nw*nw+nx*nx+ny*ny+nz*nz);
                        w=nw/norm;x=nx/norm;y=ny/norm;z=nz/norm;
                    }
                }
            }
            return new Sample(desired.forward(),desired.left(),desired.up(),w,-x,-y,-z);
        }
    }
    private record Source(double minimum,double step,double[][] rows) {}
    private final Source source=load();
    private static final class Holder {static final NativeThirdPersonCameraProfile PROFILE=new NativeThirdPersonCameraProfile();}
    public static NativeThirdPersonCameraProfile prepared(){return Holder.PROFILE;}
    private static Source load(){
        try(var stream=NativeThirdPersonCameraProfile.class.getResourceAsStream(
                "/assets/destiny2mod/native_third_person_camera.json")){
            if(stream==null)throw new IllegalStateException("Original third-person camera resource is absent");
            var root=JsonParser.parseReader(new InputStreamReader(stream,StandardCharsets.UTF_8)).getAsJsonObject();
            var profile=root.getAsJsonObject("profiles").getAsJsonObject(SOURCE_TAG);
            var samples=profile.getAsJsonArray("samples");
            double minimum=profile.get("pitch_min").getAsDouble(),step=profile.get("pitch_step").getAsDouble();
            double[][] rows=new double[samples.size()][7];
            for(int i=0;i<rows.length;i++){
                var row=samples.get(i).getAsJsonArray();
                for(int k=0;k<7;k++)rows[i][k]=row.get(k).getAsDouble();
            }
            return new Source(minimum,step,rows);
        }catch(java.io.IOException exception){throw new IllegalStateException("Cannot read original third-person camera",exception);}
    }
    /** MC pitch is positive downward. Units are source metres to MC blocks 1:1.
     * The finite table is compiled by D13E70/D07FF0 from sin(pitch/2); do not
     * apply another camera pitch rotation to the already sampled position. */
    public static Sample sample(float pitchDegrees){
        if(!Float.isFinite(pitchDegrees))throw new IllegalArgumentException("Finite actual camera pitch required");
        var source=prepared().source;
        double cursor=(Math.clamp(pitchDegrees,-90,90)-source.minimum())/source.step();
        int first=Math.min((int)Math.floor(cursor),source.rows().length-2);
        double alpha=cursor-first;var a=source.rows()[first];var b=source.rows()[first+1];
        double dot=0;for(int k=3;k<7;k++)dot+=a[k]*b[k];double sign=dot<0?-1:1;
        double w=a[3]+(sign*b[3]-a[3])*alpha,x=a[4]+(sign*b[4]-a[4])*alpha,
            y=a[5]+(sign*b[5]-a[5])*alpha,z=a[6]+(sign*b[6]-a[6])*alpha;
        double norm=Math.sqrt(w*w+x*x+y*y+z*z);
        return new Sample(a[0]+(b[0]-a[0])*alpha,a[1]+(b[1]-a[1])*alpha,a[2]+(b[2]-a[2])*alpha,
            w/norm,x/norm,y/norm,z/norm);
    }
    private NativeThirdPersonCameraProfile(){}
}
