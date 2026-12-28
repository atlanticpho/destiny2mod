"""Full-resolution Minecraft input adapter for the original dual-depth particle shaders.

With equal native depths both original color targets agree. Use target 0 and its
native coverage; keep original four outputs available for independent validation.
"""
import native_depth_adapter as depth

HEADER=['uniform int HostUseSingleDepth;']+depth.PIXEL_HEADER+['''vec4 hostDualDepth(vec2 uv) {
    if(HostUseSingleDepth==0) return texture(t10,uv);
    if(HostUseSceneDepth==0) return vec4(1000000,1000000,0,1);
    float inverseDepth=loadScene10(ivec2(uv*vec2(textureSize(HostSceneDepth,0)))).x;
    float d=inverseDepth>0.0?1.0/inverseDepth:1000000.0;
    return vec4(d,d,0,1);
}''']


def install(shader):
    if 'texture(t10,(' not in shader:raise ValueError('Expected original dual depth sample')
    return shader.replace('texture(t10,(', 'hostDualDepth((')
