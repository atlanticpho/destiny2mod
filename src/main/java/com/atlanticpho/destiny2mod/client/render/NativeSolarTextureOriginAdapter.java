package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/** MC viewport/texture-origin bridge around the pinned DXBC lowering.
 * Original body/wrapper files and hashes stay unchanged. Each actual texture
 * view says whether its rows were produced by a GL framebuffer or are literal
 * source rows. This class rewrites transport coordinates, never VFX formulas.
 */
final class NativeSolarTextureOriginAdapter {
    static final String TARGET_HELPER="uniform float SourceMcTargetHeight;\n"
                +"vec4 sourceMcPixelPosition(){return vec4(gl_FragCoord.x,SourceMcTargetHeight-gl_FragCoord.y,gl_FragCoord.zw);}\n";
    private static final java.util.regex.Pattern FLIPPED=java.util.regex.Pattern.compile("gl_Position=vec4\\((o[0-9]+)\\.x,-\\1\\.y,");
    private NativeSolarTextureOriginAdapter() {}
    static String adapt(String original,JsonObject abi) {
        // Keep a single mutable body across position, derivative and sampler
        // rewrites. Do not copy unchanged, sampler-free stages.
        int main=original.lastIndexOf("void main()");
        boolean frag=main>=0&&original.indexOf("gl_FragCoord",main)>=0;
        boolean samples=abi.getAsJsonObject("texture_sampler_pairs").size()!=0||abi.getAsJsonObject("loads").size()!=0;
        boolean derivatives=original.contains("dFdy");
        var match=original.contains("gl_Position=vec4(")?FLIPPED.matcher(original):null;
        boolean flip=match!=null&&match.find();
        if(!samples&&!frag&&!derivatives&&!flip)return original;
        var body=new StringBuilder(original.length()+(samples?1024:256));
        int start=0;
        if(flip){
            // Both APIs use upward-positive clip Y. Keep the source Z conversion.
            do{
                int minus=match.end(1)+3;
                body.append(original,start,minus);start=minus+1;
            }while(match.find());
        }
        body.append(original,start,original.length());
        if(frag){
            int at=body.lastIndexOf("void main()");
            String entry=body.substring(at).replaceAll("\\bgl_FragCoord\\b","sourceMcPixelPosition()");
            body.setLength(at);
            body.append(TARGET_HELPER).append(entry);
        }
        if(derivatives){
            negateCalls(body,"dFdy");
            negateCalls(body,"dFdyFine");
            negateCalls(body,"dFdyCoarse");
        }
        if(!samples)return body.toString();
        Set<String> resources=new LinkedHashSet<>(),gathers=new LinkedHashSet<>();StringBuilder helpers=new StringBuilder();
        for(var entry:abi.getAsJsonObject("texture_sampler_pairs").entrySet()) {
            String sampler=entry.getKey();JsonObject pair=entry.getValue().getAsJsonObject();
            if(!pair.get("dimension").getAsString().equals("2D"))continue;
            String resource=pair.get("texture").getAsString();resources.add(resource);
            for(String function:new String[]{"texture","textureLod"})rewrite(body,function,sampler,args->{
                if(args.size()<(function.equals("texture")?2:3))throw new IllegalArgumentException("Incomplete source texture sample");
                args.set(1,"sourceMcUv_"+resource+"("+args.get(1)+")");return function+"("+String.join(",",args)+")";
            });
            rewrite(body,"textureGather",sampler,args->{
                if(args.size()!=3||!args.get(2).trim().matches("[0-3]"))throw new IllegalArgumentException("Original gather component must be literal");
                String name="sourceMcGather_"+sampler+"_"+args.get(2).trim();gathers.add(name);
                return name+"("+args.get(1)+")";
            });
            String kind=abi.getAsJsonObject("resources").get(resource).getAsString();String vector=vector(kind);
            for(int component=0;component<4;component++) {
                String name="sourceMcGather_"+sampler+"_"+component;
                if(gathers.contains(name))helpers.append(vector).append(' ').append(name).append("(vec2 uv){")
                    .append(vector).append(" v=textureGather(").append(sampler).append(",sourceMcUv_").append(resource).append("(uv),")
                    .append(component).append(");return C_").append(resource).append("_sourceYFlipped?v.wzyx:v;}\n");
            }
        }
        for(var entry:abi.getAsJsonObject("loads").entrySet()) {
            if(!entry.getValue().getAsJsonObject().get("dimension").getAsString().equals("2D"))continue;
            String resource=entry.getKey();resources.add(resource);
            rewrite(body,"texelFetch","C_"+resource+"_load",args->{
                if(args.size()!=3)throw new IllegalArgumentException("Original 2D Load ABI differs");
                args.set(1,"sourceMcTexel_"+resource+"("+args.get(1)+","+args.get(2)+")");
                return "texelFetch("+String.join(",",args)+")";
            });
            helpers.append("ivec2 sourceMcTexel_").append(resource).append("(ivec2 at,int mip){return C_")
                .append(resource).append("_sourceYFlipped?ivec2(at.x,textureSize(C_").append(resource)
                .append("_load,mip).y-1-at.y):at;}\n");
        }
        if(resources.isEmpty())return body.toString();
        StringBuilder declarations=new StringBuilder(),coordinates=new StringBuilder();
        for(String resource:resources) {
            declarations.append("uniform bool C_").append(resource).append("_sourceYFlipped;\n");
            coordinates.append("vec2 sourceMcUv_").append(resource).append("(vec2 uv){return C_")
                .append(resource).append("_sourceYFlipped?vec2(uv.x,1.0-uv.y):uv;}\n");
        }
        //Put prototypes before source Load helpers, which can occur amongst
        //the original uniform declarations. Sampler globals precede definitions.
        int afterDirectives=0;
        while(afterDirectives<body.length()) {
            int end=body.indexOf("\n",afterDirectives);if(end<0)break;
            String line=body.substring(afterDirectives,end).trim();
            if(!line.isEmpty()&&!line.startsWith("#"))break;afterDirectives=end+1;
        }
        StringBuilder prototypes=new StringBuilder(declarations);
        for(String resource:resources)prototypes.append("vec2 sourceMcUv_").append(resource).append("(vec2 uv);\n")
            .append("ivec2 sourceMcTexel_").append(resource).append("(ivec2 at,int mip);\n");
        if(!prototypes.isEmpty())
            body.insert(afterDirectives,prototypes);
        int insertion=body.indexOf("float sourceMin(");
        if(insertion<0)insertion=body.indexOf("void d2Source");
        if(insertion<0)throw new IllegalArgumentException("Pinned source shader has no adapter insertion boundary");
        if(coordinates.isEmpty()&&helpers.isEmpty())return body.toString();
        return body.insert(insertion,coordinates.append(helpers)).toString();
    }
    private static String vector(String kind){return switch(kind){case "float"->"vec4";case "uint"->"uvec4";case "sint"->"ivec4";default->throw new IllegalArgumentException("Typed source sample kind differs");};}
    private static void negateCalls(StringBuilder source,String function) {
        String prefix=function+"(";
        int cursor=source.length();
        while(true) {
            int at=source.lastIndexOf(prefix,cursor);
            if(at<0)return;
            int end=at+prefix.length(),depth=1;
            for(;end<source.length()&&depth!=0;end++){char c=source.charAt(end);if(c=='(')depth++;else if(c==')')depth--;}
            if(depth!=0)throw new IllegalArgumentException("Unbalanced source derivative call");
            source.insert(end,')').insert(at,"(-");
            cursor=at-1;
        }
    }
    /** Balanced argument parsing: source coordinates contain nested calls and
     * constructors, so a regex that stops at the first ')' would corrupt them.
     */
    private static void rewrite(StringBuilder source,String function,String sampler,Function<List<String>,String> transform) {
        String prefix=function+"("+sampler+",";
        int cursor=source.length();
        while(true) {
            int begin=source.lastIndexOf(prefix,cursor);if(begin<0)return;
            int start=begin+function.length()+1,depth=1,at=start,last=start;
            List<String> args=new ArrayList<>();
            for(;at<source.length();at++) {
                char value=source.charAt(at);
                if(value=='(')depth++;else if(value==')') {depth--;if(depth==0){args.add(source.substring(last,at));break;}}
                else if(value==','&&depth==1){args.add(source.substring(last,at));last=at+1;}
            }
            if(depth!=0)throw new IllegalArgumentException("Unbalanced original shader source call");
            String replacement=transform.apply(args);
            source.replace(begin,at+1,replacement);
            cursor=begin-1;
        }
    }
}
