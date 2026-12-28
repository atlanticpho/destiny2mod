package com.atlanticpho.destiny2mod.client.render;

import java.lang.reflect.Field;
import java.util.List;

/** Isolated smoke source-set only. This tests the authored consumers of two external inputs. */
public final class SolarMortarInputsProbe {
    private static final Field CONTACTS;
    static {
        try {
            CONTACTS=NativeArcGrenadePhases.class.getDeclaredField("contacts");
            CONTACTS.setAccessible(true);
        }catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
    }
    public static void sample(int age,boolean controlled){
        try{
            for(Object it:(List<?>)CONTACTS.get(null)){
                var phase=(NativeArcGrenadePhases.Phase)it;
                var actor=phase.particles;
                if(actor==null||actor.sequence!=0x80C3CB7D)continue;
                float value=controlled&&age>=30&&age<70?1:0;
                if(controlled)phase.mortar.inputs(value,value);
                if(age%5==0&&age<78)System.out.println("[SolarControlled] age="+age+" controlled="+controlled+" parent="+phase.mortar.visibility()+" actor="+actor.works.keySet());
                for(var child:phase.children){
                    var shot=child.particles;
                    if(shot==null||shot.sequence!=0x80C3CBBB)continue;
                    
                    if(age%5==0&&age<78)System.out.println("[SolarControlled] age="+age+" controlled="+controlled+" switch="+phase.mortar.shot()+" shot="+shot.works.keySet());
                }
            }
        }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
}
