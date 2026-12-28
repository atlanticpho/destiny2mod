#version 430
uniform vec4 C_cb0[2];
uniform vec4 C_cb12[10];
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

void d2SourceVertex(vec4 v0,out vec4 o0){
vec4 r0,r1;
uvec4 nativeDividend0=floatBitsToUint((v0).xxxx),nativeDivisor0=floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)));
vec4 nativeValue0=uintBitsToFloat(sourceUdiv(nativeDividend0,nativeDivisor0));r0.x=nativeValue0.x;

vec4 nativeValue2=uintBitsToFloat(floatBitsToUint((r0).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0xfffffffau,0xfffffffau,0xfffffffau,0xfffffffau)))+floatBitsToUint((v0).xxxx));r0.y=nativeValue2.y;
vec4 nativeValue3=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.z=nativeValue3.z;
vec4 nativeValue4=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz)))))*0xffffffffu);r0.w=nativeValue4.w;
vec4 nativeValue5=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)),notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u))))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy)))))*0xffffffffu);r0.w=nativeValue6.w;
vec4 nativeValue7=mix((r0).yyyy,(r0).zzzz,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.y=nativeValue7.y;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue8.y;
vec4 nativeValue9=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e000000u,0x3e800000u,0x00000000u)));r0.yz=nativeValue9.yz;
vec4 nativeValue10=fract((r0).yyzy);r0.yz=nativeValue10.yz;
vec4 nativeValue11=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u))))*0xffffffffu);r0.yz=nativeValue11.yz;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyzy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r0.yz=nativeValue12.yz;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((C_cb0[1]).xxxx));r0.w=nativeValue13.w;
uvec4 nativeDividend14=floatBitsToUint((r0).xxxx),nativeDivisor14=floatBitsToUint((r0).wwww);
vec4 nativeValue14=uintBitsToFloat(sourceUdiv(nativeDividend14,nativeDivisor14));r0.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat(sourceUrem(nativeDividend14,nativeDivisor14));r1.x=nativeValue15.x;
vec4 nativeValue16=vec4(floatBitsToUint((r1).xxxx));r1.x=nativeValue16.x;
vec4 nativeValue17=vec4(floatBitsToUint((r0).xxxx));r1.y=nativeValue17.y;
vec4 nativeValue18=((r1).xxxy)*((C_cb0[1]).zzzw);r0.xw=nativeValue18.xw;
vec4 nativeValue19=fma((r0).yyzy,(C_cb0[1]).zzwz,(r0).xxwx);r0.yz=nativeValue19.yz;
vec4 nativeValue20=fma((C_cb0[1]).zzzw,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)),(r0).xxxw);r0.xw=nativeValue20.xw;
vec4 nativeValue21=textureLod(C_t0_s1,((r0).xwxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue21.x;
vec4 nativeValue22=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0xc0000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue23.yz;
vec4 nativeValue24=((r0).xxxx)*((r0).yzyy);o0.xy=nativeValue24.xy;
vec4 nativeValue25=(C_cb12[9]).xxxx;o0.z=nativeValue25.z;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue26.w;
return;
}


void main(){vec4 v0;vec4 o0;v0.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,o0);gl_Position=vec4(o0.x,-o0.y,2.0*o0.z-o0.w,o0.w);}
