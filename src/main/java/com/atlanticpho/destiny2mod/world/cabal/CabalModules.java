package com.atlanticpho.destiny2mod.world.cabal;

import com.atlanticpho.destiny2mod.building.door.DoorType;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Rotation;
import static net.minecraft.core.Direction.*;

import static com.atlanticpho.destiny2mod.world.cabal.CabalShell.*;
import static com.atlanticpho.destiny2mod.world.cabal.CabalPlan.require;

/** Module centres use terrain X/Z. All coordinates and elevations returned to callers are world-space. */
public final class CabalModules {
    private CabalModules(){}
    public enum Piece {
        GATE(21,6,18), HANGAR(18,13,19), COMMAND(11,10,35), SUPPLY(10,9,18),
        FREIGHT(22,13,19), TUNNEL(22,9,25);
        final int w,d,h;
        Piece(int w,int d,int h){this.w=w;this.d=d;this.h=h;}
    }
    public record Port(DoorType type,BlockPos root,Direction face){}
    public record Placement(List<BlockPos> decks,List<Port> doors,int blocks){}
    private static final class Layout {
        final CabalPlan plan;
        final BlockPos anchor;
        final Rotation r;
        Layout(ServerLevel level,BlockPos pos,Rotation rotation){
            plan=new CabalPlan(level);anchor=pos;r=rotation;
        }
        BlockPos add(Piece kind,int x,int z){
            var pos=anchor.offset(new BlockPos(x,0,z).rotate(r));
            boolean flip=r.rotate(EAST).getAxis()==Direction.Axis.Z;
            BlockPos deck=plan.lot(pos,flip?kind.d:kind.w,flip?kind.w:kind.d,kind.h);
            switch(kind){
                case COMMAND -> new CabalRooms(plan,deck,r).command();
                case SUPPLY -> new CabalRooms(plan,deck,r).supply();
                case GATE -> new CabalWorks(plan,deck,r).gate();
                case HANGAR,FREIGHT -> new CabalWorks(plan,deck,r).hall(kind==Piece.FREIGHT);
                case TUNNEL -> new CabalWorks(plan,deck,r).bunker();
            }
            return deck;
        }
        // C12 and C13: leave landings at both thresholds. Stair risers never touch one another.
        void span(BlockPos a,BlockPos b,Direction local,boolean service){
            Direction forward=r.rotate(local);
            int n=Math.abs(a.getX()-b.getX())+Math.abs(a.getZ()-b.getZ())-1;
            int delta=b.getY()-a.getY();
            require(n>=(service?4:7)&&n<=(service?24:36)&&Math.abs(delta)*2<=n-3
                    && a.relative(forward,n+1).atY(b.getY()).equals(b),a,"桥长、坡度或轴线不合");
            int radius=service?2:4;
            int[] ys=new int[n+2];
            for(int i=1;i<=n+1;i++) ys[i]=Math.round(delta*Math.clamp((i-2f)/(n-3),0f,1f));
            for(int i=1;i<=n;i++){
                var c=a.relative(forward,i);
                var frame=new CabalShell(plan,c,Rotation.NONE);
                int y=ys[i];
                Direction up=ys[i+1]>y?forward:ys[i-1]>y?forward.getOpposite():null;
                for(int j=-radius;j<=radius;j++){
                    var pos=c.relative(forward.getClockWise(),j).above(y);
                    int x=pos.getX()-c.getX(),z=pos.getZ()-c.getZ();
                    int gap=pos.getY()-plan.ground(pos);
                    require(gap>=0 && gap<=22,pos,"桥下地形冲突");
                    boolean end=i<3||i>n-2;
                    boolean rib=end||i==n/2||i==n/2+1;
                    if(Math.abs(j)==radius){
                        frame.box(x,y,z,x,y+(service?4:1),z,service?STEEL:DARK);
                        if(!service) frame.put(x,y+2,z,rib?IRON:RED);
                        if(service) frame.put(x,y+3,z,rib?IRON:DARK);
                        if(gap>0 && (end||n>22&&rib)) frame.leg(x,y,z,DARK);
                    } else if(up!=null) frame.stair(x,y,z,up);
                    else frame.put(x,y,z,Math.abs(j)==radius-1?(rib?LIGHT:IRON):STEEL);
                    if(gap>0) frame.put(x,y-1,z,Math.abs(j)==radius?RED:DARK);
                    if(service) frame.put(x,y+5,z,rib&&j==0?LIGHT:DARK);
                }
            }
        }
        void apron(BlockPos base,int start,int width){

            var shell=new CabalShell(plan,base,start<0?r.getRotated(Rotation.CLOCKWISE_180):r);
            for(int x=-width;x<=width;x++){
                int y=0;
                for(int i=1;i<=10;i++){
                    int z=Math.abs(start)+i;
                    BlockPos p=shell.p(x,y,z);
                    int height=plan.ground(p)-base.getY();
                    require(height<=y+1,p,"入口迎坡");
                    if(height==y+1) break;
                    if(height==y){
                        shell.stair(x,y,z,NORTH);
                        break;
                    }
                    shell.leg(x,y,z,DARK);
                    shell.stair(x,y,z,NORTH);
                    y--;
                    require(i<10,p,"入口悬空");
                }
            }
        }
        void landing(BlockPos base,Piece kind){
            var frame=new CabalShell(plan,base,r);
            int side=kind==Piece.COMMAND?-1:1;
            for(int i=1;i<=5;i++) for(int z=-4;z<=4;z++){
                int x=side*(kind.w+i);
                require(plan.ground(frame.p(x,0,z))<=base.getY()+7,base,"平台与山体冲突");
                frame.put(x,9,z,Math.abs(z)==3?IRON:STEEL);
                if(Math.abs(z)==4||i==5){
                    frame.put(x,10,z,DARK);
                    frame.put(x,11,z,RED);
                }
                if(i==4 && Math.abs(z)==3) frame.leg(x,9,z,DARK);
            }
        }
        Placement finish(){
            plan.apply();
            return new Placement(List.copyOf(plan.decks),List.copyOf(plan.doors),plan.blocks.size());
        }
    }

    public static Placement single(ServerLevel l,BlockPos p,Rotation r,Piece piece) {
        Layout q=new Layout(l,p,r);
        var base=q.add(piece,0,0);
        q.apron(base,piece.d,piece==Piece.COMMAND?2:4);
        if(piece==Piece.COMMAND||piece==Piece.HANGAR) q.landing(base,piece);
        if(piece!=Piece.SUPPLY) q.apron(base,-piece.d,piece==Piece.COMMAND?1:4);
        return q.finish();
    }

    /** Offsets are centre-to-centre distances. Each room has its own surveyed footing. */
    public static Placement outpost(ServerLevel l,BlockPos p,Rotation r,int front,int east,int west){
        require(front>=27&&front<=56&&east>=37&&east<=66&&west>=33&&west<=53,p,"模块间距越界");
        Layout q=new Layout(l,p,r);
        var hall=q.add(Piece.HANGAR,0,0);
        var gate=q.add(Piece.GATE,0,front);
        var tower=q.add(Piece.COMMAND,east,0);
        var stock=q.add(Piece.SUPPLY,-west,0);
        q.span(hall.relative(r.rotate(SOUTH),13),gate.relative(r.rotate(NORTH),6),SOUTH,false);
        q.span(hall.relative(r.rotate(EAST),18).above(9),tower.relative(r.rotate(WEST),11).above(9),EAST,false);
        q.span(hall.relative(r.rotate(WEST),18),stock.relative(r.rotate(EAST),10),WEST,true);
        q.apron(gate,6,6);
        q.apron(tower,10,2);
        q.apron(stock,9,4);
        q.apron(hall,-13,4);
        q.apron(tower,-10,1);
        return q.finish();
    }
    public static Placement depot(ServerLevel l,BlockPos p,Rotation r,int rear){
        require(rear>=30&&rear<=59,p,"模块间距越界");
        Layout q=new Layout(l,p,r);
        var hall=q.add(Piece.FREIGHT,0,0);
        var ring=q.add(Piece.TUNNEL,0,-rear);
        q.span(hall.relative(r.rotate(NORTH),13),ring.relative(r.rotate(SOUTH),9),NORTH,false);
        q.apron(hall,13,6);
        q.apron(ring,-9,4);
        return q.finish();
    }
}