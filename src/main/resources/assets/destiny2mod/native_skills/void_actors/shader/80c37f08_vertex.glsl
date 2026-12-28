#version 430
uniform vec4 C_cb0[121];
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
vec4 nativeValue16=fma((v3).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r3.xyz=nativeValue16.xyz;
vec4 nativeValue17=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[115]).xxxx);r0.w=nativeValue17.w;
vec4 nativeAngle18=(r0).wwww;
vec4 nativeValue18=sin(nativeAngle18);r4.x=nativeValue18.x;
vec4 nativeValue19=cos(nativeAngle18);r5.x=nativeValue19.x;
vec4 nativeValue20=((r3).xyzx)*((r5).xxxx);r2.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r3).yzxx)*(-((r4).zxzx));r6.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=fma(-((r3).zxyz),-((r4).zzxz),(r6).xyzx);r3.xyz=nativeValue23.xyz;
vec4 nativeValue24=-((r6).wwww);r3.w=nativeValue24.w;
vec4 nativeValue25=((r2).xyzw)+((r3).xyzw);r2.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r2).zxyy)*((r4).xzzz);r3.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=fma((r4).zxzz,(r2).xyzz,-((r3).xyzw));r3.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=fma((r5).xxxx,(r2).yzxx,(r3).xyzw);r3.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((r2).wwww,(r4).zzxx,(r3).xyzw);r2.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r2).xyzw)*(uintBitsToFloat(uvec4(0x40f9999au,0x40f9999au,0x40f9999au,0x00000000u)));r2.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((r2).xxxx,(r0).xxyz,(r2).zzww);r2.xzw=nativeValue31.xzw;
vec4 nativeValue32=fma((r2).yyyy,(r1).xyzx,(r2).xzwx);r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue33.w;
vec4 nativeAngle34=(r0).wwww;
vec4 nativeValue34=sin(nativeAngle34);r3.x=nativeValue34.x;
vec4 nativeValue35=cos(nativeAngle34);r6.x=nativeValue35.x;
vec4 nativeValue36=((r2).xyzx)*((r6).xxxx);r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue37.w;
vec4 nativeValue38=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r2).yzxx)*(-((r3).zxzx));r8.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma(-((r2).zxyz),-((r3).zzxz),(r8).xyzx);r2.xyz=nativeValue40.xyz;
vec4 nativeValue41=-((r8).wwww);r2.w=nativeValue41.w;
vec4 nativeValue42=((r7).xyzw)+((r2).xyzw);r2.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r2).yyzx)*((r3).zzxz);r5.yzw=nativeValue43.yzw;
vec4 nativeValue44=fma((r3).zzzx,(r2).zzxy,-((r5).yyzw));r5.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((r6).xxxx,(r2).xyzx,(r5).yzwy);r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r2).wwww,(r3).xzzx,(r2).xyzx);r2.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r2).xyzx)+((v1).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r2).yyyy)*((C_cb1[1]).xxyz);r5.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((C_cb1[0]).xyxz,(r2).xxxx,(r5).yzyw);r2.xyw=nativeValue49.xyw;
vec4 nativeValue50=fma((C_cb1[2]).xyzx,(r2).zzzz,(r2).xywx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r2).xyzx)+((C_cb1[3]).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((C_cb12[0]).xyzw,(r2).xxxx,(r7).xyzw);r7.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((C_cb12[2]).xyzw,(r2).zzzz,(r7).xyzw);r7.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r7).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=(r2).wwww;o0.w=nativeValue57.w;
vec4 nativeValue58=((C_cb0[17]).yyyy)*((C_cb0[120]).xxxx);r0.w=nativeValue58.w;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r1.w=nativeValue59.w;
vec4 nativeValue60=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.w=nativeValue60.w;
vec4 nativeValue61=(r0).wwww;o0.z=nativeValue61.z;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue62.w;
vec4 nativeValue63=fma((v4).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue63.xy;
vec4 nativeValue64=(v5).xyzx;r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue65.w;
vec4 nativeValue66=(-((r4).zxzx))*((v5).yzxx);r8.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma(-((v5).zxyz),-((r4).zzxz),(r8).xyzx);r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=-((r8).wwww);r9.w=nativeValue68.w;
vec4 nativeValue69=fma((r5).xxxx,(r7).xyzw,(r9).xyzw);r7.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r4).zzxz)*((r7).yyzx);r5.yzw=nativeValue70.yzw;
vec4 nativeValue71=fma((r4).zzzx,(r7).zzxy,-((r5).yyzw));r5.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma((r5).xxxx,(r7).xyzx,(r5).yzwy);r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r7).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r0).xyzx)*((r4).yyyy);r0.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyzx);r0.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r4).zzzz,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r0).xyzx)*((r6).xxxx);r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=(-((r3).zxzx))*((r0).yzxx);r4.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma(-((r0).zxyz),-((r3).zzxz),(r4).xyzx);r5.xyz=nativeValue79.xyz;
vec4 nativeValue80=-((r4).wwww);r5.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue81.w;
vec4 nativeValue82=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r1).yzxy)*((r3).zxzz);r0.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r3).zzxz,(r1).zxyz,-((r0).xyzx));r0.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r6).xxxx,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r1).wwww,(r3).xyzx,(r0).xyzx);r0.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb1[2]).xyzx,(r0).zzzz,(r1).xyzx);o1.xyz=nativeValue89.xyz;
vec4 nativeValue90=(v2).yzyy;o3.xy=nativeValue90.xy;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan((v2).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue91.x;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue92.x;
vec4 nativeValue93=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue93.xyzw;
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
