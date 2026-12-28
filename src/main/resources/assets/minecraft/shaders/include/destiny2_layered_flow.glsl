// Native 93cfd22d / 3cd25298, original sampled material channels.
vec4 nativeCompositeSample(int slot,vec2 uv);
vec4 sourceLayeredFlow(bool scope,vec2 uv,vec3 normal,vec3 view,vec4 c[45]){
    int d=scope?2:0;
    float band=sourceOpticBand(uv.x,c[10+d])*sourceOpticBand(uv.x,c[11+d])*sourceOpticBand(uv.y,c[9+d])*sourceOpticBand(uv.y,c[12+d])*sourceOpticBand(uv.y,c[13+d]);
    vec2 p=uv*c[14+d].xy+c[14+d].zw;
    vec2 warp=(nativeCompositeSample(1,p*c[20+d].xy+c[20+d].zw).xy-c[22+d].xy)*c[21+d].x+p.yx*c[19+d].xy+c[19+d].zw;
    warp+=(nativeCompositeSample(1,p*c[23+d].xy+c[23+d].zw).xy-c[24+d].xy)*c[21+d].x;
    float flow=clamp(nativeCompositeSample(0,p*c[15+d].xy+c[15+d].zw).r*c[16+d].x+c[16+d].y,0.0,1.0);
    vec4 value=(c[18+d]*flow+c[17+d])*nativeCompositeSample(2,warp).r+vec4(vec3(band),1.0);
    value*=nativeCompositeSample(3,uv).r;
    float facing=dot(view,normal);facing=clamp(facing*facing*c[25+d].x+c[25+d].y,0.0,1.0);
    value*=pow(facing,c[26+d].x);
    vec4 overlay;
    if(scope){
        vec2 p0=uv*c[35].xy+c[35].zw,p1=uv*c[36].xy+c[36].zw;
        vec4 a=mix(nativeCompositeSample(6,p0),nativeCompositeSample(6,p1),c[40].x)*c[41].x+c[41].y;
        a*=c[38].x*c[33].x*c[42];
        vec4 b=mix(nativeCompositeSample(5,p0),nativeCompositeSample(5,p1),c[37].x)*c[38].x*c[33].x;
        vec4 q=mix(nativeCompositeSample(4,uv*c[29].xy+c[29].zw),nativeCompositeSample(4,uv*c[30].xy+c[30].zw),c[31].x)*c[33].x*c[32].x;
        overlay=(b*c[39]+a+q*c[34])*nativeCompositeSample(4,uv*c[43].xy+c[43].zw);
        value*=c[10].x*c[9].x;
    }else{
        vec4 a=mix(nativeCompositeSample(6,uv*c[38].xy+c[38].zw),nativeCompositeSample(6,uv*c[39].xy+c[39].zw),c[40].x)*c[41].x+c[41].y;
        a*=c[42].x*c[31].x*c[43];
        vec4 b=mix(nativeCompositeSample(5,uv*c[33].xy+c[33].zw),nativeCompositeSample(5,uv*c[34].xy+c[34].zw),c[35].x)*c[36].x*c[31].x;
        vec4 q=mix(nativeCompositeSample(4,uv*c[27].xy+c[27].zw),nativeCompositeSample(4,uv*c[28].xy+c[28].zw),c[29].x)*c[31].x*c[30].x;
        overlay=q*c[32]+b*c[37]+a;
    }
    value*=overlay;value*=vec4(vec3(c[44].x*4.59479332),4.59479332);
    return vec4(value.rgb*value.a,value.a*clamp(c[3].x,0.0,1.0));
}
