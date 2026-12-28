package com.atlanticpho.destiny2mod.world.cabal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static com.atlanticpho.destiny2mod.building.door.DoorType.*;

/** Occupied rooms, with a continuous stair route on the inside of the hull. */
final class CabalRooms extends CabalShell {
    CabalRooms(CabalPlan plan,BlockPos base,Rotation r){super(plan,base,r);}

    void command(){
        deck(11,10);
        for(int s:SIDES){
            box(s*7,1,-7,s*8,20,7,STEEL);
            box(-7,1,s*6,7,20,s*7,STEEL);
            box(s*9,1,-6,s*9,3,6,DARK);
            for(int t:SIDES){
                box(s*6,1,t*6,s*9,14,t*8,DARK);
                box(s*7,3,t*8,s*8,12,t*8,IRON);
                for(int i=0;i<12;i++) for(int x=6;x<=8;x++)
                    plate(s*x,i+2,t*9,t>0?SOUTH:NORTH,i,i<4);
                box(s*6,15,t*5,s*7,21,t*6,IRON);
            }
            box(4*s,2,8,5*s,8,8,RED);
            box(5*s,2,-6,5*s,7,-5,DARK);
            box(5*s,3,-5,5*s,6,-5,IRON);
        }
        box(-8,8,-7,8,9,7,DARK);
        box(-9,9,-7,9,9,8,IRON);
        for(int s:SIDES){
            box(-8,14,7*s,8,14,7*s,SEAM);
            box(8*s,14,-6,8*s,14,6,SEAM);
            box(s*6,15,-3,s*6,15,3,LIGHT);
        }
        // Recessed neck, occupied observation deck, cantilevered command crown.
        box(-9,17,-8,9,18,8,DARK);
        box(-10,18,-9,10,18,9,IRON);
        for(int s:SIDES){
            box(-9,19,s*8,9,23,s*8,STEEL);
            box(-7,20,s*8,7,22,s*8,GLASS);
            box(9*s,19,-8,9*s,23,8,STEEL);
            box(9*s,20,-6,9*s,22,6,GLASS);
            box(8*s,19,7,9*s,23,8,DARK);
            box(s*8,19,-7,s*8,23,-7,DARK);
            box(5*s,19,6,6*s,19,6,IRON);
        }
        box(-9,23,-8,9,23,8,SEAM);
        flare(11,10,24,4,true);
        box(-10,24,-9,10,25,9,RED);
        box(-9,28,-8,9,28,8,DARK);
        box(-7,29,-6,7,29,6,STEEL);
        box(-6,24,10,6,24,10,SEAM);
        box(-4,24,10,4,24,10,LIGHT);
        box(-6,30,-5,-3,30,-2,IRON);
        box(-5,31,-4,-5,35,-4,STEEL);
        box(-3,31,-3,-3,32,-3,STEEL);
        // Remove the old neck where it would interrupt the wraparound glazing.
        for(int s:SIDES){
            box(6*s,19,-6,8*s,22,6,AIR);
            box(-7,19,6*s,7,22,7*s,AIR);
            box(6*s,19,6,6*s,19,6,IRON);
        }
        for(int y=0;y<=9;y+=9){
            int x=y==0?3:-5;
            int dir=y==0?1:-1;
            box(x,y+7,-4,x+2,y+9,4,AIR);
            for(int i=0;i<9;i++) for(int a=x;a<=x+2;a++){
                int z=dir*(4-i);
                if(i>0) put(a,y+i,z,DARK);
                stair(a,y+i+1,z,dir>0?NORTH:SOUTH);
            }
            box(x,y+9,-5*dir,x+2,y+9,-5*dir,IRON);
            box(-2,y+7,-3,-2,y+7,3,LIGHT);
        }
        box(-11,9,-3,-7,9,3,DARK);
        box(-9,10,-2,-7,13,2,AIR);
        bulkhead(-8,10,0,WEST,S);
        box(-6,10,-2,-6,13,2,AIR);
        bulkhead(0,1,7,SOUTH,S);
        bulkhead(0,1,-7,NORTH,M);
        box(-3,19,4,3,19,5,DARK);
        box(-2,20,5,2,20,5,GLASS);
        box(-1,19,4,1,19,4,LIGHT);
    }

    void supply(){
        deck(10,9);
        for(int s:SIDES){
            box(8*s,1,-8,9*s,8,8,STEEL);
            box(8*s,9,-8,9*s,13,1,STEEL);
            box(-8,1,7*s,8,8,8*s,STEEL);
            box(9*s,1,5,10*s,7,8,DARK);
            box(10*s,2,5,10*s,6,8,RED);
            box(s*6,4,-6,s*7,4,5,IRON);
            for(int z=-5;z<=4;z+=9) {
                pallet(s*6,z,3);
                box(s*6,5,z-1,s*7,6,z+1,BROWN_TERRACOTTA);
                box(s*6,6,z,s*7,6,z,IRON);
            }
            box(s*7,7,-6,s*7,7,5,LIGHT);
        }
        box(-9,8,-8,9,8,8,DARK);
        box(-10,8,2,10,9,9,RED);
        box(-8,8,9,8,8,9,SEAM);
        box(-4,8,9,4,8,9,LIGHT);
        box(-9,9,1,9,13,2,STEEL);
        box(-9,9,-8,9,13,-7,STEEL);
        box(-6,10,2,6,11,2,GLASS);
        box(-8,13,-7,8,13,1,DARK);
        // Low offset rooftop vent bank on the set-back upper bay.
        for(int i=0;i<4;i++){
            box(-9,14+i,-8,9,14+i,2,RED);
            for(int z=-8;z<=2;z++) for(int s:SIDES) plate(10*s,14+i,z,s>0?EAST:WEST,i,true);
        }
        box(-8,17,-7,8,17,1,STEEL);
        for(int s:SIDES) box(s*3,18,-6,s*5,18,0,DARK);
        box(-4,7,-5,-2,8,1,AIR);
        for(int i=0;i<8;i++) for(int x=-4;x<=-2;x++) stair(x,i+1,3-i,NORTH);
        box(-4,8,-5,-2,8,-5,IRON);
        bulkhead(0,1,8,SOUTH,W);
        bulkhead(9,1,0,EAST,M);
    }
}
