package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.render.GuardianPoseSockets;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.player.AbstractClientPlayer;
import org.joml.Matrix4f;

/** Test state outside the reserved mixin package; accessible after target merge. */
public final class ArcNativeStaffMeshScope {
    public final AbstractClientPlayer owner;
    public final long frame;
    public final boolean world;
    public NativeSkillMeshAssets.Binding attached,drawing;
    public float sourceTime;
    public Matrix4f socketMatrix;
    public int vertices;
    public boolean matricesMatch=true;
    public final Set<Integer> consumers=new LinkedHashSet<>();
    public ArcNativeStaffMeshScope(AbstractClientPlayer owner){this.owner=owner;frame=GuardianPoseSockets.frame();world=GuardianPoseSockets.worldPass();}
}
