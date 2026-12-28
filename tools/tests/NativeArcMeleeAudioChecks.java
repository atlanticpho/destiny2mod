package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonParser;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceProvider;

public final class NativeArcMeleeAudioChecks {
    private static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    public static void main(String[] args)throws Exception {
        Path assets=Path.of("src/main/resources/assets");
        var info=new net.minecraft.server.packs.PackLocationInfo("mod/destiny2mod",
                net.minecraft.network.chat.Component.literal("MOD assets"),net.minecraft.server.packs.repository.PackSource.DEFAULT,Optional.empty());
        var pack=new net.minecraft.server.packs.PathPackResources(info,assets.getParent());
        ResourceProvider provider=id->{
            var path=assets.resolve(id.getNamespace()).resolve(id.getPath());
            return Files.isRegularFile(path)?Optional.of(new Resource(pack,()->Files.newInputStream(path))):Optional.empty();
        };
        var schedules=new HashMap<NativeArcSkillAudio.ScheduleKey,NativeArcSkillAudio.Schedule>();
        var decoded=new java.util.HashSet<String>();
        for(String file:new String[]{"skill_audio","ballistic_audio","blink_audio","hunter_jump_audio","marksman_audio","gambler_audio","thruster_audio","rift_80c32bee_audio","rift_80c32c70_audio","towering_audio","rally_audio","ball_repeat_audio","small_abilities/thunder_release_audio","small_abilities/thunder_charge_audio"}){
            var id=ResourceLocation.parse("destiny2mod:native_skills/arc/"+file+".json");
            var doc=JsonParser.parseString(Files.readString(assets.resolve(id.getNamespace()).resolve(id.getPath()))).getAsJsonObject();
            NativeArcSkillAudio.prepare(id,doc,schedules);
            if(file.equals("small_abilities/thunder_charge_audio")){
                var source=NativeSolarGrenadeAudio.prepare(id,doc);
                long key=Integer.toUnsignedLong(0x80C39361)<<32;
                check(source.size()==2&&source.get(key|28).definition().soundTag()==0x80D4B562
                        &&source.get(key|30).definition().soundTag()==0x80D4B565,"Charge onset and high threshold select their own original sounds");
            }
            for(var element:doc.getAsJsonArray("media")){
                var row=element.getAsJsonObject();
                var pcm=PreparedAudioClip.prepare(provider,ResourceLocation.parse(row.get("resource").getAsString()));
                check(pcm.channels==row.get("channels").getAsInt(),"actual Minecraft decoder channel count");
                boolean nonzero=false;
                var reader=new PreparedAudioClip.Reader();
                for(int i=0;i<pcm.frames()*pcm.channels;i++)if(reader.sample(pcm,i)!=0){nonzero=true;break;}
                check(nonzero,"nonzero decoded PCM "+row.get("id"));decoded.add(row.get("resource").getAsString());
            }
        }
        grenadeThrows(assets,provider,schedules,decoded);
        var cues=schedules.get(new NativeArcSkillAudio.ScheduleKey(2708585276L,NativeArcSkillAudio.Trigger.ACTION)).cues();
        check(cues.size()==2&&cues.get(0).ticks()==0&&cues.get(1).ticks()==10,"paid root sound timeline");
        check(cues.get(0).work().workIndex()==6&&cues.get(0).work().companionEvent()==NativeSolarWork6.EMPTY_NAME,"one-shot work");
        check(cues.get(1).work().workIndex()==7&&cues.get(1).work().companionEvent()==0x8F114E22,"controlled work and stop");
        var thunder=schedules.get(new NativeArcSkillAudio.ScheduleKey(2708585279L,NativeArcSkillAudio.Trigger.ACTION)).cues().getFirst().work();
        check(thunder.sequence()==0x80C39361&&thunder.workIndex()==5,"Thunderclap still uses its original work");
        var release=schedules.get(new NativeArcSkillAudio.ScheduleKey(2708585279L,NativeArcSkillAudio.Trigger.COMMIT)).cues().getFirst().work();
        check(release.sequence()==0x80C393B3&&release.workIndex()==4&&release.parameters().stream().anyMatch(p->p.originalName()==0x7D673CB7),"committed Thunderclap owns its charge-sensitive sound");
        var blink=schedules.get(new NativeArcSkillAudio.ScheduleKey(95544329L,NativeArcSkillAudio.Trigger.ACTION)).cues().getFirst();
        check(blink.ticks()==0&&blink.work().sequence()==0x80C39C30&&blink.work().workIndex()==20,"Blink uses Work20 on the admitted body sequence");
        check(blink.work().companionEvent()==NativeSolarWork6.EMPTY_NAME,"Blink one-shot has no synthetic stop");
        for(long inventory:new long[]{95544328L,95544330L,95544331L}){
            var jump=schedules.get(new NativeArcSkillAudio.ScheduleKey(inventory,NativeArcSkillAudio.Trigger.ACTION)).cues().getFirst();
            check(jump.ticks()==0&&jump.work().sequence()==0x80C397CA&&jump.work().entryEvent()==0x19CFD7B1,"selected jump source root");
        }
        int[] actors={0x80C32287,0x80C3227B,0x80C3973E};
        long[] inventories={426473316L,426473317L,489583098L};
        for(int i=0;i<inventories.length;i++){
            var cue=schedules.get(new NativeArcSkillAudio.ScheduleKey(inventories[i],NativeArcSkillAudio.Trigger.ACTION)).cues().getFirst();
            check(cue.ticks()==0&&cue.work().sequence()==actors[i]&&cue.work().companionEvent()==NativeSolarWork6.EMPTY_NAME,"accepted movement child source");
        }
        for(long inventory:new long[]{25156514L,25156515L}){
            var field=schedules.get(new NativeArcSkillAudio.ScheduleKey(inventory,NativeArcSkillAudio.Trigger.RIFT)).cues();
            check(field.size()==2&&field.get(0).work().workIndex()==19&&field.get(0).work().sequence()==0x80C32B1D,"common Rift deployment");
            var loop=field.get(1).work();
            check(loop.companionEvent()==(inventory==25156514L?0xEA900034:0x021EDE6F),"actual Rift lifetime companion");
            check(loop.parameters().stream().anyMatch(p->p.originalName()==0x414428AF),"field remaining-time input");
        }
        for(long inventory:new long[]{489583096L,489583097L}){
            var schedule=schedules.get(new NativeArcSkillAudio.ScheduleKey(inventory,NativeArcSkillAudio.Trigger.PLACED_WORK));
            var work=schedule.cues().getFirst().work();
            check(schedule.trigger()==NativeArcSkillAudio.Trigger.PLACED_WORK&&work.workIndex()==29,"barricade terminal Work29");
            check(work.entryEvent()==(inventory==489583096L?0x475588D1:0xBDF1F2DA),"correct barricade variant");
        }
        var ball=schedules.get(new NativeArcSkillAudio.ScheduleKey(1232050830L,NativeArcSkillAudio.Trigger.PLACED_WORK));
        check(ball.trigger()==NativeArcSkillAudio.Trigger.PLACED_WORK&&ball.cues().getFirst().work().entryEvent()==0xBB9DBCDD,"additional Ball Lightning discharge");
        System.out.println("PASS: Arc schedules and "+decoded.size()+" distinct actual nonzero Minecraft-decoded clips");
    }
    private static void grenadeThrows(Path assets,ResourceProvider provider,
            HashMap<NativeArcSkillAudio.ScheduleKey,NativeArcSkillAudio.Schedule> schedules,
            java.util.Set<String> decoded)throws Exception {
        record Throw(long inventory,int sequence,int index,int sound,int event){}
        var expected=java.util.List.of(
            new Throw(146194908L,0x80C38A11,0,0x80D4B2B8,0x002A1CF7),
            new Throw(1582574009L,0x80C349A0,0,0x80D4B172,0xFFA83D12),
            new Throw(1713935764L,0x80C388E9,0,0x80D4B2B4,0xE1ABE2DB),
            new Throw(2909720723L,0x80C3DC07,1,0x80D4B288,0xFF23D1CC),
            new Throw(2994412667L,0x80C3D9CA,1,0x80D4B487,0x9D6602BC),
            new Throw(4198689901L,0x80C3AD31,1,0x80D4B3C9,0x7364B992));
        for(var item:expected){
            var id=ResourceLocation.parse("destiny2mod:native_skills/arc/grenades/throws/"+item.inventory()+"_audio.json");
            var root=JsonParser.parseString(Files.readString(assets.resolve(id.getNamespace()).resolve(id.getPath()))).getAsJsonObject();
            NativeArcSkillAudio.prepare(id,root,schedules);
            var cue=schedules.get(new NativeArcSkillAudio.ScheduleKey(item.inventory(),NativeArcSkillAudio.Trigger.ACTION)).cues().getFirst();
            var w=cue.work();
            check(cue.ticks()==0&&w.sequence()==item.sequence()&&w.workIndex()==item.index()&&w.soundTag()==item.sound()
                    &&w.entryEvent()==item.event()&&w.companionEvent()==NativeSolarWork6.EMPTY_NAME,"ordinary paid throw Work "+id);
            for(var entry:root.getAsJsonArray("media")){
                var row=entry.getAsJsonObject();
                var resource=ResourceLocation.parse(row.get("resource").getAsString());
                if(!decoded.add(resource.toString()))continue;
                var pcm=PreparedAudioClip.prepare(provider,resource);
                var reader=new PreparedAudioClip.Reader();
                int peak=0;for(int i=0;i<pcm.frames()*pcm.channels;i++)peak=Math.max(peak,Math.abs((int)reader.sample(pcm,i)));
                check(peak>0&&pcm.channels==row.get("channels").getAsInt(),"projectile source PCM "+resource);
                System.out.printf("throw source %s frames=%d channels=%d peak=%d%n",resource,pcm.frames(),pcm.channels,peak);
            }
            var groups=root.getAsJsonArray("works").get(0).getAsJsonObject().getAsJsonArray("ordinary_throw_groups");
            if(groups!=null){
                var predicate=groups.asList().stream().map(e->e.getAsJsonObject()).filter(g->g.has("predicate")).findFirst().orElseThrow().getAsJsonObject("predicate");
                predicate.add("actor_value",predicate.get("maximum_exclusive"));
                try{NativeArcSkillAudio.prepare(id,root,new HashMap<>());throw new AssertionError("inclusive upper bound "+id);}
                catch(java.io.IOException expectedInactive){}
            }
            checkGrenadePacket(item.inventory());
        }
        checkGrenadePacket(2481624867L);
    }
    private static void checkGrenadePacket(long inventory){
        var p=new com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket(3,
                com.atlanticpho.destiny2mod.network.GuardianActionIdentity.of(3,7),inventory,
                com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.START,45);
        var b=io.netty.buffer.Unpooled.buffer();
        try{
            var codec=com.atlanticpho.destiny2mod.network.NativeArcAbilityAudioPacket.STREAM_CODEC;
            codec.encode(b,p);
            check(codec.decode(b).equals(p)&&!b.isReadable(),"paid grenade cast packet "+inventory);
        }finally{b.release();}
    }
}
