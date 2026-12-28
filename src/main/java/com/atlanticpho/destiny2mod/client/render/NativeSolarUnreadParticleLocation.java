package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.nio.*;
import java.util.*;
import java.util.regex.*;

/** Proves only that an unwritten emitter metadata row is not a pose input.
 * This does not evaluate particle/shader output or supply any transform. An
 * unknown address is a failed proof, never an assumed empty source read. */
final class NativeSolarUnreadParticleLocation {
    private static final Pattern REGISTER=Pattern.compile("(r\\d+)(?:\\.([xyzw]{1,4}))?");
    private static final Pattern BUFFER=Pattern.compile("cb(\\d+)\\[([^\\]]+)\\](?:\\.([xyzw]{1,4}))?",Pattern.CASE_INSENSITIVE);
    private static final Pattern ADDRESS=Pattern.compile("(r\\d+)\\.([xyzw])(?:\\s*\\+\\s*(-?\\d+))?");
    private static final Pattern POSE_READ=Pattern.compile("\\bC_cb(?:9|10)\\s*\\[");
    private static final Set<String> MULTIPLE_OUTPUTS=Set.of("udiv","imul","umul","sincos","uaddc","usubb");
    /** Immutable CPU/DXBC analysis. Retained by the owning assets/collector;
     * no source resources or instruction text are read on a cache hit. */
    static Proof analyze(NativeSolarSourceAssets assets,NativeSolarSourceAssets.Particle particle,
            NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Source source,int slot)throws IOException {
        if(slot<source.initialCount()||slot>=source.totalCount())
            throw new IllegalArgumentException("Unwritten row is not an original derived metadata declaration");
        var proof=prepare(assets,particle,cpu,source).get(slot);
        if(proof==null)throw new IllegalArgumentException("Original emitter transform writer did not supply its output: "+particle.tag()+":"+slot);
        return proof;
    }
    static Map<Integer,Proof> prepare(NativeSolarSourceAssets assets,NativeSolarSourceAssets.Particle particle,
            NativeSolarSourceAssets.Cpu cpu,NativeSolarParticleLocations.Source source)throws IOException{
        var unwritten=new LinkedHashSet<Integer>();
        for(int slot=source.initialCount();slot<source.totalCount();slot++)unwritten.add(slot);
        if(unwritten.isEmpty())return Map.of();
        unwritten.removeAll(cpu.writtenTransforms());
        if(unwritten.isEmpty())return Map.of();
        var compiled=assets.poseReaders(particle);
        // Runtime address proofs have their own operand and branch-stack
        // types. Resolve their compiled layout only for actual GPU readers.
        if(!compiled.isEmpty())NativeRenderLayout.link(Addresses.class);
        var result=new HashMap<Integer,Proof>();
        for(int slot:unwritten)result.put(slot,new Proof(slot,source.totalCount(),compiled));
        return Map.copyOf(result);
    }
    /** A material can be selected by many particles. Its translated instructions
     * depend on the stage and GPU record scope, never on emitter instance data.
     * Proof itself keeps a per-particle/slot result and is not shared here. */
    static final class Readers {
        private static final Pattern UNIFORM=Pattern.compile("(?m)^[ \\t]*uniform[^\\n]*$");
        static boolean readsPose(String code){
            var reads=POSE_READ.matcher(code);
            if(!reads.find())return false;
            var declarations=UNIFORM.matcher(code);
            boolean declaration=declarations.find();
            do{
                while(declaration&&declarations.end()<=reads.start())declaration=declarations.find();
                if(!declaration||reads.start()<declarations.start())return true;
            }while(reads.find());
            return false;
        }

        List<StageProof> select(NativeSolarSourceAssets assets,NativeSolarSourceAssets.Particle particle,
                                List<NativeSolarSourceAssets.Stage> selected)throws IOException {
            var readers=new ArrayList<StageProof>();
            for(var stage:selected){
                if(!assets.stageText(stage.material(),stage.stage()).wrapper().readsPose())continue;
                // Only GPU birth/update sees 27:83/84. A shared prepare program does not.
                boolean gpuRecord="Compute".equals(stage.stage())&&
                        (Objects.equals(particle.slots().get(8),stage.material())||Objects.equals(particle.slots().get(12),stage.material()))
                        &&!Objects.equals(particle.slots().get(20),stage.material());
                readers.add(stage.addressProgram(gpuRecord));
            }
            return List.copyOf(readers);
        }
    }
    static final class Proof {
        private final int slot,total;private final List<StageProof> readers;
        private short[] lastMetadata;private int lastGroups,lastRenderCount;private boolean lastDoubled;
        Proof(int slot,int total,List<StageProof> readers){this.slot=slot;this.total=total;this.readers=readers;}
        void requireUnread(short[] metadata,int groups,int renderCount,boolean doubled){
            if(metadata.length!=total*2||groups<=0||renderCount<0)
                throw new IllegalArgumentException("Actual metadata/group/render address domain required");
            if(lastMetadata!=null&&lastGroups==groups&&lastRenderCount==renderCount&&lastDoubled==doubled
                    &&Arrays.equals(lastMetadata,metadata))return;

            int first=metadata[slot*2];
            int count=metadata[slot*2+1]*(doubled?2:1);
            if(count<=0||first+count>32)throw new IllegalArgumentException("Actual unwritten transform span is outside the original CB9 domain");
            for(var stage:readers)for(int group=0;group<groups;group++)
                stage.requireUnread(metadata,slot,first,count,group,renderCount);
            // Only successful proofs are cached. Every field of every metadata
            // row participates, including other rows used by source addresses.
            lastMetadata=metadata.clone();lastGroups=groups;lastRenderCount=renderCount;lastDoubled=doubled;
        }
    }
    private record Read(int bank,Integer literal,String register,int lane,int offset) {
        static Read of(int bank,String text){
            text=text.trim();if(text.matches("[0-9]+"))return new Read(bank,Integer.valueOf(text),null,0,0);
            var match=ADDRESS.matcher(text);if(!match.matches())return new Read(bank,null,null,0,0);
            return new Read(bank,null,match.group(1),"xyzw".indexOf(match.group(2)),match.group(3)==null?0:Integer.parseInt(match.group(3)));
        }
    }
    private record Instruction(NativeSolarOwnedParticleRuntime.RegisterAbi.Instruction row,List<Read> reads){}
    /** Also used by the finite offline source check; it accepts original
     * source instructions, never a replacement shader or a supplied pose. */
    static final class StageProof {
        final String material,stage;final Instruction[] instructions;final Map<String,Operand> operands=new HashMap<>();
        final NativeSolarSourceTfx.Prepared constants;final byte[] addressRows;
        StageProof(NativeSolarSourceAssets.Stage source,boolean gpuRecordScope){
            material=source.material();stage=source.stage();var abi=source.source().layout().instructions();
            if(abi==null)throw new IllegalArgumentException("Original address instructions are required: "+material);
            instructions=new Instruction[abi.size()];
            for(int at=0;at<instructions.length;at++){
                var row=abi.get(at);
                List<Read> reads=null;
                for(int i=0;i<row.size();i++){
                    String text=row.argument(i);
                    operands.computeIfAbsent(text,Operand::new);
                    var match=BUFFER.matcher(text);
                    while(match.find()){
                        if(reads==null)reads=new ArrayList<>(1);
                        reads.add(Read.of(Integer.parseInt(match.group(1)),match.group(2)));
                    }
                }
                instructions[at]=new Instruction(row,reads==null?List.of():reads);
            }
            constants=source.prepared().tfx;
            addressRows=source.source().addressRows(gpuRecordScope);
        }
        void requireUnread(short[] metadata,int slot,int first,int count,int group,int renderCount){
            new Addresses(this,metadata,slot,first,count,group,renderCount).check();
        }
    }
    private static final class Operand {
        final String register;final int[] swizzle;final Integer[] literal;final int bank,row;final boolean negative;
        Operand(String original){
            negative=original.startsWith("-");String text=negative?original.substring(1):original;
            var reg=REGISTER.matcher(text);var buffer=BUFFER.matcher(text);String suffix="xyzw";String found=null;int b=-1,r=-1;Integer[] bits=null;
            if(reg.matches()){found=reg.group(1);suffix=reg.group(2)==null?"xyzw":reg.group(2);}
            else if(buffer.matches()&&buffer.group(2).trim().matches("[0-9]+")){
                b=Integer.parseInt(buffer.group(1));r=Integer.parseInt(buffer.group(2).trim());suffix=buffer.group(3)==null?"xyzw":buffer.group(3);
            }else if(text.startsWith("l(")&&text.endsWith(")")){
                bits=new Integer[4];var parts=text.substring(2,text.length()-1).split(",");
                for(int lane=0;lane<4;lane++){if(parts.length!=1&&lane>=parts.length)continue;String p=parts[parts.length==1?0:lane].trim();
                    if(p.matches("0x[0-9a-fA-F]{8}"))bits[lane]=(int)Long.parseUnsignedLong(p.substring(2),16);}
            }
            register=found;bank=b;row=r;literal=bits;swizzle=new int[4];Arrays.fill(swizzle,-1);
            for(int lane=0;lane<4;lane++)if(suffix.length()==1||lane<suffix.length())swizzle[lane]="xyzw".indexOf(suffix.charAt(suffix.length()==1?0:lane));
        }
    }
    private record Branch(Map<String,Integer[]> before,Map<String,Integer[]> thenState){}
    @NativeRenderLayout.Root(instanceMethods=true)
    private static final class Addresses {
        final StageProof stage;final short[] metadata;final int slot,first,count,group,renderCount;
        Map<String,Integer[]> registers=new HashMap<>();final Deque<Branch> branches=new ArrayDeque<>();
        Addresses(StageProof stage,short[] metadata,int slot,int first,int count,int group,int renderCount){
            this.stage=stage;this.metadata=metadata;this.slot=slot;this.first=first;this.count=count;this.group=group;this.renderCount=renderCount;
        }
        void check(){
            Integer[] result=new Integer[4];
            for(var instruction:stage.instructions){var a=instruction.row();String op=a.opcode();
                // Inspect conditions and all operands before control handling.
                // Unknown metadata/pose addresses always reject the proof.
                for(var read:instruction.reads()){
                    int bank=read.bank();
                    if(bank==10){if(read.literal()==null)fail("Dynamic metadata row is not proven");
                        int row=read.literal();if(row==slot)fail("Source reads unwritten metadata row");
                        if(row>=32||row*2+1>=metadata.length)fail("Source metadata row is outside the actual table");}
                    if(bank==9){Integer address=index(read);if(address==null)fail("Dynamic pose address is not proven");int physical=address>=32?address-32:address;
                        if(address<0||address>=64||physical>=first&&physical<first+count)fail("Source reads an unwritten pose");}
                }
                if(op.equals("loop")||op.equals("switch")||op.startsWith("call")||op.equals("label"))fail("Original address control flow is not proven");
                if(op.equals("if_nz")||op.equals("if_z")){branches.push(new Branch(copy(registers),null));continue;}
                if(op.equals("else")){if(branches.isEmpty())fail("Unmatched original branch");var branch=branches.pop();branches.push(new Branch(branch.before(),copy(registers)));registers=copy(branch.before());continue;}
                if(op.equals("endif")){if(branches.isEmpty())fail("Unmatched original branch");var branch=branches.pop();registers=merge(registers,branch.thenState()==null?branch.before():branch.thenState());continue;}
                boolean multiple=MULTIPLE_OUTPUTS.contains(op);
                if(multiple&&a.size()>1&&REGISTER.matcher(a.argument(1)).matches())write(a.argument(1),null);
                if(a.size()==0||!REGISTER.matcher(a.argument(0)).matches())continue;
                if(multiple){write(a.argument(0),null);continue;}
                // Read every swizzled lane before overwriting a possibly aliased destination.
                var left=a.size()>1?stage.operands.get(a.argument(1)):null;
                var right=a.size()>2?stage.operands.get(a.argument(2)):null;
                for(int lane=0;lane<4;lane++)result[lane]=calculate(op,operand(left,lane),operand(right,lane));
                write(a.argument(0),result);
            }
            if(!branches.isEmpty())fail("Unclosed original address control flow");
        }
        Integer index(Read read){
            if(read.literal()!=null)return read.literal();if(read.register()==null)return null;
            var value=registers.get(read.register());Integer base=value==null?null:value[read.lane()];
            if(base==null)return null;long address=(long)base+read.offset();
            return address<Integer.MIN_VALUE||address>Integer.MAX_VALUE?null:(int)address;
        }
        Integer operand(Operand operand,int lane){
            if(operand==null)return null;
            int index=operand.swizzle[lane];
            if(index<0)return null;
            Integer value=null;
            if(operand.register!=null){
                var row=registers.get(operand.register);
                if(row!=null)value=row[index];
            }else if(operand.literal!=null)value=operand.literal[index];
            else if(operand.bank==10&&operand.row*2+1<metadata.length)
                value=index==0?Float.floatToRawIntBits(metadata[operand.row*2]):0;
            else if(operand.bank==0&&operand.row>=0&&operand.row<stage.addressRows.length){
                int input=stage.addressRows[operand.row];
                if(input==0)value=stage.constants.defaultBits(operand.row,index);
                else if(input>0)value=Float.floatToRawIntBits(input==83?group:renderCount);
            }
            if(operand.negative&&value!=null)return Float.floatToRawIntBits(-Float.intBitsToFloat(value));
            return value;
        }
        void write(String target,Integer[] result){
            int dot=target.indexOf('.');
            String key=dot<0?target:target.substring(0,dot);
            var value=registers.computeIfAbsent(key,k->new Integer[4]);
            if(dot<0){
                if(result==null)Arrays.fill(value,null);else System.arraycopy(result,0,value,0,4);
            }else for(int i=dot+1;i<target.length();i++){
                int lane="xyzw".indexOf(target.charAt(i));
                value[lane]=result==null?null:result[lane];
            }
        }
        void fail(String reason){throw new IllegalArgumentException(reason+": "+stage.material+":"+stage.stage+" metadata"+slot);}
    }
    private static Integer calculate(String op,Integer left,Integer right){
        if(left==null)return null;int a=left;float x=Float.intBitsToFloat(a);
        if(op.equals("mov"))return a;
        if(op.equals("ftoi"))return Float.isFinite(x)&&x>=Integer.MIN_VALUE&&x<2147483648.0f?(int)x:null;
        if(op.equals("ftou"))return Float.isFinite(x)&&x>=0&&x<4294967296.0?(int)(long)x:null;
        if(op.equals("itof"))return Float.floatToRawIntBits((float)a);
        if(op.equals("utof"))return Float.floatToRawIntBits((float)Integer.toUnsignedLong(a));
        if(right==null)return null;int b=right;float y=Float.intBitsToFloat(b);
        return switch(op){
            case "add"->Float.floatToRawIntBits(x+y);case "mul"->Float.floatToRawIntBits(x*y);
            case "lt"->x<y?-1:0;case "ge"->x>=y?-1:0;case "eq"->x==y?-1:0;case "ne"->x!=y?-1:0;
            case "and"->a&b;case "or"->a|b;case "xor"->a^b;case "iadd"->a+b;
            case "ishl"->a<<(b&31);case "ishr"->a>>(b&31);case "ushr"->a>>>(b&31);
            default->null;
        };
    }
    private static Map<String,Integer[]> copy(Map<String,Integer[]> input){var result=new HashMap<String,Integer[]>();input.forEach((k,v)->result.put(k,v.clone()));return result;}
    private static Map<String,Integer[]> merge(Map<String,Integer[]> left,Map<String,Integer[]> right){
        var result=new HashMap<String,Integer[]>();var keys=new HashSet<>(left.keySet());keys.addAll(right.keySet());
        for(String key:keys){var a=left.get(key);var b=right.get(key);var value=new Integer[4];for(int i=0;i<4;i++)if(a!=null&&b!=null&&Objects.equals(a[i],b[i]))value[i]=a[i];result.put(key,value);}return result;
    }
    private NativeSolarUnreadParticleLocation(){}
}
