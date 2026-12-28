#version 430
uniform vec4 C_cb0[119];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=fma((v3).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r1.xyz=nativeValue1.xyz;
vec4 nativeValue2=((r1).xyzx)*(uintBitsToFloat(uvec4(0x41133333u,0x41133333u,0x41133333u,0x00000000u)));r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue3.w;
vec4 nativeAngle4=(r1).wwww;
vec4 nativeValue4=sin(nativeAngle4);r2.x=nativeValue4.x;
vec4 nativeValue5=cos(nativeAngle4);r3.x=nativeValue5.x;
vec4 nativeValue6=((r1).xyzx)*((r3).xxxx);r0.xyz=nativeValue6.xyz;
vec4 nativeValue7=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue7.xyz;
vec4 nativeValue8=((r1).yzxx)*(-((r2).zxzx));r4.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=fma(-((r1).zxyz),-((r2).zzxz),(r4).xyzx);r1.xyz=nativeValue9.xyz;
vec4 nativeValue10=-((r4).wwww);r1.w=nativeValue10.w;
vec4 nativeValue11=((r0).xyzw)+((r1).xyzw);r0.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((r0).yzxy)*((r2).zxzz);r1.xyz=nativeValue12.xyz;
vec4 nativeValue13=fma((r2).zzxz,(r0).zxyz,-((r1).xyzx));r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r3).xxxx,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r0).wwww,(r2).xzzx,(r0).xyzx);r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).xyzx)+((v1).xyzx);r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((C_cb1[0]).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue18.xyw;
vec4 nativeValue19=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((v4).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);r1.xy=nativeValue21.xy;
vec4 nativeValue22=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbe6b851fu,0xbe6b851fu,0xbe6b851fu,0xbe6b851fu)));r0.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(fma(abs((r0).wwww),uintBitsToFloat(uvec4(0xc3480000u,0xc3480000u,0xc3480000u,0xc3480000u)),uintBitsToFloat(uvec4(0x424a0000u,0x424a0000u,0x424a0000u,0x424a0000u))));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*((C_cb0[113]).xxxx);r4.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xy=nativeValue25.xy;
vec4 nativeValue26=((r0).xyzx)+((r4).xyzx);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=fma((C_cb12[0]).xyzw,(r0).xxxx,(r4).xyzw);r4.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((C_cb12[2]).xyzw,(r0).zzzz,(r4).xyzw);r4.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r4).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=(r0).wwww;o0.w=nativeValue32.w;
vec4 nativeValue33=((C_cb0[11]).wwww)*((C_cb0[118]).xxxx);r1.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r2.w=nativeValue34.w;
vec4 nativeValue35=mix((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r1.z=nativeValue35.z;
vec4 nativeValue36=(r1).xyzx;o0.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue37.x;
vec4 nativeValue38=(v5).xyzx;r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue39.w;
vec4 nativeValue40=(-((r2).zxzx))*((v5).yzxx);r5.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma(-((v5).zxyz),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=-((r5).wwww);r6.w=nativeValue42.w;
vec4 nativeValue43=fma((r3).xxxx,(r4).xyzw,(r6).xyzw);r4.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r2).zzxz)*((r4).yyzx);r1.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((r2).zzzx,(r4).zzxy,-((r1).yyzw));r1.yzw=nativeValue45.yzw;
vec4 nativeValue46=fma((r3).xxxx,(r4).xxyz,(r1).yyzw);r1.yzw=nativeValue46.yzw;
vec4 nativeValue47=fma((r4).wwww,(r2).xxyz,(r1).yyzw);r1.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r1).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((C_cb1[0]).xyzx,(r1).yyyy,(r2).xyzx);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb1[2]).xyzx,(r1).wwww,(r2).xyzx);o1.xyz=nativeValue50.xyz;
vec4 nativeValue51=(v2).yyyy;o1.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(lessThan((v2).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue53.y;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r1.x=nativeValue54.x;
vec4 nativeValue55=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o4.xyzw=nativeValue55.xyzw;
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
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD30;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyz=(Attribute_POSITION0).xyz;v4.xy=(Attribute_POSITION1).xy;v5.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD3.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD30.xyz=o3.xyz;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
