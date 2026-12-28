#version 150
// Both inputs are subrectangles of the same GUI atlas. Wrap only the
// exported bitmap, never the surrounding atlas or its horizontal mask.
uniform sampler2D Sampler0;
uniform vec4 DotUV;
uniform vec4 MaskUV;
uniform vec3 Tiles;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;

float tileAlpha(vec2 p) {
    vec2 atlas=vec2(textureSize(Sampler0,0));
    vec2 size=round((DotUV.zw-DotUV.xy)*atlas);
    vec2 pos=fract(p)*size-0.5;
    vec2 f=fract(pos);
    ivec2 origin=ivec2(round(DotUV.xy*atlas));
    // Float mod can round a multiple of 26 up to the tile width and
    // address a neighbouring sprite. Both fetch indices must stay local.
    ivec2 span=ivec2(size);
    ivec2 a=(ivec2(floor(pos))+span)%span;
    ivec2 b=(a+ivec2(1))%span;
    a+=origin;
    b+=origin;
    return mix(mix(texelFetch(Sampler0,a,0).a,texelFetch(Sampler0,ivec2(b.x,a.y),0).a,f.x),
               mix(texelFetch(Sampler0,ivec2(a.x,b.y),0).a,texelFetch(Sampler0,b,0).a,f.x),f.y);
}
void main(){
    vec2 halfTexel=0.5/vec2(textureSize(Sampler0,0));
    vec2 maskUV=clamp(mix(MaskUV.xy,MaskUV.zw,uv),MaskUV.xy+halfTexel,MaskUV.zw-halfTexel);
    float mask=Tiles.z>0.0?texture(Sampler0,maskUV).a:1.0;
    fragColor=vec4(tint.rgb,tint.a*tileAlpha(uv*Tiles.xy)*mask);
}
