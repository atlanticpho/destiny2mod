#version 430
uniform vec4 C_cb0[2];
uniform vec4 C_cb12[13];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s2;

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

void d2SourcePixel(vec4 v0,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((C_cb0[1]).yxyy)/((C_cb12[12]).yxyy);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((v0).yyyx)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue1.zw;
vec4 nativeValue2=fma((r0).zwzz,(r0).xyxx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x00000000u,0x00000000u)));r1.xy=nativeValue2.xy;
vec4 nativeValue3=floor((r1).xyxx);r1.xy=nativeValue3.xy;
vec4 nativeValue4=((r1).xyxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).zwzz,(r0).xyxx,(r0).xyxx);r0.xy=nativeValue5.xy;
vec4 nativeValue6=((r0).xyxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=((r1).xxxy)*((C_cb0[1]).wwwz);r0.zw=nativeValue7.zw;
vec4 nativeValue8=((r0).xyxx)*((C_cb0[1]).wzww);r0.xy=nativeValue8.xy;
vec4 nativeValue9=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue9.x;
vec4 nativeValue10=(r0).zzzz;r2.y=nativeValue10.y;
for(;;){
vec4 nativeValue11=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,(r0).xxxx))*0xffffffffu);r1.y=nativeValue11.y;
if(floatBitsToUint((r1).yyyy).x!=0u)break;
vec4 nativeValue12=(r1).xxxx;r1.y=nativeValue12.y;
vec4 nativeValue13=(r0).wwww;r2.x=nativeValue13.x;
for(;;){
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,(r0).yyyy))*0xffffffffu);r1.z=nativeValue14.z;
if(floatBitsToUint((r1).zzzz).x!=0u)break;
vec4 nativeValue15=textureLod(C_t0_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyz=nativeValue15.xyz;
vec4 nativeValue16=textureLod(C_t1_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue16.z;
vec4 nativeValue17=((r3).yyyy)+((r3).xxxx);r1.w=nativeValue17.w;
vec4 nativeValue18=((r3).zzzz)+((r1).wwww);r1.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat(uvec4(notEqual((r1).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue19.zw;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r1).wwww))|(floatBitsToUint((r1).zzzz)));r1.z=nativeValue20.z;
vec4 nativeValue21=mix((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.y=nativeValue21.y;
vec4 nativeValue22=fma((C_cb0[1]).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx);r2.x=nativeValue22.x;
}
vec4 nativeValue23=(r1).yyyy;r1.x=nativeValue23.x;
vec4 nativeValue24=fma((C_cb0[1]).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy);r2.y=nativeValue24.y;
}
vec4 nativeValue25=(r1).xxxx;o0.xyzw=nativeValue25.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
