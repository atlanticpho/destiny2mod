package com.atlanticpho.destiny2mod.range;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

/** Source-anchored modular blueprint; placed away from the legacy range to preserve old builds. */
public final class RangeArchitecture {
    // The layout ships with the registered block kit. No world owns a JSON
    // tree or a second copy of its static placement list.
    private record Layout(JsonObject metadata, int[] blocks) {}
    private static final Layout LAYOUT = load();
    private static final JsonObject PLAN = LAYOUT.metadata();
    public static final int VERSION=PLAN.get("version").getAsInt();
    public static final BlockPos ORIGIN=position(PLAN.getAsJsonArray("origin"));
    public static final Vec3 ENTRY=vector(PLAN.getAsJsonArray("entry")).add(Vec3.atLowerCornerOf(ORIGIN));
    public static final BlockPos EXIT=position(PLAN.getAsJsonArray("exit")).offset(ORIGIN);
    public static final List<BlockPos> PADS=new ArrayList<>();
    private static final int[] BOUNDS=new int[6];
    static {
        PLAN.getAsJsonArray("pads").forEach(p->PADS.add(position(p.getAsJsonArray()).offset(ORIGIN)));
        for(int i=0;i<6;i++)BOUNDS[i]=PLAN.getAsJsonArray("bounds").get(i).getAsInt();
    }
    private static final BlockState[] PALETTE = readPalette();

    private static BlockState[] readPalette() {
        var palette = PLAN.remove("palette").getAsJsonArray();
        var states = new BlockState[palette.size()];
        for (int i = 0; i < states.length; i++) {
            var row = palette.get(i).getAsJsonObject();
            var id = ResourceLocation.parse(row.get("block").getAsString());
            if (!BuiltInRegistries.BLOCK.containsKey(id)) throw new IllegalStateException("Unregistered range block " + id);
            states[i] = readState(row);
        }
        return states;
    }

    static void prepareLayout() { /* Invoking this method initializes the bundled layout and palette. */ }

    public static int minChunkX(){return (ORIGIN.getX()+BOUNDS[0])>>4;}
    public static int maxChunkX(){return (ORIGIN.getX()+BOUNDS[3])>>4;}
    public static int minChunkZ(){return (ORIGIN.getZ()+BOUNDS[2])>>4;}
    public static int maxChunkZ(){return (ORIGIN.getZ()+BOUNDS[5])>>4;}
    public static boolean outsideTargetArea(Entity e){return Math.abs(e.getX()-ORIGIN.getX()-.5)>8.5||e.getZ()<18||e.getZ()>76||e.getY()<63;}
    public static boolean current(ServerLevel level){var data=RangeData.get(level);return data.built&&data.layoutVersion==VERSION;}
    private static boolean put(ServerLevel level,BlockPos pos,BlockState state,int flags){
        return level.setBlock(pos,state,flags)||level.getBlockState(pos).equals(state);
    }
    public static boolean build(ServerLevel level){
        var d=RangeData.get(level);d.displayGeneration=UUID.randomUUID().toString();d.setDirty();
        var old=new ArrayList<Entity>();for(var e:level.getAllEntities())if(e.getTags().contains("d2_range_display"))old.add(e);old.forEach(Entity::discard);
        var fixtures=new ArrayList<BlockPos>();var rails=new ArrayList<BlockPos>();
        var cells = LAYOUT.blocks();
        for (int i = 0; i < cells.length; i += 4) {
            var pos = ORIGIN.offset(cells[i], cells[i+1], cells[i+2]);
            var state = PALETTE[cells[i+3]];
            if(!put(level,pos,state,2))return false;
            if(state.getBlock() instanceof RangeFixtureBlock)fixtures.add(pos);
            if(state.getBlock() instanceof RangeRailBlock)rails.add(pos);
        }
        for(var pos:fixtures)if(!RangeFixtureBlock.placeParts(level,pos,level.getBlockState(pos)))return false;
        for(var pos:rails){var s=level.getBlockState(pos);if(!(s.getBlock() instanceof RangeRailBlock rail)||!put(level,pos,rail.connections(s,level,pos),2))return false;}
        for(var value:PLAN.getAsJsonArray("boards")){
            var row=value.getAsJsonObject();var pos=position(row.getAsJsonArray("position")).offset(ORIGIN);
            if(!(level.getBlockEntity(pos) instanceof RangeBoardEntity board))return false;
            board.configure(row.get("role").getAsString(),row.get("text").getAsString());
        }
        d.built=true;d.layoutVersion=VERSION;d.boundaryRevision=PLAN.get("boundary_revision").getAsInt();d.setDirty();
        return true;
    }
    /** Apply only authored v3 deltas; preserve any cell whose former state the player changed. */
    public static boolean repairBoundaries(ServerLevel level){
        var d=RangeData.get(level);int revision=PLAN.get("boundary_revision").getAsInt();if(d.boundaryRevision>=revision)return true;
        var touched=new ArrayList<BlockPos>();
        for(var v:PLAN.getAsJsonArray("boundary_repairs")){
            var row=v.getAsJsonObject();if(row.get("revision").getAsInt()<=d.boundaryRevision)continue;
            var pos=position(row.getAsJsonArray("position")).offset(ORIGIN);var before=row.getAsJsonObject("before");var current=level.getBlockState(pos);
            if(!BuiltInRegistries.BLOCK.getKey(current.getBlock()).toString().equals(before.get("block").getAsString()))continue;
            boolean matches=true;for(var p:before.getAsJsonObject("properties").entrySet())if(!property(current,p.getKey(),p.getValue().getAsString()).equals(current))matches=false;
            if(!matches)continue;
            var after=row.getAsJsonObject("after");var state=BuiltInRegistries.BLOCK.get(ResourceLocation.parse(after.get("block").getAsString())).defaultBlockState();
            for(var p:after.getAsJsonObject("properties").entrySet())state=property(state,p.getKey(),p.getValue().getAsString());
            if(!put(level,pos,state,3))return false;
            touched.add(pos);
        }
        for(var v:PLAN.getAsJsonArray("fixture_moves")){
            var row=v.getAsJsonObject();if(row.get("revision").getAsInt()<=d.boundaryRevision)continue;
            var from=position(row.getAsJsonArray("from")).offset(ORIGIN);var to=position(row.getAsJsonArray("to")).offset(ORIGIN);
            var old=readState(row.getAsJsonObject("before"));var next=readState(row.getAsJsonObject("after"));
            if(!level.getBlockState(from).equals(old)||!(next.getBlock() instanceof RangeFixtureBlock fixture))continue;
            boolean clear=true;for(var offset:fixture.parts(next).keySet())if(!level.getBlockState(to.offset(offset)).isAir())clear=false;
            if(!clear)continue;
            if(!put(level,to,next,3))return false;
            if(!RangeFixtureBlock.placeParts(level,to,next)||!level.removeBlock(from,false)){
                level.removeBlock(to,false);
                return false;
            }
            touched.add(from);touched.add(to);
        }
        for(var pos:touched)for(var at:BlockPos.betweenClosed(pos.offset(-1,-1,-1),pos.offset(1,1,1))){var s=level.getBlockState(at);if(s.getBlock() instanceof RangeRailBlock rail)if(!put(level,at,rail.connections(s,level,at),3))return false;}
        d.boundaryRevision=revision;d.setDirty();
        return true;
    }
    private static BlockState readState(JsonObject row){
        var state=BuiltInRegistries.BLOCK.get(ResourceLocation.parse(row.get("block").getAsString())).defaultBlockState();
        for(var p:row.getAsJsonObject("properties").entrySet())state=property(state,p.getKey(),p.getValue().getAsString());return state;
    }
    private static <T extends Comparable<T>> BlockState value(BlockState s,Property<T> p,String v){return s.setValue(p,p.getValue(v).orElseThrow(()->new IllegalArgumentException(p+"="+v)));}
    private static BlockState property(BlockState s,String name,String v){var p=s.getBlock().getStateDefinition().getProperty(name);if(p==null)throw new IllegalArgumentException(s+" missing "+name);return value(s,p,v);}
    private static Layout load() {
        try (var stream = Objects.requireNonNull(RangeArchitecture.class.getResourceAsStream("/data/destiny2mod/range/layout.json"));
             var reader = new com.google.gson.stream.JsonReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            var metadata = new JsonObject();
            var cells = new it.unimi.dsi.fastutil.ints.IntArrayList();
            reader.beginObject();
            while (reader.hasNext()) {
                String key = reader.nextName();
                switch (key) {
                    case "blocks" -> {
                        reader.beginArray();
                        while (reader.hasNext()) {
                            reader.beginArray();
                            for (int i = 0; i < 4; i++) cells.add(reader.nextInt());
                            reader.endArray();
                        }
                        reader.endArray();
                    }
                    case "version", "origin", "entry", "exit", "pads", "bounds", "palette", "boards",
                         "boundary_revision", "boundary_repairs", "fixture_moves" ->
                        metadata.add(key, JsonParser.parseReader(reader));
                    default -> reader.skipValue();
                }
            }
            reader.endObject();
            return new Layout(metadata, cells.toIntArray());
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
    private static BlockPos position(JsonArray a){return new BlockPos(a.get(0).getAsInt(),a.get(1).getAsInt(),a.get(2).getAsInt());}
    private static Vec3 vector(JsonArray a){return new Vec3(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble());}
    private RangeArchitecture(){}
}
