#version 430
uniform vec4 C_cb0[110];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=(C_cb1[0]).yyyy;r1.z=nativeValue1.z;
vec4 nativeValue2=(C_cb1[1]).yyyy;r1.x=nativeValue2.x;
vec4 nativeValue3=(C_cb1[2]).yyyy;r1.y=nativeValue3.y;
vec4 nativeValue4=(C_cb1[1]).zzzz;r2.y=nativeValue4.y;
vec4 nativeValue5=(C_cb1[2]).zzzz;r2.z=nativeValue5.z;
vec4 nativeValue6=(C_cb1[0]).zzzz;r2.x=nativeValue6.x;
vec4 nativeValue7=vec4(dot((uintBitsToFloat(uvec4(0x3e48d2abu,0x3f7b0756u,0x00000000u,0x00000000u))).xy,((C_cb1[0]).xyxx).xy));r3.y=nativeValue7.y;
vec4 nativeValue8=vec4(dot((uintBitsToFloat(uvec4(0x3e48d2abu,0x3f7b0756u,0x00000000u,0x00000000u))).xy,((C_cb1[1]).xyxx).xy));r3.z=nativeValue8.z;
vec4 nativeValue9=vec4(dot((uintBitsToFloat(uvec4(0x3e48d2abu,0x3f7b0756u,0x00000000u,0x00000000u))).xy,((C_cb1[2]).xyxx).xy));r3.x=nativeValue9.x;
vec4 nativeValue10=((r2).xyzx)*((r3).xyzx);r4.xyz=nativeValue10.xyz;
vec4 nativeValue11=fma((r2).zxyz,(r3).yzxy,-((r4).xyzx));r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r1.w=nativeValue12.w;
vec4 nativeValue13=inversesqrt((r1).wwww);r2.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue14.w;
vec4 nativeValue15=((r2).wwww)*((r4).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=mix((r1).xyzx,(r4).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r3).xyzx)*((r4).xyzx);r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((r3).zxyz,(r4).yzxy,-((r5).xyzx));r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=(r3).yyyy;r6.x=nativeValue19.x;
vec4 nativeValue20=(r3).zzzz;r7.x=nativeValue20.x;
vec4 nativeValue21=(r5).xxxx;r6.z=nativeValue21.z;
vec4 nativeValue22=fma((v3).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r8).xyzx)*((C_cb0[18]).xxxx);r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=(r4).zzzz;r6.y=nativeValue24.y;
vec4 nativeValue25=vec4(dot(((r8).xyzx).xyz,((r6).xyzx).xyz));r6.x=nativeValue25.x;
vec4 nativeValue26=(r4).xxxx;r7.y=nativeValue26.y;
vec4 nativeValue27=(r4).yyyy;r3.y=nativeValue27.y;
vec4 nativeValue28=(r5).yyyy;r7.z=nativeValue28.z;
vec4 nativeValue29=(r5).zzzz;r3.z=nativeValue29.z;
vec4 nativeValue30=vec4(dot(((r8).xyzx).xyz,((r3).xyzx).xyz));r6.z=nativeValue30.z;
vec4 nativeValue31=vec4(dot(((r8).xyzx).xyz,((r7).xyzx).xyz));r6.y=nativeValue31.y;
vec4 nativeValue32=fma((C_cb0[18]).zzzz,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v1).wwww);r1.w=nativeValue32.w;
vec4 nativeValue33=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue33.w;
vec4 nativeAngle34=(r1).wwww;
vec4 nativeValue34=sin(nativeAngle34);r3.x=nativeValue34.x;
vec4 nativeValue35=cos(nativeAngle34);r4.x=nativeValue35.x;
vec4 nativeValue36=((r6).xyzx)*((r4).xxxx);r0.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue37.xyz;
vec4 nativeValue38=(-((r3).zxzx))*((r6).yzxx);r5.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=fma(-((r6).zxyz),-((r3).zzxz),(r5).xyzx);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=-((r5).wwww);r6.w=nativeValue40.w;
vec4 nativeValue41=((r0).xyzw)+((r6).xyzw);r0.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r0).yyzx)*((r3).zzxz);r4.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r3).zzzx,(r0).zzxy,-((r4).yyzw));r4.yzw=nativeValue43.yzw;
vec4 nativeValue44=fma((r4).xxxx,(r0).xyzx,(r4).yzwy);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r0).wwww,(r3).xzzx,(r0).xyzx);r0.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r0).xyzx)+((v1).xyzx);r0.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).yyyy)*((C_cb1[1]).xxyz);r4.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((C_cb1[0]).xyxz,(r0).xxxx,(r4).yzyw);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r0).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((C_cb12[0]).xyzw,(r0).xxxx,(r5).xyzw);r5.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((C_cb12[2]).xyzw,(r0).zzzz,(r5).xyzw);r5.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r5).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=(r0).wwww;o0.w=nativeValue56.w;
vec4 nativeValue57=((C_cb0[16]).xxxx)*((C_cb0[109]).xxxx);r1.w=nativeValue57.w;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r2.w=nativeValue58.w;
vec4 nativeValue59=mix((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r1.w=nativeValue59.w;
vec4 nativeValue60=(r1).wwww;o0.z=nativeValue60.z;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.w=nativeValue61.w;
vec4 nativeValue62=fma((v4).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue62.xy;
vec4 nativeValue63=vec4(dot((uintBitsToFloat(uvec4(0x3e48d2abu,0x3f7b0756u,0x00000000u,0x00000000u))).xy,((C_cb1[0]).xyxx).xy));r5.y=nativeValue63.y;
vec4 nativeValue64=vec4(dot((uintBitsToFloat(uvec4(0x3e48d2abu,0x3f7b0756u,0x00000000u,0x00000000u))).xy,((C_cb1[1]).xyxx).xy));r5.z=nativeValue64.z;
vec4 nativeValue65=vec4(dot((uintBitsToFloat(uvec4(0x3e48d2abu,0x3f7b0756u,0x00000000u,0x00000000u))).xy,((C_cb1[2]).xyxx).xy));r5.x=nativeValue65.x;
vec4 nativeValue66=((r2).xxyz)*((r5).xxyz);r4.yzw=nativeValue66.yzw;
vec4 nativeValue67=fma((r2).zxyz,(r5).yzxy,-((r4).yzwy));r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r2.w=nativeValue68.w;
vec4 nativeValue69=inversesqrt((r2).wwww);r3.w=nativeValue69.w;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r2).wwww))*0xffffffffu);r2.w=nativeValue70.w;
vec4 nativeValue71=((r2).xyzx)*((r3).wwww);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=mix((r1).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r1.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r1).xyzx)*((r5).xyzx);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r5).zxyz,(r1).yzxy,-((r2).xyzx));r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=(r5).yyyy;r6.x=nativeValue75.x;
vec4 nativeValue76=(r5).zzzz;r7.x=nativeValue76.x;
vec4 nativeValue77=(r2).xxxx;r6.z=nativeValue77.z;
vec4 nativeValue78=(r1).zzzz;r6.y=nativeValue78.y;
vec4 nativeValue79=vec4(dot(((v5).xyzx).xyz,((r6).xyzx).xyz));r6.x=nativeValue79.x;
vec4 nativeValue80=(r1).xxxx;r7.y=nativeValue80.y;
vec4 nativeValue81=(r1).yyyy;r5.y=nativeValue81.y;
vec4 nativeValue82=(r2).yyyy;r7.z=nativeValue82.z;
vec4 nativeValue83=(r2).zzzz;r5.z=nativeValue83.z;
vec4 nativeValue84=vec4(dot(((v5).xyzx).xyz,((r5).xyzx).xyz));r6.z=nativeValue84.z;
vec4 nativeValue85=vec4(dot(((v5).xyzx).xyz,((r7).xyzx).xyz));r6.y=nativeValue85.y;
vec4 nativeValue86=((r4).xxxx)*((r6).xyzx);r2.xyz=nativeValue86.xyz;
vec4 nativeValue87=(-((r3).zxzx))*((r6).yzxx);r5.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma(-((r6).zxyz),-((r3).zzxz),(r5).xyzx);r6.xyz=nativeValue88.xyz;
vec4 nativeValue89=-((r5).wwww);r6.w=nativeValue89.w;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue90.w;
vec4 nativeValue91=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r2).yzxy)*((r3).zxzz);r1.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r3).zzxz,(r2).zxyz,-((r1).xyzx));r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r4).xxxx,(r2).xyzx,(r1).xyzx);r1.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r2).wwww,(r3).xyzx,(r1).xyzx);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r1).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb1[0]).xyzx,(r1).xxxx,(r2).xyzx);r2.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((C_cb1[2]).xyzx,(r1).zzzz,(r2).xyzx);o1.xyz=nativeValue98.xyz;
vec4 nativeValue99=(v2).yyyy;o1.w=nativeValue99.w;
vec4 nativeValue100=uintBitsToFloat(uvec4(lessThan((v2).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue100.x;
vec4 nativeValue101=uintBitsToFloat((floatBitsToUint((r1).xxxx))|(floatBitsToUint((r1).wwww)));r1.x=nativeValue101.x;
vec4 nativeValue102=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o3.xyzw=nativeValue102.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyz=(Attribute_POSITION0).xyz;v4.xy=(Attribute_POSITION1).xy;v5.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD3.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;gl_Position=vec4(o3.x,-o3.y,2.0*o3.z-o3.w,o3.w);}
