package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.animation.statemachine.NativeActionSelector;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.google.gson.JsonObject;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.world.entity.player.Player;

/** The owned Warlock Blink TP request, separate from its shared original FP.
 * Only the decoded sparse upper-body source is admitted. The accepted MC cast
 * lifetime still normalizes this source range; its native phase clock is open. */
public final class NativeWarlockBlinkMotion {
    public static final String CLIP="native_245048_priority_action_18057c7b_a6d5";
    private static final String REQUEST="18057C7B",SOURCE="80A8A6D5";
    private static NativeActionSelector selector;
    private static Set<String> families=Set.of();
    private record Selection(java.lang.ref.WeakReference<Object> level,GuardianActionDefinitions.Definition definition,String family,
                             boolean sourceSelectionExecuted,float blinkHost,boolean localPlayer){}
    private static final Map<Player,Selection> SELECTED=new WeakHashMap<>();

    record Request(NativeActionSelector selector,Set<String> families){}
    static Request prepare(JsonObject root){
        return new Request(new NativeActionSelector(root.getAsJsonObject("selector")),
            Set.copyOf(root.getAsJsonObject("host_families").keySet()));
    }
    static void resources(Request prepared){SELECTED.clear();selector=prepared.selector();families=prepared.families();}

    /** GuardianMobility.blink publishes Warlock0/Hunter1 on the existing wire.
     * A remote player's owner-only loadout attachments are not synchronized. */
    public static boolean acceptsHost(float blinkHost,boolean localPlayer,boolean actualLocalWarlock){
        return blinkHost==0&&(!localPlayer||actualLocalWarlock);
    }
    private static boolean warlock(Player player,float blinkHost){
        if(player==null)return false;
        boolean local=player==net.minecraft.client.Minecraft.getInstance().player;
        if(!local)return acceptsHost(blinkHost,false,false);
        var loadout=player.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        boolean actual=player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==GuardianClass.WARLOCK
            &&loadout.guardianClass()==GuardianClass.WARLOCK&&loadout.element()==GuardianElement.VOID;
        return acceptsHost(blinkHost,local,actual);
    }

    /** Read only the actual held item. Previous action/cooldown eligibility and
     * a super's body category must not replace this request's weapon context. */
    private static String family(Player player){
        String original=NativeGuardianWeaponActions.bodyFamily(player);
        if(original!=null&&families.contains(original))return original;
        var stack=player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);
        if(stack.isEmpty()||gun==null)return "unarmed";
        if(com.atlanticpho.destiny2mod.combat.SourceBowProfile.of(stack)!=null)return "bow";
        String type=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).map(index->index.getType()).orElse("").toLowerCase(Locale.ROOT);
        String value=switch(type){
            case "auto_rifle","pulse_rifle","scout_rifle","trace_rifle" -> "rifle";
            case "hand_cannon" -> "pistol";
            case "sniper" -> "sniper_rifle";
            default -> type;
        };
        if(gun.getGunId(stack).toString().equals("destiny2_gunpack:mindbendersambition"))value="shotgun";
        // Unsupported MC item categories share the established MC unarmed
        // category; this mapping is not claimed as a recovered D2 producer.
        return families.contains(value)?value:"unarmed";
    }

    /** Call after the ordinary network-action definition resolves, before the
     * actual GuardianActionMotion is constructed. Packet action42 is retained. */
    public static GuardianActionDefinitions.Definition resolve(Player player,GuardianActionDefinitions.Definition previous,float blinkHost){
        if(previous==null||previous.action()!=42||!warlock(player,blinkHost))return previous;
        String family=family(player);
        var definition=new GuardianActionDefinitions.Definition(42,CLIP,GuardianActionPlayback.Mode.SOURCE_ONCE,true,false);
        // Dimension0's live engine producer remains unresolved. This explicit
        // MC default-category input is distinct from the original selector.
        var choices=selector.choicesByHash(REQUEST,Map.of(0,NativeActionSelector.hash(""),3,NativeActionSelector.hash(family)));
        if(choices.size()!=1||!choices.getFirst().clip().equals(SOURCE)||choices.getFirst().weight()!=1)
            throw new IllegalStateException("Unconverted Warlock Blink body request choice");
        SELECTED.put(player,new Selection(new java.lang.ref.WeakReference<>(player.level()),definition,family,true,blinkHost,player==net.minecraft.client.Minecraft.getInstance().player));return definition;
    }

    public static boolean owns(GuardianActionDefinitions.Definition definition){
        return definition!=null&&definition.action()==42&&CLIP.equals(definition.clip());
    }

    /** Actual receive-time selection joined to the retained action, not a
     * synthetic resolve/sample. Used by the combined client observation. */
    public static Map<String,Object> snapshot(Player player){
        var selected=SELECTED.get(player);var motion=com.atlanticpho.destiny2mod.client.GuardianActionClient.motion(player);
        if(selected==null||selected.level().get()!=player.level()||motion==null||motion.definition()!=selected.definition())return Map.of();
        var clip=motion.clip();
        return Map.ofEntries(Map.entry("source_selection_executed",selected.sourceSelectionExecuted()),
            Map.entry("actual_action",motion.definition().action()),Map.entry("actual_definition_clip",motion.definition().clip()),
            Map.entry("actual_clip_present",clip!=null),Map.entry("actual_clip_is_loaded_cache",clip!=null&&clip==GuardianMotionClips.get(CLIP)),
            Map.entry("actual_clip_local_rig",clip!=null&&clip.localRig()),Map.entry("actual_source_end",clip==null?0:clip.lastKeyTick()),
            Map.entry("actual_gameplay_duration",motion.duration()),Map.entry("actual_gameplay_start",motion.start()),
            Map.entry("actual_held_family_at_receive",selected.family()),Map.entry("source_request",REQUEST),
            Map.entry("source_bank_row",319),Map.entry("source_clip",SOURCE),
            Map.entry("actual_blink_host_hint",selected.blinkHost()),Map.entry("actual_local_player",selected.localPlayer()),
            Map.entry("blink_host_origin","GuardianMobility.blink packet.dx: Warlock0/Hunter1; protocol identity, not native animation input"),
            Map.entry("input0_origin","MC_adapter_default_context"),Map.entry("original_phase_clock_verified",false),
            Map.entry("complete_original_composition",false));
    }

    private NativeWarlockBlinkMotion(){}
}
