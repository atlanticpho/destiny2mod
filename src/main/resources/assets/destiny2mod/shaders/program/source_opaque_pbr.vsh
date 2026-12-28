#version 330 core
layout(location=0) in vec3 Position;
layout(location=1) in vec2 AtlasUv;
layout(location=2) in vec3 Normal;
layout(location=3) in vec4 Tangent;
uniform mat4 OriginalPose;
uniform mat3 OriginalNormal;
uniform vec4 UvTransform,DefaultTangent;
uniform float InvertV,VertexColors,HasTangents;
out vec2 producerTexCoord;
out vec3 producerViewPosition,producerViewNormal;
out vec4 producerVertexTangent;
void main(){
    producerTexCoord=AtlasUv*UvTransform.xy+UvTransform.zw;
    producerViewPosition=(OriginalPose*vec4(Position/16.0,1)).xyz;
    producerViewNormal=normalize(OriginalNormal*Normal);
    vec4 t=HasTangents>.5?Tangent:DefaultTangent;
    if(VertexColors>.5)producerVertexTangent=t*2.0-1.0;
    else {
        vec3 n=normalize(OriginalNormal*t.xyz);
        producerVertexTangent=vec4(n,t.w>0.0?1.0:-1.0);
    }
    vec2 atlas=vec2(AtlasUv.x,InvertV>.5?1.0-AtlasUv.y:AtlasUv.y);
    gl_Position=vec4(atlas*2.0-1.0,0,1);
}
