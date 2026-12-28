package com.atlanticpho.destiny2mod.client.animation.statemachine;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Golden's original selected body/5/10/41/42/47 controls in one source space.
 * Selection, elapsed time, actual directions and ADS inputs belong to the
 * caller. This class neither chooses a pose from a gun type nor edits Euler
 * body channels after the original rig has run. */
public final class NativeHunterGoldenBodyControls {
    private record Curve(NativeControlClip data,int accepted,int frames) {
        NativeControlCompositor.Sample frame(float frame){return data.sample(frames<=1?0:Math.clamp(frame/(frames-1),0,1),accepted);}
    }
    private record Layer(int id,String clip,float weight) {}
    private record Look(int id,String clip,NativeCurrentBodyPoseSpace space) {}
    private record Coordinate(String clip,float[] axis) {
        List<NativeControlCompositor.Source> sample(float value,Curve curve){
            if(!Float.isFinite(value))throw new IllegalArgumentException("Missing actual Golden sprint 1:61 input");
            value=Math.clamp(value,axis[0],axis[axis.length-1]);int upper=0;
            while(upper<axis.length-1&&axis[upper]<value)upper++;
            if(upper==0||axis[upper]==value)return List.of(new NativeControlCompositor.Source(curve.frame(upper),1));
            int lower=upper-1;float weight=(value-axis[lower])/(axis[upper]-axis[lower]);
            return List.of(new NativeControlCompositor.Source(curve.frame(lower),1-weight),new NativeControlCompositor.Source(curve.frame(upper),weight));
        }
    }
    private record Route(String primary,List<Layer> layers,List<Look> look,Coordinate coordinate) {}
    public record Sample(float[][] controls,int bank,float sourceFrame,float adsPhase,float adsWeight,
                         float yaw,float pitch,List<Integer> layerIds) {}
    private final Map<String,Curve> curves=new HashMap<>();
    private final Map<Integer,Route> routes=new HashMap<>();
    private final Map<String,Curve> actions=new HashMap<>();
    private final JsonObject schema;
    private final NativeCurrentBodyRig rig;
    private final float[][] rest;
    private final int weaponParent;
    private final double[] locator;

    public NativeHunterGoldenBodyControls(JsonObject source){
        schema=source.getAsJsonObject("rig");rig=NativeCurrentBodyRig.fromJson(schema);rest=rig.rest();
        weaponParent=source.get("weapon_parent").getAsInt();locator=new double[8];
        for(int i=0;i<8;i++)locator[i]=source.getAsJsonArray("weapon_locator").get(i).getAsDouble();
        for(var entry:source.getAsJsonObject("curves").entrySet()){
            var curve=entry.getValue().getAsJsonObject();curves.put(entry.getKey(),new Curve(new NativeControlClip(curve),
                curve.get("accepted_controls").getAsInt(),curve.get("source_frames").getAsInt()));
        }
        if(source.has("actions"))for(var entry:source.getAsJsonObject("actions").entrySet()){
            var row=entry.getValue().getAsJsonObject();var curve=curves.get(row.get("source_clip").getAsString());
            actions.put(entry.getKey(),curve);
        }
        for(var entry:source.getAsJsonObject("routes").entrySet()){
            int bank=Integer.parseInt(entry.getKey());var row=entry.getValue().getAsJsonObject();
            var layers=new ArrayList<Layer>();var look=new ArrayList<Look>();
            for(var element:row.getAsJsonArray("layers")){
                var layer=element.getAsJsonObject();int id=layer.get("id").getAsInt();
                if(id!=47&&layer.get("effective_weight").getAsFloat()<=.0001f)continue;
                layers.add(new Layer(id,layer.get("source_clip").getAsString(),id==47?0:layer.get("effective_weight").getAsFloat()));
            }
            for(var element:row.getAsJsonArray("look_layers")){
                var layer=element.getAsJsonObject();int id=layer.get("layer_id").getAsInt();
                look.add(new Look(id,layer.get("clip").getAsString(),new NativeCurrentBodyPoseSpace(layer)));
            }
            Coordinate coordinate=null;
            if(row.has("coordinate_layer")){
                var selected=row.getAsJsonObject("coordinate_layer");var points=selected.getAsJsonArray("source_axis");float[] axis=new float[points.size()];
                for(int i=0;i<axis.length;i++)axis[i]=points.get(i).getAsFloat();
                coordinate=new Coordinate(selected.get("clip").getAsString(),axis);
            }
            routes.put(bank,new Route(row.get("primary").getAsString(),layers,look,coordinate));
        }
    }
    public boolean supports(int bank){return routes.containsKey(bank);}
    public NativeCurrentBodyRig rig(){return rig;}
    public JsonObject schema(){return schema.deepCopy();}
    public int weaponParent(){return weaponParent;}
    public double[] locator(){return locator.clone();}
    public boolean supportsAction(String clip){return actions.containsKey(clip);}
    /** The original sparse additive controls consume the selected body controls
     * before either rig or auxiliary solve. No completed MC Euler delta enters. */
    public Sample action(Sample base,String clip,float elapsedTicks,float weight){
        var curve=actions.get(clip);if(curve==null)throw new IllegalArgumentException("Foreign Golden action");
        if(!Float.isFinite(elapsedTicks)||!Float.isFinite(weight))throw new IllegalArgumentException("Nonfinite Golden action");
        var controls=NativeControlCompositor.composeCurrent(rest,base.controls(),List.of(
            new NativeControlCompositor.Layer(0,Math.clamp(weight,0,1),List.of(new NativeControlCompositor.Source(curve.frame(elapsedTicks*1.5f),1)))));
        return new Sample(controls,base.bank(),base.sourceFrame(),base.adsPhase(),base.adsWeight(),base.yaw(),base.pitch(),base.layerIds());
    }
    public float adsEndTicks(){return (curves.get("80A8A724").frames-1)*(20f/30f);}
    /** ADS is the original normalized 1:19 clock, not the camera's draw delta. */
    public Sample sample(int bank,float elapsedTicks,float adsPhase,float adsWeight,float yaw,float pitch){
        return sample(bank,elapsedTicks,adsPhase,adsWeight,yaw,pitch,Float.NaN);
    }
    public Sample sample(int bank,float elapsedTicks,float adsPhase,float adsWeight,float yaw,float pitch,float sprintCoordinate){
        var route=routes.get(bank);if(route==null)return null;
        Curve base=curves.get(route.primary);float sourceFrame=Math.clamp(elapsedTicks*1.5f,0,base.frames-1);
        float phase=base.frames<=1?0:sourceFrame/(base.frames-1);
        var layers=new ArrayList<NativeControlCompositor.Layer>();var ids=new ArrayList<Integer>();
        layers.add(new NativeControlCompositor.Layer(0,1,List.of(new NativeControlCompositor.Source(base.frame(sourceFrame),1))));ids.add(0);
        for(var layer:route.layers){
            var curve=curves.get(layer.clip);float weight=layer.id==47?Math.clamp(adsWeight,0,1):layer.weight;
            if(weight<=.0001f)continue;
            float frame=(layer.id==47?Math.clamp(adsPhase,0,1):phase)*(curve.frames-1);
            layers.add(new NativeControlCompositor.Layer(layer.id,weight,List.of(new NativeControlCompositor.Source(curve.frame(frame),1))));ids.add(layer.id);
        }
        for(var layer:route.look){
            var selected=layer.space.sample(yaw,pitch);var sources=new ArrayList<NativeControlCompositor.Source>(selected.size());var curve=curves.get(layer.clip);
            for(var point:selected)sources.add(new NativeControlCompositor.Source(curve.frame(point.frame()),point.weight()));
            layers.add(new NativeControlCompositor.Layer(layer.id,1,sources));ids.add(layer.id);
        }
        if(route.coordinate!=null){
            var selected=route.coordinate;layers.add(new NativeControlCompositor.Layer(32,1,selected.sample(sprintCoordinate,curves.get(selected.clip))));ids.add(32);
        }
        ids.sort(Integer::compareTo);
        return new Sample(NativeControlCompositor.composeCurrent(rest,layers),bank,sourceFrame,adsPhase,adsWeight,yaw,pitch,List.copyOf(ids));
    }
}
