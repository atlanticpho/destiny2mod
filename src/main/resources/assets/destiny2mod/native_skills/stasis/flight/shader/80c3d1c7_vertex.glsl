#version 430
uniform vec4 C_cb0[135];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(C_cb1[1]).zzzz;r0.z=nativeValue0.z;
vec4 nativeValue1=(C_cb1[2]).zzzz;r0.x=nativeValue1.x;
vec4 nativeValue2=(C_cb1[0]).zzzz;r0.y=nativeValue2.y;
vec4 nativeValue3=vec4(dot(((v3).xyzx).xyz,((v3).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v3).xyzx);r1.xyz=nativeValue5.xyz;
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
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue19.w;
vec4 nativeValue20=((v7).zzzz)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r0.w=nativeValue20.w;
vec4 nativeAngle21=(r0).wwww;
vec4 nativeValue21=sin(nativeAngle21);r5.x=nativeValue21.x;
vec4 nativeValue22=cos(nativeAngle21);r6.x=nativeValue22.x;
vec4 nativeValue23=fma((v11).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r5.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r5).yzwy)*((r6).xxxx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=vec4(dot(((C_cb0[125]).xyzx).xyz,((C_cb0[125]).xyzx).xyz));r0.w=nativeValue25.w;
vec4 nativeValue26=inversesqrt((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*((C_cb0[125]).xxyz);r6.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r5).xxxx)*((r6).yyzw);r6.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r5).wyzw)*(-((r6).zwyz));r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r5).zwyz,-((r6).wyzw),-((r7).xyzx));r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((r5).yzwy).xyz,(-((r6).yzwy)).xyz));r0.w=nativeValue31.w;
vec4 nativeValue32=-((r0).wwww);r7.w=nativeValue32.w;
vec4 nativeValue33=((r4).xyzw)+((r7).xyzw);r4.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r4).yzxy)*((r6).wyzw);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r6).zwyz,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r6).xxxx,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r4).wwww,(r6).yzwy,(r4).xyzx);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[122]).xxxx);r0.w=nativeValue38.w;
vec4 nativeAngle39=(r0).wwww;
vec4 nativeValue39=sin(nativeAngle39);r5.x=nativeValue39.x;
vec4 nativeValue40=cos(nativeAngle39);r7.x=nativeValue40.x;
vec4 nativeValue41=((r4).xyzx)*((r7).xxxx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=vec4(dot(((C_cb0[123]).xyzx).xyz,((C_cb0[123]).xyzx).xyz));r0.w=nativeValue42.w;
vec4 nativeValue43=inversesqrt((r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*((C_cb0[123]).xxyz);r5.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r5).yzwy)*((r5).xxxx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r4).zzxy)*(-((r5).yyzx));r7.yzw=nativeValue46.yzw;
vec4 nativeValue47=fma((r4).yzxy,-((r5).zxyz),-((r7).yzwy));r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r4).xyzx).xyz,(-((r5).xyzx)).xyz));r0.w=nativeValue48.w;
vec4 nativeValue49=-((r0).wwww);r8.w=nativeValue49.w;
vec4 nativeValue50=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r3).yzxy)*((r5).zxyz);r4.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r5).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r7).xxxx,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r3).wwww,(r5).xyzx,(r3).xyzx);r3.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r3).xyzx,(v8).xxxx,uintBitsToFloat(uvec4(0x3d4ccccdu,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r3).xyzx)*((v6).xyzx);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r0).xyzx)*((r3).yyyy);r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r3).xxxx,(r1).xyxz,(r4).xyxz);r3.xyw=nativeValue58.xyw;
vec4 nativeValue59=fma((r3).zzzz,(r2).xyzx,(r3).xywx);r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((v8).yyyy,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v7).xxxx);r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue61.w;
vec4 nativeAngle62=(r0).wwww;
vec4 nativeValue62=sin(nativeAngle62);r4.x=nativeValue62.x;
vec4 nativeValue63=cos(nativeAngle62);r8.x=nativeValue63.x;
vec4 nativeValue64=((r3).xyzx)*((r8).xxxx);r9.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue65.w;
vec4 nativeValue66=((r4).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r4.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r3).yzxz)*(-((r4).zyyz));r10.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma(-((r3).zxyz),-((r4).yzyy),(r10).xyzx);r3.xyz=nativeValue68.xyz;
vec4 nativeValue69=-((r10).wwww);r3.w=nativeValue69.w;
vec4 nativeValue70=((r9).xyzw)+((r3).xyzw);r3.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r3).yyzx)*((r4).zzyy);r7.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma((r4).yyzy,(r3).zzxy,-((r7).yyzw));r7.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r8).xxxx,(r3).xyzx,(r7).yzwy);r3.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r3).wwww,(r4).yyzy,(r3).xyzx);r3.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r3).xyzx)+((v4).xyzx);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r3).yyyy)*((C_cb1[1]).xxyz);r7.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((C_cb1[0]).xyxz,(r3).xxxx,(r7).yzyw);r3.xyw=nativeValue77.xyw;
vec4 nativeValue78=fma((C_cb1[2]).xyzx,(r3).zzzz,(r3).xywx);r3.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r3).yyyy)*((C_cb12[1]).xyzw);r9.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((C_cb12[0]).xyzw,(r3).xxxx,(r9).xyzw);r9.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((C_cb12[2]).xyzw,(r3).zzzz,(r9).xyzw);r9.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=(-((r3).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r9).xyzw)+((C_cb12[3]).xyzw);r3.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=(r3).wwww;o0.w=nativeValue85.w;
vec4 nativeValue86=((C_cb0[4]).yyyy)*((C_cb0[134]).xxxx);r0.w=nativeValue86.w;
vec4 nativeValue87=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v5).wwww))*0xffffffffu);r1.w=nativeValue87.w;
vec4 nativeValue88=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.w=nativeValue88.w;
vec4 nativeValue89=(r0).wwww;o0.z=nativeValue89.z;
vec4 nativeValue90=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue90.w;
vec4 nativeValue91=mix((r3).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));o11.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((v12).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue92.xy;
vec4 nativeValue93=(v13).xyzx;r3.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue94.w;
vec4 nativeValue95=(-((r6).zzwy))*((v13).zzxy);r7.yzw=nativeValue95.yzw;
vec4 nativeValue96=fma((v13).yzxy,-((r6).wyzw),-((r7).yzwy));r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((v13).xyzx).xyz,(-((r6).yzwy)).xyz));r0.w=nativeValue97.w;
vec4 nativeValue98=-((r0).wwww);r9.w=nativeValue98.w;
vec4 nativeValue99=fma((r6).xxxx,(r3).xyzw,(r9).xyzw);r3.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((r3).yyzx)*((r6).wwyz);r7.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r6).zzwy,(r3).zzxy,-((r7).yyzw));r7.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r6).xxxx,(r3).xyzx,(r7).yzwy);r3.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r3).wwww,(r6).yzwy,(r3).xyzx);r3.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r3).xyzx)*((r7).xxxx);r6.xyz=nativeValue104.xyz;
vec4 nativeValue105=(-((r5).yyzx))*((r3).zzxy);r7.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r3).yzxy,-((r5).zxyz),-((r7).yzwy));r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz));r0.w=nativeValue107.w;
vec4 nativeValue108=-((r0).wwww);r9.w=nativeValue108.w;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue109.w;
vec4 nativeValue110=((r6).xyzw)+((r9).xyzw);r3.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r3).yzxy)*((r5).zxyz);r6.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r5).yzxy,(r3).zxyz,-((r6).xyzx));r6.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r7).xxxx,(r3).xyzx,(r6).xyzx);r3.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r3).wwww,(r5).xyzx,(r3).xyzx);r3.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r0).xyzx)*((r3).yyyy);r0.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r3).xxxx,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r3).zzzz,(r2).xyzx,(r0).xyzx);r0.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r0).xyzx)*((r8).xxxx);r1.xyz=nativeValue118.xyz;
vec4 nativeValue119=(-((r4).zyyz))*((r0).yzxz);r2.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=fma(-((r0).zxyz),-((r4).yzyy),(r2).xyzx);r0.xyz=nativeValue120.xyz;
vec4 nativeValue121=-((r2).wwww);r0.w=nativeValue121.w;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue122.w;
vec4 nativeValue123=((r0).xyzw)+((r1).xyzw);r0.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r0).yzxy)*((r4).zyyz);r1.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r4).yzyy,(r0).zxyz,-((r1).xyzx));r1.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r8).xxxx,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r0).wwww,(r4).xyzx,(r0).xyzx);r0.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((C_cb1[0]).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue129.xyw;
vec4 nativeValue130=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);o1.xyz=nativeValue130.xyz;
vec4 nativeValue131=(v0).xyzw;o3.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=(v1).xyzw;o4.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=(v2).xyzw;o5.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=(v5).xyzx;o6.xyz=nativeValue134.xyz;
vec4 nativeValue135=(v3).wwww;o6.w=nativeValue135.w;
vec4 nativeValue136=(v4).wwww;o7.x=nativeValue136.x;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.yz=nativeValue137.yz;
vec4 nativeValue138=(v7).zzzz;o7.w=nativeValue138.w;
vec4 nativeValue139=(v7).wwww;o8.x=nativeValue139.x;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.yzw=nativeValue140.yzw;
vec4 nativeValue141=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.x=nativeValue141.x;
vec4 nativeValue142=(v8).xxxx;o9.y=nativeValue142.y;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o10.xyz=nativeValue143.xyz;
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
out vec4 Native_TEXCOORD30;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v11.xyz=(Attribute_POSITION0).xyz;v12.xy=(Attribute_POSITION1).xy;v13.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xy=o9.xy;Native_TEXCOORD30.xyz=o10.xyz;gl_Position=vec4(o11.x,-o11.y,2.0*o11.z-o11.w,o11.w);}
