#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[32];

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}
uint sourceFtou(float a){if(isnan(a)||a<=0.0)return 0u;if(a>=4294967296.0)return 0xffffffffu;return uint(a);}
uvec4 sourceFtou(vec4 a){return uvec4(sourceFtou(a.x),sourceFtou(a.y),sourceFtou(a.z),sourceFtou(a.w));}
uint sourceUdiv(uint a,uint b){return b==0u?0xffffffffu:a/b;}
uint sourceUrem(uint a,uint b){return b==0u?0xffffffffu:a%b;}
uvec4 sourceUdiv(uvec4 a,uvec4 b){return uvec4(sourceUdiv(a.x,b.x),sourceUdiv(a.y,b.y),sourceUdiv(a.z,b.z),sourceUdiv(a.w,b.w));}
uvec4 sourceUrem(uvec4 a,uvec4 b){return uvec4(sourceUrem(a.x,b.x),sourceUrem(a.y,b.y),sourceUrem(a.z,b.z),sourceUrem(a.w,b.w));}
uint sourceBfi(uint width,uint offset,uint insertValue,uint original){width&=31u;offset&=31u;uint mask=width==0u?0u:((1u<<width)-1u)<<offset;return (original&~mask)|((insertValue<<offset)&mask);}
uvec4 sourceBfi(uvec4 w,uvec4 o,uvec4 i,uvec4 b){return uvec4(sourceBfi(w.x,o.x,i.x,b.x),sourceBfi(w.y,o.y,i.y,b.y),sourceBfi(w.z,o.z,i.z,b.z),sourceBfi(w.w,o.w,i.w,b.w));}

void d2SourcePixel(vec4 v0,vec4 v1,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=sourceSat((C_cb0[28]).yyyy);r0.x=nativeValue0.x;
vec4 nativeValue1=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((C_cb0[29]).xxxx,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[31]).xxxx))*0xffffffffu);r0.y=nativeValue3.y;
if(floatBitsToUint((r0).yyyy).x!=0u){
vec4 nativeValue4=dFdxCoarse((v0).xxyx);r0.yz=nativeValue4.yz;
vec4 nativeValue5=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue5.y;
vec4 nativeValue6=dFdyCoarse((v0).xxxy);r0.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue7.z;
vec4 nativeValue8=sqrt((r0).yyzy);r0.yz=nativeValue8.yz;
vec4 nativeValue9=sourceMax((r0).zzzz,(r0).yyyy);r0.y=nativeValue9.y;
vec4 nativeValue10=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=log2((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=floor((r0).yyyy);r0.z=nativeValue12.z;
vec4 nativeValue13=exp2((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=ceil((r0).yyyy);r0.w=nativeValue14.w;
vec4 nativeValue15=exp2((r0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).zzzz)*((v0).xyxx);r1.xy=nativeValue16.xy;
vec4 nativeValue17=floor((r1).xyxx);r1.xy=nativeValue17.xy;
vec4 nativeValue18=vec4(dot(((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r0.z=nativeValue18.z;
vec4 nativeAngle19=(r0).zzzz;
vec4 nativeValue19=sin(nativeAngle19);r0.z=nativeValue19.z;

vec4 nativeValue21=((r0).zzzz)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.z=nativeValue21.z;
vec4 nativeValue22=fma((r1).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r1).xxxx);r1.x=nativeValue22.x;
vec4 nativeAngle23=(r1).xxxx;
vec4 nativeValue23=sin(nativeAngle23);r1.x=nativeValue23.x;

vec4 nativeValue25=(abs((r1).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.x=nativeValue25.x;
vec4 nativeValue26=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).wwww)*((v0).xyxx);r1.xy=nativeValue27.xy;
vec4 nativeValue28=floor((r1).xyxx);r1.xy=nativeValue28.xy;
vec4 nativeValue29=vec4(dot(((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r0.w=nativeValue29.w;
vec4 nativeAngle30=(r0).wwww;
vec4 nativeValue30=sin(nativeAngle30);r0.w=nativeValue30.w;

vec4 nativeValue32=((r0).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r1).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r1).xxxx);r1.x=nativeValue33.x;
vec4 nativeAngle34=(r1).xxxx;
vec4 nativeValue34=sin(nativeAngle34);r1.x=nativeValue34.x;

vec4 nativeValue36=(abs((r1).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.x=nativeValue36.x;
vec4 nativeValue37=((r0).wwww)*((r1).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=fract((r0).yyzw);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=(-((r0).zzzz))+((r0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=fma((r0).yyyy,(r0).wwww,(r0).zzzz);r0.z=nativeValue40.z;
vec4 nativeValue41=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue41.w;
vec4 nativeValue42=sourceMin((r0).wwww,(r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).yyyy)+((r0).yyyy);r1.x=nativeValue44.x;
vec4 nativeValue45=(-((r0).yyyz))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)));r1.yw=nativeValue45.yw;
vec4 nativeValue46=((r1).yyyw)*((r1).xxxw);r1.xw=nativeValue46.xw;
vec4 nativeValue47=((r0).wwww)/((r1).xxxx);r0.w=nativeValue47.w;
vec4 nativeValue48=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).zzzz);r1.z=nativeValue48.z;
vec4 nativeValue49=((r1).wwzw)/((r1).xxyx);r1.xz=nativeValue49.xz;
vec4 nativeValue50=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((r0).zzzz,(r1).yyyy))*0xffffffffu);r1.y=nativeValue51.y;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan((r0).zzzz,(r0).yyyy))*0xffffffffu);r0.y=nativeValue52.y;
vec4 nativeValue53=mix((r1).zzzz,(r0).wwww,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.y=nativeValue53.y;
vec4 nativeValue54=mix((r1).xxxx,(r0).yyyy,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.y=nativeValue54.y;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[30]).xxxx))*0xffffffffu);r0.z=nativeValue55.z;
vec4 nativeValue56=((C_cb0[30]).xxxx)+((C_cb0[30]).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r0).yyyy,-((r0).wwww),(r0).wwww);r0.w=nativeValue57.w;
vec4 nativeValue58=fma((C_cb0[30]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r1.x=nativeValue58.x;
vec4 nativeValue59=fma((r0).yyyy,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=mix((r0).yyyy,(r0).wwww,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.y=nativeValue60.y;
}else{
vec4 nativeValue61=(C_cb0[30]).xxxx;r0.y=nativeValue61.y;
}
vec4 nativeValue62=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue63.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.xyzw=nativeValue64.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xy=(Native_TEXCOORD0).xy;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
