#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;
uniform vec4 GlyphColour,NoiseUV,GlyphParams;
uniform float GameTime,QuestFactor,QuestDistance;
in vec2 uv;
in vec3 eyePosition;
out vec4 fragColor;
void main(){
    // Source t2 mask, t1 point-filtered noise, t0 wrapped ramp; source overlay equation.
    float mask=texture(Sampler2,uv).r;
    vec2 noiseCoord=uv*NoiseUV.xy+NoiseUV.zw;
    ivec2 size=textureSize(Sampler1,0);
    float noise=texelFetch(Sampler1,ivec2(floor(fract(noiseCoord)*vec2(size))),0).r;
    // Original TFX output cb0[8] / quest cb0[10]: -frac(CurrentTime*.333333).
    float ramp=texture(Sampler0,vec2(GlyphParams.x*noise-fract(GameTime*1200.0*.333333),0)).r*GlyphParams.y;
    vec4 c=vec4(GlyphColour.rgb*mask,GlyphParams.x*mask);
    vec4 product=c*ramp;
    c=c*(vec4(ramp)+c-2.0*product)+product;
    c*=QuestFactor+QuestDistance*clamp(length(eyePosition)*.028571429-.14285715,0.0,1.0);
    vec3 emission=max(vec3(0),c.rgb*GlyphParams.z*c.a*GlyphParams.w);
    // Explicit display adapter. Original HDR/Bloom is not MC's LDR output.
    fragColor=vec4(emission,0);
}
