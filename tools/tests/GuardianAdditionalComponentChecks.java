package com.atlanticpho.destiny2mod.ability;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Map;
import net.minecraft.world.phys.Vec3;
import static com.atlanticpho.destiny2mod.network.GuardianActionPacket.*;

/** Cold catalogue compilation and parity with the bundled source documents.
 * No world, renderer, GPU upload, or client acceptance is implied. */
public final class GuardianAdditionalComponentChecks {
    private static int checks;
    private static void check(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
    private static void near(double actual,double expected,String message){check(Math.abs(actual-expected)<1e-7,message+": "+actual+" != "+expected);}
    private static int hex(String value){return (int)Long.parseUnsignedLong(value,16);}
    private static void maulWaveClock(double born){
        double clock=born,travelled=0,speed=NativeBurningMaulWaveSource.speedSource()/20d;
        for(long tick=(long)Math.ceil(born);tick<born+30;tick++){
            double start=clock;
            for(int step=1;clock<tick;step++){
                double end=NativeBurningMaulWaveActions.substepEnd(start,step,tick);
                check(step<=3&&end>clock,"Ground wave created an extra partial step at "+tick);
                travelled+=speed*(end-clock);clock=end;
            }
            near(travelled,(tick-born)*speed,"Ground wave lost time at "+tick);
        }
        check(travelled>=NativeBurningMaulWaveSource.maxDistanceSource(),"Ground wave missed its sixth authored distance event");
    }
    private static JsonObject read(String name)throws Exception {
        String path="/data/destiny2mod/"+name+".json";
        try(var input=GuardianAdditionalComponentChecks.class.getResourceAsStream(path)){
            if(input==null)throw new AssertionError("Missing actual component "+path);
            return JsonParser.parseReader(new InputStreamReader(input,StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
    private static void basic(GuardianAdditionalComponents.Data data)throws Exception {
        for(var value:read("guardian_native_super_gameplay").getAsJsonArray("entries")){
            var row=value.getAsJsonObject();long owner=row.get("inventory_hash").getAsLong();
            if(!row.has("mc_reactivation"))continue;
            var raw=row.getAsJsonObject("mc_reactivation");var actual=data.storms().get(owner);
            check(actual!=null&&actual==NativeStormsEdge.config(),"Storm adapter has its declared owner");
            check(actual.maximumThrows()==raw.get("maximum_throws").getAsInt()&&actual.windowTicks()==raw.get("window_ticks").getAsInt()
                &&actual.arrivalLockTicks()==raw.get("arrival_lock_ticks").getAsInt(),"Storm adapter values");
        }
        var blade=read("native_blade_root_motion");var policy=blade.getAsJsonObject("MC_adapter");var source=data.bladeRootMotion();
        check(source.action==policy.get("action").getAsInt()&&source.source.equals(blade.get("source").getAsString()),"Blade action/source link");
        check(GuardianSkillDefinitions.sequences().bindings().stream().anyMatch(binding->binding.action()==source.action&&binding.inventoryHash()==source.inventoryHash),"Blade actual sequence owner");
        var track=blade.getAsJsonObject("translation");var words=track.getAsJsonArray("words");
        float range=track.getAsJsonArray("ranges").get(2).getAsFloat(),offset=track.getAsJsonArray("offsets").get(2).getAsFloat();
        for(float frame:new float[]{0,.5f,7.25f,29.5f,59}){
            int a=(int)frame,b=Math.min(a+1,words.size()-1);float factor=range*(1f/65535f);
            float first=words.get(a).getAsJsonArray().get(2).getAsInt()*factor+offset,second=words.get(b).getAsJsonArray().get(2).getAsInt()*factor+offset;
            near(NativeBladeRootMotion.sourceZAtFrame(frame),first+(second-first)*(frame-a),"Blade original quantize-before-lerp");
        }
        var first=data.daybreakSwings().get(NativeDaybreakActions.FIRE);
        var second=data.daybreakSwings().get(first.successor());
        check(second.action()==NativeDaybreakActions.FIRE_FOLLOWUP&&second.successor()==first.action(),"Daybreak original reciprocal rows");
        check(first.duration()==23&&second.duration()==21,"Daybreak selected clip durations");
        for(var swing:data.daybreakSwings().values()){
            int ready=swing==first?16:17;
            check(!swing.canBuffer(9)&&swing.canBuffer(10)&&swing.canBuffer(ready-1),"Daybreak early input window");
            check(!swing.canChain(ready-1)&&swing.canChain(ready)&&swing.canChain(21)&&!swing.canChain(22),"Daybreak exact inclusive commit window");
            check(!swing.finished(21)&&swing.finished(Math.max(22,swing.duration())),"Daybreak last-tick successor ownership");
            check(swing.releaseTick()==7&&swing.releaseTick()<swing.bufferStart(),"Daybreak original primary request at 334 ms precedes queue admission");
        }
        var well=read("warlock_well_landing");var tuning=data.wellLanding().get(well.get("inventory_hash").getAsLong());
        check(tuning.maximumTicks()==well.get("maximum_descent_ticks").getAsInt(),"Well maximum descent");
        near(tuning.downSpeed(),well.get("descent_blocks_per_tick").getAsDouble(),"Well descent speed");
        near(tuning.horizontalRetention(),well.get("horizontal_retention").getAsDouble(),"Well horizontal retention");
        var icarus=read("icarus_dash_mc_adapter");var movement=icarus.getAsJsonObject("MC_adapter");var profile=NativeIcarusDashProfile.profile();
        check(data.icarus().get(icarus.get("inventory_hash").getAsLong())==profile,"Icarus declared owner");
        check(profile.durationTicks()==movement.get("duration_ticks").getAsInt()&&profile.cooldownTicks()==movement.get("cooldown_ticks").getAsInt(),"Icarus clocks");
        near(profile.horizontalBlocksPerSecond(),movement.get("horizontal_blocks_per_second").getAsDouble(),"Icarus speed");
    }
    private static Vec3 vertex(JsonArray raw){return new Vec3(NativeSkillMetric.blocks(raw.get(1).getAsDouble()),NativeSkillMetric.blocks(raw.get(2).getAsDouble()),NativeSkillMetric.blocks(raw.get(0).getAsDouble()));}
    private static void barricades(GuardianAdditionalComponents.Data data)throws Exception {
        var items=read("guardian_native_barricade_sources").getAsJsonArray("items");check(data.barricades().items().size()==items.size(),"All actual barricade items");
        for(var value:items){var row=value.getAsJsonObject();long hash=row.get("inventory_hash").getAsLong();var source=NativeTitanBarricadeSources.of(hash);
            check(source==data.barricades().items().get(hash)&&source.rally()==row.get("rally").getAsBoolean()&&source.element().getSerializedName().equals(row.get("element").getAsString()),"Barricade actual owner/selection "+hash);
            check(source.worldWrapper()==hex(row.get("world_wrapper").getAsString())&&source.sequence()==hex(row.get("sequence").getAsString())&&source.model().equals(row.get("model").getAsString()),"Barricade original component references "+hash);
        }
        for(var value:read("native_barricade_stable_geometry").getAsJsonArray("surfaces")){
            var row=value.getAsJsonObject();long hash=row.get("inventory_hash").getAsLong();var raw=row.getAsJsonArray("vertices_source");
            int surviving=0;for(var element:row.getAsJsonArray("triangles")){
                var indices=element.getAsJsonArray();var a=vertex(raw.get(indices.get(0).getAsInt()).getAsJsonArray());
                var b=vertex(raw.get(indices.get(1).getAsInt()).getAsJsonArray());var c=vertex(raw.get(indices.get(2).getAsInt()).getAsJsonArray());
                if(b.subtract(a).cross(c.subtract(a)).lengthSqr()>=1e-20)surviving++;
            }
            check(data.barricadeGeometry().get(hash).triangles().size()==surviving&&NativeBarricadeGeometry.localTriangles(hash).size()==surviving,"Barricade keeps all nondegenerate original triangles "+hash);
        }
    }
    private static Object field(Object owner,String name)throws ReflectiveOperationException{
        var field=owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }
    private static void maulTimeline(Object actual,JsonObject row)throws Exception {
        // Runtime retains the compiled work graph and clocks, not the source document.
        var expected=com.atlanticpho.destiny2mod.client.render.NativeThermiteSourceTimeline.maulPlan(row);
        for(var f:expected.getClass().getDeclaredFields()){
            if(java.lang.reflect.Modifier.isStatic(f.getModifiers()))continue;
            f.setAccessible(true);
            check(java.util.Objects.deepEquals(f.get(actual),f.get(expected)),"Maul timeline "+f.getName());
        }
        var works=(java.util.List<?>)field(actual,"works");
        for(var value:row.getAsJsonArray("works")){
            var work=value.getAsJsonObject();
            var compiled=works.get(work.get("index").getAsInt());
            check((int)field(field(compiled,"work"),"kind")==work.get("kind").getAsInt(),"Maul work kind");
            check((int)field(compiled,"parent")==work.get("parent_packed").getAsInt(),"Maul source parent");
            var raw=ByteBuffer.wrap(HexFormat.of().parseHex(work.getAsJsonObject("runtime").get("raw").getAsString()));
            check(raw.equals(field(compiled,"initial")),"Maul work clock bytes");
        }
    }
    private static void maul(GuardianAdditionalComponents.Data data)throws Exception {
        var attacks=read("native_burning_maul_attacks");var component=data.maul().get(attacks.get("inventory_hash").getAsLong());
        check(component.sourceComponent().equals(attacks.get("source_component").getAsString()),"Maul actual source component");
        int index=0;for(var value:attacks.getAsJsonArray("routes")){
            var row=value.getAsJsonObject();var selected=NativeBurningMaulAttackSource.select(row.get("upward_contact").getAsBoolean(),row.get("secondary").getAsBoolean());
            check(selected==component.attacks().get(index++),"Maul source-order selection");
            check(selected.action()==row.get("action").getAsInt()&&selected.request()==Long.parseUnsignedLong(row.get("request").getAsString(),16)
                &&selected.clip().equals(row.get("clip").getAsString())&&selected.duration()==row.get("duration_ticks").getAsInt(),"Maul original attack result");
        }
        for(var value:read("native_burning_maul_hits").getAsJsonArray("entries")){
            var row=value.getAsJsonObject();var hit=NativeBurningMaulHitSource.hit(row.get("action").getAsInt());
            check(component.hits().contains(hit)&&hit.sourceQueryOffset()==row.get("source_38E9_offset").getAsInt(),"Maul actual hit query");
            near(hit.delay(),row.get("trigger_delay_seconds").getAsFloat(),"Maul hit delay");near(hit.length(),row.get("query_length").getAsFloat(),"Maul hit query length");
        }
        var regions=read("native_burning_maul_regions");check(component.regions().regions().size()==regions.getAsJsonArray("regions").size(),"All Maul source regions");
        for(var value:regions.getAsJsonArray("sequences")){
            var row=value.getAsJsonObject();maulTimeline(NativeBurningMaulRegionSource.timeline(hex(row.get("sequence").getAsString())),row);
        }
        var heavy=read("native_burning_maul_heavy");maulTimeline(field(NativeBurningMaulHeavyRegionSource.timeline(),"compiled"),heavy.getAsJsonObject("C2F32F_sequence"));
        var wave=heavy.getAsJsonObject("advancing_motion");near(NativeBurningMaulWaveSource.speedSource(),wave.get("speed_source_units_per_second").getAsFloat(),"Maul wave speed");
        near(NativeBurningMaulWaveSource.maxDistanceSource(),wave.get("distance_limit").getAsFloat(),"Maul wave distance");
        maulWaveClock(506584.6666666667); // Actual birth tick of the wave which stopped at 16.5.
        maulWaveClock(16777216.25);
        var events=wave.getAsJsonArray("distance_events");check(component.wave().events().size()==events.size(),"All Maul distance events");
        for(int i=0;i<events.size();i++){var row=events.get(i).getAsJsonObject();var event=NativeBurningMaulWaveSource.events().get(i);
            near(event.distanceSource(),row.get("distance").getAsFloat(),"Maul distance event "+i);near(event.forwardOffsetSource(),row.get("forward_axis_placement_offset").getAsFloat(),"Maul event placement "+i);
            check(event.actor().equals(row.getAsJsonObject("actor").get("target").getAsString()),"Maul original event actor "+i);
        }
    }
    private static void hammer(GuardianAdditionalComponents.Data data)throws Exception {
        var raw=read("native_hammer_of_sol_source_motion");var source=data.hammerMotion().get(raw.get("inventory_hash").getAsLong());var definition=raw.getAsJsonObject("source_definition");
        var request=ByteBuffer.wrap(HexFormat.of().parseHex(raw.getAsJsonObject("creation_request").get("raw_hex").getAsString())).order(ByteOrder.LITTLE_ENDIAN);
        double speed=Float.intBitsToFloat(hex(definition.get("initial_speed_bits").getAsString()));
        double gravityScale=Float.intBitsToFloat(hex(definition.get("gravity_scale_bits").getAsString()));
        near(source.speed(),speed,"Hammer original speed");near(source.gravityScale(),gravityScale,"Hammer original gravity scale");
        near(NativeHammerOfSolSourceMotion.initialSpeedBlocksPerTick(),NativeSkillMetric.blocks(speed*request.getFloat(0x28)*request.getFloat(0x2C))/20,"Hammer original selected request speed");
        double host=read("native_skill_source_space_compatibility").getAsJsonObject("host_particle_gravity").get("source_units_per_second_squared").getAsFloat();
        near(NativeHammerOfSolSourceMotion.hostGravityBlocksPerTickSquared(),NativeSkillMetric.blocks(host*gravityScale*request.getFloat(0x30))/400,"Hammer shared host acceleration");
    }
    private static void dodge(boolean marksman,Map<Integer,String> bindings)throws Exception {
        for(var binding:bindings.entrySet()){
            var root=read("abilities/native_245048_"+(marksman?"marksman_":"gambler_")+binding.getValue()+"_motion");var samples=root.getAsJsonArray("samples");
            for(int i=1;i<samples.size();i++){
                var a=samples.get(i-1).getAsJsonObject();var b=samples.get(i).getAsJsonObject();
                double tick=(a.get("mc_tick").getAsDouble()+b.get("mc_tick").getAsDouble())/2;
                double expected=(a.get("displacement_blocks").getAsDouble()+b.get("displacement_blocks").getAsDouble())/2;
                double actual=marksman?MarksmanDodgeSample.distance(binding.getKey(),tick):GamblerDodgeMotion.distance(binding.getKey(),tick);
                near(actual,expected,"Original directional dodge interpolation "+binding.getKey()+":"+i);
            }
        }
    }
    public static void main(String[] args)throws Exception {
        // This must be the first catalogue/runtime call: source entry compiles all components without reentry.
        var snapshot=GuardianAdditionalComponents.sourceSnapshot();var data=GuardianSkillDefinitions.additionalComponents();
        basic(data);barricades(data);maul(data);hammer(data);
        dodge(false,Map.of(NATIVE_GAMBLER_DODGE,"a8d5",NATIVE_GAMBLER_BACK,"a8ca",NATIVE_GAMBLER_LEFT,"adc4",NATIVE_GAMBLER_RIGHT,"adc7"));
        dodge(true,Map.of(NATIVE_MARKSMAN_DODGE,"a9f9",NATIVE_MARKSMAN_BACK,"ad90",NATIVE_MARKSMAN_LEFT,"ad92",NATIVE_MARKSMAN_RIGHT,"adc6"));
        check(data==GuardianSkillDefinitions.additionalComponents()&&snapshot.equals(GuardianAdditionalComponents.sourceSnapshot()),"Runtime consumes the same compiled definitions");
        System.out.println("GuardianAdditionalComponentChecks PASS checks="+checks+" sources="+snapshot+" client=false performance_measured=false");
    }
}
