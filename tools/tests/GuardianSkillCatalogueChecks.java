package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.HexFormat;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** Cold compilation of the real common catalogue, followed by parity with
 * the former availability/release queries. No world or client is required. */
public final class GuardianSkillCatalogueChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static NativeMeleeAnimations.Release previousRelease(long hash){
        var melee=NativeMeleeGameplay.profile(hash);if(melee!=null)return new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.MELEE,melee.releaseTick());
        var grenade=NativeGrenadeGameplay.profile(hash);if(grenade!=null)return new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.GRENADE,grenade.releaseTick());
        var ability=NativeClassGameplay.profile(hash);if(ability!=null)return new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.CLASS,ability.releaseTick());
        var direct=NativeSuperGameplay.profile(hash);if(direct!=null)return new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.SUPER,direct.releaseTick());
        var roaming=NativeRoamingSupers.profile(hash);if(roaming!=null)return new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.ROAMING,roaming.releaseTick());
        return new NativeMeleeAnimations.Release(NativeMeleeAnimations.Gameplay.NONE,-1);
    }
    private static boolean previousAvailable(GuardianSkillDefinitions.Entry entry){
        if(entry.runtimeAvailable())return true;long hash=entry.inventoryHash();
        return switch(entry.category()){
            case "melee"->NativeMeleeGameplay.profile(hash)!=null||hash==1139822081L||hash==2716335211L;
            case "grenade"->NativeGrenadeGameplay.profile(hash)!=null;
            case "class"->NativeClassGameplay.profile(hash)!=null;
            case "super"->NativeSuperGameplay.profile(hash)!=null||NativeRoamingSupers.profile(hash)!=null;
            case "movement"->GuardianMobility.options(entry.guardianClass(),entry.element()).stream().anyMatch(option->option.inventoryHash()==hash);
            default->false;
        };
    }
    private static JsonObject read(String resource)throws Exception {
        try(var input=GuardianSkillCatalogueChecks.class.getResourceAsStream(resource)){
            if(input==null)throw new AssertionError("Missing actual component resource "+resource);
            return JsonParser.parseReader(new InputStreamReader(input,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
    private static NativeSolarSuperMovement.Parameters parameters(ByteBuffer bytes,int offset){
        return new NativeSolarSuperMovement.Parameters(bytes.getFloat(offset),bytes.getFloat(offset+4),bytes.getFloat(offset+8),
            bytes.getFloat(offset+12),bytes.getFloat(offset+16),bytes.getFloat(offset+20),bytes.getFloat(offset+24),bytes.getFloat(offset+28));
    }
    private static void components()throws Exception {
        var strafe=NativeWarlockGlidePhysics.parameters(4154539169L);
        var burst=NativeWarlockGlidePhysics.parameters(4154539168L);
        var balanced=NativeWarlockGlidePhysics.parameters(4154539171L);
        check(strafe!=null&&strafe==NativeWarlockGlidePhysics.parameters(3686638443L),"Arc and Solar strafe select the same source modifier");
        check(burst!=null&&burst==NativeWarlockGlidePhysics.parameters(3686638442L),"Arc and Solar burst select the same source modifier");
        check(balanced!=null&&balanced==NativeWarlockGlidePhysics.parameters(3686638441L),"Arc and Solar balanced select the same source modifier");
        check(!strafe.equals(burst)&&!balanced.equals(strafe)&&!balanced.equals(burst),"Three distinct parameter blocks");
        check(NativeWarlockGlidePhysics.parameters(95544329L)==null,"Hunter Blink does not acquire Warlock glide physics");
        var chain=NativeMeleeGameplay.profile(1232050831L);
        var ball=NativeMeleeGameplay.profile(1232050830L);
        check(chain.mode()==NativeMeleeGameplay.Mode.CHAIN_LIGHTNING&&chain.mechanics().maxCharges()==2,"Chain Lightning has two independent charges");
        check(ball.mode()==NativeMeleeGameplay.Mode.BALL_LIGHTNING&&ball.mechanics().maxCharges()==1,"Ball Lightning has one charge");
        check(ball.releaseTick()==1&&Math.abs(ball.speed()-NativeSkillMetric.blocks(30d)/20)<1e-6,"Ball Lightning source request crossing and launch speed");
        check(ArcAbilityRules.chainBranches(false)==1&&ArcAbilityRules.chainBranches(true)==2,"Amplified adds a second branch");

        for(var value:read("/data/destiny2mod/native_hunter_super_movement.json").getAsJsonArray("entries")){
            var row=value.getAsJsonObject();long hash=row.get("inventory_hash").getAsLong();
            var actual=NativeHunterSuperMovement.profile(hash);var owner=GuardianSkillDefinitions.components(hash);
            check(owner!=null&&owner.hunterMovement()==actual,"Hunter movement is the catalogue-owned component "+hash);
            check(actual.speedBonus()==row.get("movement_speed_bonus").getAsDouble()
                &&actual.jumpBonus()==row.get("jump_strength_bonus").getAsDouble()
                &&actual.airJumpMultiplier()==row.get("air_jump_multiplier").getAsDouble(),"Hunter movement values changed "+hash);
        }
        for(var value:read("/data/destiny2mod/native_solar_super_movement.json").getAsJsonArray("profiles")){
            var row=value.getAsJsonObject();long hash=row.get("inventory_hash").getAsLong();
            var bytes=ByteBuffer.wrap(HexFormat.of().parseHex(row.get("raw_hex").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
            check(GuardianSkillDefinitions.components(hash).solarMovement()!=null,"Solar command associated by source inventory "+hash);
            check(NativeSolarSuperMovement.action(hash)==row.get("action").getAsInt(),"Solar action owner changed "+hash);
            check(NativeSolarSuperMovement.parameters(hash,true).equals(parameters(bytes,8)),"Solar airborne command bits changed "+hash);
            check(NativeSolarSuperMovement.parameters(hash,false).equals(parameters(bytes,40)),"Solar contact command bits changed "+hash);
        }
        var warlock=read("/data/destiny2mod/warlock_super_movement.json");long hash=warlock.get("inventory_hash").getAsLong();
        var row=warlock.getAsJsonObject("tuning");var actual=GuardianSkillDefinitions.warlockMovement(hash);
        check(actual!=null&&actual==GuardianSkillDefinitions.components(hash).warlockMovement(),"Warlock tuning is the catalogue-owned component");
        check(actual.equals(new NativeWarlockSuperMovement.Tuning(row.get("ground_speed_bonus").getAsDouble(),row.get("jump_strength_bonus").getAsDouble(),
            row.get("initial_glide_scale").getAsDouble(),row.get("glide_control_scale").getAsDouble(),row.get("glide_horizontal_cap_scale").getAsDouble(),
            row.get("positive_glide_vertical_scale").getAsDouble())),"Warlock movement values changed");
        var staff=read("/data/destiny2mod/native_arc_staff_attacks.json");long inventory=staff.get("inventory_hash").getAsLong();
        var graph=GuardianSkillDefinitions.staffAttacks(inventory);var firstActions=new LinkedHashMap<Integer,Integer>();
        check(graph!=null&&graph.inventoryHash()==inventory&&graph.sourceComponent().equals(staff.get("source_component").getAsString()),"Arc Staff graph retains its actual inventory/component owner");
        check(graph.nodes().size()==staff.getAsJsonArray("nodes").size(),"Arc Staff node graph lost declarations");
        for(var value:staff.getAsJsonArray("nodes")){
            var node=value.getAsJsonObject();int id=node.get("node").getAsInt();var route=graph.nodes().get(id);
            check(route!=null&&route.action()==node.get("action").getAsInt()&&route.clip().equals(node.get("clip").getAsString())
                &&route.sourceClip().equals(node.get("source_clip").getAsString())&&route.bank()==node.get("bank").getAsInt()
                &&route.sourceEnd()==node.get("source_end_ticks").getAsFloat()&&route.duration()==node.get("duration_ticks").getAsInt()
                &&route.hostLifetime()==node.get("MC_gameplay_lifetime_ticks").getAsInt()&&route.heavy()==node.get("MC_secondary_damage").getAsBoolean(),"Arc Staff route changed "+id);
            check(route.windows().size()==node.getAsJsonArray("windows").size(),"Arc Staff follow-up count changed "+id);
            for(int i=0;i<route.windows().size();i++){
                var source=node.getAsJsonArray("windows").get(i).getAsJsonObject();var window=route.windows().get(i);
                check(window.equals(new NativeArcStaffAttackSource.Window(source.get("flags").getAsInt(),source.get("contact_mode").getAsInt(),
                    source.get("accept_start_seconds").getAsFloat(),source.get("transition_seconds").getAsFloat(),source.get("accept_end_seconds").getAsFloat(),source.get("next_node").getAsInt())),"Arc Staff source follow-up window changed "+id);
            }
            firstActions.putIfAbsent(route.action(),id);
        }
        firstActions.forEach((action,node)->check(NativeArcStaffAttackSource.byAction(action)==graph.nodes().get(node),"Shared staff host action lost its former source-order first route "+action));
        var sequence=read("/data/destiny2mod/guardian_native_sequence_actions.json");var sequences=GuardianSkillDefinitions.sequences();
        check(sequences.actions().size()==sequence.getAsJsonArray("actions").size()&&sequences.bindings().size()==sequence.getAsJsonArray("bindings").size(),"Sequence catalogue coverage changed");
        for(var value:sequence.getAsJsonArray("actions")){
            var action=value.getAsJsonObject();var bound=NativeSequenceAnimations.action(action.get("action").getAsInt());
            check(bound.equals(new NativeSequenceAnimations.Action(action.get("action").getAsInt(),action.get("clip").getAsString(),action.get("duration_ticks").getAsInt(),action.get("target_scope").getAsString().equals("upper_body"))),"Sequence clip/duration/scope changed");
        }
        for(int i=0;i<sequences.bindings().size();i++){
            var source=sequence.getAsJsonArray("bindings").get(i).getAsJsonObject();var binding=sequences.bindings().get(i);
            check(binding.index()==i&&binding.inventoryHash()==source.get("inventory_hash").getAsLong()&&binding.category().equals(source.get("category").getAsString())
                &&binding.action()==source.get("action").getAsInt(),"Sequence owner/index order changed "+i);
        }
        var exits=new LinkedHashMap<String,WarlockGlideExitRules.Timing>();
        glideExits(exits,read("/assets/destiny2mod/guardian_airborne_profiles.json"));
        var daybreak=new LinkedHashMap<String,WarlockGlideExitRules.Timing>();
        glideExits(daybreak,read("/assets/destiny2mod/warlock/daybreak_air_profiles.json"));
        check(GuardianSkillDefinitions.glideExits().daybreak().equals(daybreak.get("daybreak")),"Daybreak exit duration changed");
        check(GuardianSkillDefinitions.glideExits().timings().equals(exits),"Glide-exit context/alias/duration changed");
        var families=new LinkedHashMap<String,String>();
        read("/assets/destiny2mod/guardian_weapon_actions.json").getAsJsonObject("profiles").entrySet().forEach(entry->families.put(entry.getKey(),entry.getValue().getAsJsonObject().get("body_family").getAsString()));
        check(GuardianSkillDefinitions.glideExits().weaponFamilies().equals(families),"Glide-exit weapon-family associations changed");
    }
    private static void glideExits(Map<String,WarlockGlideExitRules.Timing> expected,JsonObject root){
        for(var value:root.getAsJsonArray("profiles")){
            var row=value.getAsJsonObject();var action=row.getAsJsonObject("actions").getAsJsonObject("glide_deactivate");if(action==null)continue;
            var timing=new WarlockGlideExitRules.Timing(row.get("context").getAsString(),action.get("clip").getAsString(),action.get("source_end_ticks").getAsFloat(),(int)Math.ceil(action.get("source_end_ticks").getAsFloat()));
            expected.put(timing.context(),timing);if(row.has("aliases"))for(var alias:row.getAsJsonArray("aliases"))expected.put(alias.getAsString(),timing);
        }
    }
    public static void main(String[] args)throws Exception {
        // Deliberately compile before touching any individual profile API: an
        // accidental metadata/profile static cycle fails this cold entry.
        var snapshot=GuardianSkillDefinitions.resourceSnapshot();var entries=GuardianSkillDefinitions.entries();
        check(snapshot.get("metadata_entries")==entries.size()&&snapshot.get("compiled_entries")==entries.size(),"Published catalogue lost actual entries");
        check(snapshot.get("gameplay_bindings")>0,"Actual gameplay profiles were not linked");
        for(var entry:entries){
            var owner=GuardianLoadout.empty(entry.guardianClass(),entry.element());
            check(GuardianSkillDefinitions.runtimeAvailable(owner,entry.category(),entry.inventoryHash())==previousAvailable(entry),"Declared runtime availability changed: "+entry.inventoryHash());
            var request=new NativeMeleeAnimations.Entry(entry.inventoryHash(),entry.guardianClass(),entry.element(),entry.name(),"",0,1);
            var bound=GuardianSkillDefinitions.release(request);
            check(bound.equals(previousRelease(entry.inventoryHash())),"Release ownership/timing changed: "+entry.inventoryHash());
            check(GuardianSkillDefinitions.release(request)==bound,"Runtime release rebuilt its bound data");
        }
        for(var kind:GuardianClass.values())for(var element:GuardianElement.values()){
            List<GuardianMobility.Option> expected=entries.stream().filter(entry->entry.guardianClass()==kind&&entry.element()==element&&entry.category().equals("movement"))
                .map(entry->new GuardianMobility.Option(entry.inventoryHash(),entry.nameZh(),GuardianMobility.Mode.valueOf(entry.name().toUpperCase(Locale.ROOT).replace(' ','_'))))
                .sorted(Comparator.comparingInt(option->option.mode().ordinal())).toList();
            var actual=GuardianMobility.options(kind,element);check(actual.equals(expected),"Movement choices/order changed: "+kind+"/"+element);
            check(actual==GuardianMobility.options(kind,element),"Movement queries rebuilt their catalogue list");
        }
        components();
        check(snapshot.equals(GuardianSkillDefinitions.resourceSnapshot()),"Runtime queries changed published catalogue state");
        System.out.println("PASS GuardianSkillCatalogueChecks: "+checks+" real-catalogue binding/availability/release/movement checks; "+snapshot+" performance_measured=false client=false");
    }
}
