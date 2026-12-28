#version 430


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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));o0.xyw=nativeValue0.xyw;
vec4 nativeValue1=sourceSat((v1).wwww);r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf672b02u,0x3fadc7d6u,0xbf05df22u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0xbfead845u,0x3f800000u,0x00000000u)));r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=(r1).xxxx;o0.z=nativeValue3.z;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u));r0.yz=nativeValue4.yz;
vec4 nativeValue5=(r0).yyxz;o1.xyzw=nativeValue5.xyzw;
vec4 nativeValue6=(v0).xyzw;o2.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=(v1).xyzw;o3.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=(v2).xxxx;o4.w=nativeValue8.w;
vec4 nativeValue9=sourceSat((v2).zwww);r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=fma((r2).xxww,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f083a86u,0x40f1999au)),uintBitsToFloat(uvec4(0x3fc00000u,0x3f800000u,0x00000000u,0xc0d1999au)));r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=(r3).xyyx;o4.xyz=nativeValue11.xyz;
vec4 nativeValue12=(v2).yyyy;o5.w=nativeValue12.w;
vec4 nativeValue13=fma((r2).xyzw,uintBitsToFloat(uvec4(0x3f91110eu,0xbeb0ad26u,0xbe3aa10cu,0x00000000u)),uintBitsToFloat(uvec4(0xbe088872u,0x3eec2b52u,0x3f372841u,0x3f800000u)));r4.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=(r4).yzwy;o5.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf672b02u,0xbf672b02u,0xbf672b02u,0xbf672b02u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.w=nativeValue15.w;
vec4 nativeValue16=(r0).wzxz;o6.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r0).xxxx)*((r0).xxxx);r0.y=nativeValue17.y;
vec4 nativeValue18=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf672b02u,0x3f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x00000000u,0x00000000u)));o7.xy=nativeValue18.xy;
vec4 nativeValue19=fma((r1).yyyy,(r0).yyyy,(r1).zzzz);r0.x=nativeValue19.x;
vec4 nativeValue20=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue20.x;
vec4 nativeValue21=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));o7.w=nativeValue21.w;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f6eeee9u,0x3f800000u,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r0).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r0.xyw=nativeValue23.xyw;
vec4 nativeValue24=((r0).ywwy)+((r0).xywx);r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=fract((r0).xyzx);r0.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r3).zwzz)*((r0).xyxx);r0.xy=nativeValue28.xy;
vec4 nativeValue29=((r0).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue29.xy;
vec4 nativeValue30=((r0).yyyy)+((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).xxxx));r0.x=nativeValue32.x;
vec4 nativeValue33=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));o7.z=nativeValue33.z;
vec4 nativeValue34=((r2).xxxx)*((r2).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=(r2).wwww;o8.y=nativeValue35.y;
vec4 nativeValue36=((r0).xxxx)*((r4).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r0).xxxx,uintBitsToFloat(uvec4(0x41400000u,0x41400000u,0x41400000u,0x41400000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));o8.x=nativeValue38.x;
vec4 nativeValue39=(v2).zzzw;o8.zw=nativeValue39.zw;
vec4 nativeValue40=(v3).xxxx;o9.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.yzw=nativeValue41.yzw;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u));o10.xyzw=nativeValue42.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD9;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;d2SourceVertex(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyzw=o2.xyzw;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;gl_Position=vec4(o10.x,-o10.y,2.0*o10.z-o10.w,o10.w);}
