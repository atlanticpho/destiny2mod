package com.atlanticpho.destiny2mod.client.render;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Read only the exact three short attributes emitted by Iris's BufferBuilder.
 * No Iris dependency is loaded when this optional API cannot be resolved. */
public final class IrisEntityVertexContext {
    public record Snapshot(short entity,short blockEntity,short item) {}
    private static final class Access {
        final MethodHandle entity,blockEntity,item;

        Access() throws ReflectiveOperationException {
            Class<?> type=Class.forName("net.irisshaders.iris.uniforms.CapturedRenderingState");
            Object state=type.getField("INSTANCE").get(null);
            entity=getter(type,state,"getCurrentRenderedEntity");
            blockEntity=getter(type,state,"getCurrentRenderedBlockEntity");
            item=getter(type,state,"getCurrentRenderedItem");
        }

        private static MethodHandle getter(Class<?> type,Object state,String name) throws ReflectiveOperationException {
            var method=MethodHandles.publicLookup().unreflect(type.getMethod(name)).bindTo(state);
            return MethodHandles.explicitCastArguments(method,MethodType.methodType(short.class));
        }
    }
    private static final Access ACCESS=resolve();
    private static Snapshot last;

    private static Access resolve(){
        try{return new Access();}
        catch(ReflectiveOperationException|LinkageError|RuntimeException ignored){return null;}
    }
    private IrisEntityVertexContext() {}
    public static Snapshot capture(){
        if(ACCESS==null)return null;
        try{
            // Iris can change all three IDs between submissions. Reuse the value
            // only after reading the current state, including during shadow passes.
            short entity=(short)ACCESS.entity.invokeExact();
            short block=(short)ACCESS.blockEntity.invokeExact();
            short item=(short)ACCESS.item.invokeExact();
            Snapshot value=last;
            if(value==null||entity!=value.entity||block!=value.blockEntity||item!=value.item)
                last=value=new Snapshot(entity,block,item);
            return value;
        }catch(Throwable failure){
            if(failure instanceof Error error && !(error instanceof LinkageError))throw error;
            return null;
        }
    }
}
