package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/** Actual source declarations/parameter writes over explicit recipient probes.
 * These calls do not represent a real paid action, camera or visual acceptance. */
public final class NativeFistsWork13SourceChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static final class Scene implements NativeFistsWork13.Scene {
        final List<NativeFistsWork13.Request> requests=new ArrayList<>();int cancels;
        public long actualSourceOwner(){return 123;}
        public long actualPaidCast(){return 456;}
        public List<NativeFistsWork13.Recipient> actualRecipients(NativeFistsWork13.Definition definition){
            return List.of(new NativeFistsWork13.Recipient(10,11,0,new float[]{2,3,4,1},new float[]{1,0,0,0}));
        }
        public float[] currentBoundInput(int index){throw new AssertionError("Constant source read an invented input");}
        public void enqueue(NativeFistsWork13.Request request){requests.add(request);}
        public void cancel(long owner,int work){check(owner==123,"Cancellation crossed source ownership");cancels++;}
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("Pinned current Work13 source proof and SHA required");
        byte[] bytes=Files.readAllBytes(Path.of(args[0]));
        check(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)).equals(args[1]),"Source proof changed");
        var proof=JsonParser.parseString(new String(bytes,java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        check(proof.getAsJsonArray("works").size()==6,"Incomplete model-linked feedback source scope");
        for(var raw:proof.getAsJsonArray("works")){
            var original=raw.getAsJsonObject();int sequence=Integer.parseUnsignedInt(original.get("sequence").getAsString(),16);
            var definition=NativeFistsWork13.require(sequence,original.get("work").getAsInt());
            check(definition.sourceOffset()==original.get("source_offset").getAsInt()
                &&definition.feedback()==Integer.parseUnsignedInt(original.get("feedback").getAsString(),16)
                &&definition.recipientSelector31C()==original.get("selector31C").getAsInt()
                &&definition.preserveTail31D()==(original.get("preserveTail31D").getAsInt()!=0)
                &&definition.originSelector31E()==original.get("originSelector31E").getAsInt(),"Source Work13 identity/recipient fields changed");
            int strength=0x3f800000;
            for(var rawCurve:original.getAsJsonArray("caller_curves")){
                var curve=rawCurve.getAsJsonObject();
                check(curve.get("bytecode").getAsString().equals("42004c00")&&curve.getAsJsonArray("bound_indices").isEmpty(),"Unclosed source parameter program");
                int bits=Integer.parseUnsignedInt(curve.getAsJsonArray("constant_bits").get(0).getAsString(),16);
                if(curve.get("relative_offset").getAsInt()==0x1d8)strength=bits;
                else check(bits==0x3f800000,"New nonunit source parameter needs its original output mapping");
            }
            var scene=new Scene();var work=new NativeFistsWork13(definition,scene);var callbacks=work.callbacks();
            callbacks.start08(definition.work(),null,0);
            check(scene.requests.size()==1,"Actual selected recipient did not receive exactly one source request");
            var request=scene.requests.getFirst();
            check(request.actualSourceOwner()==123&&request.actualPaidCast()==456&&request.recipient().recipientActor()==11,"Feedback request changed source/recipient ownership");
            for(int i=0;i<13;i++)check(Float.floatToRawIntBits(request.original4Through34()[i])==(i==6?strength:0x3f800000),"Source parameter bits changed at output"+(4+i*4));
            callbacks.end10(definition.work(),null);check(scene.cancels==0,"Preserved original tail cancelled on Work END");
            work.hardStop();check(scene.cancels==1,"Actual owner destruction did not cancel its own request");
        }
        var scene=new Scene();var definition=NativeFistsWork13.require(0x80C3B954,0);
        new NativeFistsWork13(definition,scene).callbacks().start08(0,null,0);
        float[] old=scene.requests.getFirst().original4Through34();
        int[] offsets={8,12,28,36},bits={0x3e800000,0x3e4ccccd,0x3e19999a,0};
        for(int i=0;i<4;i++)check(Float.floatToRawIntBits(old[offsets[i]/4-1])==bits[i],"Existing B954 authored parameter changed");
        System.out.println("PASS NativeFistsWork13SourceChecks: "+checks+" checks; six current declarations, source0.75, legacy constants, recipient/owner/tail isolation; actual_game_START=false");
    }
}
