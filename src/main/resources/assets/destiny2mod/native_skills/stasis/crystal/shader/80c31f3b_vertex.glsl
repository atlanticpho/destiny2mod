#version 430
uniform vec4 C_cb0[132];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=sqrt((r0).wwww);r1.x=nativeValue6.x;
vec4 nativeValue7=inversesqrt((r0).wwww);r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=((v2).wwww)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.w=nativeValue9.w;
vec4 nativeValue10=fract((r0).wwww);r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).wwww)*(uintBitsToFloat(uvec4(0x45bb7fffu,0x45bb7fffu,0x45bb7fffu,0x45bb7fffu)));r1.y=nativeValue11.y;
vec4 nativeValue12=(-((r0).wwww))+((C_cb0[117]).xxxx);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue13.w;
vec4 nativeValue14=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r1).xxxx,uintBitsToFloat(uvec4(0x4479ffffu,0x4479ffffu,0x4479ffffu,0x4479ffffu)),-((r1).yyyy));r1.y=nativeValue15.y;
vec4 nativeValue16=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(sourceMin((r1).xxxx,(r1).yyyy));r1.x=nativeValue17.x;
vec4 nativeValue18=((r0).wwww)*((r1).xxxx);r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).wwww)*((C_cb0[15]).zzzz);r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*((C_cb0[131]).xxxx);r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r1.x=nativeValue21.x;
vec4 nativeValue22=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.w=nativeValue22.w;
vec4 nativeValue23=(r0).wwww;o0.z=nativeValue23.z;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue24.w;
vec4 nativeValue25=vec4(dot(((r0).xyzx).xyz,((C_cb1[0]).xyzx).xyz));r1.y=nativeValue25.y;
vec4 nativeValue26=vec4(dot(((r0).xyzx).xyz,((C_cb1[1]).xyzx).xyz));r1.z=nativeValue26.z;
vec4 nativeValue27=vec4(dot(((r0).xyzx).xyz,((C_cb1[2]).xyzx).xyz));r1.x=nativeValue27.x;
vec4 nativeValue28=(C_cb1[1]).zzzz;r0.y=nativeValue28.y;
vec4 nativeValue29=(C_cb1[2]).zzzz;r0.z=nativeValue29.z;
vec4 nativeValue30=(C_cb1[0]).zzzz;r0.x=nativeValue30.x;
vec4 nativeValue31=((r1).xyzx)*((r0).xyzx);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r0).zxyz,(r1).yzxy,-((r2).xyzx));r0.xyz=nativeValue32.xyz;
vec4 nativeValue33=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r1.w=nativeValue33.w;
vec4 nativeValue34=inversesqrt((r1).wwww);r2.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue35.w;
vec4 nativeValue36=((r0).xyzx)*((r2).xxxx);r0.xyz=nativeValue36.xyz;
vec4 nativeValue37=(C_cb1[0]).yyyy;r2.z=nativeValue37.z;
vec4 nativeValue38=(C_cb1[1]).yyyy;r2.x=nativeValue38.x;
vec4 nativeValue39=(C_cb1[2]).yyyy;r2.y=nativeValue39.y;
vec4 nativeValue40=mix((r2).xyzx,(r0).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).xyzx)*((r1).xyzx);r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r1).zxyz,(r0).yzxy,-((r2).xyzx));r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=(r1).yyyy;r3.x=nativeValue43.x;
vec4 nativeValue44=(r1).zzzz;r4.x=nativeValue44.x;
vec4 nativeValue45=(r2).xxxx;r3.z=nativeValue45.z;
vec4 nativeValue46=(r0).zzzz;r3.y=nativeValue46.y;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue47.w;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[126]).xxxx);r0.z=nativeValue48.z;
vec4 nativeAngle49=(r0).zzzz;
vec4 nativeValue49=sin(nativeAngle49);r2.x=nativeValue49.x;
vec4 nativeValue50=cos(nativeAngle49);r6.x=nativeValue50.x;
vec4 nativeValue51=fma((v4).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r6.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r6).yzwy)*((r6).xxxx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((C_cb0[127]).xyzx).xyz,((C_cb0[127]).xyzx).xyz));r0.z=nativeValue53.z;
vec4 nativeValue54=inversesqrt((r0).zzzz);r0.z=nativeValue54.z;
vec4 nativeValue55=((r0).zzzz)*((C_cb0[127]).xyzx);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).xxxx)*((r7).xyzx);r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r6).wyzw)*(-((r7).yzxy));r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r6).zwyz,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((r6).yzwy).xyz,(-((r7).xyzx)).xyz));r0.z=nativeValue59.z;
vec4 nativeValue60=-((r0).zzzz);r8.w=nativeValue60.w;
vec4 nativeValue61=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r5).yyzx)*((r7).zzxy);r6.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((r7).yyzx,(r5).zzxy,-((r6).yyzw));r6.yzw=nativeValue63.yzw;
vec4 nativeValue64=fma((r6).xxxx,(r5).xyzx,(r6).yzwy);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r5).xyzx)*((v2).xyzx);r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz));r8.x=nativeValue68.x;
vec4 nativeValue69=(r0).xxxx;r4.y=nativeValue69.y;
vec4 nativeValue70=(r0).yyyy;r1.y=nativeValue70.y;
vec4 nativeValue71=(r2).yyyy;r4.z=nativeValue71.z;
vec4 nativeValue72=(r2).zzzz;r1.z=nativeValue72.z;
vec4 nativeValue73=vec4(dot(((r5).xyzx).xyz,((r4).xyzx).xyz));r8.y=nativeValue73.y;
vec4 nativeValue74=vec4(dot(((r5).xyzx).xyz,((r1).xyzx).xyz));r8.z=nativeValue74.z;
vec4 nativeValue75=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue75.x;
vec4 nativeAngle76=(r0).xxxx;
vec4 nativeValue76=sin(nativeAngle76);r0.x=nativeValue76.x;
vec4 nativeValue77=cos(nativeAngle76);r2.x=nativeValue77.x;
vec4 nativeValue78=((r8).xyzx)*((r2).xxxx);r5.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue79.xyz;
vec4 nativeValue80=(-((r0).zxzx))*((r8).yzxx);r9.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma(-((r8).zxyz),-((r0).zzxz),(r9).xyzx);r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=-((r9).wwww);r8.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue83.w;
vec4 nativeValue84=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r0).zzxz)*((r5).yyzx);r2.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma((r0).zzzx,(r5).zzxy,-((r2).yyzw));r2.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((r2).xxxx,(r5).xxyz,(r2).yyzw);r2.yzw=nativeValue87.yzw;
vec4 nativeValue88=fma((r5).wwww,(r0).xxzz,(r2).yyzw);r2.yzw=nativeValue88.yzw;
vec4 nativeValue89=((r2).yyzw)+((v1).xxyz);r2.yzw=nativeValue89.yzw;
vec4 nativeValue90=((r2).zzzz)*((C_cb1[1]).xyzx);r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((C_cb1[0]).xyzx,(r2).yyyy,(r5).xyzx);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb1[2]).xxyz,(r2).wwww,(r5).xxyz);r2.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r2).yyzw)+((C_cb1[3]).xxyz);r2.yzw=nativeValue93.yzw;
vec4 nativeValue94=((r2).zzzz)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((C_cb12[0]).xyzw,(r2).yyyy,(r5).xyzw);r5.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((C_cb12[2]).xyzw,(r2).wwww,(r5).xyzw);r5.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=(-((r2).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=(r5).wwww;o0.w=nativeValue99.w;
vec4 nativeValue100=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue100.xy;
vec4 nativeValue101=(v6).xyzx;r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue102.w;
vec4 nativeValue103=(-((r7).yyzx))*((v6).zzxy);r2.yzw=nativeValue103.yzw;
vec4 nativeValue104=fma((v6).yzxy,-((r7).zxyz),-((r2).yzwy));r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((v6).xyzx).xyz,(-((r7).xyzx)).xyz));r1.w=nativeValue105.w;
vec4 nativeValue106=-((r1).wwww);r9.w=nativeValue106.w;
vec4 nativeValue107=fma((r6).xxxx,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=((r7).zzxy)*((r8).yyzx);r2.yzw=nativeValue108.yzw;
vec4 nativeValue109=fma((r7).yyzx,(r8).zzxy,-((r2).yyzw));r2.yzw=nativeValue109.yzw;
vec4 nativeValue110=fma((r6).xxxx,(r8).xxyz,(r2).yyzw);r2.yzw=nativeValue110.yzw;
vec4 nativeValue111=fma((r8).wwww,(r7).xxyz,(r2).yyzw);r2.yzw=nativeValue111.yzw;
vec4 nativeValue112=vec4(dot(((r2).yzwy).xyz,((r3).xyzx).xyz));r3.x=nativeValue112.x;
vec4 nativeValue113=vec4(dot(((r2).yzwy).xyz,((r4).xyzx).xyz));r3.y=nativeValue113.y;
vec4 nativeValue114=vec4(dot(((r2).yzwy).xyz,((r1).xyzx).xyz));r3.z=nativeValue114.z;
vec4 nativeValue115=((r2).xxxx)*((r3).xyzx);r1.xyz=nativeValue115.xyz;
vec4 nativeValue116=(-((r0).zxzx))*((r3).yzxx);r4.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma(-((r3).zxyz),-((r0).zzxz),(r4).xyzx);r3.xyz=nativeValue117.xyz;
vec4 nativeValue118=-((r4).wwww);r3.w=nativeValue118.w;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue119.w;
vec4 nativeValue120=((r1).xyzw)+((r3).xyzw);r1.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r0).zzxz)*((r1).yyzx);r2.yzw=nativeValue121.yzw;
vec4 nativeValue122=fma((r0).zzzx,(r1).zzxy,-((r2).yyzw));r2.yzw=nativeValue122.yzw;
vec4 nativeValue123=fma((r2).xxxx,(r1).xyzx,(r2).yzwy);r1.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r1).wwww,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((C_cb1[2]).xyzx,(r0).zzzz,(r1).xyzx);o1.xyz=nativeValue127.xyz;
vec4 nativeValue128=(v3).xxxx;o1.w=nativeValue128.w;
vec4 nativeValue129=uintBitsToFloat(uvec4(lessThan((v3).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue129.x;
vec4 nativeValue130=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue130.x;
vec4 nativeValue131=mix((r5).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o3.xyzw=nativeValue131.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD3.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;gl_Position=vec4(o3.x,-o3.y,2.0*o3.z-o3.w,o3.w);}
