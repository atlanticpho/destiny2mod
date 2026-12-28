package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.render.NativeFistsFeedbackSourceDefinitions.*;
import com.atlanticpho.destiny2mod.ability.*;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Real MC local recipient for complete Fists31DE requests. Current source
 * fields, all135 programs, clocks and gains feed the shared camera compositor.
 * MC supplies one local presentation context across FP/TP and its actual screen
 * effect option. Native3FF7/category tables/queue priority are not claimed.
 * Device-only families retain timing and random draws without hardware output. */
final class NativeFistsMcFeedback {
    enum OriginKind { WORK13_NULL_CONTEXT,WORK29_ACTUAL_CONTEXT,COMPONENT_ACTUAL_CONTEXT }
    record Source(int sequence,int work,int sourceOffset,int feedback,OriginKind origin) {}
    /** Direct Work29/component callers preserve their own real source context
     * and original13scalars. They are not disguised as Work13 declarations. */
    record OriginalRequest(Source source,long actualSourceOwner,long actualPaidCast,
                           NativeFistsWork13.Recipient recipient,float[] original4Through34,
                           NativeSolarWork33.Pose actualOptionalContextActor) {
        OriginalRequest {Objects.requireNonNull(source);Objects.requireNonNull(recipient);if(original4Through34.length!=13)throw new IllegalArgumentException("All13 original feedback scalars required");original4Through34=original4Through34.clone();if(source.origin()!=OriginKind.WORK13_NULL_CONTEXT)Objects.requireNonNull(actualOptionalContextActor,"Actual original context actor must be resolved; no sourceOrigin substitution");}
        @Override public float[] original4Through34(){return original4Through34.clone();}
    }
    interface RecipientProvider {
        long actualSourceOwner();long actualPaidCast();
        List<NativeFistsWork13.Recipient> actualRecipients(NativeFistsWork13.Definition source);
        float[] currentBoundInput(int index);
        boolean actualLocalRecipient(NativeFistsWork13.Recipient actual);
        NativeSolarWork33.Pose actualLocalRecipientPose();
        /** Current1937110/1938CD0 writes slot590 from its real view position,
         * distance and orientation. The actual MC recipient view is therefore
         * the MainCamera, not entity RootD0 or player-eye substitution. Native
         * view-controller instance identity remains explicitly unrecovered. */
        default NativeSolarChildFeedbackClock.Vector actualFeedbackRecipientPosition(){var actual=space().positionFromMc(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());return new NativeSolarChildFeedbackClock.Vector((float)actual.x,(float)actual.y,(float)actual.z);}
        NativeSolarChildFeedbackClock.Vector actualRecipientPlaneNormal();
        NativeSolarChildFeedbackClock.Vector actualRecipientForward();
        NativeSolarMcSpace space();NativeSolarFloatMath math();
        int nextOriginalRandomState();
    }
    private static final List<Unit> UNITS=new ArrayList<>();
    private static Object level;
    private static void sync(){var actual=Minecraft.getInstance().level;if(level==actual)return;level=actual;for(int i=UNITS.size()-1;i>=0;i--)UNITS.get(i).hardStop("actual_world_changed");}
    private static long now(){var mc=Minecraft.getInstance();if(mc.level==null)throw new IllegalStateException("Actual feedback world clock required");float p=mc.getTimer().getGameTimeDeltaPartialTick(false);return NativeSolarMcClock.sourceTicks(mc.level.getGameTime())+(long)(Math.max(0,Math.min(1,p))*NativeSolarMcClock.SOURCE_TICKS_PER_MC_TICK);}
    static boolean hasLive(){sync();return UNITS.stream().anyMatch(u->!u.pulses.isEmpty());}
    static void accumulateCamera(long sourceNow,float[] offset,float[] angles){
        sync();
        // sample retires a finished unit in place. Preserve bank tie order.
        for(int i=0;i<UNITS.size();){
            var unit=UNITS.get(i);
            NativeSolarMcCameraFeedback.accumulate(unit.sample(sourceNow),offset,angles);
            if(!unit.ended||!unit.pulses.isEmpty())i++;
        }
    }
    record SourceSet(Map<Integer,Definition> definitions,Map<Long,NativeFistsWork13.ParameterCurve> programs){
        static SourceSet prepare(JsonObject data){
            var definitions=new LinkedHashMap<Integer,Definition>();
            for(var item:data.getAsJsonArray("definitions")){
                var row=item.getAsJsonObject();
                definitions.put(Integer.parseUnsignedInt(row.get("tag").getAsString(),16),NativeFistsFeedbackSourceDefinitions.decode(row));
            }
            var programs=new LinkedHashMap<Long,NativeFistsWork13.ParameterCurve>();
            for(var item:data.getAsJsonArray("programs")){
                var row=item.getAsJsonObject();
                int tag=Integer.parseUnsignedInt(row.get("resource").getAsString(),16),offset=row.get("offset").getAsInt();
                var constants=new ArrayList<NativeSolarNamedGraph.Vec4>();
                for(var words:row.getAsJsonArray("constants_bits")){
                    var bits=words.getAsJsonArray();
                    constants.add(new NativeSolarNamedGraph.Vec4((int)bits.get(0).getAsLong(),(int)bits.get(1).getAsLong(),(int)bits.get(2).getAsLong(),(int)bits.get(3).getAsLong()));
                }
                programs.put((long)tag<<32|Integer.toUnsignedLong(offset),new NativeFistsWork13.ParameterCurve(offset,
                        java.util.HexFormat.of().parseHex(row.get("code").getAsString()),List.copyOf(constants),new int[0]));
            }
            return new SourceSet(Map.copyOf(definitions),Map.copyOf(programs));
        }
        Definition require(int tag,String schema){return Objects.requireNonNull(definitions.get(tag));}
        float[] sample(int tag,int offset,float time,float seed){
            var curve=programs.get((long)tag<<32|Integer.toUnsignedLong(offset));
            return NativeSolarGraphExpressions.evaluate(curve.code(),curve.constants(),index->{
                float value=switch(index){case 0->time;case 1->seed;default->throw new IllegalArgumentException("Unbound feedback program input");};
                return new float[]{value,value,value,value};
            });
        }
    }
    private static final class Pulse {
        final OriginalRequest request;final int bank,vector,channels,rgb,direction;final long start;final float[] p,axis;
        final boolean loop;
        final NativeSolarFeedbackClock.BankClock[] clocks=new NativeSolarFeedbackClock.BankClock[2];
        final long[] bankDurations=new long[2];
        final float[][] seed=new float[2][3],sign=new float[2][3];
        NativeSolarChildFeedbackClock.Direction directional;long previous;
        float channelElapsed,rgbElapsed,directionalElapsed;
        boolean channelActive,rgbActive,directionalActive;
        Banks bankSource;VectorSource vectorSource;DirectionSource directionSource;float channelDuration,rgbDuration;
        Pulse(OriginalRequest r,Row row,long start,float[] axis,boolean loop){request=r;this.start=start;previous=start;p=r.original4Through34;this.axis=axis;this.loop=loop;bank=row.bank();vector=row.vector();channels=row.channels();rgb=row.rgb();direction=row.direction();}
        float p(int offset){return p[offset/4-1];}
    }
    static final class Unit implements NativeFistsWholeStartupEvents.Feedback {
        private final java.util.function.BiFunction<Integer,String,Definition> definitions;
        private final RecipientProvider provider;private final List<Pulse> pulses=new ArrayList<>();
        private boolean ended,stopped;private long actualRootClock;
        private int actualCancelCalls,cancelledRows,naturallyRetiredRows,hardStoppedRows;
        Unit(RecipientProvider actual){this(actual,NativeFistsFeedbackSourceDefinitions::require);}
        Unit(RecipientProvider actual,java.util.function.BiFunction<Integer,String,Definition> selectedDefinitions){definitions=Objects.requireNonNull(selectedDefinitions);provider=Objects.requireNonNull(actual);sync();if(provider.actualSourceOwner()==0||provider.actualPaidCast()==0)throw new IllegalArgumentException("Actual feedback sequence allocation and paid identity required");UNITS.add(this);}
        private SourceSet sourceSet;
        Unit(RecipientProvider actual,SourceSet sourceSet){this(actual,sourceSet::require);this.sourceSet=sourceSet;}
        private float program(int tag,int offset,float time,float seed,NativeSolarFloatMath math){return vector(tag,offset,time,seed,math)[0];}
        private float[] vector(int tag,int offset,float time,float seed,NativeSolarFloatMath math){
            if(sourceSet!=null)return sourceSet.sample(tag,offset,time,seed);
            var v=NativeFistsFeedbackCurves.sampleProgram(tag,offset,time,seed,math::roundIntegerToFloat);
            float[] out={v.x(),v.y(),v.z(),v.w()};for(float x:out)if(!Float.isFinite(x))return new float[4];return out;
        }
        private Definition def(int tag,String schema){return Objects.requireNonNull(definitions.apply(tag,schema));}
        public long actualSourceOwner(){return provider.actualSourceOwner();}public long actualPaidCast(){return provider.actualPaidCast();}
        public List<NativeFistsWork13.Recipient> actualRecipients(NativeFistsWork13.Definition source){var out=new ArrayList<NativeFistsWork13.Recipient>();for(var r:provider.actualRecipients(source)){
            if(provider.actualLocalRecipient(r)){var point=provider.actualFeedbackRecipientPosition();float[] origin=r.sourceOrigin();float[] direction=normalizeBroadcast(point.x()-origin[0],point.y()-origin[1],point.z()-origin[2],provider.math());out.add(new NativeFistsWork13.Recipient(r.selectedActor(),r.recipientActor(),r.receiverContext60(),origin,direction));}
            else out.add(r);
        }return out;}
        public float[] currentBoundInput(int index){return provider.currentBoundInput(index);}
        public void enqueue(NativeFistsWork13.Request request){var source=request.source();enqueue(new OriginalRequest(new Source(source.sequence(),source.work(),source.sourceOffset(),source.feedback(),OriginKind.WORK13_NULL_CONTEXT),request.actualSourceOwner(),request.actualPaidCast(),request.recipient(),request.original4Through34(),null));}
        void enqueue(OriginalRequest request){
            if(stopped||ended||request.actualSourceOwner()!=actualSourceOwner()||request.actualPaidCast()!=actualPaidCast())throw new IllegalArgumentException("Foreign or ended actual feedback owner");
            if(!provider.actualLocalRecipient(request.recipient()))return;
            var source=(RequestRows)def(request.source().feedback(),"808031DE");boolean loop=source.loop();
            for(var row:source.rows()){
                if((row.flags()&1)!=0)throw new IllegalArgumentException("Unbound source caller-flag restriction");
                float[] q=provider.actualLocalRecipientPose().rotation();
                q[0]=-q[0];q[1]=-q[1];q[2]=-q[2];
                float[] axis=NativeSolarSpawnTransform.rotate(q,request.recipient().sourceDirection());
                var pulse=new Pulse(request,row,now(),axis,loop);prepare(pulse);pulses.add(pulse);


            }
        }
        private void prepare(Pulse pulse){var math=provider.math();
            // Current19164E0 dispatches these admitted children in this order.
            // Each D3/CE enqueue consumes one original LCG draw; wrapping does not.
            if(pulse.vector!=-1)pulse.vectorSource=(VectorSource)def(pulse.vector,"808031C2");
            if(pulse.channels!=-1){provider.nextOriginalRandomState();pulse.channelActive=true;pulse.channelDuration=((Device)def(pulse.channels,"808031D3")).duration()*pulse.p(8);}
            if(pulse.rgb!=-1){provider.nextOriginalRandomState();pulse.rgbActive=true;pulse.rgbDuration=((Device)def(pulse.rgb,"808031CE")).duration();}
            if(pulse.bank!=-1){var source=pulse.bankSource=(Banks)def(pulse.bank,"808031D8");
                for(int b=0;b<2;b++){var bank=source.banks()[b];float duration=bank.duration()*pulse.p(0x18);if(!(duration>0))continue;pulse.bankDurations[b]=ticks(duration);pulse.clocks[b]=new NativeSolarFeedbackClock.BankClock(pulse.start,pulse.bankDurations[b],pulse.loop);}
                // CurrentB90F40 advances channel first, then bank0/bank1.
                // Zero-duration banks consume no seed or optional sign draw.
                for(int c=0;c<3;c++)for(int b=0;b<2;b++){
                    if(pulse.clocks[b]==null)continue;var bank=source.banks()[b];
                    int state=provider.nextOriginalRandomState();pulse.seed[b][c]=(float)(state>>>16)*Float.intBitsToFloat(0x37800080);pulse.sign[b][c]=1;
                    if(bank.signs()[c]!=0&&provider.nextOriginalRandomState()<0)pulse.sign[b][c]=-1;
                }
            }
            if(pulse.direction!=-1){var source=pulse.directionSource=(DirectionSource)def(pulse.direction,"808031C7");if(source.modeD()!=1)throw new IllegalArgumentException("Unadmitted source directional plane mode");
                int mode=source.modeC();float[] broadcast=pulse.request.recipient().sourceDirection();NativeSolarChildFeedbackClock.Vector actual=null;
                if(mode==1)actual=new NativeSolarChildFeedbackClock.Vector(broadcast[0],broadcast[1],broadcast[2]);
                else if(mode==3){
                    if(pulse.request.source().origin()==OriginKind.WORK13_NULL_CONTEXT){
                        // Current Work13 passes optional context=NULL, local178
                        // stays -1, and191880C copies immutable21DCFF8 zero XYZ.
                        actual=new NativeSolarChildFeedbackClock.Vector(0,0,0);
                    }else{var recipient=provider.actualLocalRecipientPose().positionScale();var optional=Objects.requireNonNull(pulse.request.actualOptionalContextActor()).positionScale();actual=new NativeSolarChildFeedbackClock.Vector(recipient[0]-optional[0],recipient[1]-optional[1],recipient[2]-optional[2]);}
                }
                Objects.requireNonNull(actual,"Actual original Fists directional mode required");var zero=new NativeSolarChildFeedbackClock.Vector(0,0,0);int prior=provider.nextOriginalRandomState();
                // directionalEnqueue advances one original LCG. The caller has
                // already supplied that actual new state, so invert its bijection.
                int before=(prior-1013904223)*0xFEE058C5;
                pulse.directional=NativeSolarChildFeedbackClock.directionalEnqueue(source.angles()[0],source.angles()[1],actual,zero,actual,true,provider.actualRecipientPlaneNormal(),provider.actualRecipientForward(),before,math);pulse.directionalActive=true;}
        }
        public void cancel(long sourceOwner,int work){actualCancelCalls++;int before=pulses.size();pulses.removeIf(p->p.request.actualSourceOwner()==sourceOwner&&p.request.source().work()==work);cancelledRows+=before-pulses.size();}
        public void frame(long actualSourceNow){actualRootClock=actualSourceNow;retireFinished(now());}
        public void endPaidOwner(String reason){ended=true;/* source31D1 tails remain queued */}
        public void hardStop(String reason){if(stopped)return;stopped=true;ended=true;hardStoppedRows+=pulses.size();pulses.clear();UNITS.remove(this);}
        public boolean released(){if(!stopped&&Minecraft.getInstance().level!=null)retireFinished(now());return ended&&pulses.isEmpty();}
        private void retireFinished(long sourceNow){int before=pulses.size();pulses.removeIf(p->!hasPendingFamily(p,sourceNow));naturallyRetiredRows+=before-pulses.size();if(ended&&pulses.isEmpty())UNITS.remove(this);}
        /** Expiration is a property of each original child queue. A looping
         * row is not assigned an invented maximum lifetime. The accumulated
         * float clocks are advanced only by the actual once-per-frame sample. */
        private boolean hasPendingFamily(Pulse p,long sourceNow){
            if(sourceNow<p.start)return true;
            if(p.channelActive||p.rgbActive||p.directionalActive)return true;
            long elapsed=sourceNow-p.start;
            for(int b=0;b<2;b++)if(p.clocks[b]!=null&&(p.loop||Long.compareUnsigned(elapsed,p.bankDurations[b])<=0))return true;
            if(p.vector!=-1){var d=p.vectorSource;for(int i=0;i<2;i++){
                long duration=ticks(d.durations()[i]*p.p(0x28));
                if(NativeSolarFeedbackClock.vectorCurveTime(elapsed,duration,p.loop).admitted())return true;
            }}
            return false;
        }
        /** CurrentA74A40 samples old elapsed before this update. A9BA30's
         * queue maximum is authored-max * caller8, deliberately separate
         * from the per-channel caller8/caller10 sampling scales. */
        private void advanceChannels(Pulse p,float delta){
            if(!p.channelActive)return;
            float duration=p.channelDuration;
            p.channelElapsed+=delta;
            if(p.channelElapsed>duration){if(p.loop)p.channelElapsed%=duration;else{p.channelActive=false;}}
        }
        /** Current35F4D0 updates every live RGB entry after selecting the
         * visible priority, and subtracts only one duration when looping. */
        private void advanceRgb(Pulse p,float duration,float delta){
            p.rgbElapsed+=delta;
            if(p.rgbElapsed>duration){if(p.loop)p.rgbElapsed-=duration;else{p.rgbActive=false;p.rgbElapsed=0;}}
        }
        /** Current17D9EC0 advances1E8BE0 before the later1E2870 grid
         * sampler. Unlike D3/CE, direction samples the updated float time. */
        private void advanceDirectional(Pulse p,float delta){
            if(!p.directionalActive)return;
            float duration=p.directionSource.duration()*p.p(0x20);
            p.directionalElapsed+=delta;
            if(p.loop&&p.directionalElapsed>duration)p.directionalElapsed%=duration;
            if(p.directionalElapsed>duration)p.directionalActive=false;
        }
        private void sampleBanks(Pulse pulse,long sourceNow,float gain,float[][] output){
            float context=pulse.bankSource.context();
            var definitions=pulse.bankSource.banks();
            var math=provider.math();
            for(int bank=0;bank<2;bank++){
                if(pulse.clocks[bank]==null)continue;
                var time=pulse.clocks[bank].observe(sourceNow);
                if(!time.admitted())continue;
                var row=definitions[bank];
                var amplitudes=row.amplitudes();
                var channels=row.offsets();
                int mode=row.mode();
                for(int channel=0;channel<3;channel++){
                    var offsets=channels[channel];
                    float seed=pulse.seed[bank][channel];
                    float frequency=program(pulse.bank,offsets[2],time.normalized(),seed,math);
                    float phase=frequency*.5f*time.normalized();
                    phase-=(float)Math.floor(phase+.5f);
                    float wave=program(pulse.bank,offsets[0],Math.abs(phase+phase),seed,math);
                    float value=program(pulse.bank,offsets[1],time.normalized(),seed,math)*amplitudes[channel];
                    value*=wave;
                    value*=pulse.p(0x1C);
                    value*=pulse.sign[bank][channel];
                    value*=context;
                    if(bank==1)value*=Float.intBitsToFloat(0x3C8EFA35);
                    value*=gain;
                    value=NativeSolarWork29FeedbackClock.projectBankChannel(mode,bank,channel,value,pulse.axis,math);
                    output[bank][channel]=NativeSolarFeedbackClock.chooseBankSlot(output[bank][channel],value);
                }
            }
        }
        private NativeSolarMcFeedback.Frame sample(long sourceNow){
            float gain=Minecraft.getInstance().options.screenEffectScale().get().floatValue();float[][] banks=new float[2][3];float directionalPitch=0,directionalYaw=0;
            for(var p:pulses){long elapsed=sourceNow-p.start;if(elapsed<0)continue;
                float delta=NativeSolarFeedbackClock.sourceSeconds(sourceNow-p.previous);advanceDirectional(p,delta);
                if(p.bank!=-1)sampleBanks(p,sourceNow,gain,banks);

                // Current1EBF70 slot14 is caller24 strength, slot18 is caller20
                // duration. The selected/random angle affects only sin/cos.
                if(p.directional!=null&&p.directionalActive){var d=p.directionSource;float duration=d.duration()*p.p(0x20),value=0;for(var chunk:NativeSolarFeedbackClock.directionalSamples(p.directionalElapsed,delta)){var t=NativeSolarFeedbackClock.directionalCurveTime(chunk.sourceTime(),duration,p.loop);if(t.admitted())value+=program(p.direction,d.offset(),t.normalized(),0,provider.math())*p.p(0x24)*gain*chunk.weight();}directionalPitch+=p.directional.x()*value;directionalYaw+=p.directional.y()*value;}
                if(p.rgbActive)advanceRgb(p,p.rgbDuration,delta);
                advanceChannels(p,delta);p.previous=sourceNow;
            }
            retireFinished(sourceNow);
            var offset=new Vec3(NativeSkillMetric.blocks(banks[0][0]),NativeSkillMetric.blocks(banks[0][1]),NativeSkillMetric.blocks(banks[0][2]));return new NativeSolarMcFeedback.Frame(offset,banks[1][0]+directionalPitch,banks[1][1]+directionalYaw,banks[1][2]);
        }
        public Map<String,Object> snapshot(){
            var out=new LinkedHashMap<String,Object>();out.put("live_feedback_rows",pulses.size());
            out.put("live_original_loop_rows",pulses.stream().filter(p->p.loop).count());out.put("actual_root_source_tick",actualRootClock);
            out.put("actual_cancel_calls",actualCancelCalls);out.put("actual_cancelled_rows",cancelledRows);out.put("naturally_retired_rows",naturallyRetiredRows);out.put("hard_stopped_rows",hardStoppedRows);
            out.put("actual_family_clocks",pulses.stream().map(p->{var row=new LinkedHashMap<String,Object>();
                row.put("sequence",String.format("%08X",p.request.source().sequence()));row.put("work",p.request.source().work());row.put("source18_loop",p.loop);
                row.put("actual_source_owner",p.request.actualSourceOwner());row.put("actual_paid_cast",p.request.actualPaidCast());row.put("actual_last_sample",p.previous);
                row.put("channel_active",p.channelActive);row.put("channel_elapsed",p.channelElapsed);
                row.put("RGB_active",p.rgbActive);row.put("RGB_elapsed",p.rgbElapsed);
                row.put("directional_active",p.directionalActive);row.put("directional_elapsed",p.directionalElapsed);return Map.copyOf(row);
            }).toList());

            out.put("MC_screen_setting","actual Minecraft screenEffectScale; native category/settings tables not captured");out.put("MC_local_context_across_views",true);
            out.put("native_queue_priority_recovered",false);out.put("hardware_backend_supported",false);out.put("paid_owner_ended",ended);out.put("hard_stopped",stopped);return Map.copyOf(out);
        }
    }
    /** A9BA30 uses subtraction/comparison selections, preserving the first
     * operand on equal finite source values rather than changing the order. */

    /** Current1E3490 normalization, not a guessed canonical-axis fallback. */
    private static float[] normalizeBroadcast(float x,float y,float z,NativeSolarFloatMath math){float square=y*y+x*x;square+=z*z;float estimate=math.reciprocalSqrtEstimate(square);float half=.5f*square;float correction=estimate*estimate;correction*=half;float refined=.5f-correction;refined*=estimate;refined+=estimate;if(Float.isNaN(refined))refined=estimate;if(refined==Float.POSITIVE_INFINITY)return new float[4];return new float[]{x*refined,y*refined,z*refined,0};}
    private static long ticks(float seconds){return NativeSolarGrenadePhaseClock.toSourceTicks(seconds);}
    private NativeFistsMcFeedback(){}
}
