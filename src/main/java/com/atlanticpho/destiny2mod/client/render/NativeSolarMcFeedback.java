package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarChildFeedbackClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildFeedbackSource;
import com.atlanticpho.destiny2mod.ability.NativeSolarFeedbackClock;
import com.atlanticpho.destiny2mod.ability.NativeSolarFeedbackCurves;
import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarWork29FeedbackClock;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.LongSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Local MC camera recipient for owned31DE requests. Source curves, duration and
 * maximum-absolute channel combination remain source-defined. MC camera mode,
 * screen-effect option and bounded recipient storage replace generic player context.
 * The colour compositor takes Work23 only. There is no 31C2 HUD recipient. */
final class NativeSolarMcFeedback {
    record Frame(Vec3 sourceLocalOffset,float pitchRadians,float yawRadians,float rollRadians) {
        private static final Frame EMPTY=new Frame(Vec3.ZERO,0,0,0);
        static Frame empty(){return EMPTY;}
    }
    private static final class Pulse {
        final int bank,direction;
        final long start;
        final float[] parameters,axis;
        final NativeSolarFeedbackClock.BankClock[] clocks=new NativeSolarFeedbackClock.BankClock[2];
        final float[][] seed=new float[2][3],sign=new float[2][3];
        NativeSolarChildFeedbackClock.Direction directional;
        long previousSample;
        Pulse(int bank,int direction,long start,float[] p,float[] axis) {
            this.bank=bank;this.direction=direction;this.start=start;
            parameters=p;this.axis=axis;
            previousSample=start;
        }
        float p(int byteOffset){return parameters[byteOffset/4-1];}
    }
    private final NativeSolarActorScene actors;
    private final NativeSolarFloatMath math;
    private final LongSupplier now;
    private final List<Pulse> pulses=new ArrayList<>();
    private int random;
    NativeSolarMcFeedback(NativeSolarActorScene actualActors,NativeSolarFloatMath actualMath,LongSupplier clock,int seed) {
        actors=Objects.requireNonNull(actualActors);math=Objects.requireNonNull(actualMath);now=Objects.requireNonNull(clock);random=seed;
    }
    void enqueueWork29(NativeSolarWork29Presentation.Request request) {
        enqueue(request.parameters().resourceTag(),request.parameters().original4Through34(),request.originalDirection());
    }
    /** Source1811040 starts all thirteen scalars at1; caller strength affects the
     * same primary strength fields as Work29's falloff publication. */
    void enqueueComponent(int feedback,int target,float[] direction,float strength) {
        var local=Minecraft.getInstance().player;
        if(local==null||!Objects.equals(actors.originalEntityForMcCollider(local),target))return;
        float[] parameters=new float[13];Arrays.fill(parameters,1);
        parameters[0]=parameters[2]=parameters[6]=parameters[12]=strength;
        // The component MC adapter supplies the actual recipient/contact pose;
        // it does not invent a global screen centre as the impact source.
        enqueue(feedback,parameters,direction);
    }
    /** The two actual3F70 child payloads have distinct31DE resources. The
     * recipient and impact point come from the same MC component/contact query.
     * EDB360 scales only parameters+8..+2C, after caller strength+4/C/1C/34. */
    void enqueueChildComponent(int component,int target,float[] direction,float strength) {
        var local=Minecraft.getInstance().player;
        if(local==null||!Objects.equals(actors.originalEntityForMcCollider(local),target))return;
        int resource=switch(component) {
            case NativeSolarChildFeedbackSource.CHILD_CONTACT -> 0x80C3A44C;
            case NativeSolarChildFeedbackSource.PATTERN_WORK_29 -> 0x80C3A71D;
            default -> throw new IllegalArgumentException("Unowned child feedback component");
        };
        float[] parameters=new float[13];Arrays.fill(parameters,1);
        parameters[0]=parameters[2]=parameters[6]=parameters[12]=strength;
        NativeSolarChildFeedbackSource.scaleFeedback(component,parameters);
        enqueue(resource,parameters,direction);
    }
    private void enqueue(int tag,float[] p,float[] direction) {
        if(p.length!=13||direction.length!=4)throw new IllegalArgumentException("Complete feedback source inputs required");
        //Original3FF7 context semantics are unconfirmed. Camera perspective
        //does not prove that context. MC's local player keeps the same local
        //presentation variant across FP/TP; recipient eligibility above stays
        //separate. The old camera-mode mapping produced a sustained red wash.
        float rowState=1;
        if(tag==0x80C3A64A||tag==0x80C3BAE4||tag==0x80C3C553) {
            for(var row:NativeSolarWork29FeedbackClock.rows(tag,rowState))
                add(row.bank31D8(),row.direction31C7(),p,direction);
        } else if(tag==0x80C3A71D||tag==0x80C3A6CF) {
            var row=NativeSolarChildFeedbackClock.row(tag,rowState);
            add(row.bank31D8(),row.direction31C7(),p,direction);
        } else if(tag==0x80C3A44C) {
            add(0x80C3A447,0x80C3A44A,p,direction);
        } else if(tag==0x80C3A4E8) {
            // BA3D/BA3E actual3F70+E0: two mutually exclusive3005 rows;
            // only the31C2 slot is populated. All other families are absent.
            return; // 31C2 alone has no camera or fullscreen recipient.
        } else throw new IllegalArgumentException("Unowned MC feedback resource");
    }
    private void add(int bank,int direction,float[] parameters,float[] axis) {
        var pulse=new Pulse(bank,direction,now.getAsLong(),parameters,localDirection(axis));
        for(int b=0;bank!=-1&&b<2;b++) {
            long duration=bank==0x80C3A6D4?NativeSolarWork29FeedbackClock.bankDurationTicks(pulse.p(0x18)):
                    bank==0x80C3A447?NativeSolarFeedbackClock.bankDurationTicks(b,pulse.p(0x18)):
                    NativeSolarChildFeedbackClock.bankDurationTicks(bank,b,pulse.p(0x18));
            if(duration>0)pulse.clocks[b]=new NativeSolarFeedbackClock.BankClock(pulse.start,duration,false);
            for(int channel=0;channel<3;channel++) {
                if(bank==0x80C3A818||bank==0x80C3A6D1) {
                    var draw=NativeSolarChildFeedbackClock.bankRandom(bank,b,random,true);
                    random=draw.randomState();pulse.seed[b][channel]=draw.seed();pulse.sign[b][channel]=draw.sign();
                } else {
                    var draw=NativeSolarWork29FeedbackClock.bankRandom(random);random=draw.randomState();
                    pulse.seed[b][channel]=draw.seed();pulse.sign[b][channel]=1;
                }
            }
        }
        if(direction!=-1) {
            var zero=new NativeSolarChildFeedbackClock.Vector(0,0,0);
            var relativeOrigin=new NativeSolarChildFeedbackClock.Vector(-pulse.axis[0],-pulse.axis[1],-pulse.axis[2]);
            var canonical=new NativeSolarChildFeedbackClock.Vector(0,0,1);
            var forward=new NativeSolarChildFeedbackClock.Vector(1,0,0);
            float range=Float.intBitsToFloat(direction==0x80C3A6D5?0x3C8EFA35:0x3DB2B8C2);
            pulse.directional=NativeSolarChildFeedbackClock.directionalEnqueue(-range,range,zero,relativeOrigin,
                    canonical,true,canonical,forward,random,math);
            random=pulse.directional.randomState();
        }
        if(pulses.size()==32)pulses.removeFirst();
        pulses.add(pulse);
    }
    /** Sample once per MC render frame before ComputeCameraAngles and frame projection.
     * Bank0 is source-camera-local displacement; bank1 is pitch/yaw/roll radians. */
    Frame sample(long sourceNow) {
        if(pulses.isEmpty())return Frame.empty();
        float gain=Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        float[][] banks=new float[2][3];
        float directionalPitch=0,directionalYaw=0;
        for(var pulse:pulses) {
            long elapsed=sourceNow-pulse.start;if(elapsed<0)continue;
            for(int b=0;b<2;b++) {
                var clock=pulse.clocks[b];if(clock==null)continue;
                var time=clock.observe(sourceNow);if(!time.admitted())continue;
                for(int c=0;c<3;c++) {
                    float value;
                    if(pulse.bank==0x80C3A6D4)value=NativeSolarWork29FeedbackClock.bankValue(b,c,time.normalized(),
                            pulse.seed[b][c],pulse.p(0x1C),1,1,gain,pulse.axis,math);
                    else if(pulse.bank==0x80C3A447) {
                        value=NativeSolarFeedbackClock.bankValue(b,c,time.normalized(),pulse.seed[b][c],
                                pulse.p(0x1C),pulse.sign[b][c],1,1,gain);
                        value=NativeSolarWork29FeedbackClock.projectBankChannel(2,b,c,value,pulse.axis,math);
                    } else value=NativeSolarChildFeedbackClock.bankValue(pulse.bank,b,c,time.normalized(),pulse.seed[b][c],
                            pulse.p(0x1C),pulse.sign[b][c],1,1,gain,pulse.axis[c],math);
                    banks[b][c]=NativeSolarFeedbackClock.chooseBankSlot(banks[b][c],value);
                }
            }
            float seconds=NativeSolarFeedbackClock.sourceSeconds(elapsed);
            if(pulse.directional!=null) {
                float delta=NativeSolarFeedbackClock.sourceSeconds(sourceNow-pulse.previousSample);
                float value=0;
                for(var chunk:NativeSolarFeedbackClock.directionalSamples(seconds,delta)) {
                    if(pulse.direction==0x80C3A722)value+=NativeSolarChildFeedbackClock.directionalValue(chunk.sourceTime(),
                            pulse.p(0x20),pulse.directional.angle(),pulse.p(0x24),gain,chunk.weight());
                    else if(pulse.direction==0x80C3A6D5)value+=NativeSolarWork29FeedbackClock.directionalValue(chunk.sourceTime(),
                            pulse.p(0x20),pulse.directional.angle(),pulse.p(0x24),gain,chunk.weight());
                    else {
                        var time=NativeSolarFeedbackClock.directionalCurveTime(chunk.sourceTime(),0,false);
                        if(time.admitted())value+=pulse.directional.angle()*NativeSolarFeedbackCurves.sample(0x80C3A44A,
                                0x18,time.normalized(),0).x()*pulse.p(0x24)*gain*chunk.weight();
                    }
                }
                directionalPitch+=pulse.directional.x()*value;directionalYaw+=pulse.directional.y()*value;
                pulse.previousSample=sourceNow;
            }
        }
        // All owned clocks are nonlooping. Retain a pulse until every authored
        // duration can expire; the literal maximum is2 seconds before caller scaling.
        pulses.removeIf(p->sourceNow>=p.start&&NativeSolarFeedbackClock.sourceSeconds(sourceNow-p.start)>
                2*Math.max(Math.max(p.p(0x18),p.p(0x28)),Math.max(p.p(8),p.p(0x20))));
        return new Frame(new Vec3(banks[0][0],banks[0][1],banks[0][2]),banks[1][0]+directionalPitch,
                banks[1][1]+directionalYaw,banks[1][2]);
    }
    private float[] localDirection(float[] sourceDirection) {
        var player=Minecraft.getInstance().player;if(player==null)return sourceDirection.clone();
        Integer entity=actors.originalEntityForMcCollider(player);if(entity==null)return sourceDirection.clone();
        float[] q=actors.originalEntityPose(entity).rotation();
        return NativeSolarSpawnTransform.rotate(new float[]{-q[0],-q[1],-q[2],q[3]},sourceDirection);
    }
    void close(){pulses.clear();}
}
