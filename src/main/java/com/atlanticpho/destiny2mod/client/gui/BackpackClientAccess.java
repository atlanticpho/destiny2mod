package com.atlanticpho.destiny2mod.client.gui;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Modifier;
import java.util.*;

/** Optional-provider API binding. Discovery is confined to init/data-change preparation. */
final class BackpackClientAccess {
    private record Call(Class<?>[] parameters,boolean isStatic,MethodHandle handle) {
        boolean accepts(Object[] args){
            if(parameters.length!=args.length)return false;
            for(int i=0;i<args.length;i++)if(args[i]==null?parameters[i].isPrimitive():!box(parameters[i]).isInstance(args[i]))return false;
            return true;
        }
        boolean narrowerThan(Call other){
            boolean strict=false;
            for(int i=0;i<parameters.length;i++){
                var a=box(parameters[i]);var b=box(other.parameters[i]);
                if(!b.isAssignableFrom(a))return false;
                if(a!=b)strict=true;
            }
            return strict;
        }
        Object invoke(Object target,Object[] args){
            try{return (Object)handle.invokeExact(target,args);}
            catch(RuntimeException|Error error){throw error;}
            catch(Throwable error){throw new IllegalStateException("Backpack provider call failed",error);}
        }
    }
    private record Binding(Map<String,List<Call>> methods,Map<String,MethodHandle> fields,List<Call> constructors) {}
    private static final class State {Binding binding;}
    private static final ClassValue<State> TYPES=new ClassValue<>() {protected State computeValue(Class<?> type){return new State();}};
    private static final Map<String,Class<?>> NAMED=new HashMap<>();
    private static int preparing;
    private BackpackClientAccess(){}

    static void prepare(Runnable work){preparing++;try{work.run();}finally{preparing--;}}
    static void bind(Object target){if(target!=null)binding(target instanceof Class<?> type?type:target.getClass());}
    static Class<?> type(String name){
        var ready=NAMED.get(name);if(ready!=null)return ready;
        if(preparing==0)throw new IllegalStateException("Unbound backpack provider type: "+name);
        try{var loaded=Class.forName(name);binding(loaded);NAMED.put(name,loaded);return loaded;}
        catch(ClassNotFoundException error){throw new IllegalStateException("Unsupported backpack provider API: "+name,error);}
    }
    private static Binding binding(Class<?> type){
        var state=TYPES.get(type);if(state.binding!=null)return state.binding;
        if(preparing==0)throw new IllegalStateException("Unbound backpack provider API: "+type.getName());
        try{
            var lookup=MethodHandles.lookup();var methods=new HashMap<String,List<Call>>();var fields=new HashMap<String,MethodHandle>();var constructors=new ArrayList<Call>();
            var signature=MethodType.methodType(Object.class,Object.class,Object[].class);
            var receiver=List.<Class<?>>of(Object.class);
            for(var method:type.getMethods()){
                method.setAccessible(true);boolean isStatic=Modifier.isStatic(method.getModifiers());
                var handle=lookup.unreflect(method).asFixedArity().asSpreader(Object[].class,method.getParameterCount());
                if(isStatic)handle=MethodHandles.dropArguments(handle,0,receiver);
                handle=handle.asType(signature);
                methods.computeIfAbsent(method.getName(),k->new ArrayList<>()).add(new Call(method.getParameterTypes(),isStatic,handle));
            }
            for(var field:type.getFields()){
                field.setAccessible(true);var getter=lookup.unreflectGetter(field);
                if(Modifier.isStatic(field.getModifiers()))getter=MethodHandles.dropArguments(getter,0,receiver);
                fields.put(field.getName(),getter.asType(MethodType.methodType(Object.class,Object.class)));
            }
            for(var constructor:type.getConstructors()){
                var handle=lookup.unreflectConstructor(constructor).asSpreader(Object[].class,constructor.getParameterCount());
                handle=MethodHandles.dropArguments(handle,0,receiver).asType(signature);
                constructors.add(new Call(constructor.getParameterTypes(),true,handle));
            }
            methods.replaceAll((name,calls)->specificFirst(calls));
            var orderedConstructors=specificFirst(constructors);
            var ready=new Binding(methods,fields,orderedConstructors);
            state.binding=ready;
            return ready;
        }catch(ReflectiveOperationException error){throw new IllegalStateException("Cannot bind backpack provider "+type.getName(),error);}
    }
    private static List<Call> specificFirst(List<Call> calls){
        for(int i=1;i<calls.size();i++){
            var next=calls.get(i);
            for(int j=0;j<i;j++)if(next.narrowerThan(calls.get(j))){
                calls.remove(i);calls.add(j,next);break;
            }
        }
        return calls;
    }
    private static Class<?> box(Class<?> type){
        if(!type.isPrimitive())return type;
        if(type==int.class)return Integer.class;if(type==boolean.class)return Boolean.class;if(type==float.class)return Float.class;
        if(type==double.class)return Double.class;if(type==long.class)return Long.class;if(type==byte.class)return Byte.class;
        if(type==short.class)return Short.class;if(type==char.class)return Character.class;return Void.class;
    }
    private static Object result(Object value){
        if(preparing>0&&value!=null&&!value.getClass().getName().startsWith("java.")&&!value.getClass().isArray())bind(value);
        return value;
    }
    private static final Object[] NO_ARGUMENTS = {};
    static Object call(Object target,String name){return call(target,name,NO_ARGUMENTS);}
    static Object call(Object target,String name,Object...args){
        boolean isStatic=target instanceof Class<?>;var type=isStatic?(Class<?>)target:target.getClass();
        for(var call:binding(type).methods().getOrDefault(name,List.of()))if(call.isStatic()==isStatic&&call.accepts(args))return result(call.invoke(target,args));
        throw new IllegalStateException("Unsupported backpack provider method: "+type.getName()+"."+name);
    }
    static Object field(Object target,String name){
        var type=target instanceof Class<?> value?value:target.getClass();var getter=binding(type).fields().get(name);
        if(getter==null)throw new IllegalStateException("Unsupported backpack provider field: "+type.getName()+"."+name);
        try{return result((Object)getter.invokeExact(target));}
        catch(RuntimeException|Error error){throw error;}
        catch(Throwable error){throw new IllegalStateException("Cannot read backpack provider field: "+name,error);}
    }
    static Object construct(Class<?> type,Object...args){
        for(var call:binding(type).constructors())if(call.accepts(args))return result(call.invoke(type,args));
        throw new IllegalStateException("Unsupported backpack provider constructor: "+type.getName());
    }
}
