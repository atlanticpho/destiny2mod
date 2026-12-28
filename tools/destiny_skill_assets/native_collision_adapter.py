"""Bind host scene geometry to the untouched native spark collision instructions."""

EMPTY='''vec4 loadScene0(ivec2 p) { return vec4(0.5,0.5,1,1); }
vec4 loadScene1(ivec2 p) { return vec4(0); }'''

HEADER='''uniform int HostUseSceneCollision;
uniform sampler2D HostSceneDepth;
uniform mat4 HostInverseProjection;
uniform mat4 HostInverseClip;
bool hostSurface(ivec2 pixel, out vec3 position, out float linearDepth) {
    ivec2 size=textureSize(HostSceneDepth,0);
    position=vec3(0);linearDepth=1000000.0;
    if(any(lessThan(pixel,ivec2(0))) || any(greaterThanEqual(pixel,size))) return false;
    float z=texelFetch(HostSceneDepth,pixel,0).r;
    if(z>=1.0 || z<0.0) return false;
    vec2 ndc=(vec2(pixel)+0.5)/vec2(size)*2.0-1.0;
    vec4 h=vec4(ndc,z*2.0-1.0,1.0);
    vec4 local=HostInverseClip*h;
    vec4 view=HostInverseProjection*h;
    if(abs(local.w)<1e-12 || abs(view.w)<1e-12) return false;
    position=local.xyz/local.w;linearDepth=-view.z/view.w;
    return linearDepth>0.0;
}
bool hostGeometry(ivec2 d3dPixel,out vec3 normal,out float linearDepth) {
    normal=vec3(0,0,1);linearDepth=1000000.0;
    if(HostUseSceneCollision==0) return false;
    ivec2 pixel=ivec2(d3dPixel.x,textureSize(HostSceneDepth,0).y-1-d3dPixel.y);
    vec3 c,l,r,b,t;float z,zl,zr,zb,zt;
    if(!hostSurface(pixel,c,z)) return false;
    // Keep a small angular footprint at larger resolutions; single-pixel depth
    // differences amplify quantization error during repeated surface slides.
    int radius=max(2,textureSize(HostSceneDepth,0).x/80);
    bool vl=hostSurface(pixel+ivec2(-radius,0),l,zl),vr=hostSurface(pixel+ivec2(radius,0),r,zr);
    bool vb=hostSurface(pixel+ivec2(0,-radius),b,zb),vt=hostSurface(pixel+ivec2(0,radius),t,zt);
    if((!vl && !vr) || (!vb && !vt)) return false;
    // Select the nearer-depth neighbour on each axis to avoid spanning silhouettes.
    vec3 dx=vl && (!vr || abs(zl-z)<abs(zr-z)) ? c-l : r-c;
    vec3 dy=vb && (!vt || abs(zb-z)<abs(zt-z)) ? c-b : t-c;
    vec3 n=cross(dx,dy);float n2=dot(n,n);
    if(n2<1e-20) return false;
    normal=n*inversesqrt(n2);linearDepth=z;return true;
}
vec4 loadScene0(ivec2 p) {
    vec3 normal;float depth;
    hostGeometry(p,normal,depth);
    return vec4(normal*0.5+0.5,1);
}
vec4 loadScene1(ivec2 p) {
    vec3 normal;float depth;
    if(!hostGeometry(p,normal,depth)) return vec4(0);
    // Native cb0[0]=(1e-6,1) reconstructs depth; zero stays the far empty-scene sentinel.
    return vec4(max(1.0/depth-1e-6,0.0),0,0,0);
}'''

PROVENANCE=dict(mode='Copied Minecraft depth; camera-visible surfaces only',
    normals='Depth neighbours in particle coordinates; nearest-depth one-sided differences at max(2,width/80) pixels',
    clip='Actual Minecraft clip transform, D3D top-left pixel convention',
    depth='Positive view depth encoded for native cb0[0]=(1e-6,1)',
    missing_surface='Original far-depth and neutral-normal probe',
    native_collision_instructions_changed=False,minecraft_in_game_verified=False)


def install(shader):
    if shader.count(EMPTY)!=1:raise ValueError('Unexpected collision adapter insertion point')
    return shader.replace('// Empty-scene adapter. Native depth/normal collision bindings are not installed.',
        '// Host scene input adapter; native collision instructions below remain unchanged.').replace(EMPTY,HEADER)
