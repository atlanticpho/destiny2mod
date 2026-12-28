package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.HashMap;
import java.util.Map;

/**
 * Builder-local copies for the read-only part of a source catalog. Never
 * intern the mutable input or expose a pooled object to a writer. Matching
 * uses ordered member names and previously matched children. Gson equality
 * alone would allow different member orders and numeric spellings to alias.
 */
final class SourceJsonCopies {
    private final Map<String,String> names=new HashMap<>();
    // Restored cbuffer lanes are already binary. Do not format them as decimal
    // strings (or collapse signed zero and different NaN payloads).
    private final it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<JsonPrimitive> lanes=
            new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
    private final Map<String,JsonPrimitive> strings=new HashMap<>();
    private final Map<Class<?>,Map<String,JsonPrimitive>> numbers=new HashMap<>();
    private final JsonPrimitive yes=new JsonPrimitive(true),no=new JsonPrimitive(false);
    private final ObjectOpenCustomHashSet<JsonElement> nodes=new ObjectOpenCustomHashSet<>(new Ordered());

    private Map<NativeSolarOwnedParticleRuntime.RegisterAbi.Instruction,NativeSolarOwnedParticleRuntime.RegisterAbi.Instruction> instructions;
    NativeSolarOwnedParticleRuntime.RegisterAbi.Instruction instruction(JsonObject row){
        if(instructions==null)instructions=new HashMap<>();
        var compiled=new NativeSolarOwnedParticleRuntime.RegisterAbi.Instruction(row,this);
        var other=instructions.putIfAbsent(compiled,compiled);
        return other==null?compiled:other;
    }
    JsonElement member(JsonElement value){return visit(value);}

    // PinnedJson.read yields a fresh tree. Canonicalize its children before publishing
    // their parent. Never mutate nodes after adding them to the ordered set.
    JsonObject adoptParsed(JsonObject source){return adopt(source).getAsJsonObject();}
    private JsonElement adopt(JsonElement value){
        if(value.isJsonPrimitive()||value.isJsonNull())return visit(value);
        if(value.isJsonArray()){
            var a=value.getAsJsonArray();
            for(int i=0;i<a.size();i++)a.set(i,adopt(a.get(i)));
        }else{
            for(var entry:value.getAsJsonObject().entrySet())entry.setValue(adopt(entry.getValue()));
        }
        return nodes.addOrGet(value);
    }

    JsonObject copy(JsonObject source){return visit(source).getAsJsonObject();}
    private JsonElement visit(JsonElement input){
        if(input.isJsonNull())return input;
        if(input.isJsonPrimitive()){
            var value=input.getAsJsonPrimitive();
            if(value.isBoolean())return value.getAsBoolean()?yes:no;
            if(value.isNumber()&&value.getAsNumber() instanceof Float lane){
                var other=lanes.putIfAbsent(Float.floatToRawIntBits(lane),value);
                return other==null?value:other;
            }
            var text=value.getAsString();
            if(text.length()>384)return value;
            var index=value.isString()?strings:numbers.computeIfAbsent(value.getAsNumber().getClass(),k->new HashMap<>());
            var other=index.putIfAbsent(text,value);
            return other==null?value:other;
        }
        if(input.isJsonArray()){
            var source=input.getAsJsonArray();
            var result=new JsonArray(source.size());
            for(var child:source)result.add(visit(child));
            return nodes.addOrGet(result);
        }
        var result=new JsonObject();
        for(var entry:input.getAsJsonObject().entrySet()){
            String key=entry.getKey(),same=names.putIfAbsent(key,key);
            result.add(same==null?key:same,visit(entry.getValue()));
        }
        return nodes.addOrGet(result);
    }
    private static final class Ordered implements Hash.Strategy<JsonElement> {
        public int hashCode(JsonElement node){
            if(node==null)return 0;
            int hash=1;
            if(node.isJsonArray()){
                for(var child:node.getAsJsonArray())hash=31*hash+System.identityHashCode(child);
            }else{
                for(var e:node.getAsJsonObject().entrySet()){
                    hash=31*hash+e.getKey().hashCode();
                    hash=31*hash+System.identityHashCode(e.getValue());
                }
            }
            return hash;
        }
        public boolean equals(JsonElement a,JsonElement b){
            if(a==b)return true;
            if(a==null||b==null||a.getClass()!=b.getClass())return false;
            if(a.isJsonArray()){
                var left=a.getAsJsonArray();var right=b.getAsJsonArray();
                if(left.size()!=right.size())return false;
                for(int i=0;i<left.size();i++)if(left.get(i)!=right.get(i))return false;
                return true;
            }
            var left=a.getAsJsonObject();var right=b.getAsJsonObject();
            if(left.size()!=right.size())return false;
            var it=right.entrySet().iterator();
            for(var e:left.entrySet()){
                var other=it.next();
                if(!e.getKey().equals(other.getKey())||e.getValue()!=other.getValue())return false;
            }
            return true;
        }
    }
}