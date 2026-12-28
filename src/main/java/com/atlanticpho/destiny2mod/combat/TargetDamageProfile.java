package com.atlanticpho.destiny2mod.combat;

import java.util.Map;
import java.util.Set;

/** Target response before MC perks, range and light scaling. Values require a
 * separately evidenced source profile; weapon translation columns alone are insufficient.
 * MC health units per source unit are explicit and applied exactly once.
 */
public record TargetDamageProfile(int schema, String provenance, String source_version,
                                  Map<String,Response> targets) {
    public record Response(float body, float precision, float blast) {
        public Response {
            if(!finite(body)||!finite(precision)||!finite(blast)||body<=0||precision<=0)
                throw new IllegalArgumentException("Invalid target damage response");
        }
    }
    public TargetDamageProfile {
        if(schema!=1||provenance==null||provenance.isBlank()||source_version==null||source_version.isBlank()
            ||targets==null||!targets.keySet().equals(Set.of("player","minor","major","ultra","boss")))
            throw new IllegalArgumentException("Incomplete target damage profile");
        targets=Map.copyOf(targets);
    }
    public float impact(String target,boolean precisionHit,float unitScale,float modifier){
        requireModifier(modifier);var row=targets.get(target);
        if(row==null)throw new IllegalArgumentException("Unmapped target "+target);
        return convert(precisionHit?row.precision:row.body,unitScale,modifier);
    }
    public float blast(String target,float unitScale,float modifier){
        requireModifier(modifier);var row=targets.get(target);
        if(row==null)throw new IllegalArgumentException("Unmapped target "+target);
        return convert(row.blast,unitScale,modifier);
    }
    private static float convert(float amount,float unitScale,float modifier){
        if(!Float.isFinite(unitScale)||unitScale<=0)throw new IllegalArgumentException("Missing unified damage unit scale");
        double result=(double)amount*unitScale*modifier;
        if(!Double.isFinite(result)||result>Float.MAX_VALUE)throw new IllegalArgumentException("Non-finite converted damage");
        return (float)result;
    }
    private static boolean finite(float v){return Float.isFinite(v)&&v>=0;}
    private static void requireModifier(float v){if(!finite(v))throw new IllegalArgumentException("Invalid damage modifier");}
}
