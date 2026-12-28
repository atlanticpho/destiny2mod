import com.atlanticpho.destiny2mod.client.render.PhotonWeaponMotionPatch;
import com.atlanticpho.destiny2mod.client.render.PhotonHandTemporalPatch;
import com.atlanticpho.destiny2mod.client.render.WeaponMeshTemporalHistory;
import com.atlanticpho.destiny2mod.client.render.WeaponSkinTemporalHistory;
import com.atlanticpho.destiny2mod.client.render.WeaponMotionFrameGate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.irisshaders.iris.helpers.StringPair;
import net.irisshaders.iris.shaderpack.preprocessor.JcppProcessor;
import io.github.douira.glsl_transformer.ast.transform.ASTParser;
import io.github.douira.glsl_transformer.ast.query.RootSupplier;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** Actual loaded pack + actual Iris JCPP/bundled parser; CPU only, no linked GL/visual claim. */
public final class WeaponOwnedMotionChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void near(float actual,float expected,String message){check(Math.abs(actual-expected)<0.0002f,message+" "+actual+" != "+expected);}
    private static String preprocess(Path path)throws Exception{
        var source=JcppProcessor.glslPreprocessSource(Files.readString(path),List.of(new StringPair("IS_IRIS","1"),new StringPair("MC_VERSION","12101")));
        Files.writeString(Path.of(path+".jcpp.glsl"),source);return source;
    }
    private static void sources(Path folder)throws Exception{
        for(String name:List.of("gbuffers_hand","gbuffers_entities")){
            String v=preprocess(folder.resolve(name+".vsh")),f=preprocess(folder.resolve(name+".fsh"));
            var pair=PhotonWeaponMotionPatch.patch(v,null,null,null,f);
            check(pair.patched(),"actual preprocessed pair admitted "+name);
            check(!PhotonWeaponMotionPatch.patch(pair.vertex(),null,null,null,pair.fragment()).patched(),"idempotent pair");
            check(pair.fragment().contains("gl_FragCoord.z, 1.0"),"motion contains actual visible depth");
            check(pair.vertex().contains("d2OwnedOriginalView"),"shader displacement explicitly bounded");
            check(pair.fragment().contains("discard;"),"original alpha discard retained");
            check(!PhotonWeaponMotionPatch.patch(v,"void main(){}",null,null,f).patched(),"geometry rejected");
            check(!PhotonWeaponMotionPatch.patch(v,null,"void main(){}",null,f).patched(),"tessellation rejected");
            check(!PhotonWeaponMotionPatch.patch(v.replace("clip_pos.w * 0.66","clip_pos.w * 0.5"),null,null,null,f).patched(),"altered jitter rejected");
            check(!PhotonWeaponMotionPatch.patch(v,null,null,null,f+"\nlayout(location=7) out vec4 existing;\n").patched(),"occupied output rejected");
            check(!PhotonWeaponMotionPatch.patch(v,null,null,null,f.replace("gbuffer_data_0.x =", "gl_FragDepth = 0.2; gbuffer_data_0.x =")).patched(),"custom depth rejected");
            check(!PhotonWeaponMotionPatch.patch(v+"\nvoid main(){}",null,null,null,f).patched(),"duplicate main rejected");
            Files.writeString(folder.resolve(name+".patched.vsh"),pair.vertex());
            Files.writeString(folder.resolve(name+".patched.fsh"),pair.fragment());
            // Full Iris transformation requires the real NeoForge loader; do not stub it.
            // Its bundled parser can validate the two complete generated stages in isolation.
            var parser=new ASTParser();parser.setThrowParseErrors(true);
            check(parser.parseTranslationUnit(RootSupplier.DEFAULT,pair.vertex())!=null,"bundled AST parses generated vertex");
            check(parser.parseTranslationUnit(RootSupplier.DEFAULT,pair.fragment())!=null,"bundled AST parses generated fragment");
            var skin=PhotonWeaponMotionPatch.patch(v,null,null,null,f,true);
            check(skin.patched(),"actual pair with GL43 skin storage admitted");
            check(skin.vertex().contains("#extension GL_ARB_shader_storage_buffer_object : require"),"GLSL400 uses explicit storage extension");
            check(!pair.vertex().contains("readonly buffer"),"non-GL43 path keeps original vertex capability");
            check(parser.parseTranslationUnit(RootSupplier.DEFAULT,skin.vertex())!=null,"bundled AST parses full skin vertex");
            check(parser.parseTranslationUnit(RootSupplier.DEFAULT,skin.fragment())!=null,"bundled AST parses full skin fragment");
            String finalVertex=PhotonWeaponMotionPatch.finishStorageStage(skin.vertex().replace("400 compatibility","400 core"));
            String finalFragment=PhotonWeaponMotionPatch.finishStorageStage(skin.fragment().replace("400 compatibility","400 core"));
            check(finalVertex.matches("(?s).*#version\\s+430 core.*"),"owned storage ABI after actual Iris core version convention");
            check(finalFragment.matches("(?s).*#version\\s+430 core.*"),"paired fragment uses same storage program version");
            check(!finalVertex.contains("#extension GL_ARB_shader_storage_buffer_object"),"core storage no longer relies on pre-transform extension");
            check(parser.parseTranslationUnit(RootSupplier.DEFAULT,finalVertex)!=null,"bundled AST parses final core storage vertex");
            Files.writeString(folder.resolve(name+".storage-core.vsh"),finalVertex);
            Files.writeString(folder.resolve(name+".storage-core.fsh"),finalFragment);
            Files.writeString(folder.resolve(name+".skin.vsh"),skin.vertex());
            Files.writeString(folder.resolve(name+".skin.fsh"),skin.fragment());
        }
        String composite=preprocess(folder.resolve("composite4.fsh"));
        String patched=PhotonHandTemporalPatch.patch(composite);
        check(patched!=composite&&patched.contains("texelFetch(d2OwnedMotionTex"),"actual composite consumes private motion");
        check(patched.contains("abs(owned.z - current_screen.z)"),"depth witness rejects occluders");
        check(patched.contains("!is_lod"),"alternate depth convention rejected");
        check(patched.contains("catmull_rom_filter_fast_rgb(colortex5, previous_uv, 0.6)"),"original TAA history remains");
        Files.writeString(folder.resolve("composite4.patched.fsh"),patched);
    }
    private static void history(){
        var history=new WeaponMeshTemporalHistory();Object world=new Object(),owner=new Object(),other=new Object(),bow=new Object(),left=new Object(),right=new Object();
        Matrix4f projection=new Matrix4f().perspective(1.2f,1.7f,.05f,512f);
        Matrix4f first=new Matrix4f(projection).translate(.1f,.2f,-1).rotateY(.25f);
        Matrix4f next=new Matrix4f(projection).translate(-.05f,.1f,-.8f).rotateZ(-.2f);
        for(Object mesh:List.of(bow,left,right)){
            check(!history.capture(10,world,owner,mesh,0,"bow/uuid",true,first).valid(10),"first frame needs history");
        }
        var bowState=history.capture(11,world,owner,bow,0,"bow/uuid",true,next);
        check(bowState.valid(11),"bow adjacent frame valid");
        var leftState=history.capture(11,world,owner,left,0,"bow/uuid",true,new Matrix4f(next).translate(.2f,0,0));
        var rightState=history.capture(11,world,owner,right,0,"bow/uuid",true,new Matrix4f(next).translate(-.2f,0,0));
        check(leftState.valid(11)&&rightState.valid(11),"arms retain independent history");
        check(!leftState.matrix().equals(rightState.matrix()),"different arms never use bow/root pose");
        for(int i=0;i<200;i++){
            var vertex=new Vector4f(i*.001f,.1f-i*.0002f,-.3f,1);
            var now=next.transform(new Vector4f(vertex));var old=first.transform(new Vector4f(vertex));
            var mapped=bowState.matrix().transform(now);
            near(mapped.x/mapped.w,old.x/old.w,"per-part previous x");near(mapped.y/mapped.w,old.y/old.w,"per-part previous y");
        }
        check(history.capture(11,world,owner,bow,0,"bow/uuid",true,new Matrix4f(next)).valid(11),"equal duplicate does not advance");
        check(!history.capture(11,world,owner,bow,0,"bow/uuid",true,new Matrix4f(next).translate(1,0,0)).valid(11),"conflicting duplicate rejected");
        check(history.conflicted(11),"rigid conflict exposed to entire-frame consumer gate");
        history.capture(11,world,owner,right,0,"bow/uuid",true,next);
        check(history.conflicted(11),"other mesh cannot clear current-frame conflict");
        check(!history.capture(12,world,owner,bow,0,"bow/uuid",true,next).valid(12),"frame after conflict cannot use ambiguous previous");
        check(history.capture(13,world,owner,bow,0,"bow/uuid",true,next).valid(13),"fresh unambiguous consecutive history recovers");
        // Independent key cases start in a fresh history clock, not by rewinding the same instance.
        history.clear();
        check(!history.capture(12,world,other,bow,0,"bow/uuid",true,next).valid(12),"other owner never borrows history");
        check(!history.capture(12,world,owner,bow,1,"bow/uuid",true,next).valid(12),"different slot invalid");
        check(!history.capture(12,world,owner,bow,0,"bow/uuid2",true,next).valid(12),"same model different UUID invalid");
        check(!history.capture(12,world,owner,bow,0,"bow/uuid",false,next).valid(12),"TP independent from FP");
        check(!history.capture(14,world,owner,bow,0,"bow/uuid",true,next).valid(14),"hidden frame gap invalid");
        check(!history.capture(15,new Object(),owner,bow,0,"bow/uuid",true,next).valid(15),"new world invalid");
        check(history.size()==1,"old-world references removed");
        history.clear();check(history.size()==0,"resource reload clears history");
        check(!history.capture(16,world,owner,bow,0,"bow/uuid",true,new Matrix4f().zero()).valid(16),"singular pose rejected");
    }
    private static float[] palette(float a,float b){
        float[] p=new float[64];
        new Matrix4f().translation(a,0,0).get(p,0);new Matrix4f().get(p,16);
        new Matrix4f().translation(0,b,0).get(p,32);new Matrix4f().get(p,48);return p;
    }
    private static void skinHistory(){
        var h=new WeaponSkinTemporalHistory();Object world=new Object(),owner=new Object(),other=new Object(),mesh=new Object();
        var first=new Matrix4f().perspective(1.2f,1.7f,.05f,512).translate(.1f,.2f,-2).rotateY(.2f);
        var next=new Matrix4f().perspective(1.0f,1.7f,.05f,512).translate(-.2f,.4f,-2.3f).rotateZ(.4f);
        var old=palette(.2f,-.5f);var fresh=palette(-.4f,.9f);
        check(!h.capture(10,world,owner,mesh,0,"bow/a",true,old,first).valid(),"skin first frame invalid");
        old[12]=100; // The producer can reuse/mutate its capture after it has been recorded.
        var sample=h.capture(11,world,owner,mesh,0,"bow/a",true,fresh,next);
        check(sample.valid(),"skin adjacent frame valid");near(sample.previousPalette()[12],.2f,"skin capture owns palette data");
        check(sample.previousClip().equals(first),"skin retains actual old projection/view/pose");
        for(int i=0;i<200;i++){
            float weight=i/199f;var rest=new Vector4f(i*.002f,.3f,-.1f,1);
            var a=new Matrix4f().set(sample.previousPalette(),0).transform(new Vector4f(rest));
            var b=new Matrix4f().set(sample.previousPalette(),32).transform(new Vector4f(rest));
            var previous=new Vector4f(a).mul(weight).fma(1-weight,b);
            sample.previousClip().transform(previous);
            var expected=first.transform(new Vector4f(rest.x+.2f*weight,rest.y-.5f*(1-weight),rest.z,1));
            near(previous.x/previous.w,expected.x/expected.w,"previous skinned x per original influence");
            near(previous.y/previous.w,expected.y/expected.w,"previous skinned y per original influence");
        }
        check(h.capture(11,world,owner,mesh,0,"bow/a",true,fresh,next).valid(),"skin same-frame identical draw reuses previous");
        var conflict=h.capture(11,world,owner,mesh,0,"bow/a",true,palette(3,.9f),next);
        check(!conflict.valid(),"skin conflicting palette rejected");check(conflict.conflicted()&&conflict.repeated(),"skin conflict exposed to entire-frame consumer gate");
        var gate=new WeaponMotionFrameGate();if(conflict.conflicted())gate.suppress(11);
        check(!gate.allows(11),"conflicting already-written pixels are unavailable for entire frame");
        var otherHistory=new WeaponSkinTemporalHistory();
        otherHistory.capture(10,world,other,mesh,0,"bow/a",true,fresh,next);
        check(otherHistory.capture(11,world,other,mesh,0,"bow/a",true,fresh,next).valid(),"other owner still has valid history");
        check(!gate.allows(11),"valid later draw cannot reopen suppressed frame");
        check(gate.allows(12),"next frame can consume unambiguous other owners again");
        var repeated=otherHistory.capture(11,world,other,mesh,0,"bow/a",true,fresh,next);
        if(repeated.repeated()){otherHistory.invalidate(other,mesh,0,"bow/a",true);gate.suppress(11);}
        check(!gate.allows(11),"repeated prepared but rejected shader draw suppresses earlier pixels");
        check(gate.suppressions()==1,"same-frame repeat rejection counts one suppression");
        check(!otherHistory.capture(12,world,other,mesh,0,"bow/a",true,fresh,next).valid(),"shader rejection discards seeding palette");
        check(!h.capture(12,world,owner,mesh,0,"bow/a",true,fresh,next).valid(),"skin frame after conflict cannot use ambiguous previous");
        check(h.capture(13,world,owner,mesh,0,"bow/a",true,fresh,next).valid(),"skin recovery requires two unambiguous frames");
        check(!h.capture(13,world,other,mesh,0,"bow/a",true,fresh,next).valid(),"shared output never borrows other owner palette");
        check(!h.capture(13,world,owner,mesh,1,"bow/a",true,fresh,next).valid(),"skin slot separation");
        check(!h.capture(13,world,owner,mesh,0,"bow/b",true,fresh,next).valid(),"skin UUID separation");
        check(!h.capture(13,world,owner,new Object(),0,"bow/a",true,fresh,next).valid(),"skin mesh separation");
        check(!h.capture(13,world,owner,mesh,0,"bow/a",false,fresh,next).valid(),"skin FP TP separation");
        h.invalidate(owner,mesh,0,"bow/a",true);
        check(!h.capture(14,world,owner,mesh,0,"bow/a",true,fresh,next).valid(),"unadmitted shader draw cannot seed history");
        check(!h.capture(16,world,owner,mesh,0,"bow/a",true,fresh,next).valid(),"skin skipped frame invalid");
        check(!h.capture(17,new Object(),owner,mesh,0,"bow/a",true,fresh,next).valid(),"skin world invalidation");
        check(h.size()==1,"skin old world references removed");
        var bad=fresh.clone();bad[0]=Float.NaN;
        check(!h.capture(18,world,owner,mesh,0,"bow/a",true,bad,next).valid(),"nonfinite palette invalid");
        h.clear();check(h.size()==0,"skin reload clears captured palettes");
    }
    public static void main(String[] args)throws Exception{history();skinHistory();sources(Path.of(args[0]));
        var parser=new ASTParser();parser.setThrowParseErrors(true);
        check(parser.parseTranslationUnit(RootSupplier.DEFAULT,Files.readString(Path.of(args[0]).resolve("source_skin.comp")))!=null,"actual single-dispatch compute parses with prior-palette branch");
        System.out.println("PASS "+checks+" CPU assertions; GL/FBO and visuals require actual client");}
}
