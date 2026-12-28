import com.atlanticpho.destiny2mod.client.render.ReticleBloomInput.Envelope;
import com.atlanticpho.destiny2mod.client.resource.ClientAssetsManager;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import java.nio.file.*;
import java.util.*;

public final class VerifyReticleDynamics {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        var e=new Envelope();double now=24000001;
        check(e.sample(now)==0,"rest");e.fire(now,10);
        float peak=e.sample(now);check(peak>0,"shot input");
        check(Math.abs(e.sample(now+5)-peak/2)<1e-6,"source clip recovery duration");
        check(e.sample(now+10)==0,"returns to rest");
        for(int i=0;i<50;i++)e.fire(now,10);
        check(e.sample(now)<=12f/720f,"bounded accumulation");e.clear();check(e.sample(now)==0,"weapon reset");
        for(String arg:args){
            var display=ClientAssetsManager.GSON.fromJson(Files.readString(Path.of(arg)),GunDisplay.class);display.init();
            var hip=display.getCrosshairs().select(false,0).sourceProgram;
            check(hip!=null,"source hip program");var rest=hip.evaluate(720,0,1);var shot=hip.evaluate(720,.02f,1);
            check(!Arrays.equals(rest,shot),"source expressions respond to bloom");
            for(var p:hip.primitives)check(rest[p.rotation]==shot[p.rotation],"bloom does not author a rotation");
        }
        System.out.println("PASS: MC bloom recovery/limits/reset and "+args.length+" actual source hip programs.");
    }
}
