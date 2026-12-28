package com.atlanticpho.destiny2mod.range;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;

/** Conservative rotated-cube collision, shared by anchors and their occupied cells. */
final class RangeShapes {
    private static final Map<String,VoxelShape> SHAPES=new HashMap<>();
    static {
        try(var stream=Objects.requireNonNull(RangeShapes.class.getResourceAsStream("/data/destiny2mod/range/shapes.json"));
            var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)) {
            var root=JsonParser.parseReader(reader).getAsJsonObject();
            for(var entry:root.entrySet()) {
                var boxes=new ArrayList<AABB>();
                for(var value:entry.getValue().getAsJsonArray()) {
                    var a=value.getAsJsonArray();boxes.add(new AABB(a.get(0).getAsDouble(),Math.max(0,a.get(1).getAsDouble()),a.get(2).getAsDouble(),a.get(3).getAsDouble(),a.get(4).getAsDouble(),a.get(5).getAsDouble()));
                }
                for(int turn=0;turn<4;turn++) {
                    VoxelShape shape=Shapes.empty();
                    for(var original:boxes) {
                        double x0=original.minX,x1=original.maxX,z0=original.minZ,z1=original.maxZ;
                        for(int i=0;i<turn;i++){
                            double nextX0=1-z1,nextX1=1-z0;
                            z0=x0;z1=x1;x0=nextX0;x1=nextX1;
                        }
                        shape=Shapes.joinUnoptimized(shape,Shapes.box(x0,original.minY,z0,x1,original.maxY,z1),BooleanOp.OR);
                    }
                    SHAPES.put(entry.getKey()+turn,shape.optimize());
                }
            }
        } catch(IOException e){throw new ExceptionInInitializerError(e);}
    }
    static int turn(Direction facing){return switch(facing){case EAST->1;case SOUTH->2;case WEST->3;default->0;};}
    static VoxelShape get(String model,Direction facing){return get(model,turn(facing));}
    static VoxelShape get(String model,int turn){return Objects.requireNonNull(SHAPES.get(model+turn),model);}
    static List<Map<BlockPos,VoxelShape>> parts(String model){
        var directions=new ArrayList<Map<BlockPos,VoxelShape>>(4);
        for(int i=0;i<4;i++){
            var shape=get(model,i);
            var b=shape.bounds();
            var cells=new LinkedHashMap<BlockPos,VoxelShape>();
            for(int x=(int)Math.floor(b.minX+1e-5);x<(int)Math.ceil(b.maxX-1e-5);x++)
            for(int y=0;y<(int)Math.ceil(b.maxY-1e-5);y++)
            for(int z=(int)Math.floor(b.minZ+1e-5);z<(int)Math.ceil(b.maxZ-1e-5);z++){
                var part=Shapes.join(shape.move(-x,-y,-z),Shapes.block(),BooleanOp.AND);
                if(!part.isEmpty())cells.put(new BlockPos(x,y,z),part);
            }
            directions.add(Collections.unmodifiableMap(cells));
        }
        return List.copyOf(directions);
    }
    private RangeShapes(){}
}
