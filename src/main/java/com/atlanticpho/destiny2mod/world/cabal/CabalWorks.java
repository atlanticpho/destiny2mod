package com.atlanticpho.destiny2mod.world.cabal;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Rotation;
import static net.minecraft.core.Direction.*;
import static net.minecraft.world.level.block.Blocks.*;
import static com.atlanticpho.destiny2mod.building.door.DoorType.*;

/** Heavy traffic modules. Gate machinery is buried between the two structural skins. */
final class CabalWorks extends CabalShell {
    CabalWorks(CabalPlan plan,BlockPos base,Rotation r){super(plan,base,r);}

    void gate(){
        deck(21,6);
        for(int s:SIDES){
            box(11*s,1,-5,17*s,13,3,DARK);
            box(12*s,1,-4,18*s,2,4,IRON);
            box(10*s,1,-5,10*s,9,-2,STEEL);
            for(int i=0;i<12;i++){
                int a=18+i/4;
                box(s*15,i+1,-4,s*(a-1),i+1,4,RED);
                for(int z=-4;z<=4;z++) plate(a*s,i+1,z,s>0?EAST:WEST,i,false);
                box(s*15,i+1,5,s*(a-1),i+1,5,i==2||i==10?DARK:RED);
                put(s*(a-1),i+1,5,IRON);
            }
            box(11*s,9,-5,18*s,10,-5,SEAM);
            box(11*s,10,-5,16*s,10,-5,LIGHT);
            box(9*s,0,-6,9*s,0,6,STRIPE);
        }
        box(-17,9,-5,17,13,0,STEEL);
        box(-10,9,-4,10,9,-3,SEAM);
        box(-6,9,-4,6,9,-4,LIGHT);
        box(-19,14,-5,19,14,4,SEAM);
        box(-20,15,-5,20,15,5,RED);
        box(-19,16,-4,19,16,4,STEEL);
        box(-11,17,-3,11,17,3,DARK);
        box(-9,18,-2,9,18,2,IRON);
        box(-15,1,1,15,13,2,DARK);
        box(-13,1,2,13,12,2,AIR);
        hatch(G,0,1,3,SOUTH,0);
        box(-9,1,1,9,8,1,AIR);
    }

    // C02 and C08 have different roof trusses, service levels and heavy-gate magazines.
    void hall(boolean cargo){
        int w=cargo?22:18, inner=w-2;
        deck(w,13);
        for(int s:SIDES){
            box(s*(w-3),1,-11,s*(w-2),13,11,STEEL);
            box(s*(w-1),1,-11,s*(w-1),3,11,DARK);
            box(s*(w-1),5,-9,s*(w-1),11,9,RED);
            box(s*(w-1),9,-9,s*(w-1),9,9,SEAM);
            for(int z=-10;z<=8;z+=18){
                box(s*(w-1),1,z,s*(w-1),13,z+2,IRON);
                for(int i=0;i<12;i++) for(int j=z;j<=z+2;j++)
                    plate(s*w,1+i,j,s>0?EAST:WEST,i%4,i<4);
            }
            box(s*inner,1,-9,s*inner,2,8,DARK);
            box(s*(w-4),12,-10,s*(w-4),13,10,DARK);
            box(s*(w-4),12,-8,s*(w-4),12,8,LIGHT);
            box(s*9,0,-12,s*9,0,13,IRON);
        }
        box(-inner,1,-12,inner,13,-10,STEEL);
        box(-inner,1,10,inner,13,12,DARK);
        box(-inner,14,-11,inner,14,11,STEEL);
        for(int s:SIDES){
            box(s*5,13,-9,s*6,13,9,DARK);
            box(s*5,13,-7,s*5,13,7,LIGHT);
            box(10*s,1,9,10*s,10,9,DARK);
            box(10*s,3,9,10*s,8,9,LIGHT);
        }
        for(int s:SIDES){
            box(11*s,1,12,(w-2)*s,12,12,RED);
            box(11*s,2,13,(w-3)*s,3,13,STEEL);
            box(11*s,4,13,12*s,12,13,IRON);
            box(13*s,4,13,(w-3)*s,9,13,RED);
            box(13*s,9,13,(w-3)*s,9,13,SEAM);
            box(11*s,11,13,(w-2)*s,12,13,RED);
            box(s*(w-4),1,-9,s*(w-4),3,-8,DARK);
            box(s*(w-4),1,-8,s*(w-4),2,-8,IRON);
            box(s*8,1,-10,s*9,12,-9,DARK);
            box(s*8,6,-9,s*8,10,-9,IRON);
        }
        box(-10,11,12,10,12,13,STEEL);
        box(-8,11,13,8,11,13,SEAM);
        box(-5,11,13,5,11,13,LIGHT);
        box(-inner,13,12,inner,13,13,SEAM);
        if(cargo){
            // Keep both lateral pockets behind the jambs and the two roof spans above the cranes.
            for(int s:SIDES){
                for(int i=0;i<4;i++) box(s*(2+i),15+i,-11,s*(20-i),15+i,11,i==0?DARK:RED);
                box(s*7,19,-10,s*15,19,10,STEEL);
                box(s*9,19,-8,s*13,19,8,SEAM);
                box(s*7,13,-9,s*8,13,9,DARK);
                box(s*7,13,-8,s*7,13,8,LIGHT);
                for(int z=-6;z<=6;z+=6) pallet(s*18,z,3);
            }
            hatch(HA,0,1,11,SOUTH,1);
        } else {
            // The raised leaf disappears into the deep stepped head over the front bay.
            box(-11,15,8,11,17,12,STEEL);
            for(int i=0;i<3;i++) box(-15+i,15+i,-10,15-i,14+i+1,7,RED);
            box(-14,14,11,14,16,13,RED);
            box(-13,17,10,13,17,12,DARK);
            box(-11,18,-9,11,18,11,STEEL);
            for(int s:SIDES){
                box(s*7,19,-8,s*9,19,7,DARK);
                box(s*7,19,-7,s*8,19,6,IRON);
            }
            hatch(HB,0,1,11,SOUTH,1);
            // Separate side spine and stair, entirely outside the 23 x 15 x 11 assembly area.
            box(12,1,-9,15,14,9,AIR);
            box(12,15,-9,15,15,9,STEEL);
            box(15,14,3,15,14,8,LIGHT);
            box(12,9,-8,16,9,1,DARK);
            for(int i=0;i<9;i++) for(int x=12;x<=14;x++){
                if(i>0) box(x,1,9-i,x,i,9-i,STEEL);
                stair(x,1+i,9-i,NORTH);
            }
            box(11,10,-7,11,10,-2,IRON);
            box(15,9,-3,18,9,3,IRON);
            box(15,10,-5,17,14,5,STEEL);
            box(15,10,-2,18,13,2,AIR);
            bulkhead(17,10,0,EAST,S);
            bulkhead(-17,1,0,WEST,M);
            box(-15,1,-1,-15,4,1,AIR);
        }
        bulkhead(0,1,-11,NORTH,W);
    }

    void bunker(){
        deck(22,9);
        // Recess the light ring two courses inside a stepped arch on both sides.
        for(int z=-9;z<=9;z++){
            int depth=Math.abs(z);
            int r=depth>=7?12:depth>=5?14:16;
            for(int y=1;y<=25;y++){
                int dy=y-5;
                int half=(int)Math.sqrt(Math.max(0,r*r-dy*dy));
                int outer= y<=9 ? 20 : Math.max(6,(int)Math.round(Math.sqrt(21*21-dy*dy)));
                if(depth==9) outer-=2;
                for(int x=-outer;x<=outer;x++){
                    if(half>0 && Math.abs(x)<=half) continue;
                    int a=Math.abs(x);
                    var block=depth==9?DARK:STEEL;
                    if(depth==7 && (half>0 && a==half+1 || y==r+5 && a<=2)) block=LIGHT;
                    if(depth==9 && a>=outer-1) block=IRON;
                    if(depth==8 && a>=outer-1 || depth<8 && y>=19 && a>=outer-1) block=RED;
                    if(depth<=7 && y==25) block=DARK;
                    put(x,y,z,block);
                }
            }
        }
        for(int s:SIDES){
            box(17*s,1,-9,21*s,3,9,DARK);
            box(17*s,4,-9,19*s,12,9,RED);
            box(17*s,13,-9,19*s,13,9,IRON);
            for(int i=0;i<8;i++) for(int z=-9;z<=9;z++){
                int a=21-i/4;
                if(a>20) put(20*s,i+4,z,RED);
                plate(a*s,i+4,z,s>0?EAST:WEST,i,true);
            }
        }
        // Measured disc envelope extends to x=-30.83 at both ends of the animation.
        // A lower asymmetric side housing covers the swing without enlarging the clear bore.
        for(int x=18;x<=32;x++){
            int top=19-Math.max(0,x-20);
            for(int z=-6;z<=6;z++){
                if(x>22){
                    var foot=p(-x,0,z);
                    int bottom=plan.ground(foot)-base.getY();
                    CabalPlan.require(bottom>=-4&&bottom<=0,foot,"侧舱地面超出甲板高差");
                    if(bottom<0)box(-x,bottom,z,-x,-1,z,DARK);
                    put(-x,0,z,DARK);
                }
                int side=Math.abs(z);
                if(side>=4 || x==32 || x<=21) {
                    box(-x,1,z,-x,top-2,z,side==6?DARK:STEEL);
                    if(side==6 && top>9) box(-x,4,z,-x,top-5,z,RED);
                }
                box(-x,top-1,z,-x,top,z,side==6?IRON:RED);
            }
        }
        hatch(R,0,1,0,SOUTH,0);
    }
}