"""Minecraft depth/coordinate binding only; original particle fade arithmetic stays in DXBC."""

VERTEX_HEADER=['uniform int HostUseSceneDepth;']


def vertex_outputs(position):
    return [f'gl_Position=HostClip*uintBitsToFloat({position});',
            '// Native v0.w is clip W, not the identity intermediate frame W.',
            'if(HostUseSceneDepth!=0) NativeV0.w=gl_Position.w;']


PIXEL_HEADER='''uniform int HostUseSceneDepth;
uniform sampler2D HostSceneDepth;
uniform mat4 HostInverseProjection;
// D3D integer pixel coordinates start at top left; the copied GL depth starts bottom left.
// Return inverse view depth so native cb2=(0,1) recovers its original linear depth input.
vec4 loadScene10(ivec2 p) {
    if(HostUseSceneDepth==0) return vec4(0);
    ivec2 size=textureSize(HostSceneDepth,0);
    ivec2 pixel=ivec2(p.x,size.y-1-p.y);
    if(any(lessThan(pixel,ivec2(0))) || any(greaterThanEqual(pixel,size))) return vec4(0);
    float depth=texelFetch(HostSceneDepth,pixel,0).r;
    vec2 ndc=(vec2(pixel)+0.5)/vec2(size)*2.0-1.0;
    vec4 view=HostInverseProjection*vec4(ndc,depth*2.0-1.0,1.0);
    return vec4(max(-view.w/view.z,0.0),0,0,0);
}'''.splitlines()

PROVENANCE=dict(mode='Minecraft copied depth or explicit empty-scene probe',
    copy='same-format GPU texture copy, once per explosion render pass',
    coordinates='D3D top-left integer pixel to GL bottom-left integer pixel',
    reconstruction='inverse Minecraft projection, return inverse view-space depth',
    cb2_when_enabled=[0,1,0,0],clip_w='HostClip output W replaces identity intermediate W',
    original_fade_arithmetic_changed=False,minecraft_in_game_verified=False)
