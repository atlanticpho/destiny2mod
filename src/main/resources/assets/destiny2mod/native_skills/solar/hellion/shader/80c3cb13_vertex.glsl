#version 430
uniform vec4 C_cb0[126];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=(C_cb1[1]).zzzz;r0.z=nativeValue0.z;
vec4 nativeValue1=(C_cb1[2]).zzzz;r0.x=nativeValue1.x;
vec4 nativeValue2=(C_cb1[0]).zzzz;r0.y=nativeValue2.y;
vec4 nativeValue3=((r0).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=fma((r0).zxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),-((r1).xyzx));r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r1.x=nativeValue6.x;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).xyzx)*((r1).xxxx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=(C_cb1[0]).yyyy;r1.x=nativeValue9.x;
vec4 nativeValue10=(C_cb1[1]).yyyy;r1.y=nativeValue10.y;
vec4 nativeValue11=(C_cb1[2]).yyyy;r1.z=nativeValue11.z;
vec4 nativeValue12=mix((r1).xyzx,(r0).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.xyz=nativeValue12.xyz;
vec4 nativeValue13=((r0).yzxy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r0).zxyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r1).xyzx));r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue16.w;
vec4 nativeValue17=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[14]).zzzz);r0.w=nativeValue17.w;
vec4 nativeAngle18=(r0).wwww;
vec4 nativeValue18=sin(nativeAngle18);r4.x=nativeValue18.x;
vec4 nativeValue19=cos(nativeAngle18);r5.x=nativeValue19.x;
vec4 nativeValue20=fma((v9).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r4.yzw=nativeValue20.yzw;
vec4 nativeValue21=((r4).yzwy)*((r5).xxxx);r3.xyz=nativeValue21.xyz;
vec4 nativeValue22=vec4(dot(((C_cb0[121]).xyzx).xyz,((C_cb0[121]).xyzx).xyz));r0.w=nativeValue22.w;
vec4 nativeValue23=inversesqrt((r0).wwww);r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*((C_cb0[121]).xxyz);r5.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r4).xxxx)*((r5).yyzw);r5.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r4).wyzw)*(-((r5).zwyz));r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((r4).zwyz,-((r5).wyzw),-((r6).xyzx));r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=vec4(dot(((r4).yzwy).xyz,(-((r5).yzwy)).xyz));r0.w=nativeValue28.w;
vec4 nativeValue29=-((r0).wwww);r6.w=nativeValue29.w;
vec4 nativeValue30=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r3).yzxy)*((r5).wyzw);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r5).zwyz,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r5).xxxx,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r3).wwww,(r5).yzwy,(r3).xyzx);r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[118]).xxxx);r0.w=nativeValue35.w;
vec4 nativeAngle36=(r0).wwww;
vec4 nativeValue36=sin(nativeAngle36);r4.x=nativeValue36.x;
vec4 nativeValue37=cos(nativeAngle36);r6.x=nativeValue37.x;
vec4 nativeValue38=((r3).xyzx)*((r6).xxxx);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=vec4(dot(((C_cb0[119]).xyzx).xyz,((C_cb0[119]).xyzx).xyz));r0.w=nativeValue39.w;
vec4 nativeValue40=inversesqrt((r0).wwww);r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)*((C_cb0[119]).xxyz);r4.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r4).yzwy)*((r4).xxxx);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r3).zzxy)*(-((r4).yyzx));r6.yzw=nativeValue43.yzw;
vec4 nativeValue44=fma((r3).yzxy,-((r4).zxyz),-((r6).yzwy));r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r3).xyzx).xyz,(-((r4).xyzx)).xyz));r0.w=nativeValue45.w;
vec4 nativeValue46=-((r0).wwww);r7.w=nativeValue46.w;
vec4 nativeValue47=((r2).xyzw)+((r7).xyzw);r2.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r2).yzxy)*((r4).zxyz);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r4).yzxy,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r6).xxxx,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r2).wwww,(r4).xyzx,(r2).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)*((v7).wwww);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).xyzx)*((v6).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r0).xyzx)*((r2).yyyy);r3.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyxz);r2.xyw=nativeValue55.xyw;
vec4 nativeValue56=fma((r2).zzzz,(r1).xyzx,(r2).xywx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((v3).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue57.w;
vec4 nativeAngle58=(r0).wwww;
vec4 nativeValue58=sin(nativeAngle58);r3.x=nativeValue58.x;
vec4 nativeValue59=cos(nativeAngle58);r7.x=nativeValue59.x;
vec4 nativeValue60=((r2).xyzx)*((r7).xxxx);r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue61.w;
vec4 nativeValue62=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r2).yzxx)*(-((r3).zxzx));r9.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma(-((r2).zxyz),-((r3).zzxz),(r9).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=-((r9).wwww);r2.w=nativeValue65.w;
vec4 nativeValue66=((r8).xyzw)+((r2).xyzw);r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r2).yyzx)*((r3).zzxz);r6.yzw=nativeValue67.yzw;
vec4 nativeValue68=fma((r3).zzzx,(r2).zzxy,-((r6).yyzw));r6.yzw=nativeValue68.yzw;
vec4 nativeValue69=fma((r7).xxxx,(r2).xyzx,(r6).yzwy);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r2).wwww,(r3).xzzx,(r2).xyzx);r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xyzx)+((v3).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r2).yyyy)*((C_cb1[1]).xxyz);r6.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((C_cb1[0]).xyxz,(r2).xxxx,(r6).yzyw);r2.xyw=nativeValue73.xyw;
vec4 nativeValue74=fma((C_cb1[2]).xyzx,(r2).zzzz,(r2).xywx);r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r2).xyzx)+((C_cb1[3]).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r2).yyyy)*((C_cb12[1]).xyzw);r8.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((C_cb12[0]).xyzw,(r2).xxxx,(r8).xyzw);r8.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((C_cb12[2]).xyzw,(r2).zzzz,(r8).xyzw);r8.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r8).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=(r2).wwww;o0.w=nativeValue81.w;
vec4 nativeValue82=((C_cb0[13]).wwww)*((C_cb0[125]).xxxx);r0.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r1.w=nativeValue83.w;
vec4 nativeValue84=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.w=nativeValue84.w;
vec4 nativeValue85=(r0).wwww;o0.z=nativeValue85.z;
vec4 nativeValue86=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue86.w;
vec4 nativeValue87=fma((v10).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue87.xy;
vec4 nativeValue88=(v11).xyzx;r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue89.w;
vec4 nativeValue90=(-((r5).zzwy))*((v11).zzxy);r6.yzw=nativeValue90.yzw;
vec4 nativeValue91=fma((v11).yzxy,-((r5).wyzw),-((r6).yzwy));r9.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((v11).xyzx).xyz,(-((r5).yzwy)).xyz));r1.w=nativeValue92.w;
vec4 nativeValue93=-((r1).wwww);r9.w=nativeValue93.w;
vec4 nativeValue94=fma((r5).xxxx,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r5).wwyz)*((r8).yyzx);r6.yzw=nativeValue95.yzw;
vec4 nativeValue96=fma((r5).zzwy,(r8).zzxy,-((r6).yyzw));r6.yzw=nativeValue96.yzw;
vec4 nativeValue97=fma((r5).xxxx,(r8).xxyz,(r6).yyzw);r6.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((r8).wwww,(r5).yzwy,(r6).yzwy);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r5).xyzx)*((r6).xxxx);r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=(-((r4).yyzx))*((r5).zzxy);r6.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r5).yzxy,-((r4).zxyz),-((r6).yzwy));r9.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((r5).xyzx).xyz,(-((r4).xyzx)).xyz));r1.w=nativeValue102.w;
vec4 nativeValue103=-((r1).wwww);r9.w=nativeValue103.w;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue104.w;
vec4 nativeValue105=((r8).xyzw)+((r9).xyzw);r5.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r4).zzxy)*((r5).yyzx);r6.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((r4).yyzx,(r5).zzxy,-((r6).yyzw));r6.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r6).xxxx,(r5).xyzx,(r6).yzwy);r5.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r5).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue109.xyz;
vec4 nativeValue110=((r0).xyzx)*((r4).yyyy);r0.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyzx);r0.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r4).zzzz,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r0).xyzx)*((r7).xxxx);r1.xyz=nativeValue113.xyz;
vec4 nativeValue114=(-((r3).zxzx))*((r0).yzxx);r4.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=fma(-((r0).zxyz),-((r3).zzxz),(r4).xyzx);r5.xyz=nativeValue115.xyz;
vec4 nativeValue116=-((r4).wwww);r5.w=nativeValue116.w;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue117.w;
vec4 nativeValue118=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=((r1).yzxy)*((r3).zxzz);r0.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r3).zzxz,(r1).zxyz,-((r0).xyzx));r0.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r7).xxxx,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r1).wwww,(r3).xyzx,(r0).xyzx);r0.xyz=nativeValue122.xyz;
vec4 nativeValue123=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((C_cb1[2]).xyzx,(r0).zzzz,(r1).xyzx);o1.xyz=nativeValue125.xyz;
vec4 nativeValue126=(v0).xyzw;o3.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=(v1).xyzw;o4.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=(v4).xyzx;o5.xyz=nativeValue128.xyz;
vec4 nativeValue129=(v5).wwww;o5.w=nativeValue129.w;
vec4 nativeValue130=(v5).xyzx;o6.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.w=nativeValue131.w;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.xy=nativeValue132.xy;
vec4 nativeValue133=(v7).xxxy;o7.zw=nativeValue133.zw;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.xyw=nativeValue134.xyw;
vec4 nativeValue135=(v6).wwww;o8.z=nativeValue135.z;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o10.xz=nativeValue137.xz;
vec4 nativeValue138=(v7).zzzw;o10.yw=nativeValue138.yw;
vec4 nativeValue139=(v8).xyxx;o11.xy=nativeValue139.xy;
vec4 nativeValue140=uintBitsToFloat(uvec4(lessThan((v8).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue140.x;
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue141.x;
vec4 nativeValue142=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o12.xyzw=nativeValue142.xyzw;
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
out vec4 Native_TEXCOORD11;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyz=(Attribute_POSITION0).xyz;v10.xy=(Attribute_POSITION1).xy;v11.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyzw=o10.xyzw;Native_TEXCOORD11.xy=o11.xy;gl_Position=vec4(o12.x,-o12.y,2.0*o12.z-o12.w,o12.w);}
