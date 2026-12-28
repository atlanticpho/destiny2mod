// Latest deferred_shading 80C0D035 consumes o2.y and multiplies o0.rgb.
// Scene exposure cb13[1].xw belongs to the caller, not this material decoding.
float nativeGbufferEmission(float encoded){return exp2(clamp(encoded*2.0-1.00784314,0.0,1.0)*13.0-7.0)-.0078125;}
vec3 nativeGearDirectLight(vec3 N,vec3 V,vec3 L,vec3 diffuse,vec3 f0,float rough){
    L=normalize(L);vec3 H=normalize(V+L);
    float nl=max(dot(N,L),0.0),nv=max(dot(N,V),.0001),nh=max(dot(N,H),0.0),vh=max(dot(V,H),0.0);
    float a=max(rough*rough,.0025),a2=a*a,denom=nh*nh*(a2-1.0)+1.0;
    float distribution=a2/max(3.14159265*denom*denom,.00001);
    float k=(rough+1.0)*(rough+1.0)/8.0;
    float geometry=nl/(nl*(1.0-k)+k)*nv/(nv*(1.0-k)+k);
    vec3 fresnel=f0+(1.0-f0)*pow(1.0-vh,5.0);
    vec3 spec=distribution*geometry*fresnel/max(4.0*nl*nv,.0001);
    return ((1.0-fresnel)*diffuse/3.14159265+spec)*nl;
}
vec3 nativeGearLighting(sampler2D lookupTexture,vec3 base,vec3 N,vec3 V,float rough,float metal,float ao,float code,vec3 lightmap,vec3 light0,vec3 light1){
    rough=clamp(rough,.05,1.0);metal=clamp(metal,0.0,1.0);
    vec3 tint=base,f0=vec3(.04*(1.0-metal));
    if(code>.5){float nv=dot(N,V);vec4 lookup=textureLod(lookupTexture,vec2(min(1.0,nv*nv),clamp((code*255.0-127.5)/128.0,0.0,1.0)),0.0);lookup*=lookup;tint*=lookup.a;f0=lookup.rgb;}
    vec3 specularColor=tint*metal+f0,diffuseColor=(1.0-metal)*tint;
    vec3 ambient=(diffuseColor*.35+specularColor*.22)*ao;
    return (ambient+.8*nativeGearDirectLight(N,V,light0,diffuseColor,specularColor,rough)+.8*nativeGearDirectLight(N,V,light1,diffuseColor,specularColor,rough))*lightmap;
}
