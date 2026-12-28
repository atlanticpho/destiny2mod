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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=(C_cb1[0]).yyyy;r1.z=nativeValue1.z;
vec4 nativeValue2=(C_cb1[1]).yyyy;r1.x=nativeValue2.x;
vec4 nativeValue3=(C_cb1[2]).yyyy;r1.y=nativeValue3.y;
vec4 nativeValue4=(C_cb1[1]).zzzz;r2.y=nativeValue4.y;
vec4 nativeValue5=(C_cb1[2]).zzzz;r2.z=nativeValue5.z;
vec4 nativeValue6=(C_cb1[0]).zzzz;r2.x=nativeValue6.x;
vec4 nativeValue7=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[0]).xyzx).xyz));r3.y=nativeValue7.y;
vec4 nativeValue8=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[1]).xyzx).xyz));r3.z=nativeValue8.z;
vec4 nativeValue9=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[2]).xyzx).xyz));r3.x=nativeValue9.x;
vec4 nativeValue10=((r2).xyzx)*((r3).xyzx);r4.xyz=nativeValue10.xyz;
vec4 nativeValue11=fma((r2).zxyz,(r3).yzxy,-((r4).xyzx));r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r1.w=nativeValue12.w;
vec4 nativeValue13=inversesqrt((r1).wwww);r2.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue14.w;
vec4 nativeValue15=((r2).wwww)*((r2).xyzx);r2.xyz=nativeValue15.xyz;
vec4 nativeValue16=mix((r1).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r1).xyzx)*((r3).xyzx);r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((r3).zxyz,(r1).yzxy,-((r2).xyzx));r2.xyz=nativeValue18.xyz;
vec4 nativeValue19=(r3).yyyy;r4.x=nativeValue19.x;
vec4 nativeValue20=(r3).zzzz;r5.x=nativeValue20.x;
vec4 nativeValue21=(r2).xxxx;r4.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue22.w;
vec4 nativeValue23=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[117]).xxxx);r1.w=nativeValue23.w;
vec4 nativeAngle24=(r1).wwww;
vec4 nativeValue24=sin(nativeAngle24);r2.x=nativeValue24.x;
vec4 nativeValue25=cos(nativeAngle24);r7.x=nativeValue25.x;
vec4 nativeValue26=fma((v4).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r7.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r7).yzwy)*((r7).xxxx);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=vec4(dot(((C_cb0[118]).xyzx).xyz,((C_cb0[118]).xyzx).xyz));r1.w=nativeValue28.w;
vec4 nativeValue29=inversesqrt((r1).wwww);r1.w=nativeValue29.w;
vec4 nativeValue30=((r1).wwww)*((C_cb0[118]).xyzx);r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r2).xxxx)*((r8).xyzx);r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r7).wyzw)*(-((r8).yzxy));r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r7).zwyz,-((r8).zxyz),-((r9).xyzx));r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=vec4(dot(((r7).yzwy).xyz,(-((r8).xyzx)).xyz));r1.w=nativeValue34.w;
vec4 nativeValue35=-((r1).wwww);r9.w=nativeValue35.w;
vec4 nativeValue36=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r6).yyzx)*((r8).zzxy);r7.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((r8).yyzx,(r6).zzxy,-((r7).yyzw));r7.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r7).xxxx,(r6).xyzx,(r7).yzwy);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r6).xyzx)*((v2).xyzx);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f99999au,0x3f99999au,0x3f99999au,0x00000000u)));r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=(r1).zzzz;r4.y=nativeValue43.y;
vec4 nativeValue44=vec4(dot(((r6).xyzx).xyz,((r4).xyzx).xyz));r9.x=nativeValue44.x;
vec4 nativeValue45=(r1).xxxx;r5.y=nativeValue45.y;
vec4 nativeValue46=(r1).yyyy;r3.y=nativeValue46.y;
vec4 nativeValue47=(r2).yyyy;r5.z=nativeValue47.z;
vec4 nativeValue48=(r2).zzzz;r3.z=nativeValue48.z;
vec4 nativeValue49=vec4(dot(((r6).xyzx).xyz,((r5).xyzx).xyz));r9.y=nativeValue49.y;
vec4 nativeValue50=vec4(dot(((r6).xyzx).xyz,((r3).xyzx).xyz));r9.z=nativeValue50.z;
vec4 nativeValue51=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue51.x;
vec4 nativeAngle52=(r1).xxxx;
vec4 nativeValue52=sin(nativeAngle52);r1.x=nativeValue52.x;
vec4 nativeValue53=cos(nativeAngle52);r2.x=nativeValue53.x;
vec4 nativeValue54=((r9).xyzx)*((r2).xxxx);r0.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=(-((r1).zxzx))*((r9).yzxx);r6.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma(-((r9).zxyz),-((r1).zzxz),(r6).xyzx);r9.xyz=nativeValue57.xyz;
vec4 nativeValue58=-((r6).wwww);r9.w=nativeValue58.w;
vec4 nativeValue59=((r0).xyzw)+((r9).xyzw);r0.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r0).yyzx)*((r1).zzxz);r2.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r1).zzzx,(r0).zzxy,-((r2).yyzw));r2.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma((r2).xxxx,(r0).xyzx,(r2).yzwy);r0.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r0).wwww,(r1).xzzx,(r0).xyzx);r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).xyzx)+((v1).xyzx);r0.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r0).yyyy)*((C_cb1[1]).xxyz);r2.yzw=nativeValue65.yzw;
vec4 nativeValue66=fma((C_cb1[0]).xyxz,(r0).xxxx,(r2).yzyw);r0.xyw=nativeValue66.xyw;
vec4 nativeValue67=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r0).xyzx)+((C_cb0[14]).xyzx);r0.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r0).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((C_cb12[0]).xyzw,(r0).xxxx,(r6).xyzw);r6.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((C_cb12[2]).xyzw,(r0).zzzz,(r6).xyzw);r6.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r6).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=(r0).wwww;o0.w=nativeValue75.w;
vec4 nativeValue76=((C_cb0[16]).xxxx)*((C_cb0[125]).xxxx);r1.w=nativeValue76.w;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r2.y=nativeValue77.y;
vec4 nativeValue78=mix((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r2).yyyy),uvec4(0u)));r1.w=nativeValue78.w;
vec4 nativeValue79=(r1).wwww;o0.z=nativeValue79.z;
vec4 nativeValue80=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.w=nativeValue80.w;
vec4 nativeValue81=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue81.xy;
vec4 nativeValue82=(v6).xyzx;r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue83.w;
vec4 nativeValue84=(-((r8).yyzx))*((v6).zzxy);r2.yzw=nativeValue84.yzw;
vec4 nativeValue85=fma((v6).yzxy,-((r8).zxyz),-((r2).yzwy));r9.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((v6).xyzx).xyz,(-((r8).xyzx)).xyz));r2.y=nativeValue86.y;
vec4 nativeValue87=-((r2).yyyy);r9.w=nativeValue87.w;
vec4 nativeValue88=fma((r7).xxxx,(r6).xyzw,(r9).xyzw);r6.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((r6).yyzx)*((r8).zzxy);r2.yzw=nativeValue89.yzw;
vec4 nativeValue90=fma((r8).yyzx,(r6).zzxy,-((r2).yyzw));r2.yzw=nativeValue90.yzw;
vec4 nativeValue91=fma((r7).xxxx,(r6).xxyz,(r2).yyzw);r2.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((r6).wwww,(r8).xxyz,(r2).yyzw);r2.yzw=nativeValue92.yzw;
vec4 nativeValue93=vec4(dot(((r2).yzwy).xyz,((r4).xyzx).xyz));r4.x=nativeValue93.x;
vec4 nativeValue94=vec4(dot(((r2).yzwy).xyz,((r5).xyzx).xyz));r4.y=nativeValue94.y;
vec4 nativeValue95=vec4(dot(((r2).yzwy).xyz,((r3).xyzx).xyz));r4.z=nativeValue95.z;
vec4 nativeValue96=((r2).xxxx)*((r4).xyzx);r3.xyz=nativeValue96.xyz;
vec4 nativeValue97=(-((r1).zxzx))*((r4).yzxx);r5.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma(-((r4).zxyz),-((r1).zzxz),(r5).xyzx);r4.xyz=nativeValue98.xyz;
vec4 nativeValue99=-((r5).wwww);r4.w=nativeValue99.w;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue100.w;
vec4 nativeValue101=((r3).xyzw)+((r4).xyzw);r3.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r1).zzxz)*((r3).yyzx);r2.yzw=nativeValue102.yzw;
vec4 nativeValue103=fma((r1).zzzx,(r3).zzxy,-((r2).yyzw));r2.yzw=nativeValue103.yzw;
vec4 nativeValue104=fma((r2).xxxx,(r3).xyzx,(r2).yzwy);r2.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r3).wwww,(r1).xyzx,(r2).xyzx);r1.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r1).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((C_cb1[0]).xyzx,(r1).xxxx,(r2).xyzx);r2.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb1[2]).xyzx,(r1).zzzz,(r2).xyzx);o1.xyz=nativeValue108.xyz;
vec4 nativeValue109=(v3).xxxx;o1.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(lessThan((v3).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue111.x;
vec4 nativeValue112=uintBitsToFloat((floatBitsToUint((r1).xxxx))|(floatBitsToUint((r1).wwww)));r1.x=nativeValue112.x;
vec4 nativeValue113=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o4.xyzw=nativeValue113.xyzw;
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
out vec4 Native_TEXCOORD30;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD3.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD30.xyz=o3.xyz;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
