// Exact VS80C38B4D; coordinates and matrices are SOURCE coordinates.
// Caller must apply a single coherent axis/unit adapter to frame, eye and PV.
// p[0..7] are original GPU-prepared TEXCOORD attrs, NOT guessed CPU VM banks.
// SourceVsCb0[2]=Generic vec4 extern26/index2;
// [117].x=Particle extern27/field77;
// [103].x=0.3 - Particle extern27/field71 * 1.301.
// Static [97].x=0.25 and [132].x=1 come from original material cbuffer.
struct D2SolarHammerVertex{
 vec4 clip;vec4 v0;vec3 v1;float w1;vec3 v2;vec4 v3;vec4 v4;vec4 v5;vec3 world;
};
D2SolarHammerVertex d2SolarHammerVertex(int vertexId,vec4 p[8]){
 vec2 corners[4]=vec2[4](vec2(-1,1),vec2(-1,-1),vec2(1,1),vec2(1,-1));
 vec2 uvs[4]=vec2[4](vec2(0,0),vec2(0,1),vec2(1,0),vec2(1,1));
 int corner=vertexId%4;
 vec2 c=corners[corner];float s=sin(p[3].w),co=cos(p[3].w);
 c=vec2(c.x*co-c.y*s,c.y*co+c.x*s);
 vec3 velocity=(SourceFrame*vec4(p[1].xyz,0.0)).xyz;
 float speed=length(velocity),denom=0.0000999999975+speed;
 float stretch=min(1.0,0.0333333351*(p[5].x*denom));
 float backShift=c.x>0.0?0.0:stretch;
 vec3 center=(SourceFrame*vec4(p[2].xyz,1.0)).xyz;
 vec3 view=normalize(SourceEye-center);
 vec3 width=normalize(cross(view,normalize(velocity)));
 vec3 longitudinal=cross(width,view);
 vec3 world=center-backShift*velocity/denom+p[5].z*(longitudinal*c.x+width*c.y);
 float distance=length(SourceEye-center);
 float phase=fract(0.280000001*p[4].z);
 float phaseFade=clamp(3.33333302*(1.0+SourceVsCb0[103].x-phase),0.0,1.0);
 float rangeFade=clamp(min(5.0*distance-5.0*SourceVsCb0[97].x*phase-2.5,10000.0-distance),0.0,1.0);
 float stretchFade=max(0.0,1.0/(1.0+stretch/(2.0*p[5].z)));
 float alpha=rangeFade*phaseFade*stretchFade*SourceVsCb0[2].y*SourceVsCb0[117].x;
 if(p[1].w>0.999000013)alpha=0.0;
 D2SolarHammerVertex o;o.world=world;o.clip=SourceProjectionView*vec4(world,1.0);
 o.v0=vec4(uvs[corner],alpha,o.clip.w);o.v1=view;o.w1=p[5].w;
 o.v2=SourceEye-world;o.v3=p[0];o.v4=vec4(p[3].xyz,p[4].w);
 o.v5=vec4(p[4].xy,p[5].yz);
 if(alpha<9.99999997e-7||SourceVsCb0[132].x<9.99999997e-7)o.clip=vec4(10000,10000,-10000,1);
 return o;
}
