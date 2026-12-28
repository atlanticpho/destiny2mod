package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import java.nio.file.Path;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Current source projection branches, using the real SQRT/RSQRT math library.
 * No world, game bootstrap, shader compilation or GL context is created. */
public final class NativeSolarWorldFieldProjectionChecks {
    private static int checks;
    private static void near(float actual,float expected,String message){
        checks++;
        if(!Float.isFinite(actual)||Math.abs(actual-expected)>0.00001f)
            throw new AssertionError(message+": actual="+actual+" expected="+expected);
    }
    private static void mapping(NativeSolarWorldFieldProjection.View actual,float x,float y,float inverseSpan){
        var row=actual.mapping();near(row[0],x,"Original field map X");near(row[1],y,"Original field map Y");
        near(row[2],inverseSpan,"Original field inverse span X");near(row[3],inverseSpan,"Original field inverse span Y");
    }
    public static void main(String[] args){
        if(args.length!=1)throw new IllegalArgumentException("One verified current source-math DLL path required");
        var math=new NativeSolarOriginalMath(new NativeSolarFloatMath(Path.of(args[0]).toAbsolutePath()));
        float[] eye={11f,-17f,3f};
        var direction=new Matrix4f().m20(-3f).m21(-4f);
        var force=NativeSolarWorldFieldProjection.force(eye,direction,math);
        mapping(force,23.8f,-2.6f,1f/16f);
        var top=force.view().invert().transformPosition(new Vector3f());
        near(top.x,15.8f,"Actual source force eye X");near(top.y,-10.6f,"Actual source force eye Y");
        near(top.z,23f,"Actual source field height");
        var center=force.projection().mul(force.view()).transformProject(new Vector3f(15.8f,-10.6f,3f));
        near(center.x,0f,"Actual source field center clip X");near(center.y,0f,"Actual source field center clip Y");

        // The current initialized epsilon guards more than exact zero.
        mapping(NativeSolarWorldFieldProjection.force(eye,new Matrix4f().m20(0f).m21(-.003f),math),27f,-9f,1f/16f);
        mapping(NativeSolarWorldFieldProjection.force(eye,new Matrix4f().m20(0f).m21(0f),math),27f,-9f,1f/16f);
        var water=NativeSolarWorldFieldProjection.water(eye,new Matrix4f().m20(-1f).m21(0f),math);
        mapping(water,30.5f,-7f,.05f);
        mapping(NativeSolarWorldFieldProjection.water(eye,new Matrix4f().m20(0f).m21(0f),math),21f,-7f,.05f);
        // The two real source normalizers have different near-vertical rules.
        mapping(NativeSolarWorldFieldProjection.water(eye,new Matrix4f().m20(0f).m21(-.003f),math),21f,2.5f,.05f);
        var copy=water.mapping();copy[0]=-100;
        water.view().zero();water.projection().zero();
        mapping(water,30.5f,-7f,.05f);
        near(water.view().m33(),1f,"A caller mutated the retained source view");
        System.out.println("PASS NativeSolarWorldFieldProjectionChecks: "+checks+" checks; current initialized tolerance, separate SQRT/RSQRT branches, native lead/span/height and isolated snapshots");
    }
}
