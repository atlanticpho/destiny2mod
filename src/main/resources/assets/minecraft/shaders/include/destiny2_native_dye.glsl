// Original common PlayerGear producer. Scope float4 layout is NativeDyeFields.NAMES.
uniform vec4 DyeFields[63];
uniform vec4 DyeRecipes[128];
uniform sampler2D Sampler11,Sampler12,Sampler13,Sampler14,Sampler15;
// Same producer invocation, before native o0/E normalisation. Consumers must
// use it only where the original correspondence map has an authored recipe.
vec3 nativeDyeRawColor;
float dyeSat(float x){return clamp(x,0.0,1.0);}
float dyeRemap(float value,vec4 r){return dyeSat(r.z+r.w*dyeSat(r.x+r.y*value));}
vec3 dyeOverlay(vec3 a,vec3 b){return clamp(a*clamp(b*4.0,0.0,1.0)+clamp(b-.25,0.0,1.0),0.0,1.0);}
ivec2 dyeWrap(ivec2 p,ivec2 size){return ivec2((p.x%size.x+size.x)%size.x,(p.y%size.y+size.y)%size.y);}
vec4 dyeTexel(sampler2D plate,ivec2 p,ivec2 size,bool srgb){
    vec4 c=texelFetch(plate,dyeWrap(p,size),0);if(srgb)c.rgb=linearColor(c.rgb);return c;
}
vec4 dyeDetail(sampler2D plate,vec2 sourceUv,bool srgb){
    ivec2 size=textureSize(plate,0);vec2 p=vec2(sourceUv.x,NativeDye==3?sourceUv.y:1.0-sourceUv.y)*vec2(size)-.5;
    ivec2 corner=ivec2(floor(p));vec2 weight=fract(p);
    return mix(mix(dyeTexel(plate,corner,size,srgb),dyeTexel(plate,corner+ivec2(1,0),size,srgb),weight.x),
               mix(dyeTexel(plate,corner+ivec2(0,1),size,srgb),dyeTexel(plate,corner+ivec2(1,1),size,srgb),weight.x),weight.y);
}
vec4 dyeDiffuse(int channel,vec2 sourceUv){return channel==0?dyeDetail(Sampler3,sourceUv,true):channel==1?dyeDetail(Sampler4,sourceUv,true):dyeDetail(Sampler5,sourceUv,true);}
vec4 dyeNormal(int channel,vec2 sourceUv){return channel==0?dyeDetail(Sampler6,sourceUv,false):channel==1?dyeDetail(Sampler9,sourceUv,false):dyeDetail(Sampler10,sourceUv,false);}

// Sampling/raster correspondence and source producer algebra are separate, allowing direct DXBC comparison.
void nativeDyeProducer(vec4 albedo,vec4 gs,vec4 sourceNormal,vec4 detail,vec4 dn,int channel,int part,
                       vec4 recipe0,vec4 recipe1,vec4 recipe2,vec4 recipe3,out vec3 base,out vec3 tangentNormal,
                       out float rough,out float metal,out float ao,out float code,out float emissionCode){
    int d=channel*21,p=d+3+part*9;
    vec4 params=DyeFields[p+2],worn=DyeFields[p+8],advanced=DyeFields[p+3],spec=DyeFields[d+2];
    float wear=dyeRemap(dyeSat((gs.a-.188235298)*1.231884),DyeFields[p+6]);bool dyeActive=gs.a>=40.0/255.0;
    vec3 tint=DyeFields[p].rgb,wt=DyeFields[p+5].rgb;
    vec3 raw=dyeActive?mix(dyeOverlay(mix(wt,dyeOverlay(wt,detail.rgb),dyeSat(worn.x)),albedo.rgb),
                        dyeOverlay(mix(tint,dyeOverlay(tint,detail.rgb),dyeSat(params.x)),albedo.rgb),wear):albedo.rgb;
    float detailRough=dyeSat(detail.a*dyeSat(gs.g*4.0)+dyeSat(gs.g-.25));
    vec4 r=DyeFields[p+4],wr=DyeFields[p+7];
    float smoothness=mix(mix(dyeRemap(gs.g,wr),dyeRemap(detailRough,wr),dyeSat(worn.z)),
                         mix(dyeRemap(gs.g,r),dyeRemap(detailRough,r),dyeSat(params.z)),wear);
    float amount=mix(dyeSat(worn.y),dyeSat(params.y),wear),cavity=dyeSat(dn.b+spec.z);
    smoothness=min(smoothness,1.0+amount*(cavity-1.0));
    float aa=dyeSat(advanced.y);if(aa>1e-4)smoothness=min(smoothness,(-2.0*aa-.2)*smoothness*-5.00250101-2.0*aa);
    if(!dyeActive)smoothness=gs.g;rough=clamp(1.0-dyeSat(smoothness),.05,1.0);
    metal=dyeActive?mix(dyeSat(worn.w),dyeSat(params.w),wear):dyeSat(gs.a*recipe3.x+recipe3.y);
    vec2 xy=sourceNormal.rg*recipe0.x+recipe0.y;if(dyeActive)xy+=(dn.rg*spec.x+spec.y)*amount;
    tangentNormal=vec3(xy,sqrt(max(0.0,1.0-dot(xy,xy))));
    tangentNormal=dot(tangentNormal,tangentNormal)<1e-24?vec3(0,0,1):normalize(tangentNormal);ao=dyeSat(gs.r);
    vec3 emission=vec3(0);float mask=pow(dyeSat((gs.b-.156862751)*1.18604648),recipe0.z);
    if(recipe1.x==2.0){vec4 et=DyeFields[p+1];if(dyeActive&&et.a!=0.0)emission=et.rgb*recipe0.w*mask*wear;}
    else if(recipe1.x==1.0)emission=recipe1.yzw*recipe0.w*mask;
    nativeDyeRawColor=raw;
    nativeDyeGbuffer(raw,emission,gs.r,base,emissionCode);base*=recipe2.rgb;
    float gate=dyeActive?dyeSat(params.w):dyeSat(gs.a*recipe3.x+recipe3.y),index=dyeActive?advanced.x:recipe2.w;
    code=gate<=.0500000007?clamp((index+128.5)/256.0,0.0,1.0):0.0;
}
// Existing producers keep the historical source-program default.
void nativeDyeProducer(vec4 albedo,vec4 gs,vec4 sourceNormal,vec4 detail,vec4 dn,int channel,int part,
                       vec4 recipe0,vec4 recipe1,vec4 recipe2,out vec3 base,out vec3 tangentNormal,
                       out float rough,out float metal,out float ao,out float code,out float emissionCode){
    nativeDyeProducer(albedo,gs,sourceNormal,detail,dn,channel,part,recipe0,recipe1,recipe2,vec4(7.96875,0,0,0),
                      base,tangentNormal,rough,metal,ao,code,emissionCode);
}
// Negative correspondence IDs are independent Decals, not Gear. Each map
// component is an exact 24-bit integer storing two linear UNORM12 samples.
vec2 decalPair(float a){
    float hi=floor(a/4096.0);
    return vec2(hi,a-4096.0*hi)/4095.0;
}
float decalGloss(sampler2D plate,vec2 uv0){
    ivec2 size=textureSize(plate,0);
    vec2 p=fract(uv0)*vec2(size)-.5;
    ivec2 c=ivec2(floor(p));vec2 f=fract(p);
    return mix(mix(texelFetch(plate,dyeWrap(c,size),0).a,texelFetch(plate,dyeWrap(c+ivec2(1,0),size),0).a,f.x),
               mix(texelFetch(plate,dyeWrap(c+ivec2(0,1),size),0).a,texelFetch(plate,dyeWrap(c+ivec2(1),size),0).a,f.x),f.y);
}
void nativeDecal(vec4 map,vec2 atlasUv,out vec3 base,out float rough,out float metal,out float opacity){
    int tag=int(-map.a),slot=tag&7,channel=slot/2;
    int d=channel*21,p=d+3+(slot%2)*9;
    vec2 rg=decalPair(map.x),bg=decalPair(map.y),aw=decalPair(map.z);
    bool enabled=(tag&32)!=0;
    base=vec3(rg,bg.x);
    vec4 params=DyeFields[p+2];
    if(enabled)base=dyeOverlay(base,DyeFields[p].rgb);
    nativeDyeRawColor=base;
    opacity=aw.x;
    if((tag&16)!=0){
        vec4 wear=DyeFields[p+6];
        opacity=dyeSat(aw.x*(wear.z+wear.w*dyeSat(wear.x+wear.y*aw.y)));
    }
    metal=enabled?dyeSat(params.w):0.0;
    float gloss=0.0;
    if((tag&8)!=0){
        gloss=bg.y;
        if(enabled){
            float weight=dyeSat(params.z);
            if(weight>0.0){
                int recipe=tag/64-1;
                vec4 rect=DyeRecipes[recipe],uv=DyeRecipes[recipe+1],dd=DyeFields[d];
                vec2 pixel=floor(atlasUv*vec2(textureSize(Sampler8,0)));
                vec2 uv0=uv.xy+(clamp(pixel-rect.xy,vec2(0),rect.zw)+.5)*uv.zw;
                vec2 q=uv0*dd.xy+dd.zw;
                float detail=channel==0?decalGloss(Sampler3,q):channel==1?decalGloss(Sampler4,q):decalGloss(Sampler5,q);
                gloss=mix(gloss,detail,weight);
            }
            gloss=dyeRemap(gloss,DyeFields[p+4]);
        }
    }
    rough=1.0-gloss;
}

void nativeDynamicDye(vec2 atlasUv,vec4 map,vec4 original,out vec3 base,out vec3 tangentNormal,out float rough,out float metal,
                      out float ao,out float code,out float emissionCode,out float opacity){
    opacity=original.a;
    if(map.a<.5){
        vec4 fallbackNormal=texture(Sampler14,atlasUv);
        vec2 xy=fallbackNormal.rg*2.0-1.0;tangentNormal=vec3(xy,sqrt(max(0.0,1.0-dot(xy,xy))));
        ao=fallbackNormal.b;
        if(map.a<0.0){
            nativeDecal(map,atlasUv,base,rough,metal,opacity);
            code=0.0;emissionCode=.5;
        }else{
            vec4 fallbackMaterial=texture(Sampler15,atlasUv);
            base=linearColor(original.rgb);rough=max(.05,fallbackMaterial.r);metal=fallbackMaterial.g;
            code=fallbackMaterial.b;emissionCode=fallbackMaterial.a;
        }
        return;
    }
    int slot=int(floor(map.b+.5)),channel=slot/2,part=slot%2,recipe=(int(floor(map.a+.5))-1)*4;
    vec4 dd=DyeFields[channel*21],dn=DyeFields[channel*21+1];
    vec4 albedo=texture(Sampler11,atlasUv);albedo.rgb=linearColor(albedo.rgb);
    nativeDyeProducer(albedo,texture(Sampler12,atlasUv),texture(Sampler13,atlasUv),
        dyeDiffuse(channel,map.rg*dd.xy+dd.zw),dyeNormal(channel,map.rg*dn.xy+dn.zw),channel,part,
        DyeRecipes[recipe],DyeRecipes[recipe+1],DyeRecipes[recipe+2],DyeRecipes[recipe+3],base,tangentNormal,rough,metal,ao,code,emissionCode);
}
