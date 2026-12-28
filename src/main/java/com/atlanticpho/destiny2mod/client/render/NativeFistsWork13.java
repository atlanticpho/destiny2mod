package com.atlanticpho.destiny2mod.client.render;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Current245114 original Work13 start/end and all selected sources.
 * Scene maps actual source actors to the actual MC recipient; no owner fallback.
 * Request owns the original13 scalars, current origin/direction and paid source owner.
 */
final class NativeFistsWork13 {
    record ParameterCurve(int outputOffset,byte[] code,List<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4> constants,int[] boundIndices) {}
    record Definition(int sequence,int work,int sourceOffset,int feedback,int recipientSelector31C,
                      boolean preserveTail31D,int originSelector31E,Map<Integer,Integer> constantParameterBits,List<ParameterCurve> curves) {
        private static final NativeSolarSequenceOwner.CallbackProgram<NativeFistsWork13> CALLBACKS=
            new NativeSolarSequenceOwner.CallbackProgram<>(null,(o,i,s,e)->o.start(),(o,i,s)->o.end(),(o,i,s)->o.end(),null,null);
        Definition {constantParameterBits=Map.copyOf(constantParameterBits);curves=List.copyOf(curves);}
        Definition(int sequence,int work,int sourceOffset,int feedback,int recipientSelector31C,
                   boolean preserveTail31D,int originSelector31E,Map<Integer,Integer> constants){
            this(sequence,work,sourceOffset,feedback,recipientSelector31C,preserveTail31D,originSelector31E,constants,List.of());
        }
        Definition(int sequence,int work,int sourceOffset,int feedback,int recipientSelector31C,
                   boolean preserveTail31D,int originSelector31E){
            this(sequence,work,sourceOffset,feedback,recipientSelector31C,preserveTail31D,originSelector31E,Map.of());
        }
    }
    static Definition prepare(com.google.gson.JsonObject row){
        return new Definition(Integer.parseUnsignedInt(row.get("sequence").getAsString(),16),row.get("work").getAsInt(),row.get("offset").getAsInt(),Integer.parseUnsignedInt(row.get("feedback").getAsString(),16),row.get("recipient").getAsInt(),row.get("preserve_tail").getAsBoolean(),row.get("origin").getAsInt(),Map.of(),prepareCurves(row));
    }
    /** The nested 2FFF caller is also used by Work29. Preparing its curves
     * does not turn that caller into a Work13 or invent a recipient selector. */
    static List<ParameterCurve> prepareCurves(com.google.gson.JsonObject row){
        var rows=row.getAsJsonArray("curves");
        var curves=new java.util.ArrayList<ParameterCurve>(rows.size());
        for(var item:rows){
            var c=item.getAsJsonObject();var constants=c.getAsJsonArray("constants_bits");
            var values=new java.util.ArrayList<com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4>(constants.size());
            for(var raw:constants){
                var b=raw.getAsJsonArray();
                values.add(new com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4((int)b.get(0).getAsLong(),(int)b.get(1).getAsLong(),(int)b.get(2).getAsLong(),(int)b.get(3).getAsLong()));
            }
            var bindings=c.getAsJsonArray("bound_indices");int[] indices=new int[bindings.size()];for(int i=0;i<indices.length;i++)indices[i]=bindings.get(i).getAsInt();
            int output=c.get("output_offset").getAsInt();
            curves.add(new ParameterCurve(output,java.util.HexFormat.of().parseHex(c.get("code").getAsString()),List.copyOf(values),indices));
        }
        return List.copyOf(curves);
    }
    static final List<Definition> ALL=List.of(
        new Definition(0x80C3D844,30,36632,0x80C36A69,0,true,0),
        new Definition(0x80C3D844,58,57752,0x80C36DEC,1,false,0),
        new Definition(0x80C3D862,5,12248,0x80C36DF7,0,true,0),
        new Definition(0x80C3D862,8,15512,0x80C36A69,0,true,0),
        new Definition(0x80C3D863,5,9592,0x80C36A69,0,true,0),
        new Definition(0x80C3B92F,4,8648,0x80C36DF7,0,true,0),
        new Definition(0x80C32113,0,3632,0x80C36AA2,0,true,0),
        new Definition(0x80C32113,2,5416,0x80C36AA4,0,false,0),
        new Definition(0x80C3B954,0,3456,0x80C3A8D9,0,true,0,
            Map.of(0x08,0x3E800000,0x0C,0x3E4CCCCD,0x1C,0x3E19999A,0x24,0x00000000)),
        new Definition(0x80C3D860,5,15992,0x80C36DF7,0,true,0),
        new Definition(0x80C3D860,8,19256,0x80C36A69,0,true,0),
        new Definition(0x80C3D86C,0,3664,0x80C36DF7,0,true,0,Map.of(0x1C,0x3F400000)),
        new Definition(0x80C3D876,3,11192,0x80C36A69,0,true,0),
        new Definition(0x80C3D885,4,7288,0x80C36A69,0,true,0),
        new Definition(0x80C3D889,4,7688,0x80C36A69,0,true,0),
        new Definition(0x80C3D899,5,13544,0x80C36A69,0,true,0),
        new Definition(0x80C3D89A,2,4992,0x80C36DF7,0,true,0,Map.of(0x1C,0x3F400000)));
    static Definition require(int sequence,int work) {
        for(int i=0;i<ALL.size();i++){
            var d=ALL.get(i);
            if(d.sequence()==sequence&&d.work()==work)return d;
        }
        throw new IllegalArgumentException("Unowned Fists Work13 source");
    }
    /** Each entry is the actual180D8A0 selection after its missing-recipient branch.
     * In particular selector1 uses the source selected actor; it is not owner0.
     * The MC adapter supplies current real origin/rotation on that allocation.
     */
    record Recipient(int selectedActor,int recipientActor,int receiverContext60,float[] sourceOrigin,float[] sourceDirection) {
        Recipient {sourceOrigin=sourceOrigin.clone();sourceDirection=sourceDirection.clone();}
        @Override public float[] sourceOrigin(){return sourceOrigin.clone();}
        @Override public float[] sourceDirection(){return sourceDirection.clone();}
    }
    record Request(Definition source,long actualSourceOwner,long actualPaidCast,Recipient recipient,float[] original4Through34) {
        // parameters() transfers its fresh scalar array to this request.
    }
    interface Scene {
        long actualSourceOwner();
        long actualPaidCast();
        List<Recipient> actualRecipients(Definition source);
        /** Actual sequence binding, sampled at this original start dispatch. */
        float[] currentBoundInput(int originalBoundIndex);
        /** Actual queue/recipient/settings implementation consumes each selected31DE row. */
        void enqueue(Request source);
        /**1DD960 is keyed by this real source owner and source Work, not all casts. */
        void cancel(long actualSourceOwner,int sourceWork);
    }
    private final Definition source;
    private final Scene scene;
    NativeFistsWork13(Definition source,Scene scene) {this.source=Objects.requireNonNull(source);this.scene=Objects.requireNonNull(scene);}
    NativeSolarSequenceOwner.Callbacks callbacks() { return Definition.CALLBACKS.bind(this);
    }
    private void start() {
        // Current180D8A0 does not seek/synthesize historical emissions from elapsed.
        for(var recipient:scene.actualRecipients(source)) {
            if(recipient.receiverContext60()==-1)continue;
            scene.enqueue(new Request(source,scene.actualSourceOwner(),scene.actualPaidCast(),recipient,parameters()));
        }
    }
    private float[] parameters() {
        // Current180C567..180C5C9 writes all thirteen original ones before its
        // ten caller curves. Nonunit constants belong to each original Work
        // definition, including the two model-linked0.75 source curves.
        float[] out=new float[13];Arrays.fill(out,1.0f);
        for(var constant:source.constantParameterBits().entrySet())
            out[constant.getKey()/4-1]=Float.intBitsToFloat(constant.getValue());
        if(!source.curves().isEmpty()){
            for(var curve:source.curves())out[curve.outputOffset()/4-1]=clamp(NativeSolarGraphExpressions.evaluate(curve.code(),curve.constants(),index->{
                // The caller exposes two local inputs before its bound table.
                // Selected curves consume only actual sequence bindings.
                if(index<2||index-2>=curve.boundIndices().length)throw new IllegalArgumentException("Unbound original feedback caller input "+index);
                return scene.currentBoundInput(curve.boundIndices()[index-2]);
            })[0]);
            return out;
        }
        if(source.sequence()==0x80C3D844&&source.work()==58) {
            float quantity=scene.currentBoundInput(11)[0]; //3ABD6D5A, meaning not defaulted
            float airborne=scene.currentBoundInput(4)[0]; //6A68789F actual source reader
            // The actual divisor is authored float4(10); original epsilon guard
            // admits it. Preserve source products/adds and no FMA.
            float first=quantity+1.0f;first/=10.0f;
            first*=Float.intBitsToFloat(0x3EA66666);first*=1.0f-airborne;
            out[0xC/4-1]=clamp(first);
            float second=quantity/10.0f;second*=Float.intBitsToFloat(0x40333333);
            out[0x1C/4-1]=clamp(second);
        }
        return out;
    }
    private static float clamp(float x) {
        // MAXSS x,0 followed by subtraction/comparison and source1 selection.
        x=x>0.0f?x:0.0f;return x-1.0f<0.0f?x:1.0f;
    }
    private void end() {if(!source.preserveTail31D())scene.cancel(scene.actualSourceOwner(),source.work());}
    /** Actual owner destruction is separate from a Work's source END policy. */
    void hardStop(){scene.cancel(scene.actualSourceOwner(),source.work());}
}
