import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

/** Checks the installed MC bytecode, including the exact local targeted by the mixin. */
public final class VerifyReticleHook {
    public static void main(String[] args)throws Exception {
        var node=new ClassNode();
        try(var in=ClassLoader.getSystemResourceAsStream("net/minecraft/client/renderer/GameRenderer.class")) {
            if(in==null)throw new AssertionError("MC class missing");new ClassReader(in).accept(node,0);
        }
        var method=node.methods.stream().filter(m->m.name.equals("renderLevel")).findFirst().orElseThrow();
        int lens=-1,bob=-1,slot=-1,stores=0;
        for(int i=0;i<method.instructions.size();i++) {
            var insn=method.instructions.get(i);
            if(insn instanceof MethodInsnNode call) {
                if(call.name.equals("getProjectionMatrix") && lens<0) {
                    lens=i;var next=insn.getNext();while(next!=null && next.getOpcode()<0)next=next.getNext();
                    if(!(next instanceof VarInsnNode v) || v.getOpcode()!=Opcodes.ASTORE)throw new AssertionError("projection local changed");
                    slot=v.var;
                }
                if(call.name.equals("bobHurt") && bob<0)bob=i;
            }
        }
        for(var insn:method.instructions)if(insn instanceof VarInsnNode v && v.getOpcode()==Opcodes.ASTORE && v.var==slot)stores++;
        int firstMatrix=method.localVariables.stream().filter(v->v.desc.equals("Lorg/joml/Matrix4f;"))
            .mapToInt(v->v.index).min().orElseThrow();
        if(lens<0 || lens>=bob || stores!=1 || slot!=firstMatrix)throw new AssertionError("unstable reticle hook: "+lens+","+bob+","+stores+","+slot);
        System.out.println("MC reticle hook verified: first Matrix4f local, one STORE, before bobHurt/bobView");
    }
}
