#version 430
uniform vec4 C_cb0[123];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=((v3).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v3).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v3).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[9]).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*((C_cb0[122]).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r0.y=nativeValue12.y;
vec4 nativeValue13=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue13.x;
vec4 nativeValue14=(r0).xxxx;o0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue15.x;
vec4 nativeValue16=(C_cb1[1]).zzzz;r1.z=nativeValue16.z;
vec4 nativeValue17=(C_cb1[2]).zzzz;r1.x=nativeValue17.x;
vec4 nativeValue18=(C_cb1[0]).zzzz;r1.y=nativeValue18.y;
vec4 nativeValue19=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue19.y;
vec4 nativeValue20=inversesqrt((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*((v2).xxyz);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r0).zwyz)*((r1).xyzx);r2.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r1).zxyz,(r0).wyzw,-((r2).xyzx));r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue24.w;
vec4 nativeValue25=inversesqrt((r1).wwww);r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue26.w;
vec4 nativeValue27=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=(C_cb1[0]).yyyy;r2.x=nativeValue28.x;
vec4 nativeValue29=(C_cb1[1]).yyyy;r2.y=nativeValue29.y;
vec4 nativeValue30=(C_cb1[2]).yyyy;r2.z=nativeValue30.z;
vec4 nativeValue31=mix((r2).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).wyzw)*((r1).yzxy);r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r0).zwyz,(r1).zxyz,-((r2).xyzx));r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue34.w;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[116]).xxxx);r1.w=nativeValue35.w;
vec4 nativeAngle36=(r1).wwww;
vec4 nativeValue36=sin(nativeAngle36);r4.x=nativeValue36.x;
vec4 nativeValue37=cos(nativeAngle36);r5.x=nativeValue37.x;
vec4 nativeValue38=fma((v9).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r4.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r4).yzwy)*((r5).xxxx);r3.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((C_cb0[117]).xyzx).xyz,((C_cb0[117]).xyzx).xyz));r1.w=nativeValue40.w;
vec4 nativeValue41=inversesqrt((r1).wwww);r1.w=nativeValue41.w;
vec4 nativeValue42=((r1).wwww)*((C_cb0[117]).xxyz);r5.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r4).xxxx)*((r5).yyzw);r5.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r4).wyzw)*(-((r5).zwyz));r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r4).zwyz,-((r5).wyzw),-((r6).xyzx));r6.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot(((r4).yzwy).xyz,(-((r5).yzwy)).xyz));r1.w=nativeValue46.w;
vec4 nativeValue47=-((r1).wwww);r6.w=nativeValue47.w;
vec4 nativeValue48=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r3).yzxy)*((r5).wyzw);r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r5).zwyz,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r5).xxxx,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r3).wwww,(r5).yzwy,(r3).xyzx);r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r3).xyzx)+((v5).xyzx);r3.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r3).xyzx)*((v6).xyzx);r3.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r1).xyzx)*((r3).yyyy);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r3).xxxx,(r0).yzyw,(r4).xyxz);r3.xyw=nativeValue56.xyw;
vec4 nativeValue57=fma((r3).zzzz,(r2).xyzx,(r3).xywx);r3.xyz=nativeValue57.xyz;
vec4 nativeValue58=((v3).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue58.w;
vec4 nativeAngle59=(r1).wwww;
vec4 nativeValue59=sin(nativeAngle59);r4.x=nativeValue59.x;
vec4 nativeValue60=cos(nativeAngle59);r6.x=nativeValue60.x;
vec4 nativeValue61=((r3).xyzx)*((r6).xxxx);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue62.w;
vec4 nativeValue63=((r4).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r3).yzxy)*(-((r4).zzyy));r8.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma(-((r3).zxyz),-((r4).yzzy),(r8).xyzx);r3.xyz=nativeValue65.xyz;
vec4 nativeValue66=-((r8).wwww);r3.w=nativeValue66.w;
vec4 nativeValue67=((r7).xyzw)+((r3).xyzw);r3.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r3).yyzx)*((r4).zzzy);r6.yzw=nativeValue68.yzw;
vec4 nativeValue69=fma((r4).yyzz,(r3).zzxy,-((r6).yyzw));r6.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((r6).xxxx,(r3).xyzx,(r6).yzwy);r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r3).wwww,(r4).zyzz,(r3).xyzx);r3.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r3).xyzx)+((v3).xyzx);r3.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r3).yyyy)*((C_cb1[1]).xxyz);r6.yzw=nativeValue73.yzw;
vec4 nativeValue74=fma((C_cb1[0]).xyxz,(r3).xxxx,(r6).yzyw);r3.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((C_cb1[2]).xyzx,(r3).zzzz,(r3).xywx);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r3).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((C_cb12[0]).xyzw,(r3).xxxx,(r7).xyzw);r7.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((C_cb12[2]).xyzw,(r3).zzzz,(r7).xyzw);r7.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=(-((r3).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r7).xyzw)+((C_cb12[3]).xyzw);r3.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=(r3).wwww;o0.w=nativeValue82.w;
vec4 nativeValue83=fma((v10).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue83.xy;
vec4 nativeValue84=(v11).xyzx;r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue85.w;
vec4 nativeValue86=(-((r5).zzwy))*((v11).zzxy);r6.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((v11).yzxy,-((r5).wyzw),-((r6).yzwy));r8.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((v11).xyzx).xyz,(-((r5).yzwy)).xyz));r1.w=nativeValue88.w;
vec4 nativeValue89=-((r1).wwww);r8.w=nativeValue89.w;
vec4 nativeValue90=fma((r5).xxxx,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r5).wwyz)*((r7).yyzx);r6.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((r5).zzwy,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue92.yzw;
vec4 nativeValue93=fma((r5).xxxx,(r7).xxyz,(r6).yyzw);r6.yzw=nativeValue93.yzw;
vec4 nativeValue94=fma((r7).wwww,(r5).yzwy,(r6).yzwy);r5.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r1).xyzx)*((r5).yyyy);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r5).xxxx,(r0).yyzw,(r1).xxyz);r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=fma((r5).zzzz,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=((r0).yzwy)*((r6).xxxx);r1.xyz=nativeValue98.xyz;
vec4 nativeValue99=(-((r4).zzyy))*((r0).zwyz);r2.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma(-((r0).wyzw),-((r4).yzzy),(r2).xyzx);r5.xyz=nativeValue100.xyz;
vec4 nativeValue101=-((r2).wwww);r5.w=nativeValue101.w;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue102.w;
vec4 nativeValue103=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r1).yyzx)*((r4).zzzy);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=fma((r4).yyzz,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r6).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((r1).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue107.yzw;
vec4 nativeValue108=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((C_cb1[2]).xyzx,(r0).wwww,(r1).xyzx);o1.xyz=nativeValue110.xyz;
vec4 nativeValue111=(v0).xyzw;o3.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=(v1).xyzw;o4.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=(v4).xyzx;o5.xyz=nativeValue113.xyz;
vec4 nativeValue114=(v5).wwww;o5.w=nativeValue114.w;
vec4 nativeValue115=(v7).xyzw;o6.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=(v8).xyxx;o7.xy=nativeValue116.xy;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.zw=nativeValue117.zw;
vec4 nativeValue118=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=(v6).wwww;o9.x=nativeValue119.x;
vec4 nativeValue120=(v8).zzzz;o9.y=nativeValue120.y;
vec4 nativeValue121=uintBitsToFloat(uvec4(lessThan((v6).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue121.y;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue122.x;
vec4 nativeValue123=mix((r3).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o10.xyzw=nativeValue123.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyz=(Attribute_POSITION0).xyz;v10.xy=(Attribute_POSITION1).xy;v11.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xy=o9.xy;gl_Position=vec4(o10.x,-o10.y,2.0*o10.z-o10.w,o10.w);}
