package com.atlanticpho.destiny2mod.combat;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;

/** Verify independent per-use clocks against the installed resources at several action rates. */
public final class InstalledSwordTimelineChecks {
    public static void main(String[] args) throws Exception {
        var root=Path.of(args[0]);
        var gson=new Gson();
        int weapons=0,actions=0,comparisons=0,windows=0,lateTicks=0;
        var registry=JsonParser.parseString(Files.readString(root.resolve("assets/destiny2mod/generated_weapons.json"))).getAsJsonArray();
        for(var value:registry){
            var row=value.getAsJsonObject();
            if(!row.has("type")||!"sword".equals(row.get("type").getAsString()))continue;
            String id=row.get("id").getAsString();
            var data=JsonParser.parseString(Files.readString(root.resolve("data/destiny2_gunpack/data/guns/"+id+"_data.json")));
            var profile=gson.fromJson(data.getAsJsonObject().get("source_sword"),SourceSwordProfile.class);
            profile.validate();
            weapons++;
            for(var action:profile.actions.values()){
                actions++;
                boolean expectLate=false;
                for(var follow:action.followUps){
                    windows++;
                    float first=(float)follow.acceptStartSeconds,last=(float)follow.acceptEndSeconds;
                    if(!follow.accepts(first)||!follow.accepts(last)||follow.accepts(Math.nextDown(first))
                            ||follow.accepts(Math.nextUp(last))||follow.accepts(Double.NaN))
                        throw new AssertionError("Window endpoints "+id+" "+follow.sourceWindow);
                    if(last>=action.durationSeconds)expectLate=true;
                    for(int tick=(int)Math.floor(action.durationSeconds*20)+1;tick/20f<=last;tick++){
                        double t=tick/20.;
                        if(t<first)continue;
                        if(!action.hasLateWindow()||!follow.accepts(t)||!action.contactsAt(0,1).finished(t)
                                ||follow.deadline(0,1,t)!=t)
                            throw new AssertionError("Post-playback input "+id+" "+tick);
                        lateTicks++;
                    }
                }
                if(expectLate!=action.hasLateWindow())throw new AssertionError("Wrong window lifetime "+id);
                for(double scale:new double[]{.65,1,1.4}){
                    double start=624.5;
                    var one=action.contactsAt(start,scale);
                    var two=action.contactsAt(start+.45,scale);
                    var sounds=action.soundsAt(start,scale);
                    for(int tick=0;tick<Math.ceil(action.durationSeconds*scale*20)+15;tick++){
                        double now=start+tick/20.;
                        long contacts=action.contacts.stream().filter(c->start+c.timeSeconds*scale<=now+1e-9).count();
                        long delayed=action.contacts.stream().filter(c->start+.45+c.timeSeconds*scale<=now+1e-9).count();
                        long audible=action.sounds.stream().filter(c->start+c.timeSeconds*scale<=now+1e-9).count();
                        if(one.drain(now)!=contacts||one.drain(now)!=contacts||two.drain(now)!=delayed||sounds.drain(now)!=audible
                            ||one.finished(now)!=(now+1e-9>=start+action.durationSeconds*scale))
                            throw new AssertionError(id+" "+action.clip+" "+tick);
                        comparisons++;
                    }
                }
            }
        }
        if(weapons==0)throw new AssertionError("No swords");
        System.out.println("PASS weapons="+weapons+" actions="+actions+" samples="+comparisons+" windows="+windows+" postPlaybackTicks="+lateTicks);
    }
}
