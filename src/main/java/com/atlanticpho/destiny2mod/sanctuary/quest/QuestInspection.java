package com.atlanticpho.destiny2mod.sanctuary.quest;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;

/** Explicit player-requested, loaded-area functional inspection. Never runs from render or tick. */
public final class QuestInspection {
    public record Result(boolean success,String message,BlockPos anchor,Set<Long> footprint){
        public Result {footprint=Set.copyOf(footprint);}
    }
    public static Result inspect(ServerPlayer player,BlockPos at,String kind){
        if(player.distanceToSqr(at.getX()+.5,at.getY()+.5,at.getZ()+.5)>100)return fail(at,"请站在设施附近进行验收");
        if(kind.equals("inspect_room"))return room(player,at);
        var lights=new LinkedHashSet<Long>();var barriers=new LinkedHashSet<Long>();
        for(var pos:BlockPos.betweenClosed(at.offset(-8,-3,-8),at.offset(8,4,8))){
            if(!player.serverLevel().hasChunkAt(pos))return fail(at,"请靠近设施，等待所在区域载入");
            var state=player.level().getBlockState(pos);
            if(state.getLightEmission()>0)lights.add(pos.asLong());
            if(state.is(BlockTags.FENCES)||state.is(BlockTags.WALLS)||state.is(Blocks.IRON_BARS))barriers.add(pos.asLong());
        }
        if(kind.equals("inspect_lighting"))return lights.size()>=4?ok(lights):fail(at,"附近需要至少4处光源");
        if(kind.equals("inspect_defense"))return lights.size()>=4&&barriers.size()>=24?ok(barriers):fail(at,"防线需要24个围栏/围墙/铁栏杆和4处光源");
        if(kind.equals("inspect_road")){
            if(lights.size()<4)return fail(at,"道路附近需要4处光源");
            for(int y=-2;y<=1;y++)for(var start:BlockPos.betweenClosed(at.offset(-8,y,-8),at.offset(8,y,8)))
                for(var direction:List.of(Direction.NORTH,Direction.EAST)){
                    var surface=new LinkedHashSet<Long>();boolean valid=true;for(int i=0;i<16;i++){var pos=start.relative(direction,i);
                        if(!player.serverLevel().hasChunkAt(pos)||!road(player.level().getBlockState(pos))
                                ||!player.level().getBlockState(pos.above()).getCollisionShape(player.level(),pos.above()).isEmpty()
                                ||!player.level().getBlockState(pos.above(2)).getCollisionShape(player.level(),pos.above(2)).isEmpty()){valid=false;break;}surface.add(pos.asLong());}
                    if(valid)return ok(surface);
                }
            return fail(at,"需要连续16格、上方两格可通行的道路，可用土径、砂砾、石砖或木板");
        }
        return fail(at,"这项任务没有可用的设施验收");
    }
    private static boolean road(BlockState state){return state.is(Blocks.DIRT_PATH)||state.is(Blocks.GRAVEL)||state.is(Blocks.STONE_BRICKS)||state.is(BlockTags.PLANKS);}
    private static Result room(ServerPlayer p,BlockPos at){
        for(var pos:BlockPos.betweenClosed(at.offset(-8,-3,-8),at.offset(8,3,8))){
            if(!p.serverLevel().hasChunkAt(pos))continue;var state=p.level().getBlockState(pos);
            if(state.getBlock() instanceof BedBlock&&state.getValue(BedBlock.PART)==BedPart.HEAD){
                var result=roomAt(p,pos.immutable());if(result.success())return result;
            }
        }
        return fail(at,"需要封闭屋顶与入口、至少3×3的两格高内部空间、床、箱子、工作台和2处光源");
    }
    private static Result roomAt(ServerPlayer p,BlockPos bed){
        var queue=new ArrayDeque<BlockPos>();var cells=new LinkedHashSet<BlockPos>();queue.add(bed);
        while(!queue.isEmpty()){
            var pos=queue.remove();if(cells.contains(pos))continue;
            if(Math.abs(pos.getX()-bed.getX())>8||Math.abs(pos.getZ()-bed.getZ())>8||!p.serverLevel().hasChunkAt(pos))return fail(bed,"房屋边界尚未封闭");
            var state=p.level().getBlockState(pos);
            if(state.getBlock() instanceof DoorBlock)continue;
            boolean furniture=state.getBlock() instanceof BedBlock||state.getBlock() instanceof ChestBlock||state.is(Blocks.CRAFTING_TABLE);
            if(!furniture&&!state.getCollisionShape(p.level(),pos).isEmpty())continue;
            if(!p.level().getBlockState(pos.above()).getCollisionShape(p.level(),pos.above()).isEmpty())continue;
            if(p.level().getBlockState(pos.below()).getCollisionShape(p.level(),pos.below()).isEmpty())return fail(bed,"房屋内部需要地板");
            boolean roof=false;for(int h=2;h<=4;h++)if(!p.level().getBlockState(pos.above(h)).getCollisionShape(p.level(),pos.above(h)).isEmpty()){roof=true;break;}
            if(!roof)return fail(bed,"房屋需要完整屋顶");
            cells.add(pos);if(cells.size()>256)return fail(bed,"请在要验收的小屋内部重试");
            for(var direction:Direction.Plane.HORIZONTAL)queue.add(pos.relative(direction));
        }
        boolean space=false;
        centers:for(var center:cells){
            for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)if(!cells.contains(center.offset(x,0,z)))continue centers;
            space=true;break;
        }
        if(!space)return fail(bed,"内部空间不足3×3");
        boolean chest=false,workbench=false,door=false;int lights=0;
        var columns=new HashSet<>(cells);
        for(var pos:cells){
            var state=p.level().getBlockState(pos);
            chest|=state.getBlock() instanceof ChestBlock;
            workbench|=state.is(Blocks.CRAFTING_TABLE);
            for(var dir:Direction.Plane.HORIZONTAL)columns.add(pos.relative(dir));
        }
        for(var base:columns){
            if(!p.serverLevel().hasChunkAt(base))continue;
            for(int y=0;y<=3;y++){
                var state=p.level().getBlockState(base.above(y));
                if(y==0&&state.getBlock() instanceof DoorBlock)door=true;
                if(state.getLightEmission()>0)lights++;
            }
        }
        return chest&&workbench&&door&&lights>=2?ok(cells.stream().map(BlockPos::asLong).collect(java.util.stream.Collectors.toSet())):fail(bed,"小屋还需要箱子、工作台、门和2处光源");
    }
    /** Nearby relocations are not a new project. Expansions retain half the old footprint and add >=50%, at least 8 blocks. */
    public static boolean newProject(List<Set<Long>> previous,Set<Long> candidate){
        return newProject(previous,candidate,List.of(),BlockPos.ZERO);
    }
    public static boolean newProject(List<Set<Long>> previous,Set<Long> candidate,List<Long> lightingAreas,BlockPos at){
        if(candidate.isEmpty())return false;
        for(int i=0;i<previous.size();i++){var old=previous.get(i);boolean sameLightingArea=false;
            if(i<lightingAreas.size()){var center=BlockPos.of(lightingAreas.get(i));sameLightingArea=Math.abs(center.getX()-at.getX())<=16
                &&Math.abs(center.getZ()-at.getZ())<=16&&Math.abs(center.getY()-at.getY())<=8;}
            long shared=0;for(var point:candidate)if(old.contains(point))shared++;
            if(shared==0&&!sameLightingArea&&!near(old,candidate))continue;
            long added=candidate.size()-shared;
            if(shared*2<old.size()||added<Math.max(8,(old.size()+1)/2))return false;
        }
        return true;
    }
    private static boolean near(Set<Long> first,Set<Long> second){
        for(long a:first){var p=BlockPos.of(a);for(long b:second){var q=BlockPos.of(b);
            if(Math.abs(p.getX()-q.getX())<=2&&Math.abs(p.getY()-q.getY())<=2&&Math.abs(p.getZ()-q.getZ())<=2)return true;}}
        return false;
    }
    private static Result ok(Set<Long> footprint){return new Result(true,"验收完成",footprint.stream().map(BlockPos::of).min(BlockPos::compareTo).orElseThrow(),footprint);}
    private static Result fail(BlockPos anchor,String message){return new Result(false,message,anchor,Set.of());}
    private QuestInspection(){}
}

