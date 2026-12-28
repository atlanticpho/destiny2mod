package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HexFormat;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Per-birth source record for an existing MC event adapter. This does not
 * start an original Work, select its native phase or execute its emitter. */
final class NativeSolarEventParticleRecord {
    /** An accepted birth keeps one clock domain for its whole life. A source
     * cast supplies actual server ticks. Other existing MC events retain their
     * measured receipt age, then advance only with the local tick ordinal. */
    static final class Clock {
        final boolean publishedCast;
        private final double birthTick,receiptOrdinal,receiptAgeTicks;
        Clock(boolean publishedCast,double birthTick,double receiptWorldTick,double receiptOrdinal){
            if(!Double.isFinite(birthTick)||!Double.isFinite(receiptWorldTick)||!Double.isFinite(receiptOrdinal))
                throw new IllegalArgumentException("Actual event birth and receipt clock required");
            this.publishedCast=publishedCast;this.birthTick=birthTick;this.receiptOrdinal=receiptOrdinal;
            receiptAgeTicks=receiptWorldTick-birthTick;
        }
        float elapsedSeconds(double actualClockTick){
            if(!Double.isFinite(actualClockTick))throw new IllegalArgumentException("Actual event clock sample required");
            return (float)((publishedCast?actualClockTick-birthTick:
                receiptAgeTicks+(actualClockTick-receiptOrdinal))/20.);
        }
    }
    static final class Source {
        final JsonObject program;
        final byte[] raw;
        final NativeSolarFloatMath floats;
        final NativeSolarOriginalMath math;
        final NativeSolarParticleRecordUpdate.Source update;
        private final boolean song3470d;

        static Source load(ResourceProvider provider,String resource)throws Exception {
            try(var reader=provider.openAsReader(ResourceLocation.parse(resource))){
                return read(JsonParser.parseReader(reader).getAsJsonObject(),NativeSolarMcNativeLibrary.load());
            }
        }
        static Source read(JsonObject asset,NativeSolarFloatMath floats)throws Exception {
            var raw=HexFormat.of().parseHex(asset.get("original_cpu_hex").getAsString());
            return new Source(asset.getAsJsonObject("decoded_program"),raw,floats,
                    "80C3470D".equals(asset.get("program").getAsString()));
        }
        private Source(JsonObject program,byte[] raw,NativeSolarFloatMath floats,boolean song3470d) {
            this.program=program;this.raw=raw;this.floats=floats;this.song3470d=song3470d;
            math=new NativeSolarOriginalMath(floats);update=NativeSolarParticleRecordUpdate.Source.of(raw);
        }
        Particle birth(int mcSeed){return new Particle(this,mcSeed);}
        private NativeSolarParticleCpu.Inputs inputs(){return new NativeSolarParticleCpu.Inputs(Map.of(),Map.of(),Map.of(),floats);}
        private NativeSolarParticleCpu.State initialState(int mcSeed) {return initialState(mcSeed,null);}
        private NativeSolarParticleCpu.State initialState(int mcSeed,NativeSolarWork33.Pose actualOwnerPose) {
            Map<Integer,NativeSolarParticleCpu.Transform> transforms;
            if(song3470d) {
                if(actualOwnerPose==null)throw new IllegalArgumentException("Song actual owner physical0 is absent");
                transforms=Map.of(0,new NativeSolarParticleCpu.Transform(actualOwnerPose.positionScale(),actualOwnerPose.rotation()));
            } else {
                var identity=new NativeSolarParticleCpu.Transform(new float[]{0,0,0,1},new float[]{0,0,0,1});
                transforms=Map.of(0,identity,1,identity);
            }
            var state=new NativeSolarParticleCpu.State(program,mcSeed,Map.of(),transforms);
            // Existing one-birth MC event clock starts at zero. Descriptor38
            // is absent, so its prefix copy of emitter age2 has no output.
            state.supplyOriginalDescriptor(40,0.0f);state.supplyOriginalDescriptor(2,0.0f);
            var inputs=inputs();
            NativeSolarParticleCpu.stage(state,7,inputs);NativeSolarParticleCpu.stage(state,0,inputs);
            NativeSolarParticleCpu.stage(state,1,inputs);return state;
        }
        /** Independent preview of the same birth stage6/2 lifetime producer.
         * This ephemeral state never advances the accepted event's RNG. The
         * legacy double-math stream differs by one float ULP for some seeds. */
        float lifetimeSeconds(int mcSeed) {
            //3470D descriptor5 is the authored default bank6 scalar15. Its
            //stages6/2 are empty: no pose or RNG preview is needed for life.
            if(song3470d)return program.getAsJsonArray("defaults").get(3).getAsJsonArray().get(3).getAsFloat();
            var state=initialState(mcSeed);var inputs=inputs();
            NativeSolarParticleCpu.stage(state,6,inputs);NativeSolarParticleCpu.stage(state,2,inputs);
            return state.originalUncheckedDescriptor(5,1)[0];
        }
    }

    static final class Particle {
        private final Source source;
        private final int mcSeed;
        private final NativeSongOfFlameEventPose songPose;
        private NativeSolarParticleCpu.State state;
        private NativeSolarParticleCpu.Inputs inputs;
        private float previousElapsed;
        private long updates;

        private Particle(Source source,int mcSeed){
            this.source=source;this.mcSeed=mcSeed;
            songPose=source.song3470d?new NativeSongOfFlameEventPose(source.floats):null;
        }
        boolean requiresOwnerPose(){return songPose!=null;}
        NativeSolarWork33.Pose sampleOwnerPose(net.minecraft.world.entity.Entity actualOwner,float partialTick,NativeSolarMcSpace space) {
            if(songPose==null)throw new IllegalStateException("This source does not own a Song pose publisher");
            return songPose.sample(actualOwner,partialTick,space);
        }
        private void initialize(NativeSolarParticleAttributes.View view,NativeSolarWork33.Pose actualOwnerPose) {
            state=source.initialState(mcSeed,actualOwnerPose);inputs=source.inputs();
            NativeSolarParticleBirthShapes.originalPrefix(state,
                    NativeSolarParticleBirthShapes.Modes.source(ByteBuffer.wrap(source.raw)),0,inputs,source.math);
            var birth=actualPose(state,Byte.toUnsignedInt(source.raw[0x40]));
            var reference=actualPose(state,Byte.toUnsignedInt(source.raw[0x41]));
            float[] position6=state.originalUncheckedDescriptor(6,3);
            float[] velocity7=state.originalUncheckedDescriptor(7,3);
            NativeSolarParticleBirthTransformMath.transform(reference,birth,position6,velocity7,
                    0,0,0,state.originalUncheckedScalar(36));
            state.originalDescriptorComponents(6,position6,3);
            state.originalDescriptorComponents(7,velocity7,3);
            NativeSolarParticleAttributes.original778720(state,null,true,birth.rotation(),reference,
                    view,source.math,
                    new NativeSolarGrenadeSourceGeometry.OriginalMath(){
                        @Override public float atan2f(float y,float x){return source.math.arcTangent2(y,x);}
                        @Override public float lengthXYZ(float x,float y,float z){return length(x,y,z,source.math);}
                    });
        }

        float[] shaderInputs(float elapsedSeconds,NativeSolarParticleAttributes.View actualView,int[] consumedLanes,int rowCount) {
            return shaderInputs(elapsedSeconds,actualView,consumedLanes,rowCount,null);
        }
        float[] shaderInputs(float elapsedSeconds,NativeSolarParticleAttributes.View actualView,int[] consumedLanes,int rowCount,
                             NativeSolarWork33.Pose actualOwnerPose) {
            if(!Float.isFinite(elapsedSeconds)||elapsedSeconds<0)throw new IllegalArgumentException("Actual MC event age required");
            if(source.song3470d&&actualOwnerPose==null)throw new IllegalArgumentException("Song actual owner physical0 is absent");
            boolean first=state==null;
            if(first)initialize(actualView,actualOwnerPose);
            //Work placement refreshes physical0. Existing local position and
            //velocity survive; a repeated elapsed only refreshes the frame.
            if(source.song3470d)state.supplyOriginalTransform(0,
                    new NativeSolarParticleCpu.Transform(actualOwnerPose.positionScale(),actualOwnerPose.rotation()));
            if(elapsedSeconds<previousElapsed)throw new IllegalArgumentException("MC event clock moved backwards");
            // Render callbacks sharing the same elapsed time must not consume
            // another RNG value, advance age, apply drag or move the record.
            if(first||elapsedSeconds>previousElapsed) {
                float delta=elapsedSeconds-previousElapsed;
                NativeSolarParticleRecordUpdate.advance(state,source.update,
                        new NativeSolarParticleRecordUpdate.Context(delta,actualPose(state,Byte.toUnsignedInt(source.raw[0x41])),null,
                                actualView,
                                0.0f,true,0,1,false),inputs,source.math);
                NativeSolarParticleCpu.stage(state,5,inputs);
                NativeSolarParticleRecordUpdate.finishOriginalRenderRecord(state,false);
                previousElapsed=elapsedSeconds;updates++;
            }
            float[] result=new float[rowCount*4];
            for(int row=0;row<rowCount;row++) {
                int mask=consumedLanes[row];
                state.copyOriginalTransportRow(1,row,mask,result,row*4);
            }
            return result;
        }
        long updateCount(){return updates;}
        int originalSeed(){return state.originalSeed();}
        float[] descriptor(int index,int count){return state.originalUncheckedDescriptor(index,count);}
    }
    private static NativeSolarWork33.Pose actualPose(NativeSolarParticleCpu.State state,int physicalSlot) {
        var pose=state.originalTransform(physicalSlot);
        if(pose==null)throw new IllegalArgumentException("Actual source physical transform missing: "+physicalSlot);
        return new NativeSolarWork33.Pose(pose.quaternion(),pose.position());
    }
    private static float length(float x,float y,float z,NativeSolarOriginalMath math) {
        float square=(y*y+x*x)+z*z,estimate=math.reciprocalSqrtEstimate(square);
        float correction=(estimate*estimate)*(0.5f*square),inverse=(0.5f-correction)*estimate+estimate;
        if(Float.isNaN(inverse))inverse=estimate;return inverse==Float.POSITIVE_INFINITY?0.0f:inverse*square;
    }
    private NativeSolarEventParticleRecord(){}
}
