package com.atlanticpho.destiny2mod.client.effects;
import static com.atlanticpho.destiny2mod.client.effects.EffectGeometry.*;

/** Surface discharge in bone-local game blocks. No damage, hitbox or entity ownership. */
public final class WalkerEffectGeometry {
    private WalkerEffectGeometry() {}
    private static int detail(double distance) {
        if (!Double.isFinite(distance) || distance < 0 || distance > 80) return 0;
        return distance <= 24 ? 16 : distance <= 56 ? 10 : 6;
    }
    private static double strength(double time, double amount, double distance) {
        if (!Double.isFinite(time) || !Double.isFinite(amount) || detail(distance) == 0) return 0;
        return Math.clamp(amount, 0, 1) * Math.clamp((80 - distance) / 12, 0, 1);
    }
    /** Narrow animated bands hug one real chamber; no duplicate engine shell. */
    public static void engine(double time, double exposure, double distance, long seed,
                              Point center, double radius, double halfLength, Sink out) {
        double power = strength(time, exposure, distance);
        if (power <= 0 || !finite(center) || !Double.isFinite(radius) || radius <= 0
                || !Double.isFinite(halfLength) || halfLength <= 0) return;
        int n = detail(distance), bands = n == 6 ? 3 : 6;
        double step=2*Math.PI/n,cos=Math.cos(step),sin=Math.sin(step);
        double phase = (seed & 1023) * .013;
        for (int band = 0; band < bands; band++) {
            double p = (band / (double) bands + time * .36) % 1;
            if (p < 0) p++;
            double z = (p * 2 - 1) * halfLength, edge = Math.sin(p * Math.PI);
            double x=radius,y=0;
            for (int i = 0; i < n; i++) {
                double a=i*step,nx=i+1==n?radius:x*cos-y*sin,ny=i+1==n?0:x*sin+y*cos;
                double hot = .55 + .45 * Math.sin(a * 3 + time * 9 + phase + band);
                double width = radius * (.035 + .04 * hot);
                Tint tint = new Tint(1, (float) (.19 + .55 * hot), .04f, (float) (power * edge * (.25 + .6 * hot)));
                double low=center.z()+z-width,high=center.z()+z+width;
                out.quad(new Point(center.x()+x,center.y()+y,low),new Point(center.x()+nx,center.y()+ny,low),
                        new Point(center.x()+nx,center.y()+ny,high),new Point(center.x()+x,center.y()+y,high),tint);
                x=nx;y=ny;
            }
        }
        Tint strandTint=new Tint(1,.64f,.22f,(float)(power*.6));
        for (int j = 0; j < (n == 6 ? 1 : 3); j++) {
            double a = phase + j * 2.094 + time * .7;
            Point last = ring(center, radius * 1.015, a, -halfLength * .8);
            for (int k = 1; k <= 5; k++) {
                double z = halfLength * (-.8 + 1.6 * k / 5);
                Point next = ring(center,radius*(1.015+.05*Math.sin(k*2+time*17)),a+.1*Math.sin(k*3+time*20),z);
                strand(last,next,radius*.021,strandTint,out);last=next;
            }
        }
    }
    /** Coherent arcs follow the upper-leg frame, avoiding a duplicated charging mesh. */
    public static void legCharge(double time, double charge, double distance, long seed,
                                 Point start, Point end, double spread, Sink out) {
        double power = strength(time, charge, distance);
        if (power <= 0 || !finite(start) || !finite(end) || !Double.isFinite(spread) || spread <= 0) return;
        Point axis=end.sub(start);if(axis.length()<1e-6)return;Point unit=axis.unit();
        Point u=unit.cross(Math.abs(unit.y())<.9?new Point(0,1,0):new Point(1,0,0)).unit(),v=unit.cross(u);
        int n=detail(distance),segments=n==16?9:n==10?6:4,arcs=n==6?1:3;
        long tick=(long)Math.floor(time*24);
        for(int j=0;j<arcs;j++) {
            double a=j*Math.PI*2/arcs+(seed&255)*.025;Point rim=u.mul(Math.cos(a)).add(v.mul(Math.sin(a)));
            Point last=start.add(rim.mul(spread*.65));
            for(int i=1;i<=segments;i++) {
                double p=i/(double)segments,envelope=Math.sin(p*Math.PI);
                double noise=Math.sin((seed%997)+tick*12.9898+i*78.233+j*37.719);
                Point next=start.add(axis.mul(p)).add(rim.mul(spread*(.65+envelope*.5))).add(u.mul(noise*spread*.22*envelope));
                strand(last,next,spread*(.035+.025*power),new Tint(.38f,.68f,1,(float)(power*(.58+.25*noise))),out);last=next;
            }
        }
    }
    private static boolean finite(Point p) {
        return p!=null&&Double.isFinite(p.x())&&Double.isFinite(p.y())&&Double.isFinite(p.z());
    }
    private static Point ring(Point p,double r,double a,double z) {return p.add(new Point(r*Math.cos(a),r*Math.sin(a),z));}
    private static void strand(Point a,Point b,double r,Tint tint,Sink out) {
        Point d=b.sub(a).unit(),u=d.cross(Math.abs(d.y())<.9?new Point(0,1,0):new Point(1,0,0)).unit().mul(r),v=d.cross(u).mul(.8660254);
        Point[] q={u,u.mul(-.5).add(v),u.mul(-.5).sub(v)};
        for(int i=0;i<3;i++)out.quad(a.add(q[i]),b.add(q[i]),b.add(q[(i+1)%3]),a.add(q[(i+1)%3]),tint);
    }
}
