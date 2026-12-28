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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(C_cb1[1]).zzzz;r0.z=nativeValue0.z;
vec4 nativeValue1=(C_cb1[2]).zzzz;r0.x=nativeValue1.x;
vec4 nativeValue2=(C_cb1[0]).zzzz;r0.y=nativeValue2.y;
vec4 nativeValue3=vec4(dot(((v0).xyzx).xyz,((v0).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v0).xyzx);r1.xyz=nativeValue5.xyz;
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
vec4 nativeValue19=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[106]).xxxx);r0.w=nativeValue19.w;
vec4 nativeAngle20=(r0).wwww;
vec4 nativeValue20=sin(nativeAngle20);r4.x=nativeValue20.x;
vec4 nativeValue21=cos(nativeAngle20);r5.x=nativeValue21.x;
vec4 nativeValue22=fma((v4).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r4.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r4).yzwy)*((r5).xxxx);r3.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((C_cb0[107]).xyzx).xyz,((C_cb0[107]).xyzx).xyz));r0.w=nativeValue24.w;
vec4 nativeValue25=inversesqrt((r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)*((C_cb0[107]).xxyz);r5.yzw=nativeValue26.yzw;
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
vec4 nativeValue37=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3fe00000u,0x3fe00000u,0x3fe00000u,0x00000000u)),uintBitsToFloat(uvec4(0x40200000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r3).xyzx)*((v2).xyzx);r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r0).xyzx)*((r3).yyyy);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r3).xxxx,(r1).xyxz,(r4).xyxz);r3.xyw=nativeValue40.xyw;
vec4 nativeValue41=fma((r3).zzzz,(r2).xyzx,(r3).xywx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue42.w;
vec4 nativeAngle43=(r0).wwww;
vec4 nativeValue43=sin(nativeAngle43);r4.x=nativeValue43.x;
vec4 nativeValue44=cos(nativeAngle43);r6.x=nativeValue44.x;
vec4 nativeValue45=((r3).xyzx)*((r6).xxxx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue46.w;
vec4 nativeValue47=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r3).yzxx)*(-((r4).zxzx));r8.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma(-((r3).zxyz),-((r4).zzxz),(r8).xyzx);r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=-((r8).wwww);r3.w=nativeValue50.w;
vec4 nativeValue51=((r7).xyzw)+((r3).xyzw);r3.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r3).yyzx)*((r4).zzxz);r6.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((r4).zzzx,(r3).zzxy,-((r6).yyzw));r6.yzw=nativeValue53.yzw;
vec4 nativeValue54=fma((r6).xxxx,(r3).xyzx,(r6).yzwy);r3.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r3).wwww,(r4).xzzx,(r3).xyzx);r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r3).xyzx)+((v1).xyzx);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r3).yyyy)*((C_cb1[1]).xxyz);r6.yzw=nativeValue57.yzw;
vec4 nativeValue58=fma((C_cb1[0]).xyxz,(r3).xxxx,(r6).yzyw);r3.xyw=nativeValue58.xyw;
vec4 nativeValue59=fma((C_cb1[2]).xyzx,(r3).zzzz,(r3).xywx);r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r3).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((C_cb12[0]).xyzw,(r3).xxxx,(r7).xyzw);r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((C_cb12[2]).xyzw,(r3).zzzz,(r7).xyzw);r7.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(-((r3).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r7).xyzw)+((C_cb12[3]).xyzw);r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(r3).wwww;o0.w=nativeValue66.w;
vec4 nativeValue67=((C_cb0[13]).xxxx)*((C_cb0[111]).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r1.w=nativeValue68.w;
vec4 nativeValue69=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.w=nativeValue69.w;
vec4 nativeValue70=(r0).wwww;o0.z=nativeValue70.z;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue71.w;
vec4 nativeValue72=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue72.xy;
vec4 nativeValue73=(v6).xyzx;r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue74.w;
vec4 nativeValue75=(-((r5).zzwy))*((v6).zzxy);r6.yzw=nativeValue75.yzw;
vec4 nativeValue76=fma((v6).yzxy,-((r5).wyzw),-((r6).yzwy));r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((v6).xyzx).xyz,(-((r5).yzwy)).xyz));r1.w=nativeValue77.w;
vec4 nativeValue78=-((r1).wwww);r8.w=nativeValue78.w;
vec4 nativeValue79=fma((r5).xxxx,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r5).wwyz)*((r7).yyzx);r6.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((r5).zzwy,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((r5).xxxx,(r7).xxyz,(r6).yyzw);r6.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r7).wwww,(r5).yzwy,(r6).yzwy);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r0).xyzx)*((r5).yyyy);r0.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r5).xxxx,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r5).zzzz,(r2).xyzx,(r0).xyzx);r0.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r0).xyzx)*((r6).xxxx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=(-((r4).zxzx))*((r0).yzxx);r2.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma(-((r0).zxyz),-((r4).zzxz),(r2).xyzx);r5.xyz=nativeValue89.xyz;
vec4 nativeValue90=-((r2).wwww);r5.w=nativeValue90.w;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue91.w;
vec4 nativeValue92=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r1).yzxy)*((r4).zxzz);r0.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r4).zzxz,(r1).zxyz,-((r0).xyzx));r0.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r6).xxxx,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r1).wwww,(r4).xyzx,(r0).xyzx);r0.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((C_cb1[2]).xyzx,(r0).zzzz,(r1).xyzx);o1.xyz=nativeValue99.xyz;
vec4 nativeValue100=(v3).xyxz;o3.xyw=nativeValue100.xyw;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.z=nativeValue101.z;
vec4 nativeValue102=uintBitsToFloat(uvec4(lessThan((v3).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue102.x;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue103.x;
vec4 nativeValue104=mix((r3).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue104.xyzw;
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
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
