import com.atlanticpho.destiny2mod.combat.SourceReloadClock;
import com.atlanticpho.destiny2mod.perk.SourceReloadTiming;
import com.google.gson.*;
import java.nio.file.*;

/** Production clocks and provenance against the independently decoded content
 * rows. Synthetic clip lengths exercise math only, never supply source markers. */
public final class SourceReloadClockCheck {
    private static void require(boolean value,String text){if(!value)throw new AssertionError(text);}
    private static void close(double a,double b,String text){require(Math.abs(a-b)<1e-6,text+": "+a+" / "+b);}
    public static void main(String[] args)throws Exception{
        Path repo=Path.of(args[0]);
        var audit=JsonParser.parseString(Files.readString(repo.resolve(
            "E:/destiny2mod-workspace/research/runs/reload-feed-next-20261009/native-completion-proof.json"))).getAsJsonObject().getAsJsonArray("weapons");
        int bindings=0,cases=0;
        for(var entry:audit){var row=entry.getAsJsonObject();String gun=row.get("gun").getAsString();
            long id=row.get("inventory_hash").getAsLong();
            var data=JsonParser.parseString(Files.readString(repo.resolve(
                "src/main/resources/data/destiny2_gunpack/data/guns/"+gun+".json"))).getAsJsonObject();
            var timing=new Gson().fromJson(data.get("source_reload_timing"),SourceReloadTiming.class);
            timing.validate(id);
            require(timing.hasCompletion(id)&&!timing.hasCompletion(id+1),"owned content provenance "+gun);
            for(boolean tactical:new boolean[]{false,true}){
                double original=timing.originalSeconds(id,tactical);require(Double.isFinite(original),"owned duration "+gun);
                for(double durationScale:new double[]{.5,1,1.25,2}){
                    int ticks=Math.max(1,(int)Math.round(original*20*durationScale));
                    int feed=timing.feedTicks(id,ticks),ready=timing.readyTicks(id,ticks);
                    require(1<=feed&&feed<=ready&&ready<=ticks,"ordered independent deadlines "+gun);
                    for(double clip:new double[]{.9,2.93333333333333,original*1.25}){
                        var clock=new SourceReloadClock(original,clip,ticks*50,timing.completion.feed_fraction,timing.completion.ready_fraction);
                        close(clock.playbackRate(),clip*1000/(ticks*50),"native full clip / evaluated D "+gun);
                        close(clock.animationMillis(),ticks*50,"full visual completion "+gun);
                        close(clock.markerMillis(clip),ticks*50,"source audio/animation phase "+gun);
                        require(clock.feedMillis()<=feed*50+1e-6&&feed*50-clock.feedMillis()<50.000001,"feed never early "+gun);
                        require(clock.readyMillis()<=ready*50+1e-6&&ready*50-clock.readyMillis()<50.000001,"readiness never early "+gun);
                        var ack=clock.withCompletionMillis(ticks*50+50);
                        close(ack.animationMillis(),ticks*50+50,"ACK full duration "+gun);
                        close(ack.feedMillis()/clock.feedMillis(),(ticks*50+50d)/(ticks*50),"perk/ACK scales native fraction "+gun);
                        cases++;
                    }
                }
            }
            String sha=timing.completion.sha256;timing.completion.sha256="missing";
            boolean rejected=false;try{timing.validate(id);}catch(IllegalArgumentException expected){rejected=true;}
            require(rejected,"unverified content rejected before publication "+gun);
            timing.completion.sha256=sha;bindings++;
        }
        require(bindings==45&&cases==bindings*24,"full current ordinary-mag coverage "+bindings+"/"+cases);
        System.out.println("PASS "+bindings+" owned feed/ready/full contracts; "+cases+" tactical/empty, speed and clip cases; foreign/missing content rejected");
    }
}
