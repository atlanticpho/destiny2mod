package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Actual MC child allocation requests from original Work16 start callbacks.
 * Original transforms/creation constants/shared RNG are used. The MC allocator
 * owns IDs, related actor membership and authority; no D2 pool is reproduced. */
final class NativeFistsActionChildren implements NativeFistsWholeStartupEvents.Children {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    record Request(int originalParentSequence,int originalParentWork,int originalWrapper,
                   int creationKind,LivingEntity actualControlledSourceActor,
                   NativeSolarWork16.Frame actualSourceFrame,
                   Map<String,float[]> actualCreationNamespace,Object actualParentAllocation,
                   long actualParentSourceNow,String MCBridge) {
        Request {Objects.requireNonNull(actualControlledSourceActor);Objects.requireNonNull(actualSourceFrame);Objects.requireNonNull(actualParentAllocation);var copy=new LinkedHashMap<String,float[]>();actualCreationNamespace.forEach((k,v)->copy.put(k,v.clone()));actualCreationNamespace=Collections.unmodifiableMap(copy);}
    }
    interface Host {
        int sequence();Object actualAllocation();long sourceNow();
        LivingEntity actualControlledSourceActor();
        NativeSolarMcSpace space();NativeSolarFloatMath math();
        NativeSolarWorkClock.SharedRandom actualSharedRandom();
        List<NativeSolarWork33.Pose> actualSourceFrames(int selector);
        NativeSolarWork33.Pose actualSelectedActorFrame();
        float[] currentBoundInput(int index);
        /** The concrete full-owner allocator creates the source wrapper's
         * actual component contexts and scenes, not another paid cast. */
        void allocateActualChild(Request actual);
    }
    private static final Map<Long,Integer> WRAPPERS=Map.ofEntries(
        Map.entry(0x906A260813560000L,0x80C333BE),Map.entry(0xA23C2D4616C90000L,0x80C333C2),
        Map.entry(0x4DC229D815970000L,0x80C3C9C8),Map.entry(0x49806A9CDE970000L,0x80C34555),
        Map.entry(0xD046EEC06BBD0000L,0x80C34F00),Map.entry(0xE9624A0255090000L,0x80C3A12C),
        Map.entry(0x5033E9923C350000L,0x80C36ABE),
        Map.entry(0x27DF6B00790F0000L,0x80D8DF26),Map.entry(0x7E197AAA4B030000L,0x80D8A0C4),Map.entry(0x7FFB8C0FF4810000L,0x80D8DB84),
        Map.entry(0x2AC7797D92670000L,0x80C34559));
    private final Host host;
    private final java.util.function.BiFunction<Integer,Integer,NativeSolarWork16.Definition> definitions;
    private final java.util.function.ToIntFunction<NativeSolarWork16.Reference> wrappers;
    private int allocations;
    private boolean ended,stopped;
    NativeFistsActionChildren(Host actual){this(actual,NativeFistsActionChildren::source,NativeFistsActionChildren::originalWrapper);}
    NativeFistsActionChildren(Host actual,
            java.util.function.BiFunction<Integer,Integer,NativeSolarWork16.Definition> preparedDefinitions,
            java.util.function.ToIntFunction<NativeSolarWork16.Reference> verifiedWrappers){
        host=Objects.requireNonNull(actual);definitions=Objects.requireNonNull(preparedDefinitions);wrappers=Objects.requireNonNull(verifiedWrappers);
    }
    private static NativeSolarWork16.Definition source(int sequence,int work){return sequence==0x80C3D860&&work==6?NativeFistsStartWork16Source.SOURCE:NativeFistsSurfaceSources.SEQUENCES.contains(sequence)?NativeFistsSurfaceSources.work16(sequence,work):NativeFistsActionWork16Sources.require(sequence,work);}
    public NativeSolarSequenceOwner.Callbacks create(NativeThermiteSourceTimeline.Work work,NativeSolarWorkClock.State clock){
        if(work.kind()!=16)throw new IllegalArgumentException("Original Fists Work16 required");
        var source=Objects.requireNonNull(definitions.apply(host.sequence(),work.index()));
        return new NativeSolarSequenceOwner.Callbacks(null,(index,state,elapsed)->{
            if(index!=work.index()||state!=clock||stopped||ended)throw new IllegalStateException("Different/ended actual Work16 owner");
            spawn(source);
        },(i,s)->{},(i,s)->{},null,null);
    }
    private void spawn(NativeSolarWork16.Definition source){
        var actor=host.actualControlledSourceActor();if(actor.isRemoved())return;
        if(source.distribution()!=null)throw new IllegalArgumentException("No authored Fists Work16 distribution");
        int wrapper=wrappers.applyAsInt(source.resource());
        var names=creationNamespace(source,host::currentBoundInput);
        List<NativeSolarWork33.Pose> frames=source.creationKind()==0?List.of(host.actualSelectedActorFrame()):host.actualSourceFrames(source.frameSelector());
        if(frames.size()>25)frames=frames.subList(0,25);

        for(var pose:frames){
            NativeSolarWork16.Frame frame=new NativeSolarWork16.Frame(pose.rotation(),pose.positionScale());
            if(source.creationKind()==2){
                frame=transformed(source,frame,host.math());
                if(source.correction65())frame=actualBlockCorrection(frame);
                // The original scaled() and createIndependent() each consume
                // shared RNG even for the authored ranges1..1 and0..0.
                float scale=host.actualSharedRandom().range(source.minimumScale(),source.maximumScale());
                frame.positionAndScale()[3]=scale;
                host.actualSharedRandom().range(source.minimumAmplitude(),source.maximumAmplitude());
            }
            host.allocateActualChild(new Request(source.ownerResource(),source.workIndex(),wrapper,source.creationKind(),actor,frame,names,host.actualAllocation(),host.sourceNow(),
                source.creationKind()==0?"MC real controlled actor related allocation; native relation pools/authority not asserted":"MC independent source-frame allocation at actual Work16 start; no source replay"));allocations++;
        }

    }
    static int originalWrapper(NativeSolarWork16.Reference reference){
        return reference.directTag()!=-1?reference.directTag():Objects.requireNonNull(WRAPPERS.get(reference.hash64()),"Exact original Work16 wrapper resolution required");
    }
    /** Evaluate every authored key against its own sequence's bound table.
     * This is the same path used by the actual allocator, without an actor or
     * allocation side effect for source-binding checks. */
    static Map<String,float[]> creationNamespace(NativeSolarWork16.Definition source,java.util.function.IntFunction<float[]> currentBoundInput){
        var names=new LinkedHashMap<String,float[]>();
        for(var input:source.creationInputs()){
            float[] value;
            if(input.authoredConstant()!=null){var v=input.authoredConstant();value=new float[]{Float.intBitsToFloat(v.xBits()),Float.intBitsToFloat(v.yBits()),Float.intBitsToFloat(v.zBits()),Float.intBitsToFloat(v.wBits())};}
            else value=Objects.requireNonNull(currentBoundInput.apply(input.ownerInputIndex())).clone();
            if(value.length!=4)throw new IllegalArgumentException("Actual source creation float4 required");
            // Original capacity32; D86C preserves all seven authored entries.
            if(names.size()>=32)break;names.put(HEX.toHexDigits(input.key()),value);
        }
        return names;
    }
    private static NativeSolarWork16.Frame transformed(NativeSolarWork16.Definition d,NativeSolarWork16.Frame frame,NativeSolarFloatMath math){
        float[] q=frame.quaternion(),p=frame.positionAndScale(),offset=d.displacement();
        float square=(offset[1]*offset[1]+offset[0]*offset[0])+offset[2]*offset[2];
        if(square>Float.intBitsToFloat(0x322BCC76)){var rotated=NativeSolarSpawnTransform.rotate(q,offset);for(int i=0;i<3;i++)p[i]+=rotated[i];}
        return new NativeSolarWork16.Frame(NativeSolarSpawnTransform.compose(q,d.localQuaternion(),math),p);
    }
    private NativeSolarWork16.Frame actualBlockCorrection(NativeSolarWork16.Frame frame){
        var mc=Minecraft.getInstance();if(mc.level==null)throw new IllegalStateException("Actual Work16 block geometry required");
        float[] p=frame.positionAndScale();var from=host.space().positionToMc(new Vec3(p[0],p[1],p[2]+Float.intBitsToFloat(0x38D1B717)));
        var to=host.space().positionToMc(new Vec3(p[0],p[1],p[2]-35.0f));
        var hit=mc.level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,host.actualControlledSourceActor()));
        if(hit.getType()!=HitResult.Type.BLOCK)return frame;
        var actual=host.space().positionFromMc(hit.getLocation());return new NativeSolarWork16.Frame(frame.quaternion(),new float[]{(float)actual.x,(float)actual.y,(float)actual.z,p[3]});
    }
    public void frame(long actualSourceNow){}
    /** Admitted Work16 source64 is false, including the three model-linked rows. Child
     * lifetimes are owned by their own source sequences, not parent Work end. */
    public void endPaidOwner(String reason){ended=true;}
    public void hardStop(String reason){ended=true;stopped=true;}
    public boolean released(){return ended;}
    public Map<String,Object> snapshot(){return Map.of("actual_child_allocations",allocations,"paid_owner_ended",ended,"hard_stopped",stopped,"native_pool_reproduced",false);}
}
