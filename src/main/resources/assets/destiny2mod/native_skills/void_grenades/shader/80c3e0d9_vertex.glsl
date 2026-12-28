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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((C_cb0[9]).yyyy)*((C_cb0[118]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r0.y=nativeValue1.y;
vec4 nativeValue2=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue2.x;
vec4 nativeValue3=(r0).xxxx;o0.z=nativeValue3.z;
vec4 nativeValue4=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue5.w;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue6.w;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue7.w;
vec4 nativeValue8=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue8.w;
vec4 nativeValue9=((v7).xxxx)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r0.y=nativeValue9.y;
vec4 nativeAngle10=(r0).yyyy;
vec4 nativeValue10=sin(nativeAngle10);r5.x=nativeValue10.x;
vec4 nativeValue11=cos(nativeAngle10);r6.x=nativeValue11.x;
vec4 nativeValue12=fma((v9).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=((r0).yzwy)*((r6).xxxx);r4.xyz=nativeValue13.xyz;
vec4 nativeValue14=vec4(dot(((C_cb0[105]).xyzx).xyz,((C_cb0[105]).xyzx).xyz));r5.y=nativeValue14.y;
vec4 nativeValue15=inversesqrt((r5).yyyy);r5.y=nativeValue15.y;
vec4 nativeValue16=((r5).yyyy)*((C_cb0[105]).xxyz);r5.yzw=nativeValue16.yzw;
vec4 nativeValue17=((r5).yzwy)*((r5).xxxx);r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r0).wwyz)*(-((r5).yyzx));r6.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((r0).zwyz,-((r5).zxyz),-((r6).yzwy));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=vec4(dot(((r0).yzwy).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue20.y;
vec4 nativeValue21=-((r0).yyyy);r7.w=nativeValue21.w;
vec4 nativeValue22=((r4).xyzw)+((r7).xyzw);r4.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=((r4).yyzx)*((r5).zzxy);r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=fma((r5).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=fma((r6).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=fma((r4).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[102]).xxxx);r4.x=nativeValue27.x;
vec4 nativeAngle28=(r4).xxxx;
vec4 nativeValue28=sin(nativeAngle28);r4.x=nativeValue28.x;
vec4 nativeValue29=cos(nativeAngle28);r7.x=nativeValue29.x;
vec4 nativeValue30=((r0).yzwy)*((r7).xxxx);r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((C_cb0[103]).xyzx).xyz,((C_cb0[103]).xyzx).xyz));r4.y=nativeValue31.y;
vec4 nativeValue32=inversesqrt((r4).yyyy);r4.y=nativeValue32.y;
vec4 nativeValue33=((r4).yyyy)*((C_cb0[103]).xxyz);r4.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r4).yzwy)*((r4).xxxx);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r0).wwyz)*(-((r4).yyzx));r6.yzw=nativeValue35.yzw;
vec4 nativeValue36=fma((r0).zwyz,-((r4).zxyz),-((r6).yzwy));r8.xyz=nativeValue36.xyz;
vec4 nativeValue37=vec4(dot(((r0).yzwy).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue37.y;
vec4 nativeValue38=-((r0).yyyy);r8.w=nativeValue38.w;
vec4 nativeValue39=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r3).yyzx)*((r4).zzxy);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((r4).yyzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((r7).xxxx,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r3).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((v6).wwww)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r3.x=nativeValue44.x;
vec4 nativeAngle45=(r3).xxxx;
vec4 nativeValue45=sin(nativeAngle45);r3.x=nativeValue45.x;
vec4 nativeValue46=cos(nativeAngle45);r8.x=nativeValue46.x;
vec4 nativeValue47=((r0).yzwy)*((r8).xxxx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((C_cb0[101]).xyzx).xyz,((C_cb0[101]).xyzx).xyz));r3.y=nativeValue48.y;
vec4 nativeValue49=inversesqrt((r3).yyyy);r3.y=nativeValue49.y;
vec4 nativeValue50=((r3).yyyy)*((C_cb0[101]).xxyz);r3.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r3).yzwy)*((r3).xxxx);r3.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r0).wwyz)*(-((r3).yyzx));r6.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((r0).zwyz,-((r3).zxyz),-((r6).yzwy));r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r0).yzwy).xyz,(-((r3).xyzx)).xyz));r0.y=nativeValue54.y;
vec4 nativeValue55=-((r0).yyyy);r9.w=nativeValue55.w;
vec4 nativeValue56=((r2).xyzw)+((r9).xyzw);r2.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r2).yyzx)*((r3).zzxy);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=fma((r3).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((r8).xxxx,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r2).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r0).yyzw,(v7).zzzz,(v4).xxyz);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f8ccccdu,0x3ecccccdu)));r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((v8).xxxx,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v3).wwww);r2.x=nativeValue63.x;
vec4 nativeValue64=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue64.x;
vec4 nativeAngle65=(r2).xxxx;
vec4 nativeValue65=sin(nativeAngle65);r2.x=nativeValue65.x;
vec4 nativeValue66=cos(nativeAngle65);r9.x=nativeValue66.x;
vec4 nativeValue67=((r0).yzwy)*((r9).xxxx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r0).zwyy)*(-((r2).zxzx));r10.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma(-((r0).wyzw),-((r2).zzxz),(r10).xyzx);r11.xyz=nativeValue70.xyz;
vec4 nativeValue71=-((r10).wwww);r11.w=nativeValue71.w;
vec4 nativeValue72=((r1).xyzw)+((r11).xyzw);r1.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r1).yyzx)*((r2).zzxz);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=fma((r2).zzzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=fma((r9).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=fma((r1).wwww,(r2).xxzz,(r0).yyzw);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r0).yyzw)+((v3).xxyz);r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb1[2]).xxyz,(r0).wwww,(r1).xxyz);r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r0).zzzz)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=fma((C_cb12[0]).xyzw,(r0).yyyy,(r1).xyzw);r1.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=fma((C_cb12[2]).xyzw,(r0).wwww,(r1).xyzw);r1.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r1).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=(r1).wwww;o0.w=nativeValue87.w;
vec4 nativeValue88=fma((v10).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue88.xy;
vec4 nativeValue89=(v11).xyzx;r10.xyz=nativeValue89.xyz;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue90.w;
vec4 nativeValue91=(-((r5).yyzx))*((v11).zzxy);r0.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((v11).yzxy,-((r5).zxyz),-((r0).yzwy));r11.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((v11).xyzx).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue93.y;
vec4 nativeValue94=-((r0).yyyy);r11.w=nativeValue94.w;
vec4 nativeValue95=fma((r6).xxxx,(r10).xyzw,(r11).xyzw);r10.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r5).zzxy)*((r10).yyzx);r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=fma((r5).yyzx,(r10).zzxy,-((r0).yyzw));r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((r6).xxxx,(r10).xxyz,(r0).yyzw);r0.yzw=nativeValue98.yzw;
vec4 nativeValue99=fma((r10).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=((r0).yzwy)*((r7).xxxx);r5.xyz=nativeValue100.xyz;
vec4 nativeValue101=(-((r4).yzxy))*((r0).wyzw);r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r0).zwyz,-((r4).zxyz),-((r6).xyzx));r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((r0).yzwy).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue103.y;
vec4 nativeValue104=-((r0).yyyy);r6.w=nativeValue104.w;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue105.w;
vec4 nativeValue106=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r4).zzxy)*((r5).yyzx);r0.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r4).yyzx,(r5).zzxy,-((r0).yyzw));r0.yzw=nativeValue108.yzw;
vec4 nativeValue109=fma((r7).xxxx,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue109.yzw;
vec4 nativeValue110=fma((r5).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue110.yzw;
vec4 nativeValue111=((r0).yzwy)*((r8).xxxx);r4.xyz=nativeValue111.xyz;
vec4 nativeValue112=(-((r3).yzxy))*((r0).wyzw);r5.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r0).zwyz,-((r3).zxyz),-((r5).xyzx));r5.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot(((r0).yzwy).xyz,(-((r3).xyzx)).xyz));r0.y=nativeValue114.y;
vec4 nativeValue115=-((r0).yyyy);r5.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue116.w;
vec4 nativeValue117=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r3).zzxy)*((r4).yyzx);r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=fma((r3).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=fma((r8).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue120.yzw;
vec4 nativeValue121=fma((r4).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue121.yzw;
vec4 nativeValue122=((r0).yzwy)*((r9).xxxx);r3.xyz=nativeValue122.xyz;
vec4 nativeValue123=(-((r2).zxzx))*((r0).zwyy);r4.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=fma(-((r0).wyzw),-((r2).zzxz),(r4).xyzx);r5.xyz=nativeValue124.xyz;
vec4 nativeValue125=-((r4).wwww);r5.w=nativeValue125.w;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue126.w;
vec4 nativeValue127=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=((r2).zzxz)*((r3).yyzx);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=fma((r2).zzzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=fma((r9).xxxx,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma((r3).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue131.yzw;
vec4 nativeValue132=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue134.xyz;
vec4 nativeValue135=(v0).xyzw;o3.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=(v1).xyzw;o4.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=(v5).xyzw;o5.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=(v6).xyzw;o6.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=(v7).xyzw;o7.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=uintBitsToFloat(uvec4(lessThan((v7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue140.y;
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue141.x;
vec4 nativeValue142=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o8.xyzw=nativeValue142.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyz=(Attribute_POSITION0).xyz;v10.xy=(Attribute_POSITION1).xy;v11.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0,o1,o2,o3,o4,o5,o6,o7,o8);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;gl_Position=vec4(o8.x,-o8.y,2.0*o8.z-o8.w,o8.w);}
