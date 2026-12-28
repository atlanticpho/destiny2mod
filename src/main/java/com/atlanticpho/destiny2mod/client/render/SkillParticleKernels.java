package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Build small MC kernels at resource preparation. One draw-uniform choice,
 * never a per-particle interpreter. Each material keeps its own register
 * writes, sampling operations and authored entry point. No cast owns GLSL.
 */
final class SkillParticleKernels {
    static final String SELECT="McParticleKernel";
    private static final Pattern BANK=Pattern.compile("uniform vec4 C_cb[0-9]+\\[([0-9]+)\\];");
    private static final Pattern INDEX=Pattern.compile("\\bC_cb[0-9]+(?![0-9])(?!\\[[0-9]+\\])");
    // Match the complete generated unsigned count gate. Only the guarded
    // block may observe invocation X. The source outside it has no stores.
    private static final String WIDTH="layout(local_size_x=64,local_size_y=1,local_size_z=1)in;";
    private static final String GATE="""
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[ROW]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
""".stripTrailing();
    private static final Pattern COUNT_GATE=Pattern.compile(
            Pattern.quote(GATE.substring(0,GATE.indexOf("[ROW]")))+"\\[([0-9]{1,4})\\]"
                    +Pattern.quote(GATE.substring(GATE.indexOf("[ROW]")+5)));
    static int motionLane(String code){
        if(!code.contains(WIDTH)||code.contains("WorkGroup")||code.contains("gl_Local")
                ||code.contains("barrier")||code.contains("shared ")||code.contains("atomic")
                ||code.contains("subgroup")||code.contains("#define"))return -1;
        // Source packs include both LF and CRLF. Normalize only for
        // structural verification, never for the source identity.
        if(code.indexOf('\r')>=0)code=code.replace("\r\n","\n");
        int start=code.indexOf("void d2SourceCompute(){\nvec4 r0");
        if(start<0)return -1;
        int line=code.indexOf(";\n",start);
        if(line<0||!code.substring(start,line).matches(
                "void d2SourceCompute\\(\\)\\{\\nvec4 r0(,r[0-9]+)*"))return -1;
        var gate=COUNT_GATE.matcher(code).region(line+2,code.length());
        if(!gate.lookingAt())return -1;
        int i=gate.end(),depth=1;
        while(depth>0&&i<code.length()){
            char c=code.charAt(i++);
            if(c=='{')depth++;
            if(c=='}')depth--;
        }
        return depth==0&&code.substring(i).strip().equals("return;\n}\n\nvoid main(){d2SourceCompute();}")
                ?Integer.parseInt(gate.group(1))*4:-1;
    }
    static String motionWidth(String code){
        return motionLane(code)>=0?code.replace(WIDTH,WIDTH.replace("x=64","x=32")):code;
    }
    static int motionGroups(int groups,float[] rows,int lane){
        // Same float add and truncation as sourceFtou. Never extend the
        // source launch domain, including for non-finite host values.
        int limit=groups*2;
        if(rows==null||rows.length<=lane)return limit;
        int count=(int)(0.5f+rows[lane]);
        return count<=0?0:Math.min(limit,((count-1)>>>5)+1);
    }
    record Signature(String stage,String header,String ports,String resources) {}
    record Part(Signature signature,int[] sizes,String source,int start,int end,int main) {
        int sourceLength(){return end-start+source.length()-main;}
        // Retain ranges only until the link batch finishes. The link itself
        // already owns the source, including the large translated function.
        void append(StringBuilder out,int from,int limit,String name,int route){
            for(int pos=source.indexOf(name,from);pos>=0&&pos+name.length()<=limit;pos=source.indexOf(name,from)){
                out.append(source,from,pos).append(name).append(route);
                from=pos+name.length();
            }
            out.append(source,from,limit);
        }
    }

    static Part parse(String stage,String text,String resources){
        if(text.length()>32768||text.contains("/*MC_BANKS*/")||text.contains(SELECT)||text.contains("#define")||text.contains("#line")
                ||text.contains("subroutine")||text.contains("barrier(")||text.contains("shared "))return null;
        String name="d2Source"+stage;
        int start=text.indexOf("void "+name+"("),main=text.indexOf("void main()");
        if(start<0||main<=start||text.indexOf("void main()",main+1)>=0)return null;
        int end=text.indexOf('{',start),depth=0;
        if(end<0||end>=main)return null;
        do{
            char c=text.charAt(end++);
            if(c=='{')depth++;
            if(c=='}')depth--;
        }while(depth>0&&end<main);
        int last=text.length()-1;
        while(last>=main&&Character.isWhitespace(text.charAt(last)))last--;
        if(depth!=0||text.indexOf("void ",start+5)<main||last<main||text.charAt(last)!='}')return null;
        String header=text.substring(0,start),ports=text.substring(end,main);
        // This adapter is shared by screen-space materials. Keep its exact
        // definition (including the top-left conversion) once per program.
        if(stage.equals("Pixel")&&ports.endsWith(NativeSolarTextureOriginAdapter.TARGET_HELPER)){
            ports=ports.substring(0,ports.length()-NativeSolarTextureOriginAdapter.TARGET_HELPER.length());
            header+=NativeSolarTextureOriginAdapter.TARGET_HELPER;
        }
        if(ports.contains(name)||header.contains(name)||ports.contains("uniform "))return null;
        // Only constant indexing permits extending a shorter bank. A dynamic
        // index must retain the original length and out-of-range behavior.
        int[] sizes;
        var banks=BANK.matcher(header);
        if(!INDEX.matcher(text).find()&&banks.find()){
            // Layout is by original register number, not declaration order.
            // A branch may use fewer banks. No sampler or varying is unioned.
            sizes=new int[16];
            int insertion=banks.start();
            do{
                int at=banks.start()+"uniform vec4 C_cb".length();
                int slot=Integer.parseInt(header,at,header.indexOf('[',at),10);
                int count=Integer.parseInt(banks.group(1));
                if(slot>=sizes.length||count<=0||count>215||sizes[slot]!=0)return null;
                sizes[slot]=count;
            }while(banks.find());
            var compact=banks.replaceAll("");
            // Remove blank lines only where declarations were removed.
            String rest=compact.substring(insertion).stripLeading();
            header=header.substring(0,insertion)+"/*MC_BANKS*/\n"+rest+"\n";
        }else sizes=new int[0];
        return new Part(new Signature(stage,header,ports,resources),sizes,
                text,start,end,main);
    }

    static String assemble(List<NativeSolarMaterialGl.LinkBatch.Candidate> parts){
        var first=parts.getFirst().part();var sig=first.signature();
        int[] sizes=first.sizes().clone();
        // groupKernels already partitioned these parts by the exact declaration signature.
        int bodyLength=first.sourceLength()+64;
        for(int at=1;at<parts.size();at++){
            var p=parts.get(at).part();
            bodyLength+=p.sourceLength()+64;
            for(int i=0;i<sizes.length;i++)sizes[i]=Math.max(sizes[i],p.sizes()[i]);
        }
        // Keep headroom below GL 4.3's minimum per-stage uniform limit.
        int total=0;
        for(int size:sizes)total+=size;
        if(total>215)return null;
        String header=sig.header();
        if(sizes.length!=0){
            var declarations=new StringBuilder();
            for(int i=0;i<sizes.length;i++)if(sizes[i]!=0)
                declarations.append("uniform vec4 C_cb").append(i).append('[').append(sizes[i]).append("];\n");
            header=header.replace("/*MC_BANKS*/\n",declarations);
        }
        int capacity=header.length()+sig.ports().length()+64+bodyLength;
        var code=new StringBuilder(capacity).append(header).append("uniform int ").append(SELECT).append(";\n");
        String original="d2Source"+sig.stage();
        for(int i=0;i<parts.size();i++){
            var part=parts.get(i).part();
            part.append(code,part.start(),part.end(),original,i);
            code.append('\n');
        }
        code.append(sig.ports()).append("\nvoid main(){\n");
        for(int i=0;i<parts.size();i++){
            if(i!=0)code.append("else ");
            if(i+1<parts.size())code.append("if(").append(SELECT).append("==").append(i).append(") ");
            var part=parts.get(i).part();
            part.append(code,part.main()+"void main()".length(),part.source().length(),original,i);
            code.append('\n');
        }
        return code.append("}\n").toString();
    }
}
