#version 150
// Source billboard PS mask: power -> bias/gain -> premultiplied colour.
// MC adapter: exposure/visibility=1, no original atmospheric or soft-depth inputs.
uniform sampler2D Sampler0;
uniform sampler2D Atlas;
uniform sampler2D Distortion;
uniform sampler2D FlamePalette;
uniform sampler2D FlameInput;
uniform vec4 ThermalPalette; // 1=palette, 2=colour modulation; row, input sRGB, palette sRGB
uniform vec4 SmokeDetail; // distortion strength, black level, distortion sRGB
uniform vec4 ColorUV;
uniform vec4 AxialAtlas;
uniform vec4 Smoke; // smoke branch, source sRGB, source atlas phase, tile count
uniform vec4 AtlasTile;
uniform vec3 Tint;
uniform vec4 Control; // brightness, mask gain, mask bias, source mask exponent
uniform vec4 AdditiveRect; // additive RGB, source U/V flips
uniform vec4 PrismRow0,PrismRow1,PrismRow2,PrismRow3,PrismRow4,PrismRow5,PrismRow6,PrismRow7;
uniform vec4 PrismTintA,PrismSatA,PrismTintB,PrismSatB,PrismShape,PrismShape2,PrismParticle;
in vec2 texCoord;
out vec4 fragColor;
vec3 linearSource(vec3 v) {
    return mix(v/12.92,pow((v+0.055)/1.055,vec3(2.4)),step(vec3(0.04045),v));
}
void main() {
    // This program fills a reused offscreen target. Every lane writes,
    // including zero coverage, so no earlier flash survives in its mask.
    if(AxialAtlas.w>0.5 && ThermalPalette.x<0.5){
        vec2 colorPoint=texCoord;
        vec2 tilePoint=texCoord;
        if(AxialAtlas.w>2.5){
            vec2 field=linearSource(texture(Distortion,texCoord).rgb).rg;
            colorPoint+=(field-.5)*SmokeDetail.x;
            tilePoint=texCoord.yx*.05+SmokeDetail.yz;
        }
        vec2 uv=tilePoint*AtlasTile.xy+floor(AxialAtlas.y*AxialAtlas.z)*AtlasTile.zw;
        float coverage=clamp(pow(texture(Atlas,fract(uv)).r,2.2)*Control.y+Control.z,0.,1.);
        vec3 rgb=linearSource(texture(Sampler0,fract(colorPoint*ColorUV.xy+ColorUV.zw)).rgb)*Tint*Control.x;
        float luma=dot(rgb,vec3(.3,.59,.11));
        fragColor=vec4(mix(vec3(luma),rgb,SmokeDetail.w),coverage);
        return;
    }
    if(ThermalPalette.x>3.5){
        vec2 d=texCoord-0.5;
        float total=abs(d.x)+abs(d.y);
        float a=total>0.00001?((1.0-fract((abs(d.x)-abs(d.y))/total*0.125+0.375))*6.28318548+0.314159006)*0.795775354:2.75000191;
        a=(a>=0.0?fract(a):-fract(a))*1.25663602-0.628318012;
        float radius=length(d),radial=clamp(radius*PrismParticle.x+PrismParticle.y,0.0,1.0);
        float powered=pow(radius,PrismShape.y);
        vec2 phase=vec2(abs(a)/(1.0+powered)*0.159154937)+vec2(0.25,0);
        phase-=roundEven(phase);
        vec2 wave=phase*(abs(phase)*-16.0+8.0);
        wave*=abs(wave)*0.225+0.775;
        vec2 ring=wave*powered;
        vec2 noise=texture(Sampler0,fract(ring*PrismRow0.xy+PrismRow0.zw)).xy-0.5;
        float mask=texture(Atlas,fract(ring*PrismRow1.xy+PrismRow1.zw+noise*PrismRow7.x)).r;
        // Explicit unobstructed source soft-depth adapter; world pass tests MC depth.
        vec3 palette=texture(FlamePalette,vec2(PrismShape.z*mask,0)).rgb;
        if(ThermalPalette.w>0.5)palette=linearSource(palette);
        float alpha=min(1.0,pow(max(palette.g,0.0),PrismShape.z));
        float envelope=radial<PrismRow6.x?
            clamp((radial-PrismRow5.z)*PrismRow5.w,0.0,1.0)*(1.0-PrismShape2.y)+PrismShape2.y:
            1.0-clamp((radial-PrismRow5.x)*PrismRow5.y,0.0,1.0);
        vec2 warp=vec2(dot(PrismRow4.xy,texCoord)+PrismRow4.z,dot(PrismRow3.xy,texCoord)+PrismRow3.z);
        alpha*=pow(clamp(envelope,0.0,1.0),PrismShape2.z)*pow(max(texture(Atlas,fract(warp)).r,0.0),PrismShape.w)*PrismShape.z*PrismShape2.x;
        noise=texture(Sampler0,fract(texCoord*PrismRow2.xy+PrismRow2.zw)).xy-0.5;
        alpha=clamp(alpha*max(0.0,1.0-length(texCoord+noise*PrismShape.x-0.5)*3.33333302)*Control.y,0.0,1.0);
        if(alpha<0.000001){fragColor=vec4(0.);return;}
        float centre=max(0.0,1.0-length(texCoord-PrismParticle.zw));
        vec3 weights=vec3(0.300000012,0.589999974,0.109999999);
        vec3 tintA=mix(vec3(dot(PrismTintA.xyz,weights)),PrismTintA.xyz,PrismSatA.x);
        vec3 tintB=mix(vec3(dot(PrismTintB.xyz,weights)),PrismTintB.xyz,PrismSatB.x);
        vec3 colour=centre<0.5?mix(tintA,tintB,min(1.0,centre*2.0)):mix(tintB,tintA,max(0.0,(centre-0.5)*2.0));
        fragColor=vec4(max(vec3(0),(colour-2.51188652e-7)*1.00000024)*Control.x,alpha);
        return;
    }
    if(ThermalPalette.x>2.5){
        vec2 phase=texCoord.yx*0.4+AxialAtlas.zw;
        phase-=roundEven(phase);
        vec2 wave=phase*(abs(phase)*-16.0+8.0);
        wave*=abs(wave)*0.225+0.775;
        float alpha=clamp(pow(max(texture(Atlas,fract(texCoord+wave*0.05)).r,0.0),2.2)*Control.y,0.0,1.0);
        if(alpha<0.000001){fragColor=vec4(0.);return;}
        vec3 noise=texture(Distortion,texCoord).rgb;
        if(SmokeDetail.z>0.5)noise=linearSource(noise);
        vec2 uv=(texCoord+(noise.xy-0.5)*SmokeDetail.x)*ColorUV.xy+ColorUV.zw;
        vec3 colour=texture(Sampler0,fract(uv)).rgb;
        if(Smoke.y>0.5)colour=linearSource(colour);
        float black=pow(max(0.001,SmokeDetail.y),2.2);
        float value=max(0.0,(colour.r-black)/max(0.00001,1.0-black));
        fragColor=vec4(Tint*value*Control.x,alpha);
        return;
    }
    if(Smoke.x>1.5){
        vec3 noise=texture(Distortion,texCoord).rgb;
        if(SmokeDetail.z>0.5)noise=linearSource(noise);
        vec2 uv=(texCoord+(noise.xy-0.5)*SmokeDetail.x)*ColorUV.xy+ColorUV.zw;
        vec3 colour=texture(Sampler0,fract(uv)).rgb;
        if(Smoke.y>0.5)colour=linearSource(colour);
        float black=pow(max(0.001,SmokeDetail.y),2.2);
        colour=max(vec3(0),(colour-black)/max(0.00001,1.0-black));
        vec2 atlasUV=texCoord*AtlasTile.xy+floor(Smoke.w*Smoke.z)*AtlasTile.zw;
        float alpha=clamp(pow(max(texture(Atlas,fract(atlasUV)).r,0.0),2.2)*Control.y,0.0,1.0);
        if(alpha<0.000001){fragColor=vec4(0.);return;}
        fragColor=vec4(colour*Tint*Control.x,alpha);
        return;
    }
    // Flip inside a tile, before atlas addressing; flipping the whole atlas
    // can select another frame instead of mirroring the selected frame.
    vec2 maskUV=mix(texCoord,1.0-texCoord,AdditiveRect.yz);
    if(AxialAtlas.x>0.5)maskUV=fract(maskUV*AtlasTile.xy+floor(AxialAtlas.z*AxialAtlas.y)*AtlasTile.zw);
    float red=texture(Sampler0,maskUV).r;
    if(Smoke.y>0.5)red=red<=0.04045?red/12.92:pow((red+0.055)/1.055,2.4);
    float mask=pow(max(red,0.0),Control.w);
    if(Smoke.x>0.5)mask*=texture(Atlas,fract(texCoord*AtlasTile.xy+floor(Smoke.w*Smoke.z)*AtlasTile.zw)).r;
    mask=clamp(mask*Control.y+Control.z,0.0,1.0);
    if(mask<0.000001){fragColor=vec4(0.);return;}
    // Intermediate straight-alpha material; the spatial entity shader applies
    // SRC_ALPHA blending once. This shader no longer draws onto the screen.
    vec3 colour=Tint;
    if(ThermalPalette.x>1.5){
        vec3 inputColour=texture(FlameInput,fract(texCoord*ColorUV.xy+ColorUV.zw)).rgb;
        if(ThermalPalette.z>0.5)inputColour=linearSource(inputColour);
        float modulation=max(0.0,(pow(max(inputColour.r,0.0),2.2)-2.51188652e-7)*1.00000024);
        if(modulation*mask<0.000001){fragColor=vec4(0.);return;}
        colour*=modulation;
    }else if(ThermalPalette.x>0.5){
        vec3 inputColour=texture(FlameInput,texCoord).rgb;
        if(ThermalPalette.z>0.5)inputColour=linearSource(inputColour);
        float column=pow(max(inputColour.r,0.0),2.2);
        vec3 palette=texture(FlamePalette,vec2(column,ThermalPalette.y)).rgb;
        if(ThermalPalette.w>0.5)palette=linearSource(palette);
        colour*=max(vec3(0),(palette-2.51188652e-7)*1.00000024);
    }
    mask=clamp(mask*AdditiveRect.w,0.0,1.0);
    fragColor=vec4(colour*Control.x*(AdditiveRect.x>0.5?mask:1.0),mask);
}
