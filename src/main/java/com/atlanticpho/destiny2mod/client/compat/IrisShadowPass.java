package com.atlanticpho.destiny2mod.client.compat;

/** Optional Iris runtime query; no compile-time dependency or pack-name test. */
public final class IrisShadowPass {
    private static boolean resolved;
    private static java.lang.reflect.Method query;
    private IrisShadowPass(){}
    public static boolean active(){
        if(!resolved){

            try{query=Class.forName("net.irisshaders.iris.shadows.ShadowRenderingState")
                .getMethod("areShadowsCurrentlyBeingRendered");}
            catch(ClassNotFoundException ignored){}
            catch(ReflectiveOperationException error){throw new IllegalStateException("Cannot resolve Iris shadow state",error);}
            resolved=true;
        }
        if(query==null)return false;
        try{return (boolean)query.invoke(null);}
        catch(ReflectiveOperationException error){throw new IllegalStateException("Cannot read Iris shadow state",error);}
    }
}
