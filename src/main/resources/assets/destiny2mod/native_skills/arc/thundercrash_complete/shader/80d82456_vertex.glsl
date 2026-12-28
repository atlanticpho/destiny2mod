#version 430
uniform vec4 C_cb0[140];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[7];
uniform sampler3D C_t2_s1;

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.z=nativeValue0.z;
vec4 nativeValue1=fma((v10).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);r1.xy=nativeValue1.xy;
vec4 nativeValue2=((r1).xyxx)+((r1).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyzx)+((v4).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=textureLod(C_t2_s1,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=((r0).xyzx)*((v7).wwww);r0.xyz=nativeValue5.xyz;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue6.w;
vec4 nativeValue7=fma((v9).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=((r3).xyzx)*((v8).yyyy);r3.xyz=nativeValue8.xyz;
vec4 nativeValue9=((r3).xyzx)*((v5).xyzx);r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=((v3).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue10.w;
vec4 nativeAngle11=(r0).wwww;
vec4 nativeValue11=sin(nativeAngle11);r4.x=nativeValue11.x;
vec4 nativeValue12=cos(nativeAngle11);r5.x=nativeValue12.x;
vec4 nativeValue13=((r3).xyzx)*((r5).xxxx);r2.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r3).yzxx)*(-((r4).zxzx));r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=fma(-((r3).zxyz),-((r4).zzxz),(r6).xyzx);r3.xyz=nativeValue16.xyz;
vec4 nativeValue17=-((r6).wwww);r3.w=nativeValue17.w;
vec4 nativeValue18=((r2).xyzw)+((r3).xyzw);r2.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r2).yzxy)*((r4).zxzz);r3.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).zzxz,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r5).xxxx,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r2).wwww,(r4).xzzx,(r2).xyzx);r2.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r2).xyzx)+((v3).xyzx);r2.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r2).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb1[0]).xyxz,(r2).xxxx,(r3).xyxz);r2.xyw=nativeValue25.xyw;
vec4 nativeValue26=fma((C_cb1[2]).xyzx,(r2).zzzz,(r2).xywx);r2.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r2).xyzx)+((C_cb1[3]).xyzx);r2.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r0).xyzx,uintBitsToFloat(uvec4(0x3ed715e8u,0x3ee6e8d1u,0x3f29fa55u,0x00000000u)),(r2).xyzx);r0.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=fma((C_cb12[0]).xyzw,(r0).xxxx,(r2).xyzw);r2.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((C_cb12[2]).xyzw,(r0).zzzz,(r2).xyzw);r2.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r2).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=(r0).wwww;o0.w=nativeValue34.w;
vec4 nativeValue35=((C_cb0[9]).yyyy)*((C_cb0[115]).xxxx);r1.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r2.x=nativeValue36.x;
vec4 nativeValue37=mix((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r1.z=nativeValue37.z;
vec4 nativeValue38=(r1).xyzx;o0.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue39.x;
vec4 nativeValue40=(v11).xyzx;r2.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue41.w;
vec4 nativeValue42=(-((r4).zxzx))*((v11).yzxx);r3.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma(-((v11).zxyz),-((r4).zzxz),(r3).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=-((r3).wwww);r6.w=nativeValue44.w;
vec4 nativeValue45=fma((r5).xxxx,(r2).xyzw,(r6).xyzw);r2.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r2).yyzx)*((r4).zzxz);r1.yzw=nativeValue46.yzw;
vec4 nativeValue47=fma((r4).zzzx,(r2).zzxy,-((r1).yyzw));r1.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((r5).xxxx,(r2).xxyz,(r1).yyzw);r1.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((r2).wwww,(r4).xxyz,(r1).yyzw);r1.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r1).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((C_cb1[0]).xyzx,(r1).yyyy,(r2).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((C_cb1[2]).xyzx,(r1).wwww,(r2).xyzx);o1.xyz=nativeValue52.xyz;
vec4 nativeValue53=(v0).xyzw;o3.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=(v1).xyzw;o4.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=(v4).xyzx;o5.xyz=nativeValue55.xyz;
vec4 nativeValue56=(v5).wwww;o5.w=nativeValue56.w;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xyz=nativeValue57.xyz;
vec4 nativeValue58=(v7).xxxx;o6.w=nativeValue58.w;
vec4 nativeValue59=(v6).xyzw;o7.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=(v7).yzwy;o8.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.w=nativeValue61.w;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.xy=nativeValue62.xy;
vec4 nativeValue63=(v8).xxxy;o9.zw=nativeValue63.zw;
vec4 nativeValue64=(v8).zwzz;o10.xy=nativeValue64.xy;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o11.xyz=nativeValue65.xyz;
vec4 nativeValue66=((v8).zzzz)+((C_cb0[139]).xxxx);r1.y=nativeValue66.y;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue67.y;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r1.x=nativeValue68.x;
vec4 nativeValue69=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o12.xyzw=nativeValue69.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
in vec4 Attribute_TEXCOORD7;
in vec4 Attribute_TEXCOORD8;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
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
out vec4 Native_TEXCOORD10;
out vec4 Native_TEXCOORD30;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyz=(Attribute_POSITION0).xyz;v10.xy=(Attribute_POSITION1).xy;v11.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xy=o10.xy;Native_TEXCOORD30.xyz=o11.xyz;gl_Position=vec4(o12.x,-o12.y,2.0*o12.z-o12.w,o12.w);}
