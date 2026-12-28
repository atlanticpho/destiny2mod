package com.atlanticpho.destiny2mod.client.render;

public final class SolarDodgeProbe {
    private static long last;
    public static void sample(long id){
        if(id<=0||last==id)return;
        for(var draw:NativeSkillHeldSourceCapture.diagnosticDraws())if(draw.held().cast()==id){
            System.out.println("[DodgeMesh] "+id+" "+draw.held().bodyClip()+" "+draw.model()+" "+draw.submittedPasses());
            last=id;
            return;
        }
    }
}
