package com.atlanticpho.destiny2mod.client.render;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Resource preparation only. Factor literal vectors from otherwise identical
 * generated arithmetic into one MC material table. Keep the words unsigned:
 * converting via decimal floats would lose signed zero and packed values.
 */
final class SkillMaterialParameters {
    private static final String PREFIX="uintBitsToFloat(uvec4(";
    private static final int VECTOR=4*12-1, MAX_VECTORS=16;
    private static final Pattern UNIFORM=Pattern.compile("\\buniform\\s+(?:lowp\\s+|mediump\\s+|highp\\s+)?(\\w+)\\s+([^;{}]+);");
    private static final Pattern VARIABLE=Pattern.compile("\\s*\\w+\\s*(?:\\[\\s*([0-9]+)\\s*])?\\s*");
    static final String NAME="McMaterialWords";
    private final int[] positions;
    final int[] words;

    private SkillMaterialParameters(int[] positions,String text){
        this.positions=positions;
        words=new int[positions.length*4];
        for(int i=0;i<positions.length;i++)for(int lane=0;lane<4;lane++){
            int begin=positions[i]+12*lane+2;
            words[i*4+lane]=Integer.parseUnsignedInt(text,begin,begin+8,16);
        }
    }

    // The hash is just a bucket selector. The full literal-free text must
    // also match byte for byte. Ignore no function, operator, index or layout.
    static int shape(String text){
        int hash=1,at=0;
        for(int p;(p=text.indexOf(PREFIX,at))>=0;){
            int end=p+PREFIX.length();
            for(int i=at;i<end;i++)hash=31*hash+text.charAt(i);
            at=end+VECTOR;
        }
        for(int i=at;i<text.length();i++)hash=31*hash+text.charAt(i);
        return hash;
    }

    private static boolean vector(String s,int p){
        if(!s.startsWith("))",p+VECTOR))return false;
        for(int i=0;i<4;i++,p+=12){
            if(!s.startsWith("0x",p)||s.charAt(p+10)!='u'||i!=3&&s.charAt(p+11)!=',')return false;
            for(int j=p+2;j<p+10;j++)if(Character.digit(s.charAt(j),16)<0)return false;
        }
        return true;
    }

    static SkillMaterialParameters[] match(List<NativeSolarMaterialGl.PendingLink> variants){
        String first=variants.getFirst().wrapper;
        int body=first.indexOf("void d2Source");
        if(body<0||first.contains(NAME))return null;
        
        int[] changed=new int[MAX_VECTORS];
        int count=0,at=0;
        for(int p;(p=first.indexOf(PREFIX,at))>=0;){
            int start=p+PREFIX.length();
            boolean different=false;
            for(int i=1;i<variants.size();i++){
                String s=variants.get(i).wrapper;
                if(!first.regionMatches(at,s,at,start-at))return null;
                if(!first.regionMatches(start,s,start,VECTOR))different=true;
            }
            if(different){
                // Restrict substitution to generated runtime expressions.
                // Never touch indices, resource declarations or constant offsets.
                int line=first.lastIndexOf('\n',p)+1;
                if(count==MAX_VECTORS||line<body||!first.startsWith("vec4 nativeValue",line))return null;
                String statement=first.substring(line,first.indexOf('\n',p)<0?first.length():first.indexOf('\n',p));
                if(statement.contains("texture")||statement.contains("Offset")||statement.contains("Gather")
                        ||statement.contains("image")||statement.contains("atomic"))return null;
                for(var s:variants)if(!vector(s.wrapper,start))return null;
                changed[count++]=start;
            }
            at=start+VECTOR;
        }
        if(count==0||at>first.length())return null;
        for(var s:variants)if(!first.regionMatches(at,s.wrapper,at,first.length()-at))return null;
        // Stay below the GL 4.3 minimum per-stage component budget, allowing
        // space for adapter uniforms. Generated register arrays are vec4s.
        var uniforms=UNIFORM.matcher(first);
        int vectors=count+16;
        while(uniforms.find()){
            String type=uniforms.group(1);
            int columns=switch(type){case "mat2","mat2x2","mat2x3","mat2x4"->2;case "mat3","mat3x2","mat3x3","mat3x4"->3;case "mat4","mat4x2","mat4x3","mat4x4"->4;default->1;};
            for(var variable:uniforms.group(2).split(",")){
                var declaration=VARIABLE.matcher(variable);
                if(!declaration.matches())return null;
                long size=declaration.group(1)==null?1:Long.parseLong(declaration.group(1));
                if(size>(256-vectors)/columns)return null;
                vectors+=columns*(int)size;
            }
        }
        int[] positions=Arrays.copyOf(changed,count);
        SkillMaterialParameters[] result=new SkillMaterialParameters[variants.size()];
        for(int i=0;i<result.length;i++)result[i]=new SkillMaterialParameters(positions,variants.get(i).wrapper);
        return result;
    }

    String sharedSource(String text){
        int body=text.indexOf("void d2Source");
        var out=new StringBuilder(text.length()+64);
        out.append(text,0,body).append("uniform uvec4 ").append(NAME).append('[').append(positions.length).append("];\n");
        int at=body;
        for(int i=0;i<positions.length;i++){
            int p=positions[i];
            out.append(text,at,p-"uvec4(".length()).append(NAME).append('[').append(i).append(']');
            at=p+VECTOR+1;
        }
        return out.append(text,at,text.length()).toString();
    }
}