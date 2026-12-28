package com.atlanticpho.destiny2mod.validation;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/** Reads current bytecode without initializing Minecraft or a mod class.
 * Checks injection method selectors and shadows; runtime ordinals/locals and
 * transformations remain part of the real-client startup test. */
public final class MixinTargetContractChecks {
    private static final Map<String,ClassNode> classes=new HashMap<>();
    private static final List<String> failures=new ArrayList<>();
    private static int mixins,selectors,shadows,optionalAbsent;
    private static ClassNode type(String name)throws IOException{
        if(classes.containsKey(name))return classes.get(name);
        try(var input=MixinTargetContractChecks.class.getClassLoader().getResourceAsStream(name+".class")){
            if(input==null)return null;
            var node=new ClassNode();new ClassReader(input).accept(node,ClassReader.SKIP_CODE|ClassReader.SKIP_DEBUG|ClassReader.SKIP_FRAMES);classes.put(name,node);return node;
        }
    }
    private static List<AnnotationNode> annotations(List<AnnotationNode> a,List<AnnotationNode> b){var result=new ArrayList<AnnotationNode>();if(a!=null)result.addAll(a);if(b!=null)result.addAll(b);return result;}
    private static Object value(AnnotationNode annotation,String name){if(annotation.values!=null)for(int i=0;i<annotation.values.size();i+=2)if(annotation.values.get(i).equals(name))return annotation.values.get(i+1);return null;}
    private static List<?> list(Object value){return value==null?List.of():value instanceof List<?> l?l:List.of(value);}
    private static boolean member(ClassNode type,String name,String descriptor,boolean field,Set<String> seen)throws IOException{
        if(type==null||!seen.add(type.name))return false;
        if(field){for(var f:type.fields)if(f.name.equals(name)&&f.desc.equals(descriptor))return true;}
        else for(var m:type.methods)if(m.name.matches(java.util.regex.Pattern.quote(name).replace("*","\\E.*\\Q"))&&(descriptor==null||m.desc.equals(descriptor)))return true;
        if(member(type(type.superName),name,descriptor,field,seen))return true;
        for(String parent:type.interfaces)if(member(type(parent),name,descriptor,field,seen))return true;
        return false;
    }
    private static void check(String mixin)throws IOException{
        var node=type(mixin);if(node==null){failures.add("Mixin class absent: "+mixin);return;}
        var annotations=annotations(node.visibleAnnotations,node.invisibleAnnotations);AnnotationNode target=null;boolean pseudo=false;
        for(var a:annotations){if(a.desc.equals("Lorg/spongepowered/asm/mixin/Mixin;"))target=a;if(a.desc.endsWith("/Pseudo;"))pseudo=true;}
        if(target==null){failures.add("Missing @Mixin: "+mixin);return;}mixins++;
        var targets=new ArrayList<String>();for(var raw:list(value(target,"value")))targets.add(((Type)raw).getInternalName());
        for(var raw:list(value(target,"targets")))targets.add(raw.toString().replace('.','/'));
        for(String name:targets){
            var actual=type(name);if(actual==null){if(pseudo){optionalAbsent++;continue;}failures.add(mixin+": target absent "+name);continue;}
            for(var method:node.methods)for(var a:annotations(method.visibleAnnotations,method.invisibleAnnotations)){
                var selected=value(a,"method");
                if(selected!=null&&(a.desc.contains("/injection/")||a.desc.contains("/mixinextras/"))){
                    boolean any=false;var descriptions=new ArrayList<String>();
                    for(var raw:list(selected)){
                        String selector=raw.toString();descriptions.add(selector);int at=selector.indexOf('(');
                        String methodName=at<0?selector:selector.substring(0,at),desc=at<0?null:selector.substring(at);
                        if(methodName.startsWith("L")&&methodName.contains(";"))methodName=methodName.substring(methodName.indexOf(';')+1);
                        selectors++;any|=member(actual,methodName,desc,false,new HashSet<>());
                    }
                    Object require=value(a,"require");
                    if(!any&&!(require instanceof Integer n&&n==0))failures.add(mixin+"."+method.name+": no target selector "+descriptions+" in "+name);
                }
                if(a.desc.equals("Lorg/spongepowered/asm/mixin/Shadow;")){
                    String prefix=Objects.toString(value(a,"prefix"),"shadow$");String methodName=method.name.startsWith(prefix)?method.name.substring(prefix.length()):method.name;
                    boolean found=member(actual,methodName,method.desc,false,new HashSet<>());for(var alias:list(value(a,"aliases")))found|=member(actual,alias.toString(),method.desc,false,new HashSet<>());
                    shadows++;if(!found)failures.add(mixin+": missing shadow method "+methodName+method.desc+" in "+name);
                }
            }
            for(var field:node.fields)for(var a:annotations(field.visibleAnnotations,field.invisibleAnnotations))if(a.desc.equals("Lorg/spongepowered/asm/mixin/Shadow;")){
                boolean found=member(actual,field.name,field.desc,true,new HashSet<>());for(var alias:list(value(a,"aliases")))found|=member(actual,alias.toString(),field.desc,true,new HashSet<>());
                shadows++;if(!found)failures.add(mixin+": missing shadow field "+field.name+field.desc+" in "+name);
            }
        }
    }
    public static void main(String[] args)throws Exception{
        for(String file:args){
            var root=JsonParser.parseString(Files.readString(Path.of(file))).getAsJsonObject();String prefix=root.get("package").getAsString().replace('.','/')+"/";
            for(String group:List.of("mixins","client","server"))if(root.has(group))for(var name:root.getAsJsonArray(group))check(prefix+name.getAsString().replace('.','/'));
        }
        if(!failures.isEmpty())throw new AssertionError("Mixin target contracts failed ("+failures.size()+"): "+String.join("\n",failures));
        System.out.println("PASS MixinTargetContractChecks mixins="+mixins+" method_selectors="+selectors+" shadows="+shadows+" optional_absent="+optionalAbsent+" runtime_At_locals_unverified=true");
    }
}
