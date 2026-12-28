package com.atlanticpho.destiny2mod.world.cabal;

import com.atlanticpho.destiny2mod.building.BuildParts;
import com.atlanticpho.destiny2mod.building.PlateBlock;
import com.atlanticpho.destiny2mod.building.door.DoorType;
import net.minecraft.core.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.core.Direction.*;

/** Local +Z is the approach, +X the observer's right. Y=0 is always the walking deck block. */
class CabalShell {
    static final Block STEEL=GRAY_CONCRETE, IRON=POLISHED_ANDESITE, DARK=POLISHED_DEEPSLATE,
        SEAM=BLACK_CONCRETE, RED=RED_TERRACOTTA, PAINT=RED_CONCRETE, GLASS=GRAY_STAINED_GLASS,
        LIGHT=OCHRE_FROGLIGHT, STRIPE=SMOOTH_QUARTZ, GRATE=WAXED_WEATHERED_COPPER_GRATE;
    static final int[] SIDES={-1,1};
    final CabalPlan plan;
    final BlockPos base;
    final Rotation rotation;
    CabalShell(CabalPlan plan,BlockPos base,Rotation rotation){
        this.plan=plan;this.base=base;this.rotation=rotation;
    }
    BlockPos p(int x,int y,int z){return base.offset(new BlockPos(x,y,z).rotate(rotation));}
    void put(int x,int y,int z,BlockState state){
        BlockPos pos=p(x,y,z);
        if(state.isAir()) plan.blocks.remove(pos);
        else plan.blocks.put(pos,state.rotate(rotation));
    }
    void put(int x,int y,int z,Block block){put(x,y,z,block.defaultBlockState());}
    void box(int x,int y,int z,int u,int v,int w,Block b){
        for(int i=Math.min(x,u);i<=Math.max(x,u);i++)
            for(int j=Math.min(z,w);j<=Math.max(z,w);j++)
                for(int k=Math.min(y,v);k<=Math.max(y,v);k++) put(i,k,j,b);
    }
    void plate(int x,int y,int z,Direction face,int step,boolean inward){
        put(x,y,z,BuildParts.PLATE.get().defaultBlockState().setValue(PlateBlock.FACE,face)
            .setValue(PlateBlock.PHASE,step&3).setValue(PlateBlock.INWARD,inward));
    }
    void stair(int x,int y,int z,Direction face){
        put(x,y,z,POLISHED_ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,face));
    }
    void leg(int x,int y,int z,Block material){
        int bottom=plan.ground(p(x,y,z))-base.getY();
        if(bottom<y) box(x,bottom,z,x,y-1,z,material);
    }
    void deck(int w,int d){
        box(-w,0,-d,w,0,d,DARK);
        box(1-w,0,1-d,w-1,0,d-1,STEEL);
        for(int x=-w;x<=w;x++) for(int z=-d;z<=d;z++){
            int a=w-Math.abs(x), b=d-Math.abs(z);
            if(a==0||b==0||(a%8<2 && b%8<2)) leg(x,0,z,DARK);
        }
        for(int s:SIDES){
            box(s*4,0,1-d,s*4,0,d-1,IRON);
            box(s*5,0,1-d,s*5,0,d-1,GRATE);
            for(int z=3-d;z<d-1;z+=6) box(s*4,0,z,s*4,0,z+1,LIGHT);
        }
    }

    // Four consecutive plate phases form one continuous 1:4 bevel. Full backing is structural.
    void flare(int w,int d,int start,int rows,boolean inward) {
        for(int i=0;i<rows;i++){
            int y=start+i, a=w+(inward?-1:1)*(i/4), b=d+(inward?-1:1)*(i/4);
            for(int s:SIDES){
                box(s*(a-1),y,1-b,s*(a-3),y,b-1,RED);
                box(1-a,y,s*(b-1),a-1,y,s*(b-3),RED);
                for(int z=1-b;z<b;z++) plate(s*a,y,z,s>0?EAST:WEST,i,inward);
                for(int x=1-a;x<a;x++) plate(x,y,s*b,s>0?SOUTH:NORTH,i,inward);
                for(int t:SIDES){
                    Direction first=s>0?(t>0?EAST:NORTH):(t>0?SOUTH:WEST);
                    put(s*a,y,t*b,BuildParts.PLATE.get().defaultBlockState().setValue(PlateBlock.FACE,first)
                        .setValue(PlateBlock.JOIN,PlateBlock.Join.OUTER).setValue(PlateBlock.PHASE,i&3)
                        .setValue(PlateBlock.INWARD,inward));
                }
            }
        }
    }

    // A doorway is cut last. Each return wall masks the leaf pockets, including the reverse side.
    void hatch(DoorType k,int x,int y,int z,Direction face,int depth){
        Direction side=face.getCounterClockWise();
        int half=k.width/2;
        for(int j=0;j<k.height;j++) for(int i=-half;i<=half;i++){
            int a=x+i*side.getStepX(),b=z+i*side.getStepZ();
            for(int n=-depth;n<=depth;n++){
                boolean cut=k.cell(i,j);
                if(n!=0) cut=switch(k){
                    case R -> i*i+(j-4)*(j-4)<=(n>0?225:110);
                    case G -> Math.abs(i)<=(n>0?13:10) && j<(n>0?12:8);
                    case HB,HA -> Math.abs(i)<=9;
                    default -> cut;
                };
                put(a+face.getStepX()*n,y+j,b+face.getStepZ()*n,cut?AIR:STEEL);
            }
        }
        plan.doors.add(new CabalModules.Port(k,p(x,y,z),rotation.rotate(face)));
    }

    void bulkhead(int x,int y,int z,Direction face,DoorType k){
        Direction across=face.getCounterClockWise();
        int r=k.width/2+2;
        for(int i=-r;i<=r;i++) for(int n=-1;n<=1;n++){
            int a=x+i*across.getStepX()+n*face.getStepX(),b=z+i*across.getStepZ()+n*face.getStepZ();
            box(a,y,b,a,y+4,b,Math.abs(i)==r?IRON:DARK);
            put(a,y+5,b,Math.abs(i)<=1?LIGHT:STEEL);
        }
        hatch(k,x,y,z,face,1);
    }
    void pallet(int x,int z,int h){
        box(x-1,1,z-1,x+1,h,z+1,YELLOW_TERRACOTTA);
        box(x,1,z-1,x,h,z+1,BROWN_TERRACOTTA);
        box(x-1,h,z-1,x+1,h,z+1,IRON);
        box(x,h,z-1,x,h,z+1,STEEL);
    }

}
