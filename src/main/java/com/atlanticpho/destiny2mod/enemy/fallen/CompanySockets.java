package com.atlanticpho.destiny2mod.enemy.fallen;

// Source mounts at attack sample zero. RACK uses the converted launcher rim (MC adapter).
public final class CompanySockets {
    private CompanySockets(){}
    public record Socket(int bone,float x,float y,float z,float rx,float ry,float rz,float origin){}
    private static final Socket SERVITOR=new Socket(1,-0.000000f,1.382444f,-0.864294f,0.019214f,0.987878f,-0.856389f,0.461421f);
    private static final Socket EXILE_SERVITOR=new Socket(1,-0.000000f,3.456110f,-2.160735f,0.016325f,1.057223f,-2.150970f,2.535087f);
    private static final Socket PRIME_SERVITOR=new Socket(1,-0.000000f,3.431864f,-2.322972f,0.016972f,1.041712f,-2.314273f,2.535087f);
    private static final Socket BARRIER_SERVITOR=SERVITOR;
    private static final Socket BRIG=new Socket(38,-3.282589f,3.059092f,-0.873830f,-1.740158f,2.023306f,-0.925429f,0.000000f);
    private static final Socket BRIG_TOP=new Socket(48,1.370168f,6.000214f,0.416336f,1.414892f,5.870868f,-0.036608f,0.000000f);
    private static final Socket BRIG_LEFT=new Socket(12,0.587956f,3.451761f,-1.955006f,0.610490f,3.234361f,-2.369744f,0.000000f);
    private static final Socket BRIG_RIGHT=new Socket(19,-0.587795f,3.451761f,-1.955012f,-0.565144f,3.248334f,-2.378086f,0.000000f);
    private static final Socket EXILE_BRIG=new Socket(38,-8.206472f,7.647730f,-2.184575f,-4.350394f,5.058266f,-2.313573f,0.000000f);
    private static final Socket EXILE_BRIG_TOP=new Socket(48,3.425419f,15.000535f,1.040841f,3.537230f,14.677169f,-0.091520f,0.000000f);
    private static final Socket EXILE_BRIG_LEFT=new Socket(12,1.469891f,8.629401f,-4.887515f,1.526226f,8.085901f,-5.924359f,0.000000f);
    private static final Socket EXILE_BRIG_RIGHT=new Socket(19,-1.469488f,8.629402f,-4.887529f,-1.412859f,8.120835f,-5.945215f,0.000000f);
    private static final Socket EXILE_BRIG_RACK=new Socket(25,0.000000f,12.203125f,2.746094f,0.051785f,12.117919f,1.476241f,0.000000f);
    private static final Socket FACTORY_BRIG=EXILE_BRIG;
    private static final Socket FACTORY_BRIG_TOP=EXILE_BRIG_TOP;
    private static final Socket FACTORY_BRIG_LEFT=EXILE_BRIG_LEFT;
    private static final Socket FACTORY_BRIG_RIGHT=EXILE_BRIG_RIGHT;
    private static final Socket FACTORY_BRIG_RACK=EXILE_BRIG_RACK;
    private static final Socket TRIPOD_TURRET=new Socket(12,-0.002969f,1.563443f,-1.628117f,-0.003101f,1.563618f,-1.628067f,0.000000f);
    private static final Socket ROTARY_TURRET=new Socket(16,0.000000f,1.558407f,-2.745894f,-0.000244f,1.558775f,-2.732218f,0.000000f);
    public static Socket port(FallenUnitEntity.Kind kind,CaptainRound shot){
        boolean top=shot==CaptainRound.BRIG_SHELL||shot==CaptainRound.LARGE_SHELL;
        boolean lower=shot==CaptainRound.BRIG||shot==CaptainRound.LARGE_BRIG;
        boolean right=shot==CaptainRound.BRIG_RIGHT||shot==CaptainRound.LARGE_RIGHT;
        return switch(kind){
            case SERVITOR -> SERVITOR;
            case EXILE_SERVITOR -> EXILE_SERVITOR;
            case PRIME_SERVITOR -> PRIME_SERVITOR;
            case BARRIER_SERVITOR -> BARRIER_SERVITOR;
            case BRIG -> top?BRIG_TOP:lower?BRIG_LEFT:right?BRIG_RIGHT:BRIG;
            case EXILE_BRIG -> shot==CaptainRound.LARGE_RACK?EXILE_BRIG_RACK:top?EXILE_BRIG_TOP:lower?EXILE_BRIG_LEFT:right?EXILE_BRIG_RIGHT:EXILE_BRIG;
            case FACTORY_BRIG -> shot==CaptainRound.LARGE_RACK?FACTORY_BRIG_RACK:top?FACTORY_BRIG_TOP:lower?FACTORY_BRIG_LEFT:right?FACTORY_BRIG_RIGHT:FACTORY_BRIG;
            case TRIPOD_TURRET -> TRIPOD_TURRET;
            case ROTARY_TURRET -> ROTARY_TURRET;
            default -> null;
        };
    }
}
