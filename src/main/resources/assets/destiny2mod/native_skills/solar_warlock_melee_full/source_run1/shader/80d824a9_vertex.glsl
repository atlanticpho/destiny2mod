#version 430
uniform vec4 C_cb0[111];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=(C_cb1[0]).yyyy;r0.z=nativeValue0.z;
vec4 nativeValue1=(C_cb1[1]).yyyy;r0.x=nativeValue1.x;
vec4 nativeValue2=(C_cb1[2]).yyyy;r0.y=nativeValue2.y;
vec4 nativeValue3=((v5).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=fma((C_cb1[0]).xyzx,(v5).xxxx,(r1).xyzx);r1.xyz=nativeValue4.xyz;
vec4 nativeValue5=fma((C_cb1[2]).xyzx,(v5).zzzz,(r1).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=(-((r1).xyzx))+((C_cb12[7]).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=inversesqrt((r0).wwww);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=vec4(dot(((r1).xyzx).xyz,((C_cb1[0]).xyzx).xyz));r2.y=nativeValue11.y;
vec4 nativeValue12=vec4(dot(((r1).xyzx).xyz,((C_cb1[1]).xyzx).xyz));r2.z=nativeValue12.z;
vec4 nativeValue13=vec4(dot(((r1).xyzx).xyz,((C_cb1[2]).xyzx).xyz));r2.x=nativeValue13.x;
vec4 nativeValue14=(C_cb1[1]).zzzz;r1.y=nativeValue14.y;
vec4 nativeValue15=(C_cb1[2]).zzzz;r1.z=nativeValue15.z;
vec4 nativeValue16=(C_cb1[0]).zzzz;r1.x=nativeValue16.x;
vec4 nativeValue17=((r2).xyzx)*((r1).xyzx);r3.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((r1).zxyz,(r2).yzxy,-((r3).xyzx));r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue19.w;
vec4 nativeValue20=inversesqrt((r0).wwww);r1.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue21.w;
vec4 nativeValue22=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=mix((r0).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).xyzx)*((r2).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r2).zxyz,(r0).yzxy,-((r1).xyzx));r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=(r2).yyyy;r3.x=nativeValue26.x;
vec4 nativeValue27=(r2).zzzz;r4.x=nativeValue27.x;
vec4 nativeValue28=(r1).xxxx;r3.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue29.w;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[105]).xxxx);r0.w=nativeValue30.w;
vec4 nativeAngle31=(r0).wwww;
vec4 nativeValue31=sin(nativeAngle31);r1.x=nativeValue31.x;
vec4 nativeValue32=cos(nativeAngle31);r6.x=nativeValue32.x;
vec4 nativeValue33=fma((v10).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r6.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r6).yzwy)*((r6).xxxx);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((C_cb0[106]).xyzx).xyz,((C_cb0[106]).xyzx).xyz));r0.w=nativeValue35.w;
vec4 nativeValue36=inversesqrt((r0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)*((C_cb0[106]).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r1).xxxx)*((r7).xyzx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r6).wyzw)*(-((r7).yzxy));r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r6).zwyz,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((r6).yzwy).xyz,(-((r7).xyzx)).xyz));r0.w=nativeValue41.w;
vec4 nativeValue42=-((r0).wwww);r8.w=nativeValue42.w;
vec4 nativeValue43=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r5).yyzx)*((r7).zzxy);r6.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((r7).yyzx,(r5).zzxy,-((r6).yyzw));r6.yzw=nativeValue45.yzw;
vec4 nativeValue46=fma((r6).xxxx,(r5).xyzx,(r6).yzwy);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).xyzx)*((v8).zzzz);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=(r0).zzzz;r3.y=nativeValue49.y;
vec4 nativeValue50=vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz));r8.x=nativeValue50.x;
vec4 nativeValue51=(r0).xxxx;r4.y=nativeValue51.y;
vec4 nativeValue52=(r0).yyyy;r2.y=nativeValue52.y;
vec4 nativeValue53=(r1).yyyy;r4.z=nativeValue53.z;
vec4 nativeValue54=(r1).zzzz;r2.z=nativeValue54.z;
vec4 nativeValue55=vec4(dot(((r5).xyzx).xyz,((r4).xyzx).xyz));r8.y=nativeValue55.y;
vec4 nativeValue56=vec4(dot(((r5).xyzx).xyz,((r2).xyzx).xyz));r8.z=nativeValue56.z;
vec4 nativeValue57=fma((v9).yyyy,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v5).wwww);r0.x=nativeValue57.x;
vec4 nativeValue58=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue58.x;
vec4 nativeAngle59=(r0).xxxx;
vec4 nativeValue59=sin(nativeAngle59);r0.x=nativeValue59.x;
vec4 nativeValue60=cos(nativeAngle59);r1.x=nativeValue60.x;
vec4 nativeValue61=((r8).xyzx)*((r1).xxxx);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue62.w;
vec4 nativeValue63=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=(-((r0).zxzx))*((r8).yzxx);r9.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma(-((r8).zxyz),-((r0).zzxz),(r9).xyzx);r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=-((r9).wwww);r8.w=nativeValue66.w;
vec4 nativeValue67=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r0).zzxz)*((r5).yyzx);r1.yzw=nativeValue68.yzw;
vec4 nativeValue69=fma((r0).zzzx,(r5).zzxy,-((r1).yyzw));r1.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((r1).xxxx,(r5).xxyz,(r1).yyzw);r1.yzw=nativeValue70.yzw;
vec4 nativeValue71=fma((r5).wwww,(r0).xxzz,(r1).yyzw);r1.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r1).yyzw)+((v5).xxyz);r1.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r1).zzzz)*((C_cb1[1]).xyzx);r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb1[0]).xyzx,(r1).yyyy,(r5).xyzx);r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb1[2]).xxyz,(r1).wwww,(r5).xxyz);r1.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r1).yyzw)+((C_cb1[3]).xxyz);r1.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r1).zzzz)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((C_cb12[0]).xyzw,(r1).yyyy,(r5).xyzw);r5.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((C_cb12[2]).xyzw,(r1).wwww,(r5).xyzw);r5.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=(-((r1).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=(r5).wwww;o0.w=nativeValue82.w;
vec4 nativeValue83=((C_cb0[9]).yyyy)*((C_cb0[110]).xxxx);r0.w=nativeValue83.w;
vec4 nativeValue84=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v4).wwww))*0xffffffffu);r1.y=nativeValue84.y;
vec4 nativeValue85=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.w=nativeValue85.w;
vec4 nativeValue86=(r0).wwww;o0.z=nativeValue86.z;
vec4 nativeValue87=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue87.w;
vec4 nativeValue88=fma((v11).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue88.xy;
vec4 nativeValue89=(v12).xyzx;r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue90.w;
vec4 nativeValue91=(-((r7).yyzx))*((v12).zzxy);r1.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((v12).yzxy,-((r7).zxyz),-((r1).yzwy));r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((v12).xyzx).xyz,(-((r7).xyzx)).xyz));r1.y=nativeValue93.y;
vec4 nativeValue94=-((r1).yyyy);r9.w=nativeValue94.w;
vec4 nativeValue95=fma((r6).xxxx,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r7).zzxy)*((r8).yyzx);r1.yzw=nativeValue96.yzw;
vec4 nativeValue97=fma((r7).yyzx,(r8).zzxy,-((r1).yyzw));r1.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((r6).xxxx,(r8).xxyz,(r1).yyzw);r1.yzw=nativeValue98.yzw;
vec4 nativeValue99=fma((r8).wwww,(r7).xxyz,(r1).yyzw);r1.yzw=nativeValue99.yzw;
vec4 nativeValue100=vec4(dot(((r1).yzwy).xyz,((r3).xyzx).xyz));r3.x=nativeValue100.x;
vec4 nativeValue101=vec4(dot(((r1).yzwy).xyz,((r4).xyzx).xyz));r3.y=nativeValue101.y;
vec4 nativeValue102=vec4(dot(((r1).yzwy).xyz,((r2).xyzx).xyz));r3.z=nativeValue102.z;
vec4 nativeValue103=((r1).xxxx)*((r3).xyzx);r2.xyz=nativeValue103.xyz;
vec4 nativeValue104=(-((r0).zxzx))*((r3).yzxx);r4.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma(-((r3).zxyz),-((r0).zzxz),(r4).xyzx);r3.xyz=nativeValue105.xyz;
vec4 nativeValue106=-((r4).wwww);r3.w=nativeValue106.w;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue107.w;
vec4 nativeValue108=((r2).xyzw)+((r3).xyzw);r2.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r0).zzxz)*((r2).yyzx);r1.yzw=nativeValue109.yzw;
vec4 nativeValue110=fma((r0).zzzx,(r2).zzxy,-((r1).yyzw));r1.yzw=nativeValue110.yzw;
vec4 nativeValue111=fma((r1).xxxx,(r2).xyzx,(r1).yzwy);r1.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r2).wwww,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb1[2]).xyzx,(r0).zzzz,(r1).xyzx);o1.xyz=nativeValue115.xyz;
vec4 nativeValue116=(v0).xyzw;o3.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=(v1).xyzw;o4.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=(v2).xyzw;o5.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=(v3).xyzw;o6.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=(v6).xyzw;o8.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=(v7).yzwy;o9.xyz=nativeValue122.xyz;
vec4 nativeValue123=(v8).xxxx;o9.w=nativeValue123.w;
vec4 nativeValue124=(v8).yzwy;o10.xyz=nativeValue124.xyz;
vec4 nativeValue125=(v9).xxxx;o10.w=nativeValue125.w;
vec4 nativeValue126=uintBitsToFloat(uvec4(lessThan((v8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue126.x;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue127.x;
vec4 nativeValue128=mix((r5).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o11.xyzw=nativeValue128.xyzw;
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
out vec4 Native_TEXCOORD10;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v10.xyz=(Attribute_POSITION0).xyz;v11.xy=(Attribute_POSITION1).xy;v12.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyzw=o10.xyzw;gl_Position=vec4(o11.x,-o11.y,2.0*o11.z-o11.w,o11.w);}
