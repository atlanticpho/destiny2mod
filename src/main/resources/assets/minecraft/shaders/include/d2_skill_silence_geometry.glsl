// Exact source VS80C39DC8 billboard math, ten GPU-prepared vec4 attrs.
// CPU particle banks are NOT this stream. No default size/opacity is invented.
struct D2SilenceVertex { vec4 clip;vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;
 vec4 v5;vec4 v6;vec4 v7;vec2 v8;vec3 world; };
D2SilenceVertex d2SilenceVertex(int vertexId,vec4 p[10],mat4 frame,
 vec3 eye,vec3 cameraRight,vec3 cameraUp,vec3 cameraForward,mat4 projectionView,
 float generic2y,float particleVisibility,float source106){
 int corner=vertexId%4;
 vec2 corners[4]=vec2[4](vec2(-1,1),vec2(-1,-1),vec2(1,1),vec2(1,-1));
 vec2 uvs[4]=vec2[4](vec2(0,0),vec2(0,1),vec2(1,0),vec2(1,1));
 float angle=p[8].x*6.28200006+p[5].y;
 vec2 c=corners[corner];
 c=vec2(c.x*cos(angle)-c.y*sin(angle),c.y*cos(angle)+c.x*sin(angle));
 vec3 center=(frame*vec4(p[3].xyz,1.0)).xyz;
 vec3 delta=(cameraRight*c.x+cameraUp*c.y)*p[7].x;
 vec3 eyeVector=eye-center;float distance=length(eyeVector);
 vec3 world=center+delta+normalize(eyeVector)*p[6].w;
 float phase=fract(.280000001*p[5].z);
 // p[5].z = source birth particle ordinal; elapsedSeconds is p[2].w.
 float ordinalFade=clamp(3.33333302*(1.0+source106-phase),0.0,1.0);
 float rangeFade=clamp(min(distance*.166666999-6.0*phase*.166666999-1.33333302,10000.0-distance),0.0,1.0);
 float alpha=rangeFade*ordinalFade*generic2y*particleVisibility;
 if(p[3].w>.999000013)alpha=0.0;
 D2SilenceVertex o;o.world=world;o.clip=projectionView*vec4(world,1.0);
 o.v0=vec4(uvs[corner],alpha,o.clip.w);
 o.v1=vec4((normalize(delta)-cameraForward)*.850000024+cameraForward,0.0);
 o.v2=vec4(eye-world,0.0);o.v3=p[0];o.v4=p[1];o.v5=p[4];
 o.v6=vec4(p[2].w,p[5].w,p[6].xy);o.v7=vec4(0.0,p[6].z,0.0,p[7].x);o.v8=p[7].yz;
 if(alpha<9.99999997e-7||p[7].y<9.99999997e-7)o.clip=vec4(10000,10000,-10000,1);
 return o;
}
