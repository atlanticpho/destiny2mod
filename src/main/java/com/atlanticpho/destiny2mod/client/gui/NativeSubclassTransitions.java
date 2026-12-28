package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.client.render.NativeHudCurve;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Prepared CUI tracks; each displayed control owns its clock, captured values and scratch. */
public final class NativeSubclassTransitions {
    public static final long X=0xA50BCB42L,Y=0xB82EAC56L,ALPHA=0xE8D34C93L;
    public static final long SCALE_X=0x0A45EA9D4F33A612L,SCALE_Y=0x54EEB14AB43500B3L;
    public static final long ROTATION=0x12554E1CL,WIDTH=0xB4AD3452L,HEIGHT=0x70037E22L;
    public static final long COLOUR=0x2EDF31FAL;
    private record Property(int node,long hash,int component){}
    private record Key(int duration,float target,NativeHudCurve curve){}
    private record Track(int slot,Key[] keys,int duration){}

    public static final class Layout {
        private final Map<Property,Integer> slots;
        private final Track[] expand,collapse,loop;
        private final Map<String,Track[]> named;
        private final float[] initial;
        private final int scratchFloats;
        private Layout(JsonObject source,Map<String,NativeHudCurve> curves){
            var events=source.getAsJsonObject("events");
            var indices=new LinkedHashMap<Property,Integer>();
            for(var event:events.entrySet())for(var value:event.getValue().getAsJsonArray()){
                var row=value.getAsJsonObject();
                for(int component=0;component<components(row);component++)
                    indices.computeIfAbsent(property(row,component),ignored->indices.size());
            }
            slots=indices;
            var preparedEvents=new LinkedHashMap<String,Track[]>();
            for(var event:events.entrySet())preparedEvents.put(event.getKey(),tracks(events,event.getKey(),curves,event.getKey().equals("F463098E")));
            named=preparedEvents;
            int scratch=0;
            for(var event:named.values())for(var track:event)for(var key:track.keys)scratch=Math.max(scratch,key.curve.scratchFloats());
            scratchFloats=scratch;
            Track[] empty=new Track[0];
            loop=named.getOrDefault("F463098E",empty);
            if(source.has("initial_values")){
                expand=collapse=empty;initial=new float[slots.size()];
                for(var value:source.getAsJsonArray("initial_values")){
                    var row=value.getAsJsonObject();var initialValue=row.get("value");
                    int count=initialValue.isJsonArray()?initialValue.getAsJsonArray().size():1;
                    for(int component=0;component<count;component++) {
                        var slot=slots.get(property(row,component));
                        initial[slot]=(initialValue.isJsonArray()?initialValue.getAsJsonArray().get(component):initialValue).getAsFloat();
                    }
                }
                return;
            }
            collapse=named.getOrDefault(source.get("inactive_event").getAsString(),empty);
            expand=named.getOrDefault(source.get("active_event").getAsString(),empty);
            initial=new float[slots.size()];

            for(var track:collapse)initial[track.slot]=track.keys[track.keys.length-1].target;
            for(var track:loop)initial[track.slot]=track.keys[0].target;
        }
        private Track[] tracks(JsonObject events,String name,Map<String,NativeHudCurve> curves,boolean looping){
            if(!events.has(name))return new Track[0];
            var source=events.getAsJsonArray(name);var result=new ArrayList<Track>();
            for(int i=0;i<source.size();i++){
                var row=source.get(i).getAsJsonObject();
                for(int component=0;component<components(row);component++){
                    int slot=slots.get(property(row,component));
                    var values=row.getAsJsonArray("keys");var keys=new Key[values.size()];
                    int total=0;
                    for(int k=0;k<keys.length;k++){
                        var key=values.get(k).getAsJsonObject();int duration=key.get("duration").getAsInt();
                        var value=key.get("target");
                        float target=value.isJsonArray()?value.getAsJsonArray().get(component).getAsFloat():value.getAsFloat();
                        var curve=curves.get(key.get("curve").getAsString());
                        keys[k]=new Key(duration,target,curve);
                        total=Math.addExact(total,duration);
                    }
                    if(looping&&(total==0||keys[0].duration!=0))throw new IllegalArgumentException("Loop requires source initial key and period");
                    result.add(new Track(slot,keys,total));
                }
            }
            return result.toArray(Track[]::new);
        }
        public int index(int node,long property){
            return index(node,property,0);
        }
        public int index(int node,long property,int component){
            var index=slots.get(new Property(node,property,component));
            if(index==null)throw new IllegalArgumentException("Unbound CUI property "+node+":"+Long.toHexString(property));
            return index;
        }
        public Instance instance(){return new Instance(this);}
        public boolean hasEvent(String name){return named.containsKey(name);}
    }

    public static Map<String,Layout> prepare(ResourceManager manager){
        var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","native_skills/subclass_transitions.json");
        try(var reader=manager.getResourceOrThrow(id).openAsReader()){
            return prepare(JsonParser.parseReader(reader).getAsJsonObject());
        }catch(IOException error){throw new UncheckedIOException("Preparing subclass transitions",error);}
    }
    public static Map<String,Layout> prepare(JsonObject source){
            var curves=new HashMap<String,NativeHudCurve>();
            for(var row:source.getAsJsonObject("curves").entrySet())
                curves.put(row.getKey(),new NativeHudCurve(row.getValue().getAsJsonObject().getAsJsonObject("expression")));
            var layouts=new HashMap<String,Layout>();
            for(var row:source.getAsJsonObject("layouts").entrySet())layouts.put(row.getKey(),new Layout(row.getValue().getAsJsonObject(),curves));
            return Map.copyOf(layouts);
    }
    private static Property property(JsonObject row,int component){return new Property(row.get("node").getAsInt(),Long.parseUnsignedLong(row.get("property").getAsString(),16),component);}
    private static int components(JsonObject row){return row.get("value_kind").getAsString().equals("float4")?4:1;}

    public static final class Instance {
        private final Layout layout;
        private final float[] values,starts,scratch;
        private final Track[] active;
        private final double[] started;
        private double loopStarted=Double.NaN;
        private boolean expanded;
        private Instance(Layout layout){
            this.layout=layout;values=layout.initial.clone();starts=new float[values.length];scratch=new float[layout.scratchFloats];
            active=new Track[values.length];started=new double[values.length];
        }
        public float value(int slot){return values[slot];}
        public boolean running(){for(var track:active)if(track!=null)return true;return false;}
        /** Named screen events share the same captured-value and curve reader.
         * DCA8C0 retires the entry transition before starting the exit event. */
        public void play(String event,double clock){
            advance(clock);var next=layout.named.get(event);
            if(next==null)throw new IllegalArgumentException("Undeclared CUI event "+event);
            Arrays.fill(active,null);start(next,clock);
        }
        /** A widget event writes only its authored properties. Hovering a page
         * arrow must not retire the content's independently running show track.
         * As in 199A140, each new track captures the evaluated property value. */
        public void dispatch(String event,double clock){
            advance(clock);var next=layout.named.get(event);
            if(next==null)throw new IllegalArgumentException("Undeclared CUI event "+event);
            start(next,clock);
        }
        private void start(Track[] tracks,double clock){
            for(var track:tracks){int slot=track.slot;starts[slot]=values[slot];active[slot]=track;started[slot]=clock;}
            advance(clock);
        }
        /**
         * Capture the evaluated property before replacing its transition (199A140).
         * C730E0 retires the opposite Prism event through 9B4860/9B3ED0; those
         * calls backdate the event, without writing its endpoint into the property.
         * The captured colour/scale therefore remains continuous at the UI edge.
         */
        public void update(boolean next,double nativeClockUnits){
            advance(nativeClockUnits);
            if(next==expanded)return;
            expanded=next;Arrays.fill(active,null);
            start(next?layout.expand:layout.collapse,nativeClockUnits);
        }
        /** F0D6B0 / F0DF60 start the default loop once per initialized display owner. */
        public void advance(double clock){
            if(Double.isNaN(loopStarted))loopStarted=clock;
            double loopElapsed=Math.max(0,clock-loopStarted);
            for(var track:layout.loop){
                double phase=loopElapsed%track.duration;
                float from=loopElapsed>=track.duration?track.keys[track.keys.length-1].target:layout.initial[track.slot];
                values[track.slot]=sample(track,phase,from);
            }
            for(var track:active){
                if(track==null)continue;
                int slot=track.slot;double elapsed=Math.max(0,clock-started[slot]);
                values[slot]=sample(track,elapsed,starts[slot]);
                if(elapsed>=track.duration)active[slot]=null;
            }
        }
        private float sample(Track track,double remaining,float from){
            for(var key:track.keys){
                // 19995C0 uses <= at a key boundary: finish this segment before advancing.
                if(remaining>key.duration){remaining-=key.duration;from=key.target;continue;}
                if(key.duration==0)return key.target;
                float weight=key.curve.evaluateScalar((float)(remaining/key.duration),scratch);
                return from+(key.target-from)*weight;
            }
            return from;
        }
    }
    private NativeSubclassTransitions(){}
}
