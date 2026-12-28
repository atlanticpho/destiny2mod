package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.Map;

/** Build per-lane material bindings once. Only live inputs are read during a draw. */
public final class NativeSkillTfxRegisters {
    private interface Scalar { float read(Map<String,float[]> providers); }
    private record Constant(float value) implements Scalar {
        public float read(Map<String,float[]> providers){return value;}
    }
    private record Write(int offset, Scalar source) {}
    record Stage(String uniform,float[] initial,Write[] writes){
        float[] bind(Map<String,float[]> providers){
            if(writes.length==0)return initial;
            float[] values=initial.clone();
            for(var write:writes)values[write.offset()]=write.source().read(providers);
            return values;
        }
    }
    record Profile(Map<String,SourceStage> stages) {}
    record SourceStage(String material_uniform,float[][] source_static_rows,JsonObject[] live_tfx_outputs) {}

    static Stage[] prepare(Profile profile,Map<String,Integer> uniforms){
        var stages=new java.util.ArrayList<Stage>(profile.stages.size());
        for(var stage:profile.stages.values()){
            String name=stage.material_uniform;
            Integer rows=uniforms.get(name);if(rows==null)continue;
            var initial=new float[rows*4];
            for(int i=0;i<rows;i++)System.arraycopy(stage.source_static_rows[i],0,initial,i*4,4);
            var lanesByOffset=new Scalar[initial.length];
            for(var output:stage.live_tfx_outputs){
                int base=output.get("row").getAsInt()*4;
                if(output.get("type").getAsString().equals("mat4")){
                    for(var row:output.getAsJsonObject("live_matrix_rows").entrySet()){
                        int start=Integer.parseInt(row.getKey())*4;
                        for(var lane:row.getValue().getAsJsonArray()){
                            int index=start+lane.getAsInt();
                            if(base+index<initial.length)lanesByOffset[base+index]=laneSource(output.getAsJsonObject("expression"),index);
                        }
                    }
                }else for(var lane:output.getAsJsonArray("live_lanes")){
                    int index=lane.getAsInt();
                    if(base+index<initial.length)lanesByOffset[base+index]=laneSource(output.getAsJsonObject("lane_expressions").getAsJsonObject(Integer.toString(index)),0);
                }
            }
            int count=0;
            for(int i=0;i<lanesByOffset.length;i++){
                var sourceLane=lanesByOffset[i];
                if(sourceLane instanceof Constant fixed){initial[i]=fixed.value();lanesByOffset[i]=null;}
                else if(sourceLane!=null)count++;
            }
            var writes=new Write[count];
            int at=0;
            for(int i=0;i<lanesByOffset.length;i++)if(lanesByOffset[i]!=null)writes[at++]=new Write(i,lanesByOffset[i]);
            stages.add(new Stage(name,initial,writes));
        }
        return stages.toArray(Stage[]::new);
    }

    private static Scalar laneSource(JsonObject node,int lane){
        String op=node.get("op").getAsString();
        if(op.equals("input")){
            var kind=node.get("kind").getAsString();
            String key=node.has("key")?(kind.equals("object_channel")?node.get("key").getAsString():kind+":"+node.get("key").getAsString())
                :node.get("extern").getAsInt()+":"+node.get("index").getAsInt()+":"+kind;
            return inputs->inputs.get(key)[lane];
        }
        if(op.equals("constant"))return new Constant(node.getAsJsonArray("value").get(lane).getAsFloat());
        if(op.equals("swizzle"))return laneSource(node.getAsJsonObject("arg"),node.getAsJsonArray("components").get(lane).getAsInt());
        if(op.equals("negate")){
            var value=laneSource(node.getAsJsonObject("arg"),lane);
            return inputs->-value.read(inputs);
        }
        var args=node.getAsJsonArray("args");
        if(op.equals("merge")){
            int count=node.get("count").getAsInt();
            return lane<count?laneSource(args.get(0).getAsJsonObject(),lane):laneSource(args.get(1).getAsJsonObject(),lane-count);
        }
        var a=laneSource(args.get(0).getAsJsonObject(),lane);
        var b=laneSource(args.get(1).getAsJsonObject(),lane);
        return switch(op){
            case "add"->inputs->a.read(inputs)+b.read(inputs);
            case "subtract"->inputs->a.read(inputs)-b.read(inputs);
            case "multiply"->inputs->a.read(inputs)*b.read(inputs);
            case "divide"->inputs->a.read(inputs)/b.read(inputs);
            case "min"->inputs->Math.min(a.read(inputs),b.read(inputs));
            case "max"->inputs->Math.max(a.read(inputs),b.read(inputs));
            default->throw new IllegalArgumentException("Unsupported material expression "+op);
        };
    }
    private NativeSkillTfxRegisters(){}
}
