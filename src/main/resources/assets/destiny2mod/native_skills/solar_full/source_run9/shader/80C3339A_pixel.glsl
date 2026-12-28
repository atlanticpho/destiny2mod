#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[5];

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
vec4 nativeValue0=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[4]).xxxx))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=dFdxCoarse((v0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue2.x;
vec4 nativeValue3=dFdyCoarse((v0).xxyx);r0.yz=nativeValue3.yz;
vec4 nativeValue4=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue4.y;
vec4 nativeValue5=sqrt((r0).xyxx);r0.xy=nativeValue5.xy;
vec4 nativeValue6=sourceMax((r0).yyyy,(r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=log2((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=floor((r0).xxxx);r0.y=nativeValue9.y;
vec4 nativeValue10=exp2((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=ceil((r0).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=exp2((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).yyyy)*((v0).xxxy);r0.yw=nativeValue13.yw;
vec4 nativeValue14=floor((r0).yyyw);r0.yw=nativeValue14.yw;
vec4 nativeValue15=vec4(dot(((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.x=nativeValue15.x;
vec4 nativeAngle16=(r1).xxxx;
vec4 nativeValue16=sin(nativeAngle16);r1.x=nativeValue16.x;

vec4 nativeValue18=((r1).xxxx)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.x=nativeValue18.x;
vec4 nativeValue19=fma((r0).wwww,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeAngle20=(r0).yyyy;
vec4 nativeValue20=sin(nativeAngle20);r0.y=nativeValue20.y;

vec4 nativeValue22=(abs((r0).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.y=nativeValue22.y;
vec4 nativeValue23=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue23.y;
vec4 nativeValue24=((r0).zzzz)*((v0).xxxy);r0.zw=nativeValue24.zw;
vec4 nativeValue25=floor((r0).zzzw);r0.zw=nativeValue25.zw;
vec4 nativeValue26=vec4(dot(((r0).zwzz).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r1.x=nativeValue26.x;
vec4 nativeAngle27=(r1).xxxx;
vec4 nativeValue27=sin(nativeAngle27);r1.x=nativeValue27.x;

vec4 nativeValue29=((r1).xxxx)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.x=nativeValue29.x;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r0).zzzz);r0.z=nativeValue30.z;
vec4 nativeAngle31=(r0).zzzz;
vec4 nativeValue31=sin(nativeAngle31);r0.z=nativeValue31.z;

vec4 nativeValue33=(abs((r0).zzzz))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue34.z;
vec4 nativeValue35=fract((r0).xyzx);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=(-((r0).yyyy))+((r0).zzzz);r0.z=nativeValue36.z;
vec4 nativeValue37=fma((r0).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue37.y;
vec4 nativeValue38=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue38.z;
vec4 nativeValue39=sourceMin((r0).zzzz,(r0).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).xxxx)+((r0).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=(-((r0).xxyx))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r1.xz=nativeValue42.xz;
vec4 nativeValue43=((r0).wwww)*((r1).xxxx);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).zzzz)/((r0).wwww);r0.z=nativeValue44.z;
vec4 nativeValue45=fma(-((r0).xxxx),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).yyyy);r1.y=nativeValue45.y;
vec4 nativeValue46=((r1).yyyy)/((r1).xxxx);r1.y=nativeValue46.y;
vec4 nativeValue47=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue47.z;
vec4 nativeValue48=((r1).zzzz)/((r0).wwww);r0.w=nativeValue48.w;
vec4 nativeValue49=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(uvec4(lessThan((r0).yyyy,(r1).xxxx))*0xffffffffu);r1.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((r0).yyyy,(r0).xxxx))*0xffffffffu);r0.x=nativeValue51.x;
vec4 nativeValue52=mix((r1).yyyy,(r0).zzzz,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.x=nativeValue52.x;
vec4 nativeValue53=mix((r0).wwww,(r0).xxxx,notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[3]).xxxx))*0xffffffffu);r0.y=nativeValue54.y;
vec4 nativeValue55=((C_cb0[3]).xxxx)+((C_cb0[3]).xxxx);r0.z=nativeValue55.z;
vec4 nativeValue56=fma((r0).xxxx,-((r0).zzzz),(r0).zzzz);r0.z=nativeValue56.z;
vec4 nativeValue57=fma((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r0.w=nativeValue57.w;
vec4 nativeValue58=fma((r0).xxxx,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue58.x;
vec4 nativeValue59=mix((r0).xxxx,(r0).zzzz,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue59.x;
}else{
vec4 nativeValue60=(C_cb0[3]).xxxx;r0.x=nativeValue60.x;
}
vec4 nativeValue61=(-((r0).xxxx))+((C_cb0[2]).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue62.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.xyzw=nativeValue63.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xy=(Native_TEXCOORD0).xy;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
