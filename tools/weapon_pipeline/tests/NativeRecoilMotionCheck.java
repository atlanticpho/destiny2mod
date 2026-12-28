import com.atlanticpho.destiny2mod.client.gameplay.NativeRecoilMotion;
import com.atlanticpho.destiny2mod.client.gameplay.NativeRecoilMotion.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.Arrays;

/** Expected numbers are captured from the pinned executable, not this port. */
public final class NativeRecoilMotionCheck {
    static int checks; static double maximumError;
    static float[] values(JsonArray a) {
        float[] result = new float[a.size()];
        for (int i=0;i<a.size();i++) result[i]=a.get(i).getAsFloat();
        return result;
    }
    static void near(float[] actual, float[] expected) {
        if(actual.length!=expected.length) throw new AssertionError("Wrong output width");
        for(int i=0;i<actual.length;i++) {
            double error=Math.abs((double)actual[i]-expected[i]); maximumError=Math.max(maximumError,error);
            if(!Float.isFinite(actual[i]) || error>1e-6*Math.max(1,Math.abs(expected[i])))
                throw new AssertionError(Arrays.toString(actual)+" != "+Arrays.toString(expected));
        }
        checks++;
    }
    static void require(boolean condition,String reason) { if(!condition) throw new AssertionError(reason); }
    static void rejected(Runnable action) {
        try { action.run(); } catch(IllegalArgumentException expected) { checks++; return; }
        throw new AssertionError("Invalid input accepted");
    }
    public static void main(String[] args) throws Exception {
        var report=JsonParser.parseString(Files.readString(Path.of(args[0]))).getAsJsonObject();
        require(report.get("image_sha256").getAsString().equals("05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c"),"Wrong original image");
        for(var element:report.getAsJsonArray("java_fixtures")) {
            var row=element.getAsJsonObject();float[] v=values(row.getAsJsonArray("inputs"));float[] result;
            switch(row.get("kind").getAsString()) {
                case "shot" -> {
                    var shot=NativeRecoilMotion.shot(new V2(v[0],v[1]),Arrays.copyOfRange(v,2,6),Arrays.copyOfRange(v,6,10),
                        v[10],(int)row.get("seed").getAsLong(),v[11],v[12],v[13],v[14]);
                    require(Integer.toUnsignedLong(shot.seed())==row.get("next_seed").getAsLong(),"RNG differs");
                    result=new float[]{shot.delta().x(),shot.delta().y(),shot.target().x(),shot.target().y(),shot.duration()};
                }
                case "return" -> {
                    var step=NativeRecoilMotion.step(new Motion(new V2(v[0],v[1]),new V2(v[2],v[3]),v[4]),v[5],v[6],v[7]);
                    result=new float[]{step.current().x(),step.current().y(),step.target().x(),step.target().y(),step.remaining()};
                }
                case "scope" -> {
                    var scope=NativeRecoilMotion.scope(v[0],v[1],v[2],v[3],v[4],v[5],row.get("zoom").isJsonNull()?null:row.get("zoom").getAsFloat());
                    result=new float[]{scope.cap(),scope.kickSpeed(),scope.returnSpeed()};
                }
                case "zoom" -> result=new float[]{NativeRecoilMotion.zoom(v[0],v[1],v[2],v[3],row.get("forward").getAsBoolean())};
                case "fraction_shot" -> result=new float[]{NativeRecoilMotion.fractionShot(v[0],v[1],v[2],v[3],v[4])};
                case "fraction_decay" -> result=new float[]{NativeRecoilMotion.fractionDecay(v[0],v[1],v[2],v[3],v[4],row.get("suspended").getAsBoolean())};
                default -> throw new AssertionError("Unknown fixture kind");
            }
            near(result,values(row.getAsJsonArray("expected")));
        }
        int nativeCases=checks;
        // Exercise state ownership, multiple shots, frame stalls, pause and
        // reset as a controller. No Minecraft camera or device is assumed.
        for(int fps:new int[]{30,60,144}) {
            var controller=new Controller(7);float totalX=0,totalY=0;
            float[] low={-.02f,.01f,.008f,.005f},high={-.04f,.02f,.012f,.009f};
            int shots=0;
            for(int frame=0;frame<fps*4;frame++) {
                if(frame<fps && frame%(fps/5)==0) {
                    controller.fire(.2f,controller.fraction(),1,0,1,low,high,1,.2f,1,.2f);shots++;
                }
                var before=controller.state();int seed=controller.seed();float fraction=controller.fraction();
                controller.advance(0,.7f,0,1,false,.5f,1e-6f);
                require(controller.state().equals(before)&&controller.seed()==seed&&controller.fraction()==fraction,"Paused motion changed");
                var delta=controller.advance(1f/fps,.7f,0,1,false,.5f,1e-6f);totalX+=delta.x();totalY+=delta.y();
            }
            require(shots>=5,"No repeated shots");
            near(new float[]{totalX,totalY,controller.state().current().x(),controller.state().current().y()},new float[4]);
            var before=controller.state();int seed=controller.seed();float fraction=controller.fraction();
            rejected(()->controller.fire(.2f,0,1,0,1,low,high,Float.NaN,.2f,1,.2f));
            rejected(()->controller.fire(.2f,0,1,0,1,low,high,1,.2f,Float.MIN_VALUE,.2f));
            require(controller.state().equals(before)&&controller.seed()==seed&&controller.fraction()==fraction,"Failed shot partially committed");
            controller.reset(123);require(controller.seed()==123&&controller.fraction()==0&&controller.state().remaining()==0,"Reset failed");
        }
        var reached=NativeRecoilMotion.step(new Motion(new V2(0,0),new V2(.1f,0),.01f),1,10,1e-6f);
        near(new float[]{reached.current().x(),reached.remaining()},new float[]{.1f,.1f});
        rejected(()->NativeRecoilMotion.step(reached,1,-1,1e-6f));
        rejected(()->NativeRecoilMotion.fractionShot(0,0,1,2,1));
        System.out.printf("NATIVE_RECOIL_JAVA_PASS native_cases=%d total_checks=%d max_error=%.9g%n",nativeCases,checks,maximumError);
    }
}
