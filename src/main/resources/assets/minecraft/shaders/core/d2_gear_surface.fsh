#version 150
#moj_import <fog.glsl>
uniform sampler2D Sampler0;
uniform sampler2D Sampler2;
uniform sampler2D Sampler3;
uniform sampler2D Sampler4;
uniform sampler2D Sampler5;
uniform sampler2D Sampler6;
uniform sampler2D Sampler7;
uniform sampler2D Sampler8;
uniform sampler2D Sampler9;
uniform sampler2D Sampler10;
uniform int NativeMaterial;
uniform int NativeGbuffer;
uniform int LegacyEmission;
uniform int NativeDye;
uniform float DyeWeightScale;
uniform vec4 Dye0,Dye1,Dye2,Dye3,Dye4,Dye5;
uniform vec4 ColorModulator;
uniform vec3 Light0_Direction;
uniform vec3 Light1_Direction;
uniform mat4 ModelViewMat;
uniform float FogStart, FogEnd;
uniform int FogShape;
uniform vec4 FogColor;
in vec4 vertexColor;
in vec2 uv;
in vec2 lightUv;
in vec3 position;
in vec3 normal;
in vec3 viewPosition;
out vec4 fragColor;
vec3 linearColor(vec3 c){return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c));}
vec3 displayColor(vec3 c){c=max(c,vec3(0));return mix(12.92*c,1.055*pow(c,vec3(1.0/2.4))-.055,step(vec3(.0031308),c));}
#moj_import <destiny2_native_lighting.glsl>
#moj_import <destiny2_native_gbuffer.glsl>
#moj_import <destiny2_native_dye.glsl>
#moj_import <destiny2_native_view_color.glsl>
#moj_import <destiny2_native_shell_emission.glsl>
void main(){
    vec4 albedo=texture(Sampler0,uv);
    vec4 correspondence=NativeDye>=2?texture(Sampler8,uv):vec4(0);
    if(correspondence.a>=0.0&&albedo.a<.1)discard;
    vec3 N=normalize(normal),dpdx=dFdx(position),dpdy=dFdy(position);
    vec2 dx=dFdx(uv),dy=dFdy(uv);
    vec3 T=dpdx*dy.y-dpdy*dx.y;
    vec3 B=dpdy*dx.x-dpdx*dy.x;
    // Preserve the UV handedness. Mirrored atlas islands must not invert detail normals.
    float magnitude=max(dot(T,T),dot(B,B));
    if(magnitude<1e-12){T=normalize(cross(abs(N.y)<.99?vec3(0,1,0):vec3(1,0,0),N));B=cross(N,T);}
    else {float inverseScale=sign(dx.x*dy.y-dx.y*dy.x)*inversesqrt(magnitude);T*=inverseScale;B*=inverseScale;}
    vec3 normalOcclusion=texture(Sampler3,uv).rgb;vec2 xy=normalOcclusion.rg*2.0-1.0;
    N=normalize(mat3(T,B,N)*vec3(xy,sqrt(max(0.0,1.0-dot(xy,xy)))));
    vec3 V=normalize(transpose(mat3(ModelViewMat))*(-viewPosition));
    float rough=clamp(texture(Sampler4,uv).r,.05,1.0),metal=clamp(texture(Sampler5,uv).r,0.0,1.0),ao=normalOcclusion.b;
    vec3 base=linearColor(albedo.rgb),lightmap=linearColor(texture(Sampler2,lightUv).rgb);
    vec4 material=texture(Sampler6,uv);float code=0.0;
    if(NativeMaterial!=0&&material.a>.5){metal=material.g;code=material.r;}
    float emissionCode=material.b;
    if(NativeDye>=2){
        vec3 tangentNormal;
        float opacity;
        nativeDynamicDye(uv,correspondence,albedo,base,tangentNormal,rough,metal,ao,code,emissionCode,opacity);
        if(opacity<.1)discard;
        albedo.a=opacity;rough=max(.05,rough);
        N=normalize(mat3(T,B,normalize(normal))*tangentNormal);
        material=vec4(code,metal,emissionCode,1.0);
    }
    if(NativeGbuffer!=0&&NativeDye==1){
        vec4 weights=texture(Sampler9,uv);
        int slot=int(floor(weights.r*255.0+.5));
        if(weights.a>0.0&&slot>=0&&slot<6){
            float weight=(floor(weights.g*255.0+.5)*256.0+floor(weights.b*255.0+.5))/65535.0*DyeWeightScale;
            vec4 tint=slot==0?Dye0:slot==1?Dye1:slot==2?Dye2:slot==3?Dye3:slot==4?Dye4:Dye5;
            vec4 raw=texture(Sampler8,uv);
            nativeDyeGbuffer(linearColor(raw.rgb),tint.a==0.0?vec3(0):tint.rgb*weight,raw.a,base,emissionCode);
        }
    }
    nativeGearShellEmission(base,emissionCode,ao,uv);
    base=nativeGearViewColor(base,N,V,uv);
    vec3 lit=nativeGearLighting(Sampler7,base,N,V,rough,metal,ao,code,lightmap,Light0_Direction,Light1_Direction);
    if(NativeGbuffer!=0&&material.a>.5)lit+=base*nativeGbufferEmission(emissionCode);
    else if(LegacyEmission!=0){vec4 legacy=texture(Sampler10,uv);lit+=linearColor(legacy.rgb)*legacy.a;}
    float distance=FogShape==0?length(viewPosition):max(length(viewPosition.xz),abs(viewPosition.y));
    fragColor=linear_fog(vec4(displayColor(lit),albedo.a)*vertexColor*ColorModulator,distance,FogStart,FogEnd,FogColor);
}
