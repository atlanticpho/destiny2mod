#version 150
uniform sampler2D Sampler0,Sampler1,Sampler2,Sampler3;
uniform vec4 MaskUV,MaskParams,NearUV,FarUV,NearRemap,FarRemap,BlendParams;
uniform vec4 ColourUV,ColourUV2,ColourRemap,ColourRemap2,ColourBlend,Blue,Green,Other;
uniform vec3 Parallax,Intensity,Facing;
uniform float Opacity;
uniform vec3 VolumeScale;
uniform vec4 VolumeColour,VolumeParams;
uniform float GameTime;
in vec2 uv;
in vec3 eyePosition,N,T,B;
in vec3 worldSource;
out vec4 fragColor;
float volumeNoise(vec3 q){
    // Original t0=80D8A478 is 64x64x64, not the first 2D slice. s3 uses MIRROR.
    q=1.0-abs(mod(q,2.0)-1.0);q=clamp(q,vec3(.5/64.0),vec3(1.0-.5/64.0));
    float z=q.z*64.0-.5;float lo=floor(z),hi=min(63.0,lo+1.0);
    float a=texture(Sampler3,vec2(q.x,(q.y+lo)/64.0)).r;
    float b=texture(Sampler3,vec2(q.x,(q.y+hi)/64.0)).r;
    return mix(a,b,fract(z));
}
void main(){
    // 80A5B6C9 local parallax plus original volume field. Scene-depth soft
    // intersection remains external; MC coordinates provide world placement.
    vec3 view=normalize(-eyePosition);float facing=dot(view,normalize(N));
    vec2 offset=vec2(dot(view,T),dot(view,B))/max(abs(facing),.0001)*sign(facing);
    float a=clamp(texture(Sampler1,uv*NearUV.xy+NearUV.zw).r*NearRemap.x+NearRemap.y,0.0,1.0);
    float b=clamp(texture(Sampler1,uv*FarUV.xy+FarUV.zw-Parallax.x*offset).r*FarRemap.x+FarRemap.y,0.0,1.0);
    float blend=clamp(a*b*BlendParams.x*4.59479332+BlendParams.y,0.0,1.0);
    vec3 c=texture(Sampler2,uv*ColourUV.xy+ColourUV.zw-Parallax.y*offset).rgb*ColourRemap.x+ColourRemap.y;
    vec3 d=texture(Sampler2,uv*ColourUV2.xy+ColourUV2.zw-Parallax.z*offset).rgb*ColourRemap2.x+ColourRemap2.y;
    vec3 layers=clamp(c*d*ColourBlend.x*4.59479332+ColourBlend.y,0.0,100.0)+blend*Intensity.x;
    vec3 colour=layers.x*Blue.rgb+layers.y*Green.rgb+layers.z*Other.rgb;
    float mask=pow(max(0.0,texture(Sampler0,uv*MaskUV.xy+MaskUV.zw).r*MaskParams.x),MaskParams.y);
    mask=clamp(mask*MaskParams.z+MaskParams.w,0.0,1.0);
    float fresnel=pow(clamp(facing*facing*Facing.x+Facing.y,0.0,1.0),Facing.z);
    float noise=pow(max(0.0,volumeNoise(worldSource*VolumeScale+vec3(0,0,-2.0*fract(GameTime*1200.0*.083333)))),VolumeParams.x);
    vec3 emission=(colour*mask*Intensity.y*Intensity.z*4.59478998*fresnel+
        VolumeColour.rgb*clamp(noise,VolumeParams.y,VolumeParams.z)*VolumeParams.w)*Opacity;
    // Hue-preserving MC LDR adaptation; original HDR exposure/Bloom is external.
    fragColor=vec4(max(emission,vec3(0)),0);
}
