#version 150
uniform sampler2D Sampler0,SourcePalette,SourceShape,SourceNoise;
uniform float Mode,FieldTime;
uniform vec4 CageScroll,CageMask;
uniform vec3 CageColor;
uniform vec2 BurstProjection;
uniform vec4 BurstUV,BurstTint,BurstParams,BurstPalette;
uniform sampler2D BurstDetail;
in vec2 uv;
in vec4 tint;
out vec4 fragColor;
// Reconstruct scene clip W using the world projection and active viewport.
// SourceNoise holds the shared depth snapshot during soft burst passes.
float burstGap(){
    float depth=texelFetch(SourceNoise,ivec2(gl_FragCoord.xy),0).r;
    float ndc=(2.*depth-gl_DepthRange.near-gl_DepthRange.far)/gl_DepthRange.diff;
    float delta=ndc-BurstProjection.x;
    if(abs(delta)<1.e-8)return 1.e8;
    return BurstProjection.y/delta-1./gl_FragCoord.w;
}
void main(){
    if(Mode>35.5){
        float a=clamp(pow(texture(Sampler0,uv).r,2.2)*BurstParams.x,0.,1.)*tint.a;
        fragColor=vec4(BurstTint.rgb*BurstTint.w*a,a);
        return;
    }
    if(Mode>34.5){
        vec2 shift=texture(BurstDetail,uv).rg-.5;
        vec2 coord=(uv+shift*BurstParams.x)*BurstUV.xy+BurstUV.zw;
        float maskValue=texture(SourceShape,coord).r*texture(Sampler0,uv).r;
        float fade=clamp(.5*burstGap(),0.,1.);
        float a=clamp(maskValue*BurstParams.z+BurstParams.y,0.,1.)*fade*tint.a;
        float index=pow(texture(Sampler0,mix(uv,1.-uv,round(BurstPalette.xy))).r,2.2);
        vec3 palette=texture(SourcePalette,vec2(index,BurstPalette.z+1.-fade)).rgb;
        float gate=pow(max(.001,BurstPalette.w),2.2);
        vec3 lit=max(vec3(0.),(palette-gate)/max(1.e-5,1.-gate))*BurstTint.rgb*BurstTint.w;
        vec3 neutral=vec3(dot(lit,vec3(.30,.59,.11)));
        fragColor=vec4(mix(neutral,lit,BurstParams.w)*a,a);
        return;
    }
    if(Mode>33.5){
        vec2 warp=texture(SourceShape,uv*BurstUV.xy+BurstUV.zw).rg-.5;
        float opacity=pow(texture(SourcePalette,uv+warp*BurstParams.x).r,2.2/1.5);
        float a=clamp(opacity*BurstParams.z+BurstParams.y,0.,1.)*tint.a;
        a*=clamp(burstGap()/max(1.e-6,4.*BurstParams.w),0.,1.);
        fragColor=vec4(texture(Sampler0,uv).rgb*BurstTint.rgb*BurstTint.w*a,a);
        return;
    }
    if(Mode>32.5){
        float streak=pow(texture(Sampler0,uv).r,2.2);
        fragColor=vec4(vec3(.114501,.497931,1.)*streak*BurstTint.w*tint.a,0.);
        return;
    }
    float mask;
    vec3 source=tint.rgb;
    // MC world-target adaptation. Each pass uses its own sampled tracks and
    // bound source images. No scene depth, refraction target or synthetic edge.
    if(Mode>31.5){
        // Palette U comes from the first mask. Scene intersection selects V.
        vec2 coord=uv*CageScroll.xy+CageScroll.zw;
        float index=texture(Sampler0,coord).r;
        float density=texture(SourceShape,uv*vec2(3.,1.)).r;
        float span=.25+1.75*density;
        float intersection=clamp((burstGap()-span)/span,0.,1.);
        vec3 palette=texture(SourcePalette,vec2(index,1.-intersection)).rgb;
        float threshold=pow(max(.001,CageMask.x),2.2);
        vec3 emission=max(vec3(0.),(palette-threshold)/max(1.e-5,1.-threshold));
        float alpha=clamp(pow(max(density,0.),1./3.)*CageMask.z+CageMask.y,0.,1.);
        if(all(lessThan(emission*alpha,vec3(1.e-6))))discard;
        vec3 lit=CageMask.w*CageColor*emission;
        float luma=dot(lit,vec3(.30,.59,.11));
        fragColor=vec4(mix(vec3(luma),lit,.9)*clamp(tint.a*alpha,0.,1.)*intersection,0.);
        return;
    }
    if(Mode>30.5){
        // 80A5C29E: original T0.x/w mask and sampled 80A5C295 controls.
        // Forward adapter uses neutral exposure/fog and MC world depth.
        vec2 value=pow(max(texture(Sampler0,uv).ra,vec2(0.)),vec2(2.20000005));
        float red=max(0.,(value.x-2.51188652e-7)*1.00000024);
        float coverage=clamp(value.y*CageMask.y+CageMask.x,0.,1.);
        if(red*coverage<1.e-6)discard;
        float gap=burstGap()-CageMask.w*(1.-value.y);
        float fade=clamp(gap/(CageMask.w*(2.-value.y)),0.,1.);
        fragColor=vec4(vec3(.114500999,.497931004,1.)*red*CageMask.z*
                       clamp(tint.a*coverage,0.,1.)*fade,0.);
        return;
    }
    if(Mode>29.5){
        vec2 flow=texture(SourcePalette,uv+tint.gb*tint.r).rg-.5;
        float weight=texture(Sampler0,uv+flow*tint.b).r;
        fragColor=vec4(vec3(pow(weight,2.2)*tint.a*4.),0.);
        return;
    }
    if(Mode>28.5){
        vec2 drift=uv*CageScroll.xy+CageScroll.zw;
        vec2 flow=texture(SourceNoise,drift).rg-.5;
        vec2 p=uv+flow*CageMask.x;
        float shape=texture(SourceShape,p).r;
        float detail=texture(Sampler0,drift+flow*CageMask.z).r;
        vec3 palette=texture(SourcePalette,vec2(detail,CageMask.w)).rgb;
        fragColor=vec4(palette*source*shape*tint.a,0.);
        return;
    }
    if(Mode>27.5){
        vec2 flow=texture(SourceShape,uv+CageScroll.zw).rg-.5;
        float shape=texture(SourcePalette,uv+flow*CageMask.x).r;
        float detail=texture(Sampler0,uv*CageScroll.xy+CageScroll.zw).r;
        float weight=clamp((shape*detail-CageMask.y)*CageMask.z,0.,1.);
        fragColor=vec4(source*weight,0.);
        return;
    }
    if(Mode>26.5){
        // 80C3B332 mask pair, with the travel/fuse/impact phase supplied by MC.
        vec2 flow=texture(Sampler0,uv+vec2(FieldTime,tint.b)).rg-.5;
        float value=texture(SourcePalette,uv+flow*tint.r).r;
        float coverage=pow(value,2.2)*(1.-tint.g);
        fragColor=vec4(vec3(coverage),coverage);
        return;
    }
    if(Mode>20.5){
        if(Mode>25.5){
            // 80C3A0F2. T0.xw and the GPU particle color.
            vec2 spark=pow(max(texture(Sampler0,uv).ra,vec2(0.)),vec2(2.2));
            fragColor=vec4(spark.x*spark.y*source*tint.a,0.);
        }else if(Mode>24.5){
            // 80C3364B, TFX 80C37C0A outputs 118/119/122 from 80D8A32E.
            // Fractional offsets wrap. The tile and mirror bits are per spawn.
            vec2 warped=uv+(texture(SourcePalette,uv).rg-.5)*CageMask.y;
            warped=mix(warped,1.-warped,roundEven(vec2(CageScroll.x,CageMask.w)));
            float tile=floor(CageScroll.y*4.);
            float a=texture(Sampler0,warped*.5+tile*vec2(.5,.25)).r;
            float intensity=clamp(pow(a,2.2)+CageMask.z,0.,1.);
            fragColor=vec4(source*intensity*CageMask.x,0.);
        }else if(Mode>23.5){
            // 80C3A0A0. Combine the two energy outputs for MC's single world target.
            float a=pow(texture(SourcePalette,uv).r,2.2);
            vec3 detail=texture(Sampler0,uv*CageScroll.xy+CageScroll.zw).rgb;
            fragColor=vec4(source*detail*clamp(a*CageMask.x,0.,1.),0.);
        }else if(Mode>22.5){
            // 80A5AEC2 exports signed distortion, not an additive color.
            float a=clamp(pow(texture(SourcePalette,uv).r,2.2)*CageMask.x,0.,1.);
            vec2 offset=(2.*texture(Sampler0,uv*CageScroll.xy+CageScroll.zw).rg-1.)*CageMask.y;
            vec2 size=vec2(textureSize(SourceNoise,0));
            vec2 q=(gl_FragCoord.xy+offset*4.)/size;
            fragColor=vec4(texture(SourceNoise,clamp(q,vec2(0.),vec2(1.))).rgb*a,a);
        }else{
            // 80C3B1C0. Warp, power, threshold, color and gain from 80C37BF6.
            vec2 offset=texture(SourcePalette,uv*CageScroll.xy+CageScroll.zw).rg-.5;
            vec2 shape=pow(texture(Sampler0,uv+offset*CageMask.z).ra,vec2(2.2));
            float cut=pow(max(.001,CageMask.y),2.2);
            float f=max(0.,(shape.x-cut)/max(.00001,1.-cut))*clamp(shape.y*CageMask.w,0.,1.);
            fragColor=vec4(source*f*CageMask.x,0.);
        }
        return;
    }
    if(Mode>13.5){
        // 80CEF853, works 2..5. Native geometry, noise, mask, gradient
        // and shape. The MC pass has no D2 linear-depth or fog inputs.
        bool ground=Mode<14.5 || (Mode>15.5 && Mode<16.5);
        bool hit=Mode>15.5;
        vec2 st;
        if(ground){
            vec2 warp=texture(SourceNoise,uv*(hit?2.:1.)).rg;
            st=(uv+.15*(warp-.5))*(hit?1.:.5);
        }else{
            vec2 p=uv-.5;
            st=vec2(atan(p.y,p.x)/6.2831853+.5,length(p)*2.);
            st=st*vec2(2.,1.)+vec2(fract(FieldTime*.25),0.);
        }
        float pattern=texture(Sampler0,st).r;
        float shape=texture(SourceShape,uv).r;
        vec3 palette=texture(SourcePalette,vec2(pattern,hit?1.-tint.a:.25)).rgb;
        vec3 color=ground?(hit?vec3(.5055,.4613,1.):vec3(.1676,.1354,.8545)):vec3(.2397,.2122,.8256);
        if(ground&&!hit)palette=max(vec3(0.),(palette-.217637643)*1.27818012);
        float gain=ground?(hit?80.:3.):120.;
        fragColor=vec4(palette*color*min(1.,shape*tint.a)*gain,0.);
        return;
    }
    if(Mode>11.5){
        // 80CEF781 / 80CEF78D, two separately animated mask samples.
        bool inner=Mode>12.5;
        vec2 st=uv*(inner?1.:3.)+fract(FieldTime*(inner?vec2(-.75):vec2(.25,0.)));
        vec2 q=uv+(texture(Sampler0,st).rg-.5)*(inner?.1:.05);
        float m=texture(SourcePalette,q*(inner?vec2(1.,.5):vec2(.25))+
                fract(FieldTime*(inner?vec2(.1,.25):vec2(-.1,.25)))).r;
        float n=texture(SourcePalette,q*(inner?vec2(1.,.5):vec2(2.))+
                fract(FieldTime*(inner?vec2(-1.,.25):vec2(-.35)))).r;
        float opacity=inner?(.9*n+.01)*m:(.7*n+.09)*pow(clamp(1.-m/.9,0.,1.),.67)*pow(min(1.,m/.3),.75);
        vec3 color=inner?vec3(.583441,.447183,1.):vec3(.144298,.093225,.715564);
        fragColor=vec4(color*(inner?200.:30.)*opacity*opacity,0.);
        return;
    }
    if(Mode>10.5){
        fragColor=vec4(.018711217,.018711217,.016537026,.998046875);
        return;
    }
    if(Mode>9.5){
        // 80C33666 / 80C3363F. MC neutral depth and linear HDR exposure.
        float a=texture(Sampler0,uv*vec2(10.,5.)+CageScroll.xy).r;
        float b=texture(Sampler0,uv*2.+CageScroll.zw).r;
        float field=clamp(a*b*tint.r*tint.g*CageMask.y-.075,0.,1.);
        vec2 warp=texture(SourceShape,uv*2.).rg-.5;
        float grid=texture(SourcePalette,(uv+CageMask.x*warp)*vec2(4.,2.)+CageScroll.zw).r;
        float threshold=pow(max(.001,CageMask.z),2.2);
        float signal=max(0.,(grid-threshold)/max(.00001,1.-threshold));
        if(field*signal<.000001)discard;
        fragColor=vec4(CageColor*signal*field*CageMask.w,0.);
        return;
    }
    if(Mode>8.5){
        // 80CECD09 / 80CECD04, source mask, opacity and gain.
        float m=pow(texture(Sampler0,uv).r,2.2);
        fragColor=vec4(source*m*tint.a,0.);
        return;
    }
    if(Mode>7.5){
        // 80CECD10 / 80CECD0B. The three TFX transforms use emitter
        // clock 0. Neutral depth, atmosphere and lighting in this pass.
        vec2 st=uv*vec2(4.,.05)+vec2(-fract(FieldTime*.001),fract(FieldTime*.05));
        vec2 warp=(texture(SourceShape,st).rg-.5)*.1;
        vec2 q=uv+warp;
        float a=texture(SourcePalette,q*vec2(8.125,.25)+vec2(fract(FieldTime*.02),0.)).r;
        float b=texture(Sampler0,q*vec2(.25,1.)).r;
        float m=clamp(b*1.2-.1,0.,1.)*a;
        fragColor=vec4(source*m*tint.a,0.);
        return;
    }
    if(Mode>6.5){
        // 80CF8634 / 80CF7ABA. Atlas entry is selected at particle birth.
        float m=pow(texture(Sampler0,uv).r,2.2);
        fragColor=vec4(source*m*tint.a*10.,0.);
        return;
    }
    if(Mode>4.5){
        // Surface response 80808749. The mask atlas and age tracks come
        // from the selected 80806920 record. MC supplies neutral lighting.
        vec4 tex=texture(Sampler0,uv);
        float a=clamp(pow(max(0.,Mode>5.5?tex.a:tex.r),2.2)*tint.a*4.,0.,1.);
        if(a<.00001)discard;
        fragColor=vec4(tint.rgb*(Mode>5.5?pow(tex.r,2.2)*4.:1.)*a,a);
        return;
    }
    if(Mode>2.5){
        // 80CF3266 from 80CECD2F. Project its paired distortion and noise
        // masks onto the MC damage footprint or a moving victim.
        vec2 p=uv-.5;
        float radius=length(p)*2.;
        if(radius>=1.)discard;
        vec2 t=vec2(FieldTime*.1,FieldTime*.15);
        vec2 warp=(texture(Sampler0,uv+t).xy-.5)*.1;
        float a=texture(SourcePalette,uv+warp-t.yx).r*1.5;
        float b=texture(SourceShape,uv-warp+t).r*1.5;
        // Keep the low end of the original noise maps visible on the
        // SDR world buffer. The two masks are differently distributed.
        float noise=clamp(sqrt(max(0.,a*b))*1.35,0.,1.);
        float boundary=clamp(radius*4.-3.,0.,1.);
        float light=.06*noise+pow(noise,3.)+.85*boundary*(a+b);
        float alpha=(1.-smoothstep(.82,1.,radius+.08*(a-b)))*tint.a;
        alpha*=Mode>3.5?clamp(.07+noise,.0,.88):.66+.22*noise;
        fragColor=vec4(tint.rgb*2.*light*alpha,alpha);
        return;
    }
    if(Mode<.5){
        // 80CF8402, t2 silhouette + moving t0 noise / t1 colour lookup.
        mask=pow(max(texture(SourceShape,uv).r,0.),2.2);
        float n=texture(Sampler0,uv*.35+vec2(tint.g,0.)).r;
        vec3 color=texture(SourcePalette,vec2(n,.125+.125*tint.g)).rgb;
        source*=max((color-vec3(2.51188652e-7))*1.00000024,vec3(0.))*150.;
    }else{
        // 80CFA153 and 80CFAFF8. World glow placement and gain are MC inputs.
        mask=texture(Sampler0,uv).r;
        if(Mode<1.5)mask=pow(max(mask,0.),2.2);
        source*=.84;
    }
    if(mask<.000001)discard;
    fragColor=vec4(source*clamp(tint.a*mask,0.,1.),0.);
}
