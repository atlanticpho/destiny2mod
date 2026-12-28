import com.atlanticpho.destiny2mod.client.render.armor.ClothSimulation;
import com.google.gson.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.nio.file.*;
import java.util.*;

public class ClothChecks {
    static void check(boolean ok,String message){if(!ok)throw new AssertionError(message);}
    public static void main(String[] args)throws Exception {
        int count=0;
        Path resources=Path.of("src/main/resources/assets/destiny2mod/armor_models");
        try(var files=Files.walk(resources)){
            for(var file:files.filter(p->p.toString().endsWith(".json")).toList()){
                var model=JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                if(!model.has("cloth"))continue;
                for(var panel:model.getAsJsonArray("cloth")){
                    var json=panel.getAsJsonObject();
                    String id=json.get("id").getAsString();
                    check(model.getAsJsonArray("batches").asList().stream().map(JsonElement::getAsJsonObject)
                        .anyMatch(b->b.has("cloth")&&b.get("cloth").getAsString().equals(id)),"Unbound panel "+file+" "+id);
                    int rows=json.get("rows").getAsInt(),cols=json.get("cols").getAsInt();var rest=new ArrayList<Vector3f>();
                    for(var n:json.getAsJsonArray("nodes")){var v=n.getAsJsonArray();rest.add(new Vector3f(v.get(0).getAsFloat(),v.get(1).getAsFloat(),v.get(2).getAsFloat()));}
                    var sim=new ClothSimulation(rows,cols,json.get("closed").getAsBoolean(),rest);
                    for(int frame=0;frame<1500;frame++) {
                        double time=frame/60.;float yaw=frame<300?0:(float)Math.sin(time*2)*2.5f,roll=frame>800&&frame<980?(float)(time*6):0;
                        var matrix=new Matrix4f().translation(0,1.41f,0).rotateY(yaw).rotateZ(roll).scale(-.9375f,-.9375f,.9375f);
                        var move=frame>100&&frame<600?new Vector3f(.01f,0,0):new Vector3f();
                        sim.update(time,move,matrix,List.of(new ClothSimulation.Capsule(new Vector3f(0,.6f,0),new Vector3f(0,1.3f,0),.18f)),new Vector3f(-.6f,0,.15f),false);
                        for(int i=0;i<rest.size();i++){
                            var point=sim.positions()[i];check(point.isFinite(),"Non-finite cloth after twist/roll");
                            check(point.distance(new Vector3f(rest.get(i)).mulPosition(matrix))<1.2f,"Unbounded cloth displacement");
                            if(i<cols)check(point.distance(new Vector3f(rest.get(i)).mulPosition(matrix))<1e-5f,"Detached top seam");
                        }
                        if(frame==500){var copy=new Vector3f(sim.positions()[cols+1]);sim.update(time,move,matrix,List.of(),new Vector3f(),false);check(copy.equals(sim.positions()[cols+1]),"Duplicate render integrated twice");}
                    }
                    var reset=new Matrix4f().translation(0,1.41f,0).scale(-.9375f,-.9375f,.9375f);
                    sim.update(100,new Vector3f(100,0,0),reset,List.of(),new Vector3f(),false);
                    for(int i=0;i<rest.size();i++)check(sim.positions()[i].distance(new Vector3f(rest.get(i)).mulPosition(reset))<1e-6,"Teleport reset");
                    Vector3f[][] settled=new Vector3f[3][];int run=0;
                    for(int fps:new int[]{30,60,144}){
                        var test=new ClothSimulation(rows,cols,json.get("closed").getAsBoolean(),rest);
                        for(int frame=0;frame<=fps*7;frame++){
                            double t=frame/(double)fps;float yaw=t<3?(float)Math.sin(t*3)*1.5f:0;
                            var m=new Matrix4f().translation(0,1.41f,0).rotateY(yaw).scale(-.9375f,-.9375f,.9375f);
                            test.update(t,new Vector3f(),m,List.of(),new Vector3f(),false);
                            if(frame>fps*6)for(int i=cols;i<rest.size();i++)check(test.positions()[i].distance(new Vector3f(rest.get(i)).mulPosition(m))<.4f,"Failed to settle after stop at "+fps+" FPS");
                        }
                        settled[run++]=Arrays.stream(test.positions()).map(Vector3f::new).toArray(Vector3f[]::new);
                    }
                    for(int i=0;i<rest.size();i++)for(int f=1;f<3;f++)check(settled[0][i].distance(settled[f][i])<.06f,"Frame-rate-dependent settling");
                    count++;
                }
            }
        }
        check(count>=22,"Missing wearable panels");
        var p=new Vector3f(0,0,0);ClothSimulation.collide(p,new ClothSimulation.Capsule(new Vector3f(0,-1,0),new Vector3f(0,1,0),.2f));check(Math.abs(p.length()-.2)<1e-6,"Capsule collision");
        System.out.println("PASS: "+count+" cloth cages; pinned seams, " + count*1500 + " movement/twist/roll frames, duplicate passes, capsule collision and teleport reset");
    }
}
