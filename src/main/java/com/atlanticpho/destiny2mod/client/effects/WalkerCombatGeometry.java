package com.atlanticpho.destiny2mod.client.effects;

import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Point;
import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Sink;
import com.atlanticpho.destiny2mod.client.effects.EffectGeometry.Tint;

/** Small emitter-local volume meshes: no camera-facing billboard, shader, or gameplay state. */
public final class WalkerCombatGeometry {
    private static final Point X_AXIS=new Point(1,0,0),Y_AXIS=new Point(0,1,0);
    private static final Point ZERO=new Point(0,0,0);
    private static final Tint ARC=new Tint(.12f,.43f,1f,.65f), CORE=new Tint(.75f,.91f,1f,.96f);
    private static final Tint SOLAR=new Tint(1f,.26f,.035f,.78f);

    /** Local +Z is projectile forward. kind: 0 cannon, 1 machine gun, 2 rocket. */
    public static void projectile(int kind,double seconds,int detail,Sink out) {
        if(!Double.isFinite(seconds))return;
        if(kind==1) {
            tube(out,new Point(0,0,-.65),new Point(0,0,.17),.026,CORE);
            tube(out,new Point(0,0,-.95),new Point(0,0,.08),.065,ARC);
            return;
        }
        double radius=kind==2?.095:.16;
        tube(out,new Point(0,0,-.34),new Point(0,0,.19),radius,kind==2?SOLAR:CORE);
        tube(out,new Point(0,0,-1.25),new Point(0,0,-.10),radius*.45,kind==2?SOLAR:ARC);
        int n=Math.max(8,Math.min(24,detail));
        for(int band=0;band<(kind==2?2:3);band++) {
            Point last=null;
            for(int k=0;k<=n;k++) {
                double t=k/(double)n,a=t*Math.PI*4+seconds*19+band*Math.PI*2/3;
                double r=radius*(1.7+.25*Math.sin(t*27+seconds*17));
                Point p=new Point(Math.cos(a)*r,Math.sin(a)*r,(t-.70)*.90);
                if(last!=null)tube(out,last,p,.011,kind==2?SOLAR:ARC);
                last=p;
            }
        }
    }

    /** Ground warning/EMP volume, rendered in world-aligned emitter space. */
    public static void pulse(double progress,double radius,boolean warning,Sink out) {
        if(!Double.isFinite(progress+radius)||progress<0||progress>1||radius<=0)return;
        // Reach the gameplay boundary early, hold it bright, then dissipate.
        double travel=Math.min(1,progress/.48);
        double r=warning?radius:radius*(.08+.92*(1-Math.pow(1-travel,2)));
        double fade=warning?.3+.6*progress:progress<=.55?1:Math.pow((1-progress)/.45,.8);
        Tint waveTint=warning?null:new Tint(.07f,.27f,.9f,(float)(fade*.13));
        Tint color=new Tint(.12f,.46f,1f,(float)(fade*.6));
        int n=48;
        for(int i=0;i<n;i++) {
            double a=i*Math.PI*2/n,b=(i+1)*Math.PI*2/n;
            // Dim full-radius cue during charge, a broad expanding crest on discharge.
            double width=warning?.035:.14+.14*fade;
            out.quad(radial(a,r-width,.07),radial(b,r-width,.07),radial(b,r+width,.07),radial(a,r+width,.07),color);
            if(!warning) {
                // Low curved wave front has real height and is visible edge-on.
                double height=.2+1.1*fade;
                out.quad(radial(a,r,.07),radial(b,r,.07),radial(b,r*.94,height),radial(a,r*.94,height),
                    waveTint);
            }
        }
        Tint strandCore=new Tint(.7f,.88f,1,(float)(fade*.88));
        Tint branchTint=new Tint(.3f,.6f,1,(float)(fade*.65));
        int strands=warning?10:18;
        long flicker=(long)Math.floor(progress*(warning?45:18));
        for(int j=0;j<strands;j++) {
            double angle=j*Math.PI*2/strands+.11*Math.sin(j*7.3+flicker);
            double inner=warning?radius*.12:r*.40,outer=warning?radius*(.23+.11*progress):r;
            Point last=radial(angle,inner,warning?1.25:.1);
            for(int k=1;k<=7;k++) {
                double t=k/7.0,noise=Math.sin(j*71.31+k*27.71+flicker*8.3);
                double a=angle+noise*.10*Math.sin(t*Math.PI);
                double y=warning?1.25*(1-t)+.1:.12+Math.abs(noise)*.45*fade;
                Point next=radial(a,inner+(outer-inner)*t,y);
                tube(out,last,next,.014+.013*fade,color,.005+.005*fade,strandCore);
                if(k==3||k==5) {
                    Point branch=radial(a+.12*Math.signum(noise),inner+(outer-inner)*t+outer*.12,y+.22*fade);
                    tube(out,next,branch,.007,branchTint);
                }
                last=next;
            }
        }
    }

    private static Point radial(double angle,double radius,double y) {
        return new Point(Math.cos(angle)*radius,y,Math.sin(angle)*radius);
    }

    /** Impact volume: expanding electric filaments and a short white-hot core. */
    public static void impact(int kind,double progress,long seed,Sink out) {
        if(!Double.isFinite(progress)||progress<0||progress>=1)return;
        boolean cannon=kind==0;
        double size=cannon?3.5:.48, growth=1-Math.pow(1-progress,3), fade=Math.pow(1-progress,1.5);
        if(progress<.38) {
            double core=(cannon?.45:.09)*(1-progress/.38);
            tube(out,new Point(0,-core,0),new Point(0,core,0),core,
                new Tint(.72f,.92f,1,(float)(fade*.9)));
        }
        Tint arcTint=new Tint(.1f,.45f,1,(float)(fade*.8));
        Tint impactCore=new Tint(.7f,.9f,1,(float)fade);
        int count=cannon?16:7;
        for(int j=0;j<count;j++) {
            double y=1-2*(j+.5)/count, angle=j*2.399963+seed*.00013;
            Point dir=new Point(Math.cos(angle)*Math.sqrt(1-y*y),y,Math.sin(angle)*Math.sqrt(1-y*y));
            Point tangent=dir.cross(Math.abs(y)>.9?X_AXIS:Y_AXIS).unit();
            Point last=dir.mul(size*growth*.15);
            for(int k=1;k<=5;k++) {
                double t=k/5.0;
                Point next=dir.mul(size*growth*(.15+.85*t))
                    .add(tangent.mul(Math.sin(seed+j*53.1+k*17.7+Math.floor(progress*9))*size*.055*Math.sin(t*Math.PI)));
                tube(out,last,next,(cannon?.027:.012)*fade,arcTint,
                    (cannon?.009:.004)*fade,impactCore);
                last=next;
            }
        }
        if(cannon) {
            // Broken expanding hoops read as a volume from front, side and above.
            Tint hoopTint=new Tint(.16f,.52f,1,(float)(fade*.42));
            for(int band=0;band<3;band++) for(int i=0;i<24;i++) {
                if((i+band*3)%7==0)continue;
                double a=i*Math.PI/12,b=(i+1)*Math.PI/12,r=size*growth*(.75+band*.10);
                Point p=hoopPoint(a,r,band),q=hoopPoint(b,r,band);
                tube(out,p,q,.023*fade,hoopTint);
            }
        }
    }

    private static Point hoopPoint(double angle,double r,int band){
        double x=Math.cos(angle)*r,z=Math.sin(angle)*r;
        return band==1?new Point(x,z,0):band==2?new Point(0,x,z):new Point(x,0,z);
    }

    public static void beam(Point from,Point to,double radius,Tint tint,Sink out){tube(out,from,to,radius,tint);}

    private static void tube(Sink out,Point a,Point b,double radius,Tint color) {
        tube(out,a,b,radius,color,0,null);
    }
    private static void tube(Sink out,Point a,Point b,double radius,Tint color,double inner,Tint core){
        Point delta=b.sub(a);double length=delta.length();if(length<1e-7)return;
        Point direction=delta.mul(1/length),right=direction.cross(Math.abs(direction.y())>.92?X_AXIS:Y_AXIS).unit();
        Point up=direction.cross(right).unit();
        if(radius>0&&color.alpha()>=.002)prism(out,a,b,right.mul(radius),up.mul(radius),color);
        if(inner>0&&core.alpha()>=.002)prism(out,a,b,right.mul(inner),up.mul(inner),core);
    }
    private static void prism(Sink out,Point a,Point b,Point p,Point q,Tint color){
        Point ap=a.add(p),aq=a.add(q),ar=a.sub(p),as=a.sub(q);
        Point bp=b.add(p),bq=b.add(q),br=b.sub(p),bs=b.sub(q);
        out.quad(ap,aq,bq,bp,color);out.quad(aq,ar,br,bq,color);
        out.quad(ar,as,bs,br,color);out.quad(as,ap,bp,bs,color);
        out.quad(bp,bq,br,bs,color);out.quad(aq,ap,as,ar,color);
    }
    private WalkerCombatGeometry(){}
}
