package com.atlanticpho.destiny2mod.client.effects;

/** Camera-independent effect surfaces. Coordinates are emitter-local block units.
 * No world, damage, shader or texture dependency: the same mesh can be previewed offline. */
public final class EffectGeometry {
    public record Point(double x,double y,double z) {
        Point add(Point b){return new Point(x+b.x,y+b.y,z+b.z);}
        Point sub(Point b){return new Point(x-b.x,y-b.y,z-b.z);}
        Point mul(double s){return new Point(x*s,y*s,z*s);}
        double length(){return Math.sqrt(x*x+y*y+z*z);}
        Point unit(){double n=length();return n<1e-9?new Point(0,1,0):mul(1/n);}
        Point cross(Point b){return new Point(y*b.z-z*b.y,z*b.x-x*b.z,x*b.y-y*b.x);}
    }
    public record Tint(float r,float g,float b,float alpha){}
    @FunctionalInterface public interface Sink {void quad(Point a,Point b,Point c,Point d,Tint tint);}
    public enum Shape { IMPACT, PULSE, ORB, HELIX, CONE }
    public static Shape shape(String name){return switch(name){
        case "arc_detonation","ballistic_impact","kinetic_concussion","super_slam","storm_impact","thundercrash_impact","flash_burst" -> Shape.IMPACT;
        case "pulse_shell","thunder_wave" -> Shape.PULSE;
        case "grenade_core","ball_lightning","orb_of_power" -> Shape.ORB;
        case "storm_aura","super_body_pulse" -> Shape.HELIX;
        case "lightning_cone" -> Shape.CONE;
        default -> null;
    };}
    public static double radius(String name){return switch(name){
        case "grenade_core" -> .16;
        case "orb_of_power" -> .12;
        case "ball_lightning" -> .80;
        case "super_body_pulse","storm_aura" -> .60;
        case "thundercrash_impact","super_slam" -> 3.4;
        case "flash_burst" -> 2.2;
        default -> 2.8;
    };}
    private static final Point ZERO=new Point(0,0,0);
    private static double clamp(double n){return Math.max(0,Math.min(1,n));}
    public static void emit(Shape shape,double age,double duration,long seed,double radius,int detail,Sink out){
        if(shape==null||!Double.isFinite(age+duration+radius)||age<0||duration<=0||age>=duration||radius<=0)return;
        int n=Math.max(12,Math.min(48,detail));double t=age/duration,fade=Math.min(1,t*18)*Math.pow(1-t,1.3),spin=age*6.2+(seed&1023)*.017;
        if(fade<.002)return;
        Tint blue=new Tint(.16f,.55f,1f,(float)(fade*.65));Tint core=new Tint(.72f,.91f,1f,(float)(fade*.95));
        switch(shape){
            case IMPACT, PULSE -> {
                double r=radius*(.12+.88*(1-Math.pow(1-t,3)));
                torus(out,r,Math.max(.018,radius*.018),.07,n,0,blue,spin);
                torus(out,r*.76,Math.max(.012,radius*.011),.19,n,0,core,-spin);
                shell(out,r,r*.40,.08,n/2,new Tint(.13f,.45f,1f,(float)(fade*.13)),spin);
                skirt(out,r,.13*radius,n,spin,new Tint(.25f,.65f,1f,(float)(fade*.36)));
                // Curved shell ribs have height and different azimuths, never face the camera.
                for(int i=0;i<(shape==Shape.IMPACT?7:5);i++){
                    Point last=null;double az=i*Math.PI*2/7+spin*.10;
                    for(int k=0;k<=n/2;k++){
                        double a=k*Math.PI/n*2;Point p=new Point(Math.cos(az)*r*Math.cos(a),.1+Math.sin(a)*r*.40,Math.sin(az)*r*Math.cos(a));
                        if(last!=null)tube(out,last,p,.016*(1-t)+.004,blue);last=p;
                    }
                }
                if(shape==Shape.IMPACT)for(int i=0;i<7;i++){
                    double a=i*Math.PI*2/7+(seed&15);Point end=new Point(Math.cos(a)*r*.75,r*(.3+.25*Math.sin(i*1.7)),Math.sin(a)*r*.75);
                    tube(out,ZERO,end,.027*(1-t),core);
                }
            }
            case ORB -> {
                double r=radius*(.80+.08*Math.sin(age*12));
                for(int axis=0;axis<3;axis++)torus(out,r,.025*radius,0,n,axis,axis==0?core:blue,spin+axis*.7);
                shell(out,r*.74,r*.82,-r*.8,n/2,new Tint(.25f,.65f,1f,(float)(fade*.30)),spin);
                helix(out,r*.77,r*1.4,spin,n,2,core,-r*.7);
            }
            case HELIX -> {
                helix(out,radius,1.85,spin,n,3,blue,-.80);
                helix(out,radius*.86,1.90,-spin*.8,n,2,core,-.80);
                spiralRibbon(out,radius,1.9,spin,n,3,new Tint(.22f,.61f,1f,(float)(fade*.48)));
                spiralRibbon(out,radius*.73,1.8,-spin*.8+1.4,n,2,new Tint(.58f,.80f,1f,(float)(fade*.52)));
                torus(out,radius*.92,.017,-.77,n,0,blue,spin);
            }
            case CONE -> {
                double h=radius*(.35+t*.65);
                for(int i=0;i<7;i++){
                    double a=i*Math.PI*2/7+spin*.18;Point last=ZERO;
                    for(int k=1;k<=n/3;k++){
                        double u=k/(double)(n/3),r=u*h*.32;Point p=new Point(Math.cos(a+u*2)*r,u*h,Math.sin(a+u*2)*r);
                        tube(out,last,p,.025*(1-u*.8),i%2==0?core:blue);last=p;
                    }
                }
            }
        }
    }
    private static void shell(Sink out,double radius,double height,double base,int detail,Tint tint,double phase){
        int n=Math.max(8,detail);
        for(int row=0;row<5;row++)for(int col=0;col<n;col++){
            double a=col*Math.PI*2/n,b=(col+1)*Math.PI*2/n,u=row*Math.PI/10,v=(row+1)*Math.PI/10;
            float alpha=tint.alpha()*(float)(.35+.65*Math.abs(Math.sin(a*3+phase+row*.7)))*(1-row*.12f);
            out.quad(shellPoint(a,u,radius,height,base,phase),shellPoint(b,u,radius,height,base,phase),shellPoint(b,v,radius,height,base,phase),shellPoint(a,v,radius,height,base,phase),new Tint(tint.r(),tint.g(),tint.b(),alpha));
        }
    }
    private static Point shellPoint(double a,double b,double r,double h,double y,double phase){
        double rr=r*Math.cos(b)*(1+.035*Math.sin(a*7+b*5+phase));return new Point(Math.cos(a)*rr,y+Math.sin(b)*h,Math.sin(a)*rr);
    }
    private static void skirt(Sink out,double r,double width,int n,double phase,Tint tint){
        for(int i=0;i<n;i++){
            double a=i*Math.PI*2/n,b=(i+1)*Math.PI*2/n;
            out.quad(skirtPoint(a,r-width,phase,.16),skirtPoint(a,r+width,phase,.03),skirtPoint(b,r+width,phase,.03),skirtPoint(b,r-width,phase,.16),tint);
        }
    }
    private static Point skirtPoint(double a,double r,double phase,double y){return new Point(Math.cos(a)*r,y+.06*Math.sin(a*9+phase),Math.sin(a)*r);}
    private static void spiralRibbon(Sink out,double r,double h,double phase,int n,int turns,Tint tint){
        for(int i=0;i<n*2;i++){
            double u=i/(double)(n*2),v=(i+1)/(double)(n*2);float alpha=tint.alpha()*(float)Math.sin((u+.001)*Math.PI);
            out.quad(ribbonPoint(u,r,h,phase,turns,-1),ribbonPoint(u,r,h,phase,turns,1),ribbonPoint(v,r,h,phase,turns,1),ribbonPoint(v,r,h,phase,turns,-1),new Tint(tint.r(),tint.g(),tint.b(),Math.max(0,alpha)));
        }
    }
    private static Point ribbonPoint(double u,double r,double h,double phase,int turns,int edge){
        double a=u*turns*Math.PI*2+phase,rr=r*(.76+.20*Math.sin(u*Math.PI))+.07*Math.sin(u*37+phase)+edge*.075;
        return new Point(Math.cos(a)*rr,-.8+h*u+edge*.07*Math.sin(u*Math.PI),Math.sin(a)*rr);
    }
    private static void helix(Sink out,double radius,double height,double phase,int n,int turns,Tint tint,double base){
        Point last=null;
        for(int i=0;i<=n*2;i++){
            double u=i/(double)(n*2),a=u*turns*Math.PI*2+phase,r=radius*(.82+.16*Math.sin(u*Math.PI));
            Point p=new Point(Math.cos(a)*r,base+height*u,Math.sin(a)*r);
            if(last!=null)tube(out,last,p,.013+.016*Math.sin(u*Math.PI),tint);last=p;
        }
    }
    private static void torus(Sink out,double radius,double thickness,double y,int n,int axis,Tint tint,double phase){
        Point last=null;
        for(int i=0;i<=n;i++){
            double a=i*Math.PI*2/n+phase,r=radius*(1+.014*Math.sin(a*7+phase));Point p=switch(axis){
                case 1 -> new Point(Math.cos(a)*r,Math.sin(a)*r,y);
                case 2 -> new Point(y,Math.cos(a)*r,Math.sin(a)*r);
                default -> new Point(Math.cos(a)*r,y,Math.sin(a)*r);
            };
            if(last!=null)tube(out,last,p,thickness,tint);last=p;
        }
    }
    /** A triangular prism around the segment: visible from every camera direction. */
    private static void tube(Sink out,Point a,Point b,double radius,Tint tint){
        if(radius<=1e-5||tint.alpha()<.002)return;
        Point delta=b.sub(a);
        double length=delta.length();if(length<1e-7)return;
        Point direction=delta.mul(1/length),right=direction.cross(Math.abs(direction.y())>.92?new Point(1,0,0):new Point(0,1,0)).unit();
        Point vertical=direction.cross(right).unit().mul(radius*Math.sqrt(.75));
        Point p=right.mul(radius),side=p.mul(-.5),q=side.add(vertical),r=side.sub(vertical);
        Point ap=a.add(p),aq=a.add(q),ar=a.add(r),bp=b.add(p),bq=b.add(q),br=b.add(r);
        out.quad(ap,aq,bq,bp,tint);
        out.quad(aq,ar,br,bq,tint);
        out.quad(ar,ap,bp,br,tint);
    }
    private EffectGeometry(){}
}
