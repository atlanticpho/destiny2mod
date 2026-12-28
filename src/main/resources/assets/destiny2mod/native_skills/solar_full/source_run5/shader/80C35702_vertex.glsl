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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[13]).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*((C_cb0[118]).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue12.y;
vec4 nativeValue13=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue13.x;
vec4 nativeValue14=(r0).xxxx;o0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue16.w;
vec4 nativeValue17=(C_cb1[0]).yyyy;r2.z=nativeValue17.z;
vec4 nativeValue18=(C_cb1[1]).yyyy;r2.x=nativeValue18.x;
vec4 nativeValue19=(C_cb1[2]).yyyy;r2.y=nativeValue19.y;
vec4 nativeValue20=(C_cb1[1]).zzzz;r3.y=nativeValue20.y;
vec4 nativeValue21=(C_cb1[2]).zzzz;r3.z=nativeValue21.z;
vec4 nativeValue22=(C_cb1[0]).zzzz;r3.x=nativeValue22.x;
vec4 nativeValue23=(C_cb1[2]).xxxx;r4.x=nativeValue23.x;
vec4 nativeValue24=(C_cb1[0]).xxxx;r4.y=nativeValue24.y;
vec4 nativeValue25=(C_cb1[1]).xxxx;r4.z=nativeValue25.z;
vec4 nativeValue26=((r3).xxyz)*((r4).xxyz);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=fma((r3).zzxy,(r4).yyzx,-((r0).yyzw));r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r2.w=nativeValue28.w;
vec4 nativeValue29=inversesqrt((r2).wwww);r3.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r2).wwww))*0xffffffffu);r2.w=nativeValue30.w;
vec4 nativeValue31=((r0).yyzw)*((r3).xxxx);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=mix((r2).xxyz,(r0).yyzw,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).yzwy)*((r4).xyzx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r4).zxyz,(r0).zwyz,-((r2).xyzx));r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=(r2).xxxx;r3.z=nativeValue35.z;
vec4 nativeValue36=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue36.w;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[112]).xxxx);r2.x=nativeValue37.x;
vec4 nativeAngle38=(r2).xxxx;
vec4 nativeValue38=sin(nativeAngle38);r2.x=nativeValue38.x;
vec4 nativeValue39=cos(nativeAngle38);r5.x=nativeValue39.x;
vec4 nativeValue40=fma((v3).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r5.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r5).yzwy)*((r5).xxxx);r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=vec4(dot(((C_cb0[113]).xyzx).xyz,((C_cb0[113]).xyzx).xyz));r2.w=nativeValue42.w;
vec4 nativeValue43=inversesqrt((r2).wwww);r2.w=nativeValue43.w;
vec4 nativeValue44=((r2).wwww)*((C_cb0[113]).xyzx);r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r2).xxxx)*((r6).xyzx);r6.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r5).wyzw)*(-((r6).yzxy));r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r5).zwyz,-((r6).zxyz),-((r7).xyzx));r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r5).yzwy).xyz,(-((r6).xyzx)).xyz));r2.x=nativeValue48.x;
vec4 nativeValue49=-((r2).xxxx);r7.w=nativeValue49.w;
vec4 nativeValue50=((r4).xyzw)+((r7).xyzw);r4.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r4).yyzx)*((r6).zzxy);r5.yzw=nativeValue51.yzw;
vec4 nativeValue52=fma((r6).yyzx,(r4).zzxy,-((r5).yyzw));r5.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((r5).xxxx,(r4).xyzx,(r5).yzwy);r4.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r4).xyzx)*((C_cb0[15]).xxxx);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=(r0).wwww;r3.y=nativeValue56.y;
vec4 nativeValue57=(C_cb1[0]).xxxx;r3.x=nativeValue57.x;
vec4 nativeValue58=vec4(dot(((r4).xyzx).xyz,((r3).xyzx).xyz));r7.x=nativeValue58.x;
vec4 nativeValue59=(r0).yyyy;r8.y=nativeValue59.y;
vec4 nativeValue60=(r2).yyyy;r8.z=nativeValue60.z;
vec4 nativeValue61=(r2).zzzz;r0.w=nativeValue61.w;
vec4 nativeValue62=(C_cb1[1]).xxxx;r8.x=nativeValue62.x;
vec4 nativeValue63=vec4(dot(((r4).xyzx).xyz,((r8).xyzx).xyz));r7.y=nativeValue63.y;
vec4 nativeValue64=(C_cb1[2]).xxxx;r0.y=nativeValue64.y;
vec4 nativeValue65=vec4(dot(((r4).xyzx).xyz,((r0).yzwy).xyz));r7.z=nativeValue65.z;
vec4 nativeValue66=fma((C_cb0[15]).yyyy,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v1).wwww);r2.x=nativeValue66.x;
vec4 nativeValue67=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue67.x;
vec4 nativeAngle68=(r2).xxxx;
vec4 nativeValue68=sin(nativeAngle68);r2.x=nativeValue68.x;
vec4 nativeValue69=cos(nativeAngle68);r4.x=nativeValue69.x;
vec4 nativeValue70=((r7).xyzx)*((r4).xxxx);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=(-((r2).zxzx))*((r7).yzxx);r9.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma(-((r7).zxyz),-((r2).zzxz),(r9).xyzx);r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=-((r9).wwww);r7.w=nativeValue74.w;
vec4 nativeValue75=((r1).xyzw)+((r7).xyzw);r1.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r1).yyzx)*((r2).zzxz);r4.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r2).zzzx,(r1).zzxy,-((r4).yyzw));r4.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r4).xxxx,(r1).xyzx,(r4).yzwy);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r1).wwww,(r2).xzzx,(r1).xyzx);r1.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r1).xyzx)+((v1).xyzx);r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r1).yyyy)*((C_cb1[1]).xxyz);r4.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((C_cb1[0]).xyxz,(r1).xxxx,(r4).yzyw);r1.xyw=nativeValue82.xyw;
vec4 nativeValue83=fma((C_cb1[2]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r1).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((C_cb12[0]).xyzw,(r1).xxxx,(r7).xyzw);r7.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((C_cb12[2]).xyzw,(r1).zzzz,(r7).xyzw);r7.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r7).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=(r1).wwww;o0.w=nativeValue90.w;
vec4 nativeValue91=fma((v4).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue91.xy;
vec4 nativeValue92=(v5).xyzx;r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue93.w;
vec4 nativeValue94=(-((r6).yyzx))*((v5).zzxy);r4.yzw=nativeValue94.yzw;
vec4 nativeValue95=fma((v5).yzxy,-((r6).zxyz),-((r4).yzwy));r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((v5).xyzx).xyz,(-((r6).xyzx)).xyz));r2.w=nativeValue96.w;
vec4 nativeValue97=-((r2).wwww);r9.w=nativeValue97.w;
vec4 nativeValue98=fma((r5).xxxx,(r7).xyzw,(r9).xyzw);r7.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r6).zzxy)*((r7).yyzx);r4.yzw=nativeValue99.yzw;
vec4 nativeValue100=fma((r6).yyzx,(r7).zzxy,-((r4).yyzw));r4.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r5).xxxx,(r7).xxyz,(r4).yyzw);r4.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r7).wwww,(r6).xxyz,(r4).yyzw);r4.yzw=nativeValue102.yzw;
vec4 nativeValue103=vec4(dot(((r4).yzwy).xyz,((r3).xyzx).xyz));r3.x=nativeValue103.x;
vec4 nativeValue104=vec4(dot(((r4).yzwy).xyz,((r8).xyzx).xyz));r3.y=nativeValue104.y;
vec4 nativeValue105=vec4(dot(((r4).yzwy).xyz,((r0).yzwy).xyz));r3.z=nativeValue105.z;
vec4 nativeValue106=((r3).xyzx)*((r4).xxxx);r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=(-((r2).zxzx))*((r3).yzxx);r6.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=fma(-((r3).zxyz),-((r2).zzxz),(r6).xyzx);r3.xyz=nativeValue108.xyz;
vec4 nativeValue109=-((r6).wwww);r3.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue110.w;
vec4 nativeValue111=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r2).zzxz)*((r3).yyzx);r0.yzw=nativeValue112.yzw;
vec4 nativeValue113=fma((r2).zzzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue113.yzw;
vec4 nativeValue114=fma((r4).xxxx,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue114.yzw;
vec4 nativeValue115=fma((r3).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue118.xyz;
vec4 nativeValue119=(v2).yzyy;o3.xy=nativeValue119.xy;
vec4 nativeValue120=uintBitsToFloat(uvec4(lessThan((v2).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue120.y;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue121.x;
vec4 nativeValue122=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue122.xyzw;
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
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyz=(Attribute_POSITION0).xyz;v4.xy=(Attribute_POSITION1).xy;v5.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xy=o3.xy;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
