#version 150
// MC host resolve only. The emitter's original PS writes both MRTs unchanged.
// Original target1 remains preserved, not decoded as color/coverage/depth here.
uniform sampler2D SceneColor;
uniform sampler2D EncodedOffset;
uniform sampler2D SceneDepth;
uniform vec2 ResolveScale;
uniform float DepthGuardBlocks;
uniform mat4 InverseProjection;
in vec2 texCoord;
out vec4 fragColor;
float viewDepth(vec2 uv){
    vec4 p=InverseProjection*vec4(uv*2.0-1.0,texture(SceneDepth,uv).r*2.0-1.0,1.0);
    return p.z/p.w;
}
void main(){
    vec4 encoded=texture(EncodedOffset,texCoord);
    vec2 sampleUv=clamp(texCoord+(encoded.xy-encoded.zw)*ResolveScale,vec2(0.0),vec2(1.0));
    // Optional explicitly MC depth-edge policy. Disabled by the default 0.
    if(DepthGuardBlocks>0.0&&abs(viewDepth(texCoord)-viewDepth(sampleUv))>DepthGuardBlocks)sampleUv=texCoord;
    fragColor=texture(SceneColor,sampleUv);
}
