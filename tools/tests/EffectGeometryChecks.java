import com.atlanticpho.destiny2mod.client.effects.EffectGeometry;
import java.nio.file.*;
import java.util.*;

public class EffectGeometryChecks {
    static int checks;
    static void require(boolean ok,String message){checks++;if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception{
        StringBuilder export=new StringBuilder("{\"profiles\":[");boolean first=true;
        for(var shape:EffectGeometry.Shape.values()){
            final int[] count={0};double[] lo={1e9,1e9,1e9},hi={-1e9,-1e9,-1e9};StringBuilder mesh=new StringBuilder();
            for(double t:new double[]{-1,0,.01,.15,.45,.85,.999,1,Double.NaN}){
                final int[] at={0};
                EffectGeometry.emit(shape,t,1,1789,2,32,(a,b,c,d,color)->{
                    at[0]++;require(Float.isFinite(color.alpha())&&color.alpha()>=0&&color.alpha()<=1,"alpha");
                    for(var p:List.of(a,b,c,d)){
                        require(Double.isFinite(p.x()+p.y()+p.z()),"finite vertices");require(Math.abs(p.x())+Math.abs(p.y())+Math.abs(p.z())<12,"bounded mesh");
                        double[] v={p.x(),p.y(),p.z()};for(int i=0;i<3;i++){lo[i]=Math.min(lo[i],v[i]);hi[i]=Math.max(hi[i],v[i]);}
                    }
                });
                if(t<0||t==0||t>=.999||Double.isNaN(t))require(at[0]==0,"no geometry outside lifetime");
                else require(at[0]>0&&at[0]<=1500,"bounded positive quad count");
                count[0]+=at[0];
            }
            for(int i=0;i<3;i++)require(hi[i]-lo[i]>.1,"actual three-dimensional extent "+shape);
            EffectGeometry.emit(shape,.24,1,1789,2,32,(a,b,c,d,color)->{
                if(mesh.length()>0)mesh.append(',');mesh.append('[');
                for(var p:List.of(a,b,c,d))mesh.append(String.format(Locale.ROOT,"[%.6f,%.6f,%.6f],",p.x(),p.y(),p.z()));
                mesh.append(String.format(Locale.ROOT,"[%.4f,%.4f,%.4f,%.4f]]",color.r(),color.g(),color.b(),color.alpha()));
            });
            if(!first)export.append(',');first=false;export.append("{\"name\":\"").append(shape).append("\",\"quads\":[").append(mesh).append("]}");
            System.out.println(shape+" validated, sampled quads="+count[0]);
        }
        require(EffectGeometry.shape("barrier_edge")==null,"leave barrier attachment alone");
        require(EffectGeometry.shape("chain_flash")==null,"preserve accent emitters");
        export.append("]}");if(args.length>0)Files.writeString(Path.of(args[0]),export.toString());
        System.out.println("PASS "+checks+" effect geometry checks");
    }
}
