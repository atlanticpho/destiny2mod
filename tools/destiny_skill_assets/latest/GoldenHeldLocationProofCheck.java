package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

/** Finite offline check of original Golden held location addresses. Compile
 * beside SolarSuperResourceCheck on its flat classpath, never in a mod module.
 * Argument: production resources directory or candidate JAR. No GL/native math,
 * pose creation, source advance, client or world is used here. */
public final class GoldenHeldLocationProofCheck {
    private static int passed;
    public static void main(String[] args)throws Exception {
        Path root=Path.of(args[0]);
        try(ZipFile archive=Files.isRegularFile(root)?new ZipFile(root.toFile()):null){
            ResourceProvider provider=id->{
                String name="assets/"+id.getNamespace()+"/"+id.getPath();
                if(archive!=null){var entry=archive.getEntry(name);return entry==null?Optional.empty():Optional.of(new Resource(null,()->archive.getInputStream(entry)));}
                Path path=root.resolve(name);return Files.isRegularFile(path)?Optional.of(new Resource(null,()->Files.newInputStream(path))):Optional.empty();
            };
            var assets=NativeSolarSourceAssets.read(provider);
            var declarations=assets.parameter("hunter_golden_fx_emitters");
            Map<String,Integer> inputs=new LinkedHashMap<>();
            for(var work:declarations.getAsJsonArray("works"))for(var p:work.getAsJsonObject().getAsJsonArray("particles")){
                var row=p.getAsJsonObject();inputs.put(row.get("particle").getAsString(),row.get("source_location_count").getAsInt());
            }
            if(inputs.size()!=6)throw new IllegalStateException("Expected the six actual held Work4 declarations");
            // These are actual source declarations/instructions. Metadata is
            // their singleton selector domain; no positions/rotations exist.
            for(var item:inputs.entrySet()){
                var particle=assets.particle(item.getKey());var cpu=assets.cpu(particle.requireSlot(0));
                var source=cpu.locations();
                if(source.initialCount()!=item.getValue())throw new IllegalArgumentException("Work4 input arity differs from its CPU source");
                int slot=source.initialCount();
                if(Set.of("80C38CCB","80C38CAA").contains(item.getKey())){
                    var proof=NativeSolarUnreadParticleLocation.analyze(assets,particle,cpu,source,slot);
                    byte[] metadata=singleton(source.totalCount(),false);
                    proof.requireUnread(metadata,1,1,false);passed++;
                    proof.requireUnread(metadata.clone(),1,1,false);passed++; // Identical full-table cache domain.
                    if(item.getKey().equals("80C38CCB")){
                        byte[] changed=metadata.clone();ByteBuffer.wrap(changed).order(ByteOrder.LITTLE_ENDIAN).putShort(2,(short)slot);
                        reject("other metadata row invalidates the success cache","Source reads an unwritten pose",()->proof.requireUnread(changed,1,1,false));
                        reject("changed group/runtime2AC invalidates the success cache","Source reads an unwritten pose",()->proof.requireUnread(metadata,2,2,false));
                        proof.requireUnread(metadata,1,1,false);passed++; // A failed domain never poisons the valid one.
                        proof.requireUnread(singleton(source.totalCount(),true),1,1,true);passed++;
                    }
                }else reject("real emitter writer "+item.getKey(),"Original emitter transform writer",()->NativeSolarUnreadParticleLocation.analyze(assets,particle,cpu,source,slot));
            }
            var birth=assets.stage("80C38CCA","Compute");byte[] metadata=singleton(3,false);
            new NativeSolarUnreadParticleLocation.StageProof(birth,true).requireUnread(metadata,2,2,1,0,1);passed++;
            reject("GPU-only inputs cannot be supplied to a raster/prepare scope","Dynamic pose address",()->
                    new NativeSolarUnreadParticleLocation.StageProof(birth,false).requireUnread(metadata,2,2,1,0,1));
            // Mutations below are negative address fixtures only. Production
            // shader/ABI resources remain untouched and byte-pinned.
            rejectStage("literal missing metadata read",mutate(birth,"cb10[0]","cb10[2]"),metadata,"Source reads unwritten metadata row");
            rejectStage("dynamic metadata row",mutate(birth,"cb10[0]","cb10[r9.w]"),metadata,"Dynamic metadata row");
            rejectStage("dynamic pose address",mutate(birth,"cb9[r3.x + 32]","cb9[r9.w + 32]"),metadata,"Dynamic pose address");
            rejectStage("condition operand is a real consumer",condition(birth,"cb9[2].x"),metadata,"Source reads an unwritten pose");
            rejectStage("condition dynamic metadata is not skipped",condition(birth,"cb10[r9.w].x"),metadata,"Dynamic metadata row");
            System.out.println("GOLDEN_HELD_LOCATION_PROOF_PASS checks="+passed+" original_work4=6 pose_supplied=false GPU=false client=false visual=false");
        }
    }
    private static byte[] singleton(int rows,boolean doubled){
        var result=ByteBuffer.allocate(rows*6).order(ByteOrder.LITTLE_ENDIAN);
        for(int row=0;row<rows;row++){result.putShort(row*6+2,(short)(row*(doubled?2:1)));result.putShort(row*6+4,(short)1);}return result.array();
    }
    private static NativeSolarSourceAssets.Stage mutate(NativeSolarSourceAssets.Stage source,String from,String to){
        var abi=source.abi();boolean found=false;
        for(var value:abi.getAsJsonArray("original_instructions")){
            var operands=value.getAsJsonObject().getAsJsonArray("operands");
            for(int i=0;i<operands.size();i++)if(operands.get(i).getAsString().contains(from)){
                operands.set(i,new JsonPrimitive(operands.get(i).getAsString().replace(from,to)));found=true;break;
            }
            if(found)break;
        }
        if(!found)throw new IllegalStateException("Original address fixture not found: "+from);return withAbi(source,abi);
    }
    private static NativeSolarSourceAssets.Stage condition(NativeSolarSourceAssets.Stage source,String operand){
        var abi=source.abi();var instructions=abi.getAsJsonArray("original_instructions");boolean found=false;
        for(var value:instructions){var row=value.getAsJsonObject();if(row.get("opcode").getAsString().equals("if_nz")){
            row.getAsJsonArray("operands").set(0,new JsonPrimitive(operand));found=true;break;}}
        if(!found)throw new IllegalStateException("Original conditional fixture not found");return withAbi(source,abi);
    }
    private static NativeSolarSourceAssets.Stage withAbi(NativeSolarSourceAssets.Stage source,JsonObject abi){
        return new NativeSolarSourceAssets.Stage(source.material(),source.stage(),source.materialStage(),source.tfx(),abi,
                source.metadata(),source.bodySha256(),source.wrapper());
    }
    private static void rejectStage(String name,NativeSolarSourceAssets.Stage stage,byte[] metadata,String reason)throws Exception{
        reject(name,reason,()->new NativeSolarUnreadParticleLocation.StageProof(stage,true).requireUnread(metadata,2,2,1,0,1));
    }
    @FunctionalInterface private interface Check{void run()throws Exception;}
    private static void reject(String name,String reason,Check check)throws Exception{
        try{check.run();}catch(IllegalArgumentException expected){if(expected.getMessage().contains(reason)){passed++;return;}throw new IllegalStateException("Wrong rejection for "+name,expected);}
        throw new IllegalStateException("Unsafe address proof was accepted: "+name);
    }
    private GoldenHeldLocationProofCheck(){}
}
