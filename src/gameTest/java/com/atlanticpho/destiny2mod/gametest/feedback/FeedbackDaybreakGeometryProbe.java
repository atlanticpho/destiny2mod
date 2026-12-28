package com.atlanticpho.destiny2mod.gametest.feedback;

import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.google.gson.*;
import java.lang.reflect.*;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Test-only copies from completed packing and actual draws; never evaluates a source. */
public final class FeedbackDaybreakGeometryProbe {
    private static final String RENDER="com.atlanticpho.destiny2mod.client.render.";
    private static final String OBSERVER="com.atlanticpho.destiny2mod.gametest.feedback.NativeSolarSixFxClientObserver";
    private static final Set<String> MATERIALS=Set.of("80C35CA8","80C35CAF","80C35CDF","80C35CB8","80C35CBF","80C35CD6","80C35CC6","80C35CFD","80C35D04");
    private static final int MAX_BYTES=48*1024,ROW_BUDGET=40*1024,MAX_RECORDS=3;
    private static final Gson JSON=new Gson();
    private static final HexFormat HEX=HexFormat.of().withUpperCase();
    private record Contact(int owner,long cast,int projectile,long tick,long frame){}
    private record Copy(Object effect,JsonObject row){}
    private record DrawSample(int owner,long cast,int projectile,long frame,String material,JsonObject row){}
    private static final Map<Object,Copy> PACKED=new IdentityHashMap<>();
    private static final ArrayDeque<DrawSample> RECENT=new ArrayDeque<>();
    private static final List<Contact> CONTACTS=new ArrayList<>();
    private static final List<JsonObject> KEPT=new ArrayList<>();
    private static final Set<JsonObject> COMMITTED=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Map<String,Integer> MATERIAL_COUNTS=new LinkedHashMap<>(),FRAME_COUNTS=new HashMap<>();
    private static final Map<String,Field> FIELDS=new HashMap<>();
    private static final Map<String,Method> METHODS=new HashMap<>();
    private static long packedFrame=-1,drawFrame=-1,assemblies,actualDraws,notJoined,ringOmitted,budgetOmitted,materialOmitted;
    private static int keptBytes;private static String error,writeError;

    public static void reset(){PACKED.clear();RECENT.clear();CONTACTS.clear();KEPT.clear();COMMITTED.clear();MATERIAL_COUNTS.clear();FRAME_COUNTS.clear();packedFrame=-1;drawFrame=-1;assemblies=actualDraws=notJoined=ringOmitted=budgetOmitted=materialOmitted=0;keptBytes=0;error=writeError=null;}
    public static void contact(int owner,long cast,int projectile,long serverTick){
        try{if(!active())return;long frame=GuardianPoseSockets.frame();
            if(CONTACTS.stream().anyMatch(c->c.owner==owner&&c.cast==cast&&c.projectile==projectile&&c.tick==serverTick))return;
            if(CONTACTS.size()>=24){ringOmitted++;return;}
            Contact c=new Contact(owner,cast,projectile,serverTick,frame);CONTACTS.add(c);
            for(DrawSample d:RECENT)if(matches(c,d))commit(d);
        }catch(ReflectiveOperationException|RuntimeException e){failure(e);}
    }
    public static void finish(Path directory,String candidateSha){
        try{var doc=new JsonObject();doc.addProperty("candidate_sha256",candidateSha);doc.addProperty("visual_acceptance",false);
            doc.addProperty("scope","Actual Daybreak CONTACT receive frame +/-2; CPU copies and final vertex inputs only. Samples do not prove all geometry normal.");
            doc.addProperty("max_bytes",MAX_BYTES);doc.addProperty("record_sample_limit",MAX_RECORDS);doc.addProperty("per_material_draw_limit",1);
            doc.addProperty("source_advanced_by_probe",false);doc.addProperty("gpu_readback",false);doc.addProperty("draw_values_modified",false);
            doc.addProperty("float_encoding","Concatenated 8-hex-digit Float.floatToRawIntBits words; finite_mask has one bit-character per float. No numeric float serialization.");
            doc.addProperty("completed_assemblies_seen",assemblies);doc.addProperty("actual_candidate_draws_seen",actualDraws);doc.addProperty("unjoined_draws",notJoined);
            doc.addProperty("ring_omitted",ringOmitted);doc.addProperty("byte_budget_omitted",budgetOmitted);doc.addProperty("material_limit_omitted",materialOmitted);
            var contacts=new JsonArray();for(Contact c:CONTACTS){var row=new JsonObject();row.addProperty("owner",c.owner);row.addProperty("cast",c.cast);row.addProperty("projectile",c.projectile);row.addProperty("server_tick",c.tick);row.addProperty("receive_frame",c.frame);contacts.add(row);}doc.add("actual_contacts",contacts);
            var rows=new JsonArray();KEPT.forEach(rows::add);doc.add("actual_draw_samples",rows);if(error!=null)doc.addProperty("probe_error",error);if(writeError!=null)doc.addProperty("previous_write_error",writeError);
            byte[] bytes=JSON.toJson(doc).getBytes(StandardCharsets.UTF_8);while(bytes.length>MAX_BYTES&&!rows.isEmpty()){rows.remove(rows.size()-1);budgetOmitted++;doc.addProperty("byte_budget_omitted",budgetOmitted);bytes=JSON.toJson(doc).getBytes(StandardCharsets.UTF_8);}
            Files.createDirectories(directory);Files.write(directory.resolve("daybreak_geometry_contact.json"),bytes);
        }catch(Exception e){writeError=brief(e);}
    }
    private static boolean active()throws ReflectiveOperationException{
        Class<?> observer=Class.forName(OBSERVER);if(!Boolean.TRUE.equals(field(observer,"enabled")))return false;
        Object run=field(observer,"active");return run!=null&&num(field(run,"inventory"))==2274196886L&&!Boolean.TRUE.equals(field(run,"finished"));
    }
    public static void assembled(Object actual,String material,Object packed){
        try{if(!MATERIALS.contains(material)||!active())return;long frame=GuardianPoseSockets.frame();if(packedFrame!=frame){PACKED.clear();packedFrame=frame;}
            assemblies++;if(MATERIAL_COUNTS.containsKey(material)||keptBytes>=ROW_BUDGET)return;Object collected=get(actual,"collected"),cpu=get(collected,"cpuSource");byte[] source=(byte[])get(cpu,"originalSource");int mode=source[0x154]&255,rows=source[0x14C]&255;
            if(!Set.of(1,2,4).contains(mode))return;
            List<?> groups=(List<?>)get(actual,"groups");ByteBuffer stream=((ByteBuffer)get(packed,"stream")).duplicate().order(ByteOrder.LITTLE_ENDIAN);
            Map<Integer,JsonObject> copies=new HashMap<>();int groupOffset=0;
            for(int gi=0;gi<groups.size();gi++){Object group=groups.get(gi);List<?> records=(List<?>)field(group,"records");int count=records.size();
                if(count>0){var row=new JsonObject();row.addProperty("particle",String.valueOf(get(get(collected,"source"),"tag")));row.addProperty("mode",mode);row.addProperty("group",gi);row.addProperty("record_count",count);row.addProperty("cpu_rows",rows);row.addProperty("sampled_records_truncated",count>MAX_RECORDS);
                    var samples=new JsonArray();for(int index:indices(count)){var sample=new JsonObject();sample.addProperty("index",index);
                        int[] packedValues=new int[rows*4];for(int v=0;v<packedValues.length;v++)packedValues[v]=stream.getInt(groupOffset+(index*rows*4+v)*4);sample.add("packed_cpu_stream",rawBits(packedValues));
                        Object state=field(records.get(index),"state");Object bank=field(state,"bank1");
                        float[][] banks=(float[][])field(bank,"values");byte[] written=(byte[])field(bank,"masks");var bankRows=new JsonArray();
                        for(int ri=0;ri<rows;ri++){var br=new JsonObject();br.addProperty("row",ri);br.addProperty("written_mask",ri<written.length?Byte.toUnsignedInt(written[ri]):0);if(ri<banks.length&&banks[ri]!=null)br.add("raw",bits(banks[ri]));else br.addProperty("present",false);bankRows.add(br);}sample.add("actual_bank1",bankRows);samples.add(sample);
                    }row.add("record_samples",samples);row.add("source_history_bytes",byteBits((ByteBuffer)field(group,"sourceHistory")));row.add("current_pose",pose(field(group,"current")));row.add("previous_mc_pose",pose(field(group,"previousMcPose")));
                    Object motion=field(group,"mcMotion");if(motion instanceof float[] f)row.add("mc_motion",bits(f));copies.put(gi,row);
                }groupOffset=Math.addExact(groupOffset,Math.multiplyExact(Math.multiplyExact(count,rows),16));
            }
            for(Object part:(List<?>)get(packed,"draws")){int gi=(int)num(get(part,"groupIndex"));JsonObject row=copies.get(gi);if(row!=null&&PACKED.size()<128)PACKED.put(get(part,"geometry"),new Copy(get(collected,"effect"),row));else if(row!=null)ringOmitted++;}
        }catch(ReflectiveOperationException|RuntimeException e){failure(e);}
    }
    public static void submitted(Object draw){
        try{if(!active())return;String material=String.valueOf(get(draw,"material"));if(!MATERIALS.contains(material))return;actualDraws++;if(MATERIAL_COUNTS.containsKey(material)||keptBytes>=ROW_BUDGET)return;
            long frame=GuardianPoseSockets.frame();if(drawFrame!=frame){FRAME_COUNTS.clear();drawFrame=frame;while(!RECENT.isEmpty()&&RECENT.peek().frame<frame-2)RECENT.remove();}
            if(frame!=packedFrame){notJoined++;return;}Object geometry=get(draw,"geometry"),observer=Class.forName(OBSERVER);
            if(num(field(observer,"geometryFrame"))!=frame){notJoined++;return;}Object origin=((Map<?,?>)field(observer,"GEOMETRY")).get(geometry);Copy copy=PACKED.get(geometry);
            if(origin==null||copy==null){notJoined++;return;}Object id=get(origin,"cast");int owner=(int)num(get(id,"owner"));long cast=num(get(id,"cast"));
            Object phase=phase(owner,cast,copy.effect);if(phase==null){notJoined++;return;}int projectile=(int)num(field(phase,"projectile"));
            String frameKey=owner+":"+cast+":"+projectile+":"+material;if(FRAME_COUNTS.merge(frameKey,1,Integer::sum)>2){ringOmitted++;return;}
            var row=copy.row.deepCopy();row.addProperty("frame",frame);row.addProperty("owner",owner);row.addProperty("cast",cast);row.addProperty("projectile",projectile);row.addProperty("material",material);row.addProperty("source_work",String.valueOf(get(origin,"work")));row.addProperty("source_pass",num(get(origin,"sourcePass")));
            row.addProperty("source_sequence",String.format("%08X",num(field(phase,"sequence"))));row.addProperty("phase_birth_seconds_bits",Long.toHexString(Double.doubleToRawLongBits(((Number)field(phase,"born")).doubleValue())));
            row.add("phase_owner_pose",pose(field(phase,"ownerPose")));row.addProperty("draw_vertex_count",num(get(geometry,"count")));row.addProperty("draw_instances",num(get(geometry,"instances")));row.addProperty("draw_first",num(get(geometry,"first")));
            Object vertex=get(draw,"vertex");Map<?,?> buffers=(Map<?,?>)get(vertex,"buffers"),scalars=(Map<?,?>)get(vertex,"scalars");var cb=new JsonObject();for(String key:List.of("C_cb1","C_cb12")){Object value=buffers.get(key);if(value instanceof float[] f)cb.add(key,bits(f));else cb.addProperty(key+"_present",false);}row.add("final_vertex_constant_buffers",cb);
            var generic=new JsonObject();for(String key:List.of("26:1:vec4","26:3:vec4","26:4:vec4")){Object value=scalars.get(key);if(value instanceof float[] f)generic.add(key,bits(f));else generic.addProperty(key+"_present",false);}row.add("actual_generic26",generic);
            var sample=new DrawSample(owner,cast,projectile,frame,material,row);if(RECENT.size()<192)RECENT.add(sample);else ringOmitted++;
            if(CONTACTS.stream().anyMatch(c->matches(c,sample)))commit(sample);
        }catch(ReflectiveOperationException|RuntimeException e){failure(e);}
    }
    private static Object phase(int owner,long cast,Object effect)throws ReflectiveOperationException{
        for(var entry:((Map<?,?>)field(Class.forName(RENDER+"NativeDaybreakFxPresentation"),"CASTS")).entrySet()){
            Object id=entry.getKey();if(num(get(id,"owner"))!=owner||num(get(id,"cast"))!=cast)continue;
            Object batch=field(entry.getValue(),"batch");for(Object item:((Map<?,?>)field(batch,"entries")).values())if(field(item,"effect")==effect)return field(field(item,"owner"),"phase");
        }return null;
    }
    private static boolean matches(Contact c,DrawSample d){return c.owner==d.owner&&c.cast==d.cast&&c.projectile==d.projectile&&Math.abs(c.frame-d.frame)<=2;}
    private static void commit(DrawSample d){if(COMMITTED.contains(d.row))return;int count=MATERIAL_COUNTS.getOrDefault(d.material,0);if(count>=1){materialOmitted++;return;}int size=JSON.toJson(d.row).getBytes(StandardCharsets.UTF_8).length;if(keptBytes+size>ROW_BUDGET){budgetOmitted++;return;}COMMITTED.add(d.row);MATERIAL_COUNTS.put(d.material,count+1);KEPT.add(d.row);keptBytes+=size;}
    private static int[] indices(int count){int n=Math.min(count,MAX_RECORDS);int[] result=new int[n];for(int i=0;i<n;i++)result[i]=n==1?0:(int)((long)i*(count-1)/(n-1));return result;}
    private static JsonObject bits(float[] values){var result=new JsonObject();StringBuilder raw=new StringBuilder(values.length*8),finite=new StringBuilder(values.length);for(float f:values){raw.append(HEX.toHexDigits(Float.floatToRawIntBits(f)));finite.append(Float.isFinite(f)?'1':'0');}result.addProperty("count",values.length);result.addProperty("raw_u32_hex",raw.toString());result.addProperty("finite_mask",finite.toString());return result;}
    private static JsonObject rawBits(int[] values){var result=new JsonObject();StringBuilder raw=new StringBuilder(values.length*8),finite=new StringBuilder(values.length);for(int value:values){raw.append(HEX.toHexDigits(value));finite.append((value&0x7F800000)==0x7F800000?'0':'1');}result.addProperty("count",values.length);result.addProperty("raw_u32_hex",raw.toString());result.addProperty("finite_mask",finite.toString());return result;}
    private static JsonObject byteBits(ByteBuffer value){ByteBuffer b=value.duplicate();b.clear();byte[] bytes=new byte[b.remaining()];b.get(bytes);var result=new JsonObject();result.addProperty("byte_count",bytes.length);result.addProperty("raw_hex",HexFormat.of().formatHex(bytes));return result;}
    private static JsonElement pose(Object value)throws ReflectiveOperationException{if(value==null)return JsonNull.INSTANCE;var result=new JsonObject();result.add("rotation",bits((float[])get(value,"rotation")));result.add("position_scale",bits((float[])get(value,"positionScale")));return result;}
    private static Object get(Object target,String name)throws ReflectiveOperationException{if(target==null)throw new IllegalStateException("Missing actual getter "+name);Class<?> type=target.getClass();String key=type.getName()+"#"+name;Method m=METHODS.get(key);if(m==null){m=type.getDeclaredMethod(name);m.setAccessible(true);METHODS.put(key,m);}return m.invoke(target);}
    private static Object field(Object target,String name)throws ReflectiveOperationException{if(target==null)throw new IllegalStateException("Missing actual field "+name);Class<?> type=target instanceof Class<?> c?c:target.getClass();String key=type.getName()+"#"+name;Field f=FIELDS.get(key);if(f==null){f=type.getDeclaredField(name);f.setAccessible(true);FIELDS.put(key,f);}return f.get(target instanceof Class<?>?null:target);}
    private static long num(Object value){if(value instanceof Number n)return n.longValue();throw new IllegalStateException("Missing actual number");}
    private static String brief(Throwable value){String s=value.getClass().getSimpleName()+": "+String.valueOf(value.getMessage());return s.length()>320?s.substring(0,320):s;}
    private static void failure(Throwable value){if(error==null)error=brief(value);}

    private FeedbackDaybreakGeometryProbe(){}
}
