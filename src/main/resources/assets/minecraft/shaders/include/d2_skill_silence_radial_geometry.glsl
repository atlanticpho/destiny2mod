// Original camera-facing half-meter quad. All vectors share one world basis.
struct D2SilenceRadialVertex { vec3 world; vec2 uv; float visibility; float opacity; };
D2SilenceRadialVertex d2SilenceRadialVertex(int sourceVertexId, vec4 v0, vec4 v1,
        vec4 v2, mat4 sourceFrame, vec3 cameraRight, vec3 cameraUp, vec3 eye,
        float genericVisibility, float particleVisibility) {
    vec2 corners[4]=vec2[4](vec2(-1,1),vec2(-1,-1),vec2(1,1),vec2(1,-1));
    vec2 uvs[4]=vec2[4](vec2(0,0),vec2(0,1),vec2(1,0),vec2(1,1));
    vec2 c=corners[sourceVertexId]; float s=sin(v1.w), co=cos(v1.w);
    c=vec2(co*c.x-s*c.y,co*c.y+s*c.x);
    vec3 center=(sourceFrame*vec4(v1.xyz,1.0)).xyz;
    float distance=length(eye-center);
    float visibility=clamp(min(distance*0.5-0.5,10000.0-distance),0.0,1.0)
        *genericVisibility*particleVisibility;
    if(v0.w>0.999000013)visibility=0.0;
    D2SilenceRadialVertex o;
    o.world=center+0.5*(cameraRight*c.x+cameraUp*c.y);
    o.uv=uvs[sourceVertexId];o.visibility=visibility;o.opacity=v2.y;return o;
}
