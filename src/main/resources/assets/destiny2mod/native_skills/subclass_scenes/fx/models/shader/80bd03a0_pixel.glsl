#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[6];
uniform sampler2D C_t0_s1;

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
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[1]).xyxx,(C_cb0[1]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=sourceSat(fma((r0).xxxx,(C_cb0[2]).xxxx,(C_cb0[2]).yyyy));r0.x=nativeValue2.x;
vec4 nativeValue3=sourceSat((C_cb0[3]).yyyy);r0.y=nativeValue3.y;
vec4 nativeValue4=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[5]).xxxx))*0xffffffffu);r0.z=nativeValue4.z;
if(floatBitsToUint((r0).zzzz).x!=0u){
vec4 nativeValue5=dFdxCoarse((v0).xxxy);r0.zw=nativeValue5.zw;
vec4 nativeValue6=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue6.z;
vec4 nativeValue7=dFdyCoarse((v0).xyxx);r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue8.w;
vec4 nativeValue9=sqrt((r0).zzzw);r0.zw=nativeValue9.zw;
vec4 nativeValue10=sourceMax((r0).wwww,(r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=log2((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=floor((r0).zzzz);r0.w=nativeValue13.w;
vec4 nativeValue14=exp2((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=ceil((r0).zzzz);r1.x=nativeValue15.x;
vec4 nativeValue16=exp2((r1).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=((r0).wwww)*((v0).xxyx);r1.yz=nativeValue17.yz;
vec4 nativeValue18=floor((r1).yyzy);r1.yz=nativeValue18.yz;
vec4 nativeValue19=vec4(dot(((r1).yzyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r0.w=nativeValue19.w;
vec4 nativeAngle20=(r0).wwww;
vec4 nativeValue20=sin(nativeAngle20);r0.w=nativeValue20.w;

vec4 nativeValue22=((r0).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.w=nativeValue22.w;
vec4 nativeValue23=fma((r1).zzzz,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r1).yyyy);r1.y=nativeValue23.y;
vec4 nativeAngle24=(r1).yyyy;
vec4 nativeValue24=sin(nativeAngle24);r1.y=nativeValue24.y;

vec4 nativeValue26=(abs((r1).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.y=nativeValue26.y;
vec4 nativeValue27=((r0).wwww)*((r1).yyyy);r0.w=nativeValue27.w;
vec4 nativeValue28=((r1).xxxx)*((v0).xyxx);r1.xy=nativeValue28.xy;
vec4 nativeValue29=floor((r1).xyxx);r1.xy=nativeValue29.xy;
vec4 nativeValue30=vec4(dot(((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.z=nativeValue30.z;
vec4 nativeAngle31=(r1).zzzz;
vec4 nativeValue31=sin(nativeAngle31);r1.z=nativeValue31.z;

vec4 nativeValue33=((r1).zzzz)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.z=nativeValue33.z;
vec4 nativeValue34=fma((r1).yyyy,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r1).xxxx);r1.x=nativeValue34.x;
vec4 nativeAngle35=(r1).xxxx;
vec4 nativeValue35=sin(nativeAngle35);r1.x=nativeValue35.x;

vec4 nativeValue37=(abs((r1).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.x=nativeValue37.x;
vec4 nativeValue38=((r1).xxxx)*((r1).zzzz);r1.x=nativeValue38.x;
vec4 nativeValue39=fract((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=fract((r0).zzzw);r0.zw=nativeValue40.zw;
vec4 nativeValue41=(-((r0).wwww))+((r1).xxxx);r1.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).zzzz,(r1).xxxx,(r0).wwww);r0.w=nativeValue42.w;
vec4 nativeValue43=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue43.x;
vec4 nativeValue44=sourceMin((r0).zzzz,(r1).xxxx);r0.z=nativeValue44.z;
vec4 nativeValue45=((r0).wwww)*((r0).wwww);r1.x=nativeValue45.x;
vec4 nativeValue46=((r0).zzzz)+((r0).zzzz);r1.y=nativeValue46.y;
vec4 nativeValue47=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue47.z;
vec4 nativeValue48=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue48.y;
vec4 nativeValue49=fma(-((r0).zzzz),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).wwww);r1.w=nativeValue49.w;
vec4 nativeValue50=((r1).xxxw)/((r1).yyyz);r1.xw=nativeValue50.xw;
vec4 nativeValue51=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue51.x;
vec4 nativeValue52=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue52.x;
vec4 nativeValue53=((r2).xxxx)/((r1).yyyy);r1.y=nativeValue53.y;
vec4 nativeValue54=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue54.y;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan((r0).wwww,(r1).zzzz))*0xffffffffu);r1.z=nativeValue55.z;
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan((r0).wwww,(r0).zzzz))*0xffffffffu);r0.z=nativeValue56.z;
vec4 nativeValue57=mix((r1).wwww,(r1).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.z=nativeValue57.z;
vec4 nativeValue58=mix((r1).yyyy,(r0).zzzz,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.z=nativeValue58.z;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[4]).xxxx))*0xffffffffu);r0.w=nativeValue59.w;
vec4 nativeValue60=((C_cb0[4]).xxxx)+((C_cb0[4]).xxxx);r1.x=nativeValue60.x;
vec4 nativeValue61=fma((r0).zzzz,-((r1).xxxx),(r1).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=fma((C_cb0[4]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r1.y=nativeValue62.y;
vec4 nativeValue63=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue63.z;
vec4 nativeValue64=mix((r0).zzzz,(r1).xxxx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.z=nativeValue64.z;
}else{
vec4 nativeValue65=(C_cb0[4]).xxxx;r0.z=nativeValue65.z;
}
vec4 nativeValue66=fma((r0).xxxx,(r0).yyyy,-((r0).zzzz));r0.x=nativeValue66.x;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue67.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.xyzw=nativeValue68.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xy=(Native_TEXCOORD0).xy;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
