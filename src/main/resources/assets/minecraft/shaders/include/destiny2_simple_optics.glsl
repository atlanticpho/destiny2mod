// Latest native forward PS equations. All samples supplied in linear space.
vec4 sourceOpticCube(vec4 e,float gain,float coverage){return vec4(e.rgb*gain*e.a*coverage,0.0);}
vec4 sourceOpticSplit(vec2 uv,vec3 a,vec4 stack,vec4 c6,vec4 c7,vec4 c8,vec4 c9,vec4 c10,vec4 c11,vec4 c12,vec4 c13,vec4 c14,vec4 c15){
    vec3 color=a.r*c6.rgb+a.g*(uv.x<=c9.x?c7:c8).rgb+a.b*(uv.x<=c12.x?c10:c11).rgb;
    color*=c13.x*c14.x;float coverage=stack.g*c14.x;
    return vec4(color*coverage,coverage*clamp(c15.x,0.0,1.0));
}
float sourceOpticBand(float x,vec4 c){return clamp(c.y*abs(x+c.z)+c.x,0.0,1.0);}
vec4 sourceOpticBands(vec2 uv,vec4 stack,vec4 c6,vec4 c7,vec4 c8,vec4 c9,vec4 c10,vec4 c11,vec4 c12){
    vec4 value=c6*(sourceOpticBand(uv.x,c7)+sourceOpticBand(uv.x,c8))+c9*sourceOpticBand(uv.y,c10);
    value*=stack.b*c11*c12.x;return vec4(value.rgb*value.a,0.0);
}
vec4 sourceOpticTwoMasks(vec4 a,vec4 b,vec4 tint,vec4 controlA,vec4 controlB,vec4 combine,float gain){
    a=clamp(a*controlA.x+controlA.y,0.0,1.0);b=clamp(b*controlB.x+controlB.y,0.0,1.0);
    vec4 value=(a*b*combine.x+combine.y)*tint;return vec4(value.rgb*gain*value.a,0.0);
}
vec4 sourceOpticFlowBands(vec2 uv,vec4 noise,float mask,vec4 c[29]){
    vec4 value=(c[14]*clamp(mask*c[12].x+c[12].y,0.0,1.0)+c[13])*noise;
    vec4 tint=uv.x<=c[23].x?c[21]*c[20]:c[22];
    tint+=c[24]*clamp(c[25].y*abs(c[25].z+uv.x)+c[25].x,0.0,1.0);
    value=value*tint+(1.0-uv.x<=c[27].x?c[26]:c[22]);
    value.rgb*=c[28].x;
    return vec4(value.rgb*value.a,value.a*clamp(c[5].x,0.0,1.0));
}
vec4 sourceOpticGearSplit(vec2 uv,vec3 albedo,vec4 stack,vec3 reflection,vec4 c[20]){
    vec3 blue=uv.x<=c[17].x?c[15].rgb*c[14].rgb:c[16].rgb;
    vec3 color=reflection*c[11].rgb+albedo.r*c[12].rgb+albedo.g*c[13].rgb+albedo.b*blue;
    return vec4(color*c[18].x*c[19].x*clamp(stack.g,0.0,1.0)*c[19].x,0.0);
}
// PS b7170c90: native tinted Fresnel reflection, premultiplied transparency.
// Environment, atmosphere and exposure retain the declared MC adapters.
vec4 sourceOpticFresnelCube(vec3 reflection,float normalView,vec4 c[25]){
    float fresnel=min(1.0,pow(clamp(normalView*normalView*c[13].x+c[13].y,0.0,1.0),c[14].x));
    vec3 color=(c[15].rgb+c[16].rgb*fresnel)*clamp(reflection*c[10].rgb*c[20].x+c[20].y,0.0,1.0);
    color*=c[21].rgb*c[23].x;
    float coverage=c[22].x*c[23].x;
    return vec4(color*coverage,coverage*clamp(c[24].x,0.0,1.0));
}

// Source all-red selector mask: G/B source paths are rejected at conversion.
vec4 sourceOpticVertexMask(vec4 mask,vec4 tint,vec4 brightness,float gain){
    vec4 value=mask*tint*brightness;value.rgb*=gain;
    vec3 rgb=value.rgb*value.a;
    if(all(lessThan(rgb,vec3(1e-6))))discard;
    return vec4(rgb,0.0);
}
