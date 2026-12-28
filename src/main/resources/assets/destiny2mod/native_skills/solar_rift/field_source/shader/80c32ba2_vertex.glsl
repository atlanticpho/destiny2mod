#version 430
uniform vec4 C_cb0[121];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[7];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=((v1).wwww)+(uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)));r1.x=nativeValue1.x;
vec4 nativeValue2=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue2.x;
vec4 nativeAngle3=(r1).xxxx;
vec4 nativeValue3=sin(nativeAngle3);r1.x=nativeValue3.x;
vec4 nativeValue4=cos(nativeAngle3);r2.x=nativeValue4.x;
vec4 nativeValue5=fma((v4).yyzx,(C_cb1[4]).yyzx,(C_cb1[5]).yyzx);r1.yzw=nativeValue5.yzw;
vec4 nativeValue6=((r1).xyzw)*(uintBitsToFloat(uvec4(0x3f13cd3au,0x40133333u,0x40133333u,0x3f000000u)));r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=((r1).yzwy)*((r2).xxxx);r0.xyz=nativeValue7.xyz;
vec4 nativeValue8=(-((r1).xxxx))*((r1).zzwy);r2.yzw=nativeValue8.yzw;
vec4 nativeValue9=fma((r1).zwyz,-((r1).xxxx),-((r2).zwyz));r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=vec4(dot(((r1).wyzw).xyz,(-((r1).xxxx)).xyz));r1.y=nativeValue10.y;
vec4 nativeValue11=-((r1).yyyy);r3.w=nativeValue11.w;
vec4 nativeValue12=((r0).xyzw)+((r3).xyzw);r0.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=((r0).xxyz)*((r1).xxxx);r1.yzw=nativeValue13.yzw;
vec4 nativeValue14=fma((r1).xxxx,(r0).yyzx,-((r1).yyzw));r1.yzw=nativeValue14.yzw;
vec4 nativeValue15=fma((r2).xxxx,(r0).zxyz,(r1).yzwy);r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((r1).xxxx,(r0).wwww,(r0).xyzx);r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).xyzx)+((v1).xyzx);r0.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r0).yyyy)*((C_cb1[1]).xxyz);r1.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((C_cb1[0]).xyxz,(r0).xxxx,(r1).yzyw);r0.xyw=nativeValue19.xyw;
vec4 nativeValue20=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r0).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=fma((C_cb12[0]).xyzw,(r0).xxxx,(r3).xyzw);r3.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=fma((C_cb12[2]).xyzw,(r0).zzzz,(r3).xyzw);r3.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r3).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=(r0).wwww;o0.w=nativeValue27.w;
vec4 nativeValue28=((C_cb0[15]).xxxx)*((C_cb0[120]).xxxx);r1.y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r1.z=nativeValue29.z;
vec4 nativeValue30=mix((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.y=nativeValue30.y;
vec4 nativeValue31=(r1).yyyy;o0.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue32.y;
vec4 nativeValue33=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue33.xy;
vec4 nativeValue34=(v6).yzxy;r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue35.w;
vec4 nativeValue36=(-((r1).xxxx))*((v6).zzxy);r2.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((v6).zxyz,-((r1).xxxx),-((r2).zwyz));r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((v6).xyzx).xyz,(-((r1).xxxx)).xyz));r1.z=nativeValue38.z;
vec4 nativeValue39=-((r1).zzzz);r4.w=nativeValue39.w;
vec4 nativeValue40=fma((r2).xxxx,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r1).xxxx)*((r3).xxyz);r2.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((r1).xxxx,(r3).yyzx,-((r2).yyzw));r2.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r2).xxxx,(r3).zxyz,(r2).yzwy);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r1).xxxx,(r3).wwww,(r2).xxyz);r1.xzw=nativeValue44.xzw;
vec4 nativeValue45=((r1).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((C_cb1[0]).xyzx,(r1).xxxx,(r2).xyzx);r2.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((C_cb1[2]).xyzx,(r1).wwww,(r2).xyzx);o1.xyz=nativeValue47.xyz;
vec4 nativeValue48=(v2).yzwy;o3.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan((v2).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue49.x;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r1).xxxx))|(floatBitsToUint((r1).yyyy)));r1.x=nativeValue50.x;
vec4 nativeValue51=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o4.xyzw=nativeValue51.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyz=o3.xyz;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
