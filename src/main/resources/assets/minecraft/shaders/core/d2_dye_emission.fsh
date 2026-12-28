#version 150
uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform float WeightScale;
uniform vec4 Dye0;
uniform vec4 Dye1;
uniform vec4 Dye2;
uniform vec4 Dye3;
uniform vec4 Dye4;
uniform vec4 Dye5;
in vec4 vertexColor;
in vec2 texCoord0;
out vec4 fragColor;
#moj_import <destiny2_native_gbuffer.glsl>
#moj_import <destiny2_native_lighting.glsl>
vec3 srgbToLinear(vec3 color){return mix(color/12.92,pow((color+.055)/1.055,vec3(2.4)),step(vec3(.04045),color));}
vec3 linearToSrgb(vec3 color){
    bvec3 low=lessThanEqual(color,vec3(0.0031308));
    return mix(1.055*pow(color,vec3(1.0/2.4))-0.055,12.92*color,low);
}
void main(){
    vec4 encoded=texture(Sampler0,texCoord0);
    if(encoded.a<=0.0)discard;
    int slot=int(floor(encoded.r*255.0+0.5));
    if(slot<0||slot>5)discard;
    float weight=(floor(encoded.g*255.0+0.5)*256.0+floor(encoded.b*255.0+0.5))/65535.0*WeightScale;
    vec4 tint=slot==0?Dye0:slot==1?Dye1:slot==2?Dye2:slot==3?Dye3:slot==4?Dye4:Dye5;
    if(tint.a==0.0||weight<=0.0)discard;
    vec4 raw=texture(Sampler1,texCoord0);vec3 color;float emissionCode;
    nativeDyeGbuffer(srgbToLinear(raw.rgb),tint.rgb*weight,raw.a,color,emissionCode);
    // Fallback additive pass shares the original o0/o2 consumer; it does not
    // invent exposure or normalize away the source emission intensity.
    vec3 emission=color*nativeGbufferEmission(emissionCode);
    fragColor=vec4(linearToSrgb(emission),encoded.a)*vertexColor;
}
