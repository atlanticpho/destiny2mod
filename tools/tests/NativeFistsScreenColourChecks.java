package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Actual pinned Fists Work23 parameter programs, followed by the shared
 * source aggregate and its declared Minecraft filter contract. No GL or game
 * world runs here; this does not establish rendered or visual acceptance. */
public final class NativeFistsScreenColourChecks {
    private static int checks;
    private static final float EPS=0.00002f;
    private static final String[] MANIFESTS={
        "arc/fists_complete_display/parameter/auxiliary.json",
        "arc/fists_actions_complete/parameter/arc_fists_action_runtime_auxiliary.json",
        "arc/fists_surface_impacts/parameter/runtime-auxiliary.json",
        "arc/fists_model_linked/parameter/arc_fists_model_linked_runtime_auxiliary.json"};
    private static final String[] MANIFEST_SHA={
        "13035eda0ec638126792fd3d2365aa7072d8b09bd7180d2272434d33e6c1b812",
        "dfd181772a7fd67163e69875fa5a7e84b0b0971b88b84773ad5c82fbcc9351d8",
        "c1e6659d4521fbe4b3a85bef9554d0adc4d0f242d36ee25c9b3c39d8582fe1a6",
        "3711b692765346acf1db3d456406513a917bace2aae7353f5a3538ffce313664"};
    private static final Map<String,String> PROGRAM_SHA=Map.ofEntries(
        Map.entry("80C2EA1F","41570601c86001b6d8036d6b0041f0808ce396b095483b15b789994a354377c8"),
        Map.entry("80C2FF12","a94e889964cdbb1648df35e43aa924f28bb97399d3b06d25f4e6ca1f903cf0d0"),
        Map.entry("80C30015","c4cd387511594f57d5b365e47a8bda8677a787790eb48301b5557dff32329dd5"),
        Map.entry("80C31084","50cbbe24f8b52ef9c0c9999a6ac0605dfde680b5d7e53d657165857f92f7c08d"),
        Map.entry("80C36C75","93dcd776ec08845cea0f2233642ffe637c3b44f6c8b17c083e3851180abed8fa"),
        Map.entry("80C3A121","5fd6ac9e50bac6d5415cf2a14d7226bdb39101a652ef7bc771351d1b5719b474"),
        Map.entry("80C3A5DC","802c83f53a3ccde17df48a3b8a04656b16ae2e30f30e529a2cb296e97b3affc5"),
        Map.entry("80C3A607","849f40499fd32504814efe55ed18cd6086eb97f4041eddaffd886c3d68d4c3c5"),
        Map.entry("80C3A611","a35bfa9d873073ad4f824ef9688d2630850a2b2beee6d6027aae649470550757"),
        Map.entry("80C3A677","57b50eb2a26c6824e43183f20168043065832e1fd5a0d4b570b3d503b2735e69"),
        Map.entry("80C3A712","fd0c46d83adb599bbeba716bafb486c2d5d7dbb37dbd9df1d0d320ed9ccdd6df"),
        Map.entry("80C3C1B8","7bcd2ea526787ef2b3a3c9206e43800a91bba87d6fb656a7462292a78548af79"),
        Map.entry("80C3C530","5477159526b60c4b372de338352d235b27d18c3886c28dd0ca5b76a32fdf48fe"),
        Map.entry("80C3F098","4de2f2f770d846cf52de8a14165ce4a933bac6cf69defa0e26cca3328b3bae00"),
        Map.entry("80D899AE","332000eda4a60626018a4a69b04a2b078de20b1e94968e8776d1a128c2e309d9"),
        Map.entry("80D8A03C","372e56b85d395fd1233c0e73599d2714ba27b30643cb9437dfa932e2dd564478"));
    private record Source(String sequence,int work,int resource,String parameter) {}
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void near(float value,float expected,String message){
        check(Float.isFinite(value)&&Math.abs(value-expected)<=EPS,message+": "+value+" expected "+expected);
    }
    private static void vector(float[] value,float[] expected,String message){
        check(value.length==expected.length,message+" length");
        for(int i=0;i<value.length;i++)near(value[i],expected[i],message+"["+i+"]");
    }
    private static JsonObject read(Path file)throws Exception{
        return JsonParser.parseString(Files.readString(file,StandardCharsets.UTF_8)).getAsJsonObject();
    }
    private static void pinned(Path file,String sha)throws Exception{
        check(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))).equals(sha),
            "Pinned source changed: "+file);
    }
    private static String hex(int value){return String.format("%08X",value);}
    private static float[] sample(JsonObject program,float age,float channel,NativeSolarOriginalMath math){
        return NativeSolarSourceTfx.bind(program.getAsJsonObject("arrays").getAsJsonObject("defaults").getAsJsonArray("values"),
            program.getAsJsonObject("AST"),Map.of("77:2:float",new float[]{age,age,age,age},
                "414428AF",new float[]{channel,channel,channel,channel}),math);
    }
    private static NativeSolarMcScreenFrame.Effect effect(int handle,Source source,float age,float weight,float[] values){
        return new NativeSolarMcScreenFrame.Effect(handle,source.resource(),19,age,age,weight,
            new float[]{0,0,0,1},new float[]{0,0,0,1},values,Map.of(),-1,-1,-1,-1,false,
            NativeSolarObjectChannels.writeOriginal(List.of()),0L);
    }
    private static NativeSolarScreenColourParameters.Result collect(List<NativeSolarMcScreenFrame.Effect> effects,NativeSolarFloatMath math){
        return NativeSolarScreenColourParameters.collect(effects,4,.8f,1.3f,math);
    }
    private static float[] neutral(){
        float[] p=new float[52];p[0]=p[1]=p[2]=1;
        for(int i=12;i<18;i++)p[i]=-1;
        p[24]=.8f;p[25]=1.3f;p[44]=p[45]=1;return p;
    }
    private static void identity(float[] matrix,String message){
        check(matrix.length==16,message+" matrix shape");
        for(int i=0;i<16;i++)near(matrix[i],i%5==0?1:0,message+"["+i+"]");
    }
    private static void feedbackRecipient(NativeSolarFloatMath math){
        var space=new NativeSolarMcActorGraphBridge.Space(){
            public net.minecraft.world.phys.Vec3 positionFromMc(net.minecraft.world.phys.Vec3 v){return v;}
            public net.minecraft.world.phys.Vec3 vectorFromMc(net.minecraft.world.phys.Vec3 v){return v;}
            public net.minecraft.world.phys.Vec3 directionFromMc(net.minecraft.world.phys.Vec3 v){return v;}
            public net.minecraft.world.phys.Vec3 positionToMc(net.minecraft.world.phys.Vec3 v){return v;}
            public net.minecraft.world.phys.Vec3 vectorToMc(net.minecraft.world.phys.Vec3 v){return v;}
        };
        var camera=NativeSolarMcFrame.capture(new NativeSolarMcFrame.WorldSnapshot(new org.joml.Matrix4f(),
            new org.joml.Matrix4f().perspective(1.2f,16f/9f,.1f,100),net.minecraft.world.phys.Vec3.ZERO),space,1920,1080);
        var screens=new NativeSolarMcScreenFrame.Frame(List.of(),null,null);
        var settings=NativeSolarMcColourFeedback.Settings.mc();
        var empty=NativeSolarMcColourFeedback.collect(screens,camera,settings,math);
        // 31C2 is not an input to the colour compositor. D518 rows must stay neutral.
        check(!empty.colourActive(),"Empty Work23 enabled screen colour");
        for(int row=7;row<=14;row++)
            vector(empty.overlayProviders().get("65:"+row+":vec4"),new float[4],"Unowned HUD row "+row);
    }
    public static void main(String[] args)throws Exception{
        if(args.length!=2)throw new IllegalArgumentException("Actual assets directory and existing source math DLL required");
        Path namespace=Path.of(args[0]).resolve("destiny2mod"),skills=namespace.resolve("native_skills");
        Map<String,JsonObject> references=new LinkedHashMap<>();
        for(String catalog:new String[]{"arc/fists_complete_display","arc/fists_actions_complete","arc/fists_surface_impacts",
                "arc/fists_model_linked","solar_warlock_melee_full/source_run1"})
            for(var entry:read(skills.resolve(catalog+"/catalog.json")).getAsJsonObject("parameters").entrySet())
                references.put(entry.getKey(),entry.getValue().getAsJsonObject());
        List<Source> sources=new ArrayList<>();
        for(int m=0;m<MANIFESTS.length;m++){
            Path file=skills.resolve(MANIFESTS[m]);pinned(file,MANIFEST_SHA[m]);
            for(var item:read(file).getAsJsonArray("works")){
                var row=item.getAsJsonObject();if(row.get("kind").getAsInt()!=23)continue;
                byte[] bytes=HexFormat.of().parseHex(row.get("original_resource").getAsString());
                check(bytes.length==80,"Actual Work23 resource shape differs");
                var data=ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
                check(data.getInt(0x28)==-1&&data.getInt(0x3c)==-1,"Unexpected external colour program in finite scope");
                sources.add(new Source(row.get("sequence").getAsString(),row.get("work").getAsInt(),
                    Integer.parseUnsignedInt(row.get("tag").getAsString(),16),hex(data.getInt(0x44))));
            }
        }
        check(sources.size()==32,"The full four-manifest32 Work23 inventory was not sampled");
        Map<String,JsonObject> programs=new LinkedHashMap<>();
        for(var source:sources)if(!programs.containsKey(source.parameter())){
            check(PROGRAM_SHA.containsKey(source.parameter()),"Unexpected effect parameter "+source.parameter());
            String resource=references.get(source.parameter()).get("resource").getAsString();
            Path file=namespace.resolve(resource.substring(resource.indexOf(':')+1));
            pinned(file,PROGRAM_SHA.get(source.parameter()));programs.put(source.parameter(),read(file));
        }
        check(programs.keySet().equals(PROGRAM_SHA.keySet()),"All16 original effect programs are required");
        var scalar=new NativeSolarFloatMath(Path.of(args[1]).toAbsolutePath());var math=new NativeSolarOriginalMath(scalar);
        feedbackRecipient(scalar);
        var empty=collect(List.of(),scalar);identity(empty.colourMatrix(),"Empty source aggregate");
        check(!empty.colourActive(),"Empty source aggregate enabled colour");
        float[] ages={0,.05f,.1f,.25f,.5f,.75f,1};
        for(var source:sources)for(float age:ages)for(float channel:new float[]{0,.5f,1}){
            float[] p=sample(programs.get(source.parameter()),age,channel,math);
            check(p.length==52,"Actual source output is not13float4");
            for(int i=0;i<52;i++)check(Float.isFinite(p[i]),"Non-finite source lane "+source+":"+i);
            for(int i:new int[]{8,9,10,18,19,23,26,27,31,38,39,40,41,42,43})near(p[i],0,"Source neutral lane "+i);
            for(int i=12;i<18;i++)near(p[i],-1,"Source shape sentinel "+i);
            vector(java.util.Arrays.copyOfRange(p,44,48),new float[]{1,1,0,0},"Source row11 authored defaults");
            var result=collect(List.of(effect(1,source,age,.6f,p)),scalar);
            for(float lane:result.colourMatrix())check(Float.isFinite(lane),"Source matrix became non-finite");
            vector(result.sourceRows8to11(),empty.sourceRows8to11(),"p40=0 must keep source rows8..11 inactive");
        }
        var d844=sources.stream().filter(s->s.sequence().equals("80C3D844")&&s.work()==60).findFirst().orElseThrow();
        var d899=sources.stream().filter(s->s.sequence().equals("80C3D899")&&s.work()==17).findFirst().orElseThrow();
        check(d844.parameter().equals("80C31084")&&d899.parameter().equals("80C3C1B8"),"Two actual row2 sources differ");
        near(sample(programs.get(d844.parameter()),.5f,0,math)[11],.25f,"D844 Work60 source row2.w");
        near(sample(programs.get(d899.parameter()),.5f,0,math)[11],.125f,"D899 Work17 source row2.w");
        // Independent numeric anchors for the original zero-hue saturation
        // composition using the explicitly declared MC Rec709 coefficients.
        // The old diagonal-only consumer cannot satisfy these off-diagonals.
        vector(collect(List.of(effect(60,d844,.5f,1,sample(programs.get(d844.parameter()),.5f,0,math))),scalar).colourMatrix(),
            new float[]{1.0039375f,.0664375f,.0664375f,0,.2235f,1.161f,.2235f,0,.0225625f,.0225625f,.9600625f,0,-.0625f,-.0625f,-.0625f,1},
            "Actual D844 full saturation matrix");
        vector(collect(List.of(effect(17,d899,.5f,1,sample(programs.get(d899.parameter()),.5f,0,math))),scalar).colourMatrix(),
            new float[]{.9579234375f,.0282359375f,.0282359375f,0,.0949875f,1.024675f,.0949875f,0,.0095890625f,.0095890625f,.9392765625f,0,-.015625f,-.015625f,-.015625f,1},
            "Actual D899 full saturation matrix");
        check(sources.stream().filter(s->s.parameter().equals("80C3A121")).count()==6,"All six A121 source Works are required");
        var a121=sources.stream().filter(s->s.parameter().equals("80C3A121")).findFirst().orElseThrow();
        float[] at0=sample(programs.get(a121.parameter()),0,0,math),at1=sample(programs.get(a121.parameter()),1,0,math);
        // These anchors are reduced directly from the pinned source constants:
        // g(0)=1,g(1)=0; first gradient interval has base+coefficient,
        // last interval has base. No test copy of the TFX interpreter is used.
        vector(new float[]{at0[11],at0[20],at0[21],at0[22],at0[28],at0[29]},
            new float[]{.1f,.3f,.05f,7,0,0},"A121 source start anchor");
        vector(new float[]{at1[11],at1[20],at1[21],at1[22],at1[28],at1[29]},
            new float[]{0,.15f,.05f,3.5f,0,0},"A121 source end anchor");
        // The source row7 piecewise-linear knots produce0,.6,3,3,2,1,0.
        float[] row7Anchors={0,.6f,3,3,2,1,0};
        for(int i=0;i<ages.length;i++){
            var p=sample(programs.get(a121.parameter()),ages[i],0,math);
            near(p[28],row7Anchors[i],"A121 row7.x source knot "+ages[i]);near(p[29],row7Anchors[i],"A121 row7.y source knot "+ages[i]);
            check(p[20]>=.15f-EPS&&p[20]<=.3f+EPS&&p[22]>=3.5f-EPS&&p[22]<=7+EPS,"Source row5 gradient bounds");
            near(p[21],.05f,"Source row5.y");
        }
        var first=effect(101,a121,0,.25f,at0);var second=effect(202,a121,1,.5f,at1);
        var combined=collect(List.of(first,second),scalar);
        vector(combined.sourceRow5(),new float[]{.075f,.025f,1.75f,0},"Independent weighted source row5 max");
        near(combined.vignetteLow(),.8f,"A121 p30=0 must not activate its negative threshold");
        near(combined.vignetteHigh(),1.3f,"A121 p30=0 must retain the MC high threshold");
        var half=sample(programs.get(a121.parameter()),.5f,0,math);
        var impact=collect(List.of(first,effect(303,a121,.5f,.5f,half)),scalar);
        vector(impact.sourceRow7(),new float[]{1,1,0,0},"Independent weighted source row7 max");
        vector(collect(List.of(first),scalar).sourceRow5(),new float[]{.075f,.0125f,1.75f,0},"Other instance did not mutate the first aggregate");
        var neutral=collect(List.of(effect(9,a121,0,1,neutral())),scalar);
        identity(neutral.colourMatrix(),"Neutral source vector");check(!neutral.colourActive(),"Neutral source enabled matrix colour");
        vector(neutral.sourceRow5(),new float[4],"Neutral source row5");vector(neutral.sourceRow7(),new float[4],"Neutral source row7");
        var zero=collect(List.of(effect(10,a121,0,0,at0)),scalar);
        identity(zero.colourMatrix(),"Zero-weight actual source");
        vector(zero.sourceRow5(),new float[4],"Zero-weight source row5");vector(zero.sourceRow7(),new float[4],"Zero-weight source row7");
        // Controlled probes of the original branch, using clones only. No
        // authored Fists parameter or program is changed or made active.
        float[] gate=at0.clone();gate[40]=1;
        var enabled=collect(List.of(effect(11,a121,0,.5f,gate)),scalar).sourceRows8to11();
        vector(enabled,new float[]{.4f,.6f,.175f,.05f,.125f,.25f,0,0,.5f,0,0,0,1,1,0,0},"Original secondary AND gate probe");
        float[] disabled=gate.clone();disabled[35]=0;
        vector(collect(List.of(effect(12,a121,0,.5f,disabled)),scalar).sourceRows8to11(),empty.sourceRows8to11(),"p35=0 blocks the secondary branch");
        float[] clear=gate.clone();clear[40]=-1;
        vector(collect(List.of(effect(13,a121,0,.5f,gate),effect(14,a121,0,1,clear)),scalar).sourceRows8to11(),
            empty.sourceRows8to11(),"Negative p40 clears own aggregate rows8..10 and preserves row11");
        // The real production shader, rather than a CPU imitation of its
        // filter, must declare and read both exact aggregate uniforms.
        String shader=NativeSolarMcColourFeedback.mcSourceFilterShader();
        check(shader.contains("uniform vec4 SourceRow5,SourceRow7")
            ||(shader.contains("uniform vec4 SourceRow5")&&shader.contains("uniform vec4 SourceRow7")),"Actual MC shader uniforms absent");
        check(shader.contains("SourceRow5.x")&&shader.contains("SourceRow5.y")&&shader.contains("SourceRow5.z"),"Actual MC shader does not read all active source row5 components");
        check(shader.contains("SourceRow7.xy")||(shader.contains("SourceRow7.x")&&shader.contains("SourceRow7.y")),"Actual MC shader does not read source row7 axes");
        String compact=shader.replaceAll("\\s+","");
        check(compact.contains("if(SourceRow5.x<=0.0)returnoriginal;")
            &&compact.contains("if(all(lessThanEqual(radius,vec2(0))))returnoriginal;"),"Actual filter lacks the two neutral identity branches");
        check(compact.contains("returnoriginal+SourceRow5.x*(sum/16.0);")
            &&compact.contains("vec2d=radius/Viewport"),"Declared normalized kernel or output-pixel radius contract changed");
        int filterAt=compact.indexOf("vec3colour=mcSourceFilter(uv,source.rgb)"),matrixAt=compact.indexOf("ColourMatrix*vec4(colour,1.0)");
        check(filterAt>=0&&matrixAt>filterAt,
            "Actual MC filter must feed the existing source matrix before overlay/HUD");
        System.out.println("PASS: Fists source screen colour "+checks+" checks;32 Work23/16 pinned programs, real TFX/DLL samples, source gates and independent weights, actual shader contract; MC=false GL=false visual_acceptance=false");
    }
}
