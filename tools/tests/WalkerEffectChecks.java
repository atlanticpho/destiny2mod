import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.*;
import com.atlanticpho.destiny2mod.client.effects.WalkerEffectGeometry;
import java.nio.file.*;
import java.util.*;

public class WalkerEffectChecks {
    static int quads; static StringBuilder json;
    static Sink check = (a,b,c,d,t)-> {
        quads++;
        for(Point p:List.of(a,b,c,d))if(!Double.isFinite(p.x()+p.y()+p.z()))throw new AssertionError("nonfinite");
        if(t.alpha()<0||t.alpha()>1)throw new AssertionError("alpha");
    };
    static void emit(double t,double amount,double distance,Sink out) {
        for(int side:new int[]{-1,1})WalkerEffectGeometry.engine(t,amount,distance,759,
                new Point(side*4/16.0,(33.5-35.6)/16,1/16.0),3.56/16,6.2/16,out);
        for(int i=0;i<6;i++)WalkerEffectGeometry.legCharge(t,amount,distance,759+i,new Point(0,0,0),new Point(1.08,-.086,-.29),.24,out);
    }
    static Sink export(String bone) {return (a,b,c,d,t)-> {
        if(json.length()>1)json.append(',');json.append("{\"bone\":\"").append(bone).append("\",\"color\":[")
            .append(t.r()).append(',').append(t.g()).append(',').append(t.b()).append(',').append(t.alpha()).append("],\"v\":[");
        int i=0;for(Point p:List.of(a,b,c,d)){if(i++>0)json.append(',');json.append('[').append(p.x()).append(',').append(p.y()).append(',').append(p.z()).append(']');}
        json.append("]}");
    };}
    public static void main(String[] args)throws Exception {
        for(double off:new double[]{0,-1,Double.NaN}){quads=0;emit(1,off,0,check);if(quads!=0)throw new AssertionError("off emitted");}
        for(double far:new double[]{80,81,-1,Double.NaN,Double.POSITIVE_INFINITY}){quads=0;emit(1,1,far,check);if(quads!=0)throw new AssertionError("cull emitted");}
        int[] totals=new int[3];int j=0;
        for(double d:new double[]{10,40,65}){quads=0;emit(.3,1,d,check);totals[j++]=quads;}
        if(!(totals[0]<=800&&totals[0]>totals[1]&&totals[1]>totals[2]))throw new AssertionError("LOD/budget");
        for(int i=0;i<200;i++)emit(i*.013,(i%11)/10.,20,check);
        Path out=Path.of(args[0]);Files.createDirectories(out);
        String first=null;
        for(int f=0;f<96;f++){
            double t=f/24.;json=new StringBuilder("[");
            for(int side:new int[]{-1,1})WalkerEffectGeometry.engine(t,1,10,759,new Point(side*.25,-2.1/16,1/16.),3.56/16,6.2/16,export("engine_core"));
            WalkerEffectGeometry.legCharge(t,1,10,759,new Point(0,0,0),new Point(17.336/16,-1.368/16,-4.648/16),.24,export("leg_left_front_upper"));
            String s=json.append(']').toString();if(f==0)first=s;if(f==12&&s.equals(first))throw new AssertionError("static effect");
            Files.writeString(out.resolve(String.format("fx_%03d.json",f)),s);
        }
        System.out.println("PASS: off/cull, finite vertices, alpha, time animation, LOD. Whole Walker maximum quads near/mid/far="+Arrays.toString(totals));
    }
}
