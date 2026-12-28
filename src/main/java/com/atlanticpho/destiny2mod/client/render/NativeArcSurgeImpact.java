package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarChildFeedbackSource;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildFeedbackSource.ActionRow;
import com.atlanticpho.destiny2mod.ability.NativeSolarChildFeedbackSource.Receiver;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Positive 3FB8 references in the two Work27 components. Their action tables
 * share the EDD3E0 predicates but not their offsets or all their resource keys. */
final class NativeArcSurgeImpact {
    private final ActionRow[] rows;
    private final Map<Long,NativeSolarWork6.Definition> events=new HashMap<>();
    private final ResourceLocation profile;

    NativeArcSurgeImpact(int sequence,JsonObject source,String path){
        profile=ResourceLocation.fromNamespaceAndPath("destiny2mod",path.replace("phase_sequences.json","phase_audio.json"));
        var table=source.getAsJsonArray("rows");
        rows=new ActionRow[table.size()];
        for(int i=0;i<rows.length;i++){
            var row=table.get(i).getAsJsonObject();
            var flags=row.getAsJsonArray("flags");
            long key=Long.parseUnsignedLong(row.get("hash64").getAsString(),16);
            int offset=row.get("offset").getAsInt();
            rows[i]=new ActionRow(offset,key,flags.get(0).getAsInt(),flags.get(1).getAsInt(),
                    flags.get(2).getAsInt(),flags.get(3).getAsInt());
            if(events.containsKey(key))continue;
            int sound=Integer.parseUnsignedInt(row.get("sound").getAsString(),16);
            int event=Integer.parseUnsignedInt(row.get("event").getAsString(),16);
            // Reuse the playback request format, without scheduling a synthetic Work6.
            events.put(key,new NativeSolarWork6.Definition(sequence,0,offset,sound,event,
                    NativeSolarWork6.EMPTY_NAME,List.of(),List.of()));
        }
    }

    void play(NativeSolarGrenadeAudio audio,Entity owner,Entity target,float scalar,boolean absorbed){
        // MC adapter. Only a confirmed hit is supplied. Listener ownership and
        // observed absorption loss stand in for the native actor/context providers.
        var listener=Minecraft.getInstance().player;
        boolean caster=owner==listener;
        var context=new Receiver(target==listener,caster,caster,target.isRemoved(),
                caster,!owner.isRemoved(),absorbed?0:scalar,0,absorbed);
        var selected=NativeSolarChildFeedbackSource.selectAction(rows,scalar,context,events::containsKey);
        if(selected!=null)audio.impact(events.get(selected.positiveResourceHash()),
                selected.selector4B()==1?owner:target,profile);
    }
}
