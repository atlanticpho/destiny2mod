package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import java.util.*;
import java.util.regex.*;

/** Address-only proof of original VS t2 record reads. No shader values or
 * missing CPU lanes are supplied. Unknown addresses fail closed. Source draw
 * indices/offsets must remain in the original exact integer float domain. */
final class NativeSolarParticleSegmentAbi {
    private static final Pattern REGISTER=Pattern.compile("([rvo]\\d+)(?:\\.([xyzw]{1,4}))?");
    private static final Pattern BUFFER=Pattern.compile("cb0\\[(\\d+)\\](?:\\.([xyzw]{1,4}))?");
    private static final Pattern RESOURCE=Pattern.compile("t2(?:\\.([xyzw]{1,4}))?");
    private static final Pattern T2_TOKEN=Pattern.compile("\\bt2\\b");
    private static final Set<String> MULTIPLE_OUTPUTS=Set.of("udiv","sincos","uaddc","usubb");
    static int[] consumedMasks(JsonObject abi,JsonObject tfx,int rows){return new Analysis(abi,tfx,rows).run();}
    private enum Kind { INT,FLOAT }
    /** A symbolic integer-valued affine expression. Noninteger intermediates
     * are kept too, but cannot prove an address until an original conversion. */
    private record Value(Kind kind,double constant,Map<String,Double> terms){
        static Value literal(int bits){return new Value(Kind.INT,bits,Map.of());}
        static Value number(Kind kind,double number){return new Value(kind,number,Map.of());}
        static Value symbol(Kind kind,String name){return new Value(kind,0,Map.of(name,1d));}
        boolean exact(){return terms.isEmpty();}
        boolean integral(){if(!integer(constant))return false;for(double n:terms.values())if(!integer(n))return false;return true;}
        Value as(Kind wanted){if(kind==wanted)return this;if(!exact())return null;
            return wanted==Kind.FLOAT?number(wanted,Float.intBitsToFloat((int)constant)):literal(Float.floatToRawIntBits((float)constant));}
        Value converted(Kind wanted){return new Value(wanted,constant,terms);}
        Value scale(double n){var out=new TreeMap<String,Double>();terms.forEach((k,v)->{if(v*n!=0)out.put(k,v*n);});return new Value(kind,constant*n,Map.copyOf(out));}
        Value add(Value other){if(other==null||other.kind!=kind)return null;var out=new TreeMap<>(terms);other.terms.forEach((k,v)->out.merge(k,v,Double::sum));out.values().removeIf(v->v==0);return new Value(kind,constant+other.constant,Map.copyOf(out));}
    }
    private record Branch(Map<String,Value[]> before,Map<String,Value[]> thenState){}
    private static final class Analysis {
        final JsonArray instructions;final int rows;final int[] masks;final Map<Integer,Value[]> buffers=new HashMap<>();
        Map<String,Value[]> registers=new HashMap<>();final Deque<Branch> branches=new ArrayDeque<>();int serial,loads;
        Analysis(JsonObject abi,JsonObject tfx,int rows){
            if(rows<=0||rows>255)fail("Actual source record stride required");this.rows=rows;masks=new int[rows];
            instructions=abi.getAsJsonArray("original_instructions");if(instructions==null)fail("Original VS instructions required");
            var outputs=tfx.getAsJsonObject("outputs");if(outputs!=null)for(var entry:outputs.entrySet()){
                var expression=entry.getValue().getAsJsonObject().getAsJsonObject("expression");
                if(expression==null||!expression.has("op")||!expression.get("op").getAsString().equals("input")
                        ||!expression.has("extern")||expression.get("extern").getAsInt()!=27||!expression.has("index"))continue;
                int input=expression.get("index").getAsInt();Value value=switch(input){
                    case 75->Value.number(Kind.FLOAT,rows);case 76->Value.symbol(Kind.FLOAT,"base");
                    case 74->Value.symbol(Kind.FLOAT,"count");default->null;};
                if(value!=null){if(!expression.has("kind")||!expression.get("kind").getAsString().equals("float"))fail("Source draw scalar is not float");
                    var vector=new Value[4];Arrays.fill(vector,value);buffers.put(Integer.parseInt(entry.getKey()),vector);}
            }
            for(var element:abi.getAsJsonArray("signature")){var input=element.getAsJsonObject();if(input.get("output").getAsBoolean())continue;
                String system=input.get("system_value").getAsString();if(system.equals("VERTID")||system.equals("INSTID")){
                    var value=new Value[4];value[0]=Value.symbol(Kind.INT,input.get("name").getAsString());registers.put(input.get("name").getAsString(),value);}}
        }
        int[] run(){
            for(var element:instructions){serial++;var instruction=element.getAsJsonObject();String op=instruction.get("opcode").getAsString();var args=new ArrayList<String>(instruction.getAsJsonArray("operands").size());
                for(var a:instruction.getAsJsonArray("operands"))args.add(a.getAsString());
                if(op.equals("loop")||op.equals("switch")||op.startsWith("call")||op.equals("label"))fail("Unproven source address control flow: "+op);
                if(op.equals("if_nz")||op.equals("if_z")){branches.push(new Branch(copy(registers),null));continue;}
                if(op.equals("else")){if(branches.isEmpty())fail("Unmatched source else");var branch=branches.pop();branches.push(new Branch(branch.before(),copy(registers)));registers=copy(branch.before());continue;}
                if(op.equals("endif")){if(branches.isEmpty())fail("Unmatched source endif");var branch=branches.pop();registers=merge(registers,branch.thenState()==null?branch.before():branch.thenState());continue;}
                int resource=-1;for(int i=0;i<args.size();i++){
                    if(RESOURCE.matcher(args.get(i)).matches())resource=i;
                    else if(T2_TOKEN.matcher(args.get(i)).find())fail("Unproven indirect t2 resource operand");
                }
                if(resource>=0){if(!op.startsWith("ld_indexable(buffer)")||args.size()!=3||resource!=2)fail("Unproven t2 operation: "+op);
                    var address=operand(args.get(1));Value index=address[0];if(index==null||index.kind()!=Kind.INT||!index.integral())fail("Unknown t2 address at instruction "+serial);
                    double base=index.terms().getOrDefault("base",0d);if(base!=1d)fail("t2 address does not retain actual source stream base");
                    for(var term:index.terms().entrySet())if(!term.getKey().equals("base")&&Math.floorMod((long)(double)term.getValue(),rows)!=0)
                        fail("Dynamic t2 record row at instruction "+serial);
                    int row=Math.floorMod((long)index.constant(),rows);var dst=REGISTER.matcher(args.getFirst());if(!dst.matches())fail("Unproven t2 destination");
                    String mask=dst.group(2)==null?"xyzw":dst.group(2);var match=RESOURCE.matcher(args.get(2));match.matches();String swizzle=match.group(1)==null?"xyzw":match.group(1);
                    for(char lane:mask.toCharArray()){int component="xyzw".indexOf(lane);if(swizzle.length()!=1&&component>=swizzle.length())fail("Incomplete t2 resource swizzle");
                        masks[row]|=1<<"xyzw".indexOf(swizzle.charAt(swizzle.length()==1?0:component));}loads++;write(args.getFirst(),UNKNOWN);continue;
                }
                if(args.isEmpty())continue;
                if(op.equals("imul")||op.equals("umul")){
                    if(args.size()!=4)fail("Original integer multiply operands required");write(args.get(0),UNKNOWN);var values=new Value[4];
                    var a=operand(args.get(2));var b=operand(args.get(3));for(int lane=0;lane<4;lane++)values[lane]=multiply(as(a[lane],Kind.INT),as(b[lane],Kind.INT));write(args.get(1),values);continue;}
                if(MULTIPLE_OUTPUTS.contains(op)){
                    if(args.size()>1){write(args.get(0),UNKNOWN);write(args.get(1),UNKNOWN);}continue;}
                if(!REGISTER.matcher(args.getFirst()).matches())continue;
                Value[][] input=new Value[Math.max(0,args.size()-1)][];for(int i=0;i<input.length;i++)input[i]=operand(args.get(i+1));var values=new Value[4];
                for(int lane=0;lane<4;lane++)values[lane]=calculate(op,input,lane);write(args.getFirst(),values);
            }
            if(!branches.isEmpty()||loads==0)fail("Original source t2 read proof is incomplete");return masks;
        }
        Value calculate(String op,Value[][] inputs,int lane){Value a=inputs.length>0?inputs[0][lane]:null,b=inputs.length>1?inputs[1][lane]:null,c=inputs.length>2?inputs[2][lane]:null;
            if(op.equals("mov"))return a;
            if(op.equals("itof")||op.equals("utof")){a=as(a,Kind.INT);if(a==null)return null;
                if(a.exact())return Value.number(Kind.FLOAT,(float)(op.equals("utof")?Integer.toUnsignedLong((int)a.constant()):(int)a.constant()));
                // Unsigned reinterpretation can add2^32, which is not a
                // multiple of an arbitrary original record stride.
                if(op.equals("utof"))return Value.symbol(Kind.FLOAT,"unsigned"+serial+":"+lane);
                return a.converted(Kind.FLOAT);}
            if(op.equals("ftoi")||op.equals("ftou")){a=as(a,Kind.FLOAT);return a!=null&&a.integral()?a.converted(Kind.INT):Value.symbol(Kind.INT,"convert"+serial+":"+lane);}
            if(op.startsWith("round_")){a=as(a,Kind.FLOAT);if(a!=null&&a.exact()){double n=switch(op){case "round_ne"->Math.rint(a.constant());case "round_ni"->Math.floor(a.constant());case "round_pi"->Math.ceil(a.constant());case "round_z"->a.constant()<0?Math.ceil(a.constant()):Math.floor(a.constant());default->Double.NaN;};return Double.isFinite(n)?Value.number(Kind.FLOAT,n):null;}return Value.symbol(Kind.FLOAT,"round"+serial+":"+lane);}
            if(op.equals("iadd"))return add(as(a,Kind.INT),as(b,Kind.INT));
            if(op.equals("ishl")){a=as(a,Kind.INT);b=as(b,Kind.INT);return a!=null&&b!=null&&b.exact()?a.scale(1L<<((int)b.constant()&31)):null;}
            if(op.equals("add"))return add(as(a,Kind.FLOAT),as(b,Kind.FLOAT));
            if(op.equals("mul"))return multiply(as(a,Kind.FLOAT),as(b,Kind.FLOAT));
            if(op.equals("mad"))return add(multiply(as(a,Kind.FLOAT),as(b,Kind.FLOAT)),as(c,Kind.FLOAT));
            return null;
        }
        Value[] operand(String text){boolean negative=text.startsWith("-");if(negative)text=text.substring(1);var values=new Value[4];var reg=REGISTER.matcher(text);var buffer=BUFFER.matcher(text);String swizzle="xyzw";Value[] source=null;
            if(reg.matches()){source=registers.get(reg.group(1));swizzle=reg.group(2)==null?"xyzw":reg.group(2);}
            else if(buffer.matches()){source=buffers.get(Integer.parseInt(buffer.group(1)));swizzle=buffer.group(2)==null?"xyzw":buffer.group(2);}
            else if(text.startsWith("l(")&&text.endsWith(")")){source=new Value[4];var parts=text.substring(2,text.length()-1).split(",");for(int lane=0;lane<4;lane++)if(parts.length==1||lane<parts.length){String value=parts[parts.length==1?0:lane].trim();if(value.matches("0x[0-9a-fA-F]{8}"))source[lane]=Value.literal((int)Long.parseUnsignedLong(value.substring(2),16));}}
            if(source!=null)for(int lane=0;lane<4;lane++)if(swizzle.length()==1||lane<swizzle.length()){values[lane]=source["xyzw".indexOf(swizzle.charAt(swizzle.length()==1?0:lane))];if(negative&&values[lane]!=null)values[lane]=values[lane].scale(-1);}
            return values;
        }
        private static final Value[] UNKNOWN=new Value[4];
        void write(String target,Value[] values){if(target.equals("null"))return;var match=REGISTER.matcher(target);if(!match.matches())return;String mask=match.group(2)==null?"xyzw":match.group(2);var out=registers.computeIfAbsent(match.group(1),k->new Value[4]);for(int i=0;i<mask.length();i++){int lane="xyzw".indexOf(mask.charAt(i));out[lane]=values[lane];}}
    }
    private static Value as(Value value,Kind kind){return value==null?null:value.as(kind);}
    private static Value add(Value a,Value b){return a==null?null:a.add(b);}
    private static Value multiply(Value a,Value b){if(a==null||b==null||a.kind()!=b.kind())return null;return a.exact()?b.scale(a.constant()):b.exact()?a.scale(b.constant()):null;}
    private static boolean integer(double n){return Double.isFinite(n)&&Math.rint(n)==n&&Math.abs(n)<0x1p52;}
    private static Map<String,Value[]> copy(Map<String,Value[]> source){var out=new HashMap<String,Value[]>();source.forEach((key,value)->out.put(key,value.clone()));return out;}
    private static Map<String,Value[]> merge(Map<String,Value[]> left,Map<String,Value[]> right){var out=new HashMap<String,Value[]>();var keys=new HashSet<>(left.keySet());keys.addAll(right.keySet());for(String key:keys){var a=left.get(key);var b=right.get(key);var value=new Value[4];for(int lane=0;lane<4;lane++)if(a!=null&&b!=null&&Objects.equals(a[lane],b[lane]))value[lane]=a[lane];out.put(key,value);}return out;}
    private static void fail(String reason){throw new IllegalArgumentException(reason);}
    private NativeSolarParticleSegmentAbi(){}
}
