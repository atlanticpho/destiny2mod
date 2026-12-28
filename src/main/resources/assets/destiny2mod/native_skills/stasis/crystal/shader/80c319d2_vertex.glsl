#version 430
uniform vec4 C_cb0[133];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(C_cb1[1]).zzzz;r0.z=nativeValue0.z;
vec4 nativeValue1=(C_cb1[2]).zzzz;r0.x=nativeValue1.x;
vec4 nativeValue2=(C_cb1[0]).zzzz;r0.y=nativeValue2.y;
vec4 nativeValue3=vec4(dot(((v4).xyzx).xyz,((v4).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v4).xyzx);r1.xyz=nativeValue5.xyz;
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
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue18.w;
vec4 nativeValue19=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[122]).xxxx);r0.w=nativeValue19.w;
vec4 nativeAngle20=(r0).wwww;
vec4 nativeValue20=sin(nativeAngle20);r4.x=nativeValue20.x;
vec4 nativeValue21=cos(nativeAngle20);r5.x=nativeValue21.x;
vec4 nativeValue22=fma((v11).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r4.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r4).yzwy)*((r5).xxxx);r3.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((C_cb0[123]).xyzx).xyz,((C_cb0[123]).xyzx).xyz));r0.w=nativeValue24.w;
vec4 nativeValue25=inversesqrt((r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)*((C_cb0[123]).xxyz);r5.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r4).xxxx)*((r5).yyzw);r5.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r4).wyzw)*(-((r5).zwyz));r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r4).zwyz,-((r5).wyzw),-((r6).xyzx));r6.xyz=nativeValue29.xyz;
vec4 nativeValue30=vec4(dot(((r4).yzwy).xyz,(-((r5).yzwy)).xyz));r0.w=nativeValue30.w;
vec4 nativeValue31=-((r0).wwww);r6.w=nativeValue31.w;
vec4 nativeValue32=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r3).yzxy)*((r5).wyzw);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r5).zwyz,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r5).xxxx,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r3).wwww,(r5).yzwy,(r3).xyzx);r3.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r3).xyzx,(v8).zzzz,(v6).xyzx);r3.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r3).xyzx)*((v7).xyzx);r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r0).xyzx)*((r3).yyyy);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r3).xxxx,(r1).xyxz,(r4).xyxz);r3.xyw=nativeValue40.xyw;
vec4 nativeValue41=fma((r3).zzzz,(r2).xyzx,(r3).xywx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((v9).xxxx,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v7).wwww);r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue43.w;
vec4 nativeAngle44=(r0).wwww;
vec4 nativeValue44=sin(nativeAngle44);r4.x=nativeValue44.x;
vec4 nativeValue45=cos(nativeAngle44);r6.x=nativeValue45.x;
vec4 nativeValue46=((r3).xyzx)*((r6).xxxx);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue47.w;
vec4 nativeValue48=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r3).yzxx)*(-((r4).zxzx));r8.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma(-((r3).zxyz),-((r4).zzxz),(r8).xyzx);r3.xyz=nativeValue50.xyz;
vec4 nativeValue51=-((r8).wwww);r3.w=nativeValue51.w;
vec4 nativeValue52=((r7).xyzw)+((r3).xyzw);r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r3).yyzx)*((r4).zzxz);r6.yzw=nativeValue53.yzw;
vec4 nativeValue54=fma((r4).zzzx,(r3).zzxy,-((r6).yyzw));r6.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r6).xxxx,(r3).xyzx,(r6).yzwy);r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r3).wwww,(r4).xzzx,(r3).xyzx);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r3).xyzx)+((v5).xyzx);r3.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r3).yyyy)*((C_cb1[1]).xxyz);r6.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((C_cb1[0]).xyxz,(r3).xxxx,(r6).yzyw);r3.xyw=nativeValue59.xyw;
vec4 nativeValue60=fma((C_cb1[2]).xyzx,(r3).zzzz,(r3).xywx);r3.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r3).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((C_cb12[0]).xyzw,(r3).xxxx,(r7).xyzw);r7.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((C_cb12[2]).xyzw,(r3).zzzz,(r7).xyzw);r7.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=(-((r3).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r7).xyzw)+((C_cb12[3]).xyzw);r3.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(r3).wwww;o0.w=nativeValue67.w;
vec4 nativeValue68=((C_cb0[2]).yyyy)*((C_cb0[132]).xxxx);r0.w=nativeValue68.w;
vec4 nativeValue69=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v5).wwww))*0xffffffffu);r1.w=nativeValue69.w;
vec4 nativeValue70=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.w=nativeValue70.w;
vec4 nativeValue71=(r0).wwww;o0.z=nativeValue71.z;
vec4 nativeValue72=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue72.w;
vec4 nativeValue73=fma((v12).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue73.xy;
vec4 nativeValue74=(v13).xyzx;r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue75.w;
vec4 nativeValue76=(-((r5).zzwy))*((v13).zzxy);r6.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((v13).yzxy,-((r5).wyzw),-((r6).yzwy));r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((v13).xyzx).xyz,(-((r5).yzwy)).xyz));r1.w=nativeValue78.w;
vec4 nativeValue79=-((r1).wwww);r8.w=nativeValue79.w;
vec4 nativeValue80=fma((r5).xxxx,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r5).wwyz)*((r7).yyzx);r6.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((r5).zzwy,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r5).xxxx,(r7).xxyz,(r6).yyzw);r6.yzw=nativeValue83.yzw;
vec4 nativeValue84=fma((r7).wwww,(r5).yzwy,(r6).yzwy);r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r0).xyzx)*((r5).yyyy);r0.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r5).xxxx,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r5).zzzz,(r2).xyzx,(r0).xyzx);r0.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r0).xyzx)*((r6).xxxx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=(-((r4).zxzx))*((r0).yzxx);r2.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma(-((r0).zxyz),-((r4).zzxz),(r2).xyzx);r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=-((r2).wwww);r5.w=nativeValue91.w;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue92.w;
vec4 nativeValue93=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r1).yzxy)*((r4).zxzz);r0.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r4).zzxz,(r1).zxyz,-((r0).xyzx));r0.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r6).xxxx,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r1).wwww,(r4).xyzx,(r0).xyzx);r0.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb1[2]).xyzx,(r0).zzzz,(r1).xyzx);o1.xyz=nativeValue100.xyz;
vec4 nativeValue101=(v0).xyzw;o3.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=(v1).xyzw;o4.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=(v2).xyzw;o5.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=(v3).xyzw;o6.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.xyw=nativeValue105.xyw;
vec4 nativeValue106=(v8).yyyy;o7.z=nativeValue106.z;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.x=nativeValue108.x;
vec4 nativeValue109=(v8).zzwz;o9.yz=nativeValue109.yz;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o10.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(lessThan((v8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue111.x;
vec4 nativeValue112=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue112.x;
vec4 nativeValue113=mix((r3).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o11.xyzw=nativeValue113.xyzw;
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
in vec4 Attribute_TEXCOORD9;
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
out vec4 Native_TEXCOORD30;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v11.xyz=(Attribute_POSITION0).xyz;v12.xy=(Attribute_POSITION1).xy;v13.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyz=o9.xyz;Native_TEXCOORD30.xyz=o10.xyz;gl_Position=vec4(o11.x,-o11.y,2.0*o11.z-o11.w,o11.w);}
