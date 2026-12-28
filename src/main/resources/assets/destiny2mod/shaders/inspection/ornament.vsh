#version 330 core
layout(location=0) in vec3 pos;
layout(location=1) in vec3 normal;
layout(location=2) in vec4 tangent;
layout(location=3) in vec2 uv0;
layout(location=4) in vec2 uv1;
layout(location=5) in vec2 slots;
uniform mat4 projection,model;
out vec3 N,T,B,V;
out vec2 uv,detailUv;
flat out int vertexSlot;
void main(){
    vec4 p=model*vec4(pos,1);
    gl_Position=projection*p;
    V=-p.xyz;
    N=normalize(mat3(model)*normal);
    T=normalize(mat3(model)*tangent.xyz);
    B=cross(N,T)*tangent.w;
    uv=vec2(uv0.x,1.0-uv0.y);
    detailUv=uv1;
    vertexSlot=slots.x>.1?int(round(slots.x/.333))-1:int(round(slots.y/.333))+2;
}
