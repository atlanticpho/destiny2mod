#version 430
uniform vec4 C_cb0[112];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=(C_cb1[1]).zzzz;r0.z=nativeValue0.z;
vec4 nativeValue1=(C_cb1[2]).zzzz;r0.x=nativeValue1.x;
vec4 nativeValue2=(C_cb1[0]).zzzz;r0.y=nativeValue2.y;
vec4 nativeValue3=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=((r0).xyzx)*((r1).yzxy);r2.xyz=nativeValue6.xyz;
vec4 nativeValue7=fma((r0).zxyz,(r1).zxyz,-((r2).xyzx));r0.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=inversesqrt((r0).wwww);r1.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).xyzx)*((r1).wwww);r0.xyz=nativeValue11.xyz;
vec4 nativeValue12=(C_cb1[0]).yyyy;r2.x=nativeValue12.x;
vec4 nativeValue13=(C_cb1[1]).yyyy;r2.y=nativeValue13.y;
vec4 nativeValue14=(C_cb1[2]).yyyy;r2.z=nativeValue14.z;
vec4 nativeValue15=mix((r2).xyzx,(r0).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).yzxy)*((r1).zxyz);r2.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r1).yzxy,(r0).zxyz,-((r2).xyzx));r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((v8).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r3.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r3).xyzx,(v7).yyyy,(v3).xyzx);r3.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).xyzx)*((r3).yyyy);r4.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).xyzx)*((v10).yyyy);r0.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((v10).xxxx,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r3).xxxx,(r1).xyzx,(r4).xyzx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r3).zzzz,(r2).xyzx,(r1).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((v10).zzzz,(r2).xyzx,(r0).xyzx);r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=((v2).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue26.w;
vec4 nativeAngle27=(r0).wwww;
vec4 nativeValue27=sin(nativeAngle27);r2.x=nativeValue27.x;
vec4 nativeValue28=cos(nativeAngle27);r3.x=nativeValue28.x;
vec4 nativeValue29=((r1).xyzx)*((r3).xxxx);r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue30.w;
vec4 nativeValue31=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r1).yzxx)*(-((r2).zxzx));r5.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma(-((r1).zxyz),-((r2).zzxz),(r5).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=-((r5).wwww);r1.w=nativeValue34.w;
vec4 nativeValue35=((r4).xyzw)+((r1).xyzw);r1.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r1).yyzx)*((r2).zzxz);r3.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((r2).zzzx,(r1).zzxy,-((r3).yyzw));r3.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((r3).xxxx,(r1).xyzx,(r3).yzwy);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r1).wwww,(r2).xzzx,(r1).xyzx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r1).xyzx)+((v2).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).yyyy)*((C_cb1[1]).xxyz);r3.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((C_cb1[0]).xyxz,(r1).xxxx,(r3).yzyw);r1.xyw=nativeValue42.xyw;
vec4 nativeValue43=fma((C_cb1[2]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r1).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((C_cb12[0]).xyzw,(r1).xxxx,(r4).xyzw);r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((C_cb12[2]).xyzw,(r1).zzzz,(r4).xyzw);r4.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r4).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=(r1).wwww;o0.w=nativeValue50.w;
vec4 nativeValue51=((C_cb0[9]).yyyy)*((C_cb0[111]).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v1).wwww))*0xffffffffu);r2.w=nativeValue52.w;
vec4 nativeValue53=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.w=nativeValue53.w;
vec4 nativeValue54=(r0).wwww;o0.z=nativeValue54.z;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue55.w;
vec4 nativeValue56=fma((v9).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue56.xy;
vec4 nativeValue57=((r0).xyzx)*((r3).xxxx);r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r0).yzxx)*(-((r2).zxzx));r5.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma(-((r0).zxyz),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=-((r5).wwww);r6.w=nativeValue60.w;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue61.w;
vec4 nativeValue62=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r2).zxzz)*((r4).yzxy);r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r2).zzxz,(r4).zxyz,-((r0).xyzx));r0.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r3).xxxx,(r4).xyzx,(r0).xyzx);r0.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r4).wwww,(r2).xyzx,(r0).xyzx);r0.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((C_cb1[0]).xyzx,(r0).xxxx,(r2).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb1[2]).xyzx,(r0).zzzz,(r2).xyzx);o1.xyz=nativeValue69.xyz;
vec4 nativeValue70=(v0).xyzw;o3.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=(v4).xyzw;o4.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=(v5).xyzw;o5.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=(v6).xyzw;o6.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=(v7).xyzx;o7.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(lessThan((v7).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue75.x;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue76.x;
vec4 nativeValue77=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o8.xyzw=nativeValue77.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyz=(Attribute_POSITION0).xyz;v9.xy=(Attribute_POSITION1).xy;v10.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0,o1,o2,o3,o4,o5,o6,o7,o8);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyz=o7.xyz;gl_Position=vec4(o8.x,-o8.y,2.0*o8.z-o8.w,o8.w);}
