package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.NativeHunterAirActionClient;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeActionSelector;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.*;
import java.util.*;
import net.minecraft.world.entity.player.Player;

/** Hunter's own95544329 ->80DE1232 ->80C2E65D ->334B request18057C7B.
 * Reuses the shared source clip already published for this exact Blink family;
 * FP, teleport gameplay and its accepted14tick lifetime are independent. */
public final class NativeHunterBlinkMotion {
    public static final String CLIP="native_245048_priority_action_18057c7b_a6d5";
    private static final String REQUEST="18057C7B",SOURCE="80A8A6D5";
    static record Request(Set<String> families){
        static Request parse(JsonObject root){
            var selector=new NativeActionSelector(root.getAsJsonObject("selector"));
            var families=new java.util.HashSet<String>();
            for(String family:root.getAsJsonObject("host_families").keySet()){
                var choices=selector.choicesByHash(REQUEST,Map.of(0,NativeActionSelector.hash(""),3,NativeActionSelector.hash(family)));
                if(choices.size()==1&&choices.getFirst().clip().equals(SOURCE)&&choices.getFirst().weight()==1)families.add(family);
            }
            return new Request(Set.copyOf(families));
        }
        GuardianActionDefinitions.Definition select(String family){
            if(!families.contains(family))return null;
            return new GuardianActionDefinitions.Definition(42,CLIP,GuardianActionPlayback.Mode.SOURCE_ONCE,true,false);
        }
    }
    private static Request request;
    private record Selection(Object level,GuardianActionDefinitions.Definition definition,String family,float host){}
    private record Completion(Object level,GuardianActionMotion motion,com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame frame,
                              long tick,float partial,float sourceTime){}
    private static final Map<Player,Selection> SELECTED=new WeakHashMap<>();
    private static final Map<Player,Completion> COMPLETED=new WeakHashMap<>();
    public static void clear(){SELECTED.clear();COMPLETED.clear();}
    static void resources(Request prepared){clear();request=prepared;}
    /** Host1 is the existing authoritative Hunter channel hint. Remote owner
     * loadout attachments are not synchronized, so they must not veto it. */
    public static boolean acceptsHost(float host,boolean local,boolean actualLocalArcHunter){return host==1&&(!local||actualLocalArcHunter);}
    public static boolean accepts(Player player,float host){
        if(player==null)return false;var mc=net.minecraft.client.Minecraft.getInstance();boolean local=player==mc.player;
        if(!local)return acceptsHost(host,false,false);
        var loadout=player.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        return acceptsHost(host,true,player.getData(ModAttachmentTypes.CLASS_CHOSEN.get())
            &&player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.HUNTER
            &&loadout.guardianClass()==GuardianClass.HUNTER&&loadout.element()==GuardianElement.ARC);
    }
    private static String family(Player player){
        String nativeFamily=NativeGuardianWeaponActions.bodyFamily(player);
        if(nativeFamily!=null&&request.families().contains(nativeFamily))return nativeFamily;
        var stack=player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);if(stack.isEmpty())return "unarmed";if(gun==null)return nativeFamily;
        if(com.atlanticpho.destiny2mod.combat.SourceBowProfile.of(stack)!=null)return "bow";
        String type=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).map(row->row.getType()).orElse("").toLowerCase(Locale.ROOT);
        String family=switch(type){case "auto_rifle","pulse_rifle","scout_rifle","trace_rifle"->"rifle";
            case "hand_cannon"->"pistol";case "sniper"->"sniper_rifle";default->type;};
        if(gun.getGunId(stack).toString().equals("destiny2_gunpack:mindbendersambition"))family="shotgun";
        return family;
    }
    /** Only the actual accepted Hunter receive path calls this, before motion
     * creation. A missing request stays visibly unbound, never a fake success. */
    public static GuardianActionDefinitions.Definition resolve(Player player,GuardianActionDefinitions.Definition previous,float host){
        if(previous==null||previous.action()!=42||!accepts(player,host))return previous;
        String family=family(player);var definition=family==null?null:request.select(family);
        if(definition==null){SELECTED.remove(player);COMPLETED.remove(player);return previous;}
        SELECTED.put(player,new Selection(player.level(),definition,family,host));COMPLETED.remove(player);return definition;
    }
    /** Both professions share this exact clip. Only this player's committed
     * receive-time definition object identifies the Hunter body consumer. */
    public static boolean owns(Player player,GuardianActionDefinitions.Definition definition){
        var selected=SELECTED.get(player);return selected!=null&&selected.level()==player.level()&&selected.definition()==definition;
    }
    public static void committed(Player player,GuardianActionMotion motion,
            com.atlanticpho.destiny2mod.client.GuardianActionClient.MotionFrame frame,float sourceTime,float partial){
        if(motion==null||!owns(player,motion.definition())||frame==null)return;
        COMPLETED.put(player,new Completion(player.level(),motion,frame,player.level().getGameTime(),partial,sourceTime));
    }
    /** Read-only join to the real selected movement and completed body frame. */
    public static Map<String,Object> snapshot(Player player){
        var selected=SELECTED.get(player);var motion=NativeHunterAirActionClient.motion(player);
        if(selected==null||selected.level()!=player.level()||motion==null||motion.definition()!=selected.definition())return Map.of();
        var complete=COMPLETED.get(player);boolean committed=complete!=null&&complete.level()==player.level()&&complete.motion()==motion;
        var result=new LinkedHashMap<String,Object>();
        result.put("inventory_hash",95544329L);result.put("owned_item","80DE1232");result.put("source_request",REQUEST);
        result.put("source_bank_row",319);result.put("source_clip",SOURCE);result.put("source_selection_executed",true);
        result.put("actual_instance",NativeHunterAirActionClient.instance(player));result.put("actual_gameplay_start",motion.start());
        result.put("actual_gameplay_duration",motion.duration());result.put("actual_definition_clip",motion.definition().clip());
        result.put("actual_clip_is_loaded_cache",motion.clip()!=null&&motion.clip()==GuardianMotionClips.get(CLIP));
        result.put("actual_held_family_at_receive",selected.family());result.put("actual_blink_host_hint",selected.host());
        result.put("actual_completed_body_consumed",committed);result.put("actual_completed_body_tick",committed?complete.tick():-1);
        result.put("actual_completed_body_partial",committed?complete.partial():-1);result.put("actual_completed_source_time",committed?complete.sourceTime():-1);
        result.put("actual_completed_body_channels",committed?complete.frame().clip().tracks().size():0);
        result.put("input0_origin","MC_adapter_default_context");result.put("original_phase_clock_verified",false);
        result.put("complete_original_composition",false);return Map.copyOf(result);
    }
    private NativeHunterBlinkMotion(){}
}
