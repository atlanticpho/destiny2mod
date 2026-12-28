#version 150
uniform sampler2D Sampler0;
uniform vec3 WardSheet;
uniform mat4 ProjMat;
uniform mat4 ModelViewMat;
in vec2 corner;
flat in vec3 center;
flat in vec2 radii;
flat in vec4 state;
flat in vec3 tone;
flat in vec3 shadow;
flat in vec4 limits;
flat in vec4 power;
out vec4 fragColor;
float sat(float v){return clamp(v,0.,1.);}
vec3 atPixel(vec2 p){
    return textureLod(Sampler0,(WardSheet.xy+vec2(.5)+p)/vec2(textureSize(Sampler0,0)),0.).rgb;
}
vec3 tile(int i,vec2 p){
    vec2 cell=i<4?vec2(i%2,i/2):vec2(i%4,2+(i-4)/4);
    return atPixel(cell*256.+fract(p)*255.);
}
vec3 response(int i,vec2 p){
    return atPixel(vec2(768.,832.)+vec2(i%4,i/4)*64.+fract(p)*63.);
}
float slice64(vec2 uv,int z){
    return atPixel(vec2(512.,0.)+64.*vec2(z%8,z/8)+fract(uv)*63.).r;
}
float volume(vec3 v){
    float f=fract(v.z)*64.;
    int z=int(f);
    return mix(slice64(v.xy,z),slice64(v.xy,(z+1)%64),fract(f));
}
float linearMask(float v){return v<=.04045?v/12.92:pow((v+.055)/1.055,2.4);}
// 80E100AD / 80E100B0 share the scrolling displacement, ramp and view response.
// Screen refraction/atmosphere stay with the host. Only the emitted light is added.
vec3 barrier(vec2 uv,float facing,float t){
    vec2 noise=tile(6,uv*3.+vec2(0.,-.066667)*t).rg;
    float n=tile(6,uv+vec2(-.1,.25)*t).g+noise.y;
    float pattern=linearMask(tile(7,uv+.1*(noise-.5)+vec2(0.,.05)*t).r)*.638;
    float x=sat(n*power.x+power.y)*2.*sat(facing*limits.z+limits.w);
    float ramp=atPixel(vec2(768.+255.*sat(x),768.+15.*.454)).x;
    vec3 tint=mix(vec3(1.,.6884,.636)*pattern,vec3(.4367,.1538,.1065),sat(facing*limits.x+limits.y));
    float rim=sat(1.5432-1.0288*facing);
    vec3 glow=mix(tone,vec3(.1722714,.07964451,.07373215),rim*rim);
    return glow*tint*ramp*4.59479332*power.z*(.097+.903*rim*rim);
}
// Common shield PS path. Curves for life, response, respawn and output gain
// are evaluated from the material TFX during asset production.
vec3 elemental(int k,vec2 uv,vec3 pos,float facing,float t){
    float pattern;
    float scale=k==3?.666667:1.;
    if(k==1){
        float a=linearMask(tile(1,uv*vec2(3.,2.1)+t*vec2(.33,.07)).x);
        float b=linearMask(tile(1,uv*vec2(3.,1.8)+t*vec2(.17,.13)).x);
        pattern=sat(a+b);
    }else if(k==2){
        vec2 fold=vec2(uv.x,1.-2.*abs(.5-uv.y));
        vec2 noise=tile(4,uv*vec2(6.,3.99)+t*vec2(.25,.04)).xy-.5;
        pattern=linearMask(tile(5,fold*vec2(6.,.9)+t*vec2(-.13,.08)+noise).x);
    }else{
        float a=linearMask(tile(3,uv*vec2(6.,2.1)*scale+t*vec2(.3,.28)).x);
        float b=linearMask(tile(3,uv.yx*vec2(1.5,3.)+t*vec2(.3,.44)).x);
        pattern=sat(a*b*4.59479332+.05);
    }
    vec3 channels=tile(0,uv*(k==3?3.:4.)+t*vec2(.1,.5));
    float shape=linearMask(channels.g)*1.25-.25;
    float surface=1.-.5*abs(shape-pattern*power.x);
    float shift=mix(mix(.4,.65,state.z),1.,state.y)+1.-state.w;
    vec2 cut=limits.xy+limits.zw*(sat(facing+.1)*surface-shift);
    float band=sat(min(cut.x,cut.y));
    float spec=pow(band,1.5);
    vec3 front=6.*(mix(shadow,tone,spec)+tone*sat(4.*spec-2.7));
    front+=tone*band*band*power.y;
    if(k==1){
        float a=linearMask(tile(2,uv*vec2(3.,2.25)+t*vec2(.2,.1)).x);
        float b=linearMask(tile(2,uv.yx*vec2(2.25,3.)+t*vec2(-.1,.13)).x);
        float arc=sat(.059-1.1*abs(a-b))*volume(pos*vec3(.075,.075,.113)+2.-t*vec3(.02,.04,.2));
        front+=vec3(.462077,.715694,1.)*sat(6.*arc-.235)*1000.;
    }
    float a=sat(power.x*pattern*spec);
    float back=sat(facing*1.333333-.333333)*(1.-pattern*power.x*(1.-state.y))-shift;
    vec3 rear=mix(shadow,tone,sat(facing*1.111111-.388889))*.333333;
    return (a*front+sat(min(1.+4.*back,1.-2.*back))*rear)*power.z*power.w;
}
float contact(int index,vec2 uv){
    return atPixel(vec2(512.,0.)+vec2(index%4,index/4)*128.+uv*127.).b;
}
vec3 lane(int row,float u){
    return atPixel(vec2(768.+255.*u,768.+float(row)));
}
float ribbon(int layer,vec2 p){
    return atPixel(vec2(512.,128.*float(layer))+vec2(fract(p.x),sat(p.y))*vec2(511.,127.)).g;
}
// 80E10861. Three UV transforms from the source stage-1 program, colour
// and cross-section from stage 5. Depth testing stays in the host pass.
vec3 tether(int k,vec2 uv,float t){
    int row=30+(k-17)*6;
    vec3 gains=lane(row+4,uv.x);
    float a=ribbon(2,uv*vec2(-.1,1.)+vec2(t*.2,0.));
    float b=ribbon(1,uv*vec2(-.75,2.)+vec2(t*.5,-.5));
    float c=ribbon(0,uv*vec2(.5,2.)+vec2(0.,-.5));
    float alpha=sat(gains.z*(a+b)*(a+b));
    vec3 energy=lane(row,uv.x)+b*lane(row+1,uv.x)*5.*lane(row+5,uv.x).x;
    energy+=c*lane(row+2,uv.x)*2.*gains.y;
    return energy*lane(row+3,uv.x)*gains.x*32.*.75*alpha;
}
vec3 particle(int k,vec2 uv,float t){
    float age=state.y;
    if(k==5){
        float m=tile(8,uv).r;
        return max(tile(3,uv+vec2(.1,-.1)*t)-.0707403,0.)*(1.076125*m);
    }
    if(k==6)return response(4,uv).rgb*tile(7,uv+vec2(0.,t*.05))*.6;
    if(k==13){
        // 80E1250D t0 -> t1 ramp, t3 offset and t2 modulation.
        float f=pow(response(5,uv).r,2.2);
        vec2 offset=response(3,uv).rg;
        vec3 flame=response(9,vec2(f,.01))*tile(3,uv+offset*.1+vec2(0.,-age)).r;
        return vec3(.29,.074646,.0609)*(flame*f+tile(9,uv).r*state.z)*(1.-age);
    }
    if(k==14)return vec3(.29,.074646,.0609)*tile(9,uv).r*power.x*5.;
    if(k==15)return vec3(.29,.074646,.0609)*tile(7,uv).r*response(2,uv).r*power.x*5.;
    if(k==16)return vec3(.29,.074646,.0609)*tile(9,uv).r*(1.-age)*state.z;
    if(k<10){
        // Orient the baked spiral around the direction of the incoming hit.
        vec3 n=mat3(transpose(ModelViewMat))*vec3(corner,sqrt(max(0.,1.-dot(corner,corner))));
        float x=dot(n.xz,limits.xz);
        float z=dot(n.xz,vec2(-limits.z,limits.x));
        vec2 yz=mat2(limits.y,limits.w,-limits.w,limits.y)*vec2(n.y,z);
        uv=vec2(atan(yz.x,yz.y)*.15915494+.5,acos(clamp(x,-1.,1.))*.31830989);
        float f=15.*age;
        int i=int(f);
        float mask=mix(contact(i,uv),contact(min(i+1,15),uv),fract(f));
        vec3 hue=k==7?vec3(.116971,.533276,1.):k==8?
            vec3(.265169,.165783,.564784):vec3(1.,.287441,.074214);
        return hue*mask*(1.-smoothstep(.80,1.,age))*2.6;
    }
    float m=state.z>.5?tile(10,uv).x:tile(3,uv+vec2(0.,age)).r*response(7,uv).r;
    return tone*m*power.x*6.;
}
void main(){
    int k=int(state.x);
    float t=WardSheet.z;
    vec3 light;
    float depth=center.z;
    if(k>=17){
        vec3 beam=tether(k,corner,t);
        fragColor=vec4(beam/(beam+vec3(1.)),1.);
        gl_FragDepth=gl_FragCoord.z;
        return;
    }
    if(k<=4){
        float radius=dot(corner,corner);
        if(radius>=1.)discard;
        float front=sqrt(1.-radius);
        vec3 pos=vec3(corner*radii,front*radii.x);
        depth+=pos.z;
        vec3 n=mat3(transpose(ModelViewMat))*vec3(corner,front);
        vec2 uv=vec2(atan(n.z,-n.x)*.15915494,acos(clamp(n.y,-1.,1.))*.31830989);
        light=k==4?barrier(uv,1.-radius,t):elemental(k,uv,center+pos,1.-radius,t);
    }else{
        if(k>=7&&k<=9&&dot(corner,corner)>=1.)discard;
        // Project the response onto the facing side instead of burying it in the body.
        depth+=radii.x*sqrt(max(0.,1.-dot(corner,corner)));
        light=particle(k,corner*vec2(.5,-.5)+.5,t);
    }
    vec4 clip=ProjMat*vec4(0.,0.,depth,1.);
    gl_FragDepth=clip.z/clip.w*.5+.5;
    // Scene-referred emission to the host additive pass. Never write depth.
    light=max(light,vec3(0.));
    fragColor=vec4(light/(light+vec3(1.)),1.);
}