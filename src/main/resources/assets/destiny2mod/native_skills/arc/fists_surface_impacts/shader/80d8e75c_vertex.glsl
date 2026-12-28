#version 430
uniform vec4 C_cb0[122];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[7];
uniform sampler2D C_t2_s1;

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=(C_cb1[1]).zzzz;r1.z=nativeValue1.z;
vec4 nativeValue2=(C_cb1[2]).zzzz;r1.x=nativeValue2.x;
vec4 nativeValue3=(C_cb1[0]).zzzz;r1.y=nativeValue3.y;
vec4 nativeValue4=(C_cb1[2]).yyyy;r2.y=nativeValue4.y;
vec4 nativeValue5=(C_cb1[0]).yyyy;r2.z=nativeValue5.z;
vec4 nativeValue6=(C_cb1[1]).yyyy;r2.x=nativeValue6.x;
vec4 nativeValue7=((r1).xyzx)*((r2).xyzx);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=fma((r1).zxyz,(r2).yzxy,-((r3).xyzx));r1.xyz=nativeValue8.xyz;
vec4 nativeValue9=(r1).xxxx;r2.z=nativeValue9.z;
vec4 nativeValue10=fma((v11).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=((r3).xyzx)*((v7).yyyy);r3.xyz=nativeValue11.xyz;
vec4 nativeValue12=(C_cb1[0]).zyzz;r2.xy=nativeValue12.xy;
vec4 nativeValue13=vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz));r4.x=nativeValue13.x;
vec4 nativeValue14=vec4(dot(((v13).xyzx).xyz,((r2).xyzx).xyz));r2.x=nativeValue14.x;
vec4 nativeValue15=(r1).yyyy;r5.z=nativeValue15.z;
vec4 nativeValue16=(C_cb1[1]).zyzz;r5.xy=nativeValue16.xy;
vec4 nativeValue17=vec4(dot(((r3).xyzx).xyz,((r5).xyzx).xyz));r4.y=nativeValue17.y;
vec4 nativeValue18=vec4(dot(((v13).xyzx).xyz,((r5).xyzx).xyz));r2.y=nativeValue18.y;
vec4 nativeValue19=(C_cb1[2]).zyzz;r1.xy=nativeValue19.xy;
vec4 nativeValue20=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r4.z=nativeValue20.z;
vec4 nativeValue21=vec4(dot(((v13).xyzx).xyz,((r1).xyzx).xyz));r2.z=nativeValue21.z;
vec4 nativeValue22=fma((v7).zzzz,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v6).wwww);r1.x=nativeValue22.x;
vec4 nativeValue23=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue23.x;
vec4 nativeAngle24=(r1).xxxx;
vec4 nativeValue24=sin(nativeAngle24);r1.x=nativeValue24.x;
vec4 nativeValue25=cos(nativeAngle24);r3.x=nativeValue25.x;
vec4 nativeValue26=((r4).xyzx)*((r3).xxxx);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=(-((r1).zxzx))*((r4).yzxx);r5.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma(-((r4).zxyz),-((r1).zzxz),(r5).xyzx);r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=-((r5).wwww);r4.w=nativeValue30.w;
vec4 nativeValue31=((r0).xyzw)+((r4).xyzw);r0.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r0).yyzx)*((r1).zzxz);r3.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r1).zzzx,(r0).zzxy,-((r3).yyzw));r3.yzw=nativeValue33.yzw;
vec4 nativeValue34=fma((r3).xxxx,(r0).xyzx,(r3).yzwy);r0.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r0).wwww,(r1).xzzx,(r0).xyzx);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r0).xyzx)+((v6).xyzx);r0.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r0).yyyy)*((C_cb1[1]).xxyz);r3.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((C_cb1[0]).xyxz,(r0).xxxx,(r3).yzyw);r0.xyw=nativeValue38.xyw;
vec4 nativeValue39=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=(-((r1).zxzx))*((r2).yzxx);r4.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma(-((r2).zxyz),-((r1).zzxz),(r4).xyzx);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r2).xyzx)*((r3).xxxx);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=-((r4).wwww);r5.w=nativeValue44.w;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue45.w;
vec4 nativeValue46=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r1).zzxz)*((r2).yyzx);r3.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((r1).zzzx,(r2).zzxy,-((r3).yyzw));r3.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((r3).xxxx,(r2).xyzx,(r3).yzwy);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r2).wwww,(r1).xyzx,(r2).xyzx);r1.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r1).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((C_cb1[0]).xyxz,(r1).xxxx,(r2).xyxz);r1.xyw=nativeValue52.xyw;
vec4 nativeValue53=fma((C_cb1[2]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r1).xyzx).xyz,((C_cb0[109]).xyzx).xyz));r0.w=nativeValue54.w;
vec4 nativeValue55=(-(abs((r0).wwww)))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue55.w;
vec4 nativeValue56=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f378d50u,0x3f378d50u,0x3f378d50u,0x3f378d50u)),uintBitsToFloat(uvec4(0xbecccccdu,0xbecccccdu,0xbecccccdu,0xbecccccdu)));r0.w=nativeValue56.w;
vec4 nativeValue57=fma((v12).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);r2.xy=nativeValue57.xy;
vec4 nativeValue58=fma((r2).xyxx,(v4).xyxx,(v4).zwzz);r3.xy=nativeValue58.xy;
vec4 nativeValue59=textureLod(C_t2_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r1.w=nativeValue59.w;
vec4 nativeValue60=fma((r1).wwww,(C_cb0[112]).xxxx,(C_cb0[113]).xxxx);r1.w=nativeValue60.w;
vec4 nativeValue61=((r1).wwww)*((C_cb0[114]).xxxx);r1.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*((r1).wwww);r0.w=nativeValue62.w;
vec4 nativeValue63=fma((r1).zzzz,(r0).wwww,(r0).zzzz);r1.w=nativeValue63.w;
vec4 nativeValue64=((C_cb0[12]).yyyy)+((C_cb0[116]).xxxx);r2.w=nativeValue64.w;
vec4 nativeValue65=(-((r1).wwww))+((r2).wwww);r3.x=nativeValue65.x;
vec4 nativeValue66=((r1).wwww)+(-((r2).wwww));r1.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r1.w=nativeValue68.w;
vec4 nativeValue69=fma(-((r1).zzzz),(r0).wwww,(r3).xxxx);r2.w=nativeValue69.w;
vec4 nativeValue70=((r0).wwww)*((r1).xyzx);r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=(r1).xyzx;o1.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r1).wwww,(r2).wwww,(r3).zzzz);r3.w=nativeValue72.w;
vec4 nativeValue73=((r0).xyzx)+((r3).xywx);r0.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r0).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((C_cb12[0]).xyzw,(r0).xxxx,(r1).xyzw);r1.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma((C_cb12[2]).xyzw,(r0).zzzz,(r1).xyzw);r1.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r1).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=(r0).wwww;o0.w=nativeValue79.w;
vec4 nativeValue80=((v6).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb1[0]).xyzx,(v6).xxxx,(r1).xyzx);r1.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb1[2]).xyzx,(v6).zzzz,(r1).xyzx);r1.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue83.xyz;
vec4 nativeValue84=(-((r1).xyzx))+((C_cb12[7]).xyzx);r1.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.x=nativeValue85.x;
vec4 nativeValue86=sqrt((r1).xxxx);r1.x=nativeValue86.x;
vec4 nativeValue87=((v7).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r1.y=nativeValue87.y;
vec4 nativeValue88=fract((r1).yyyy);r1.y=nativeValue88.y;
vec4 nativeValue89=((r1).yyyy)*((C_cb0[98]).xxxx);r1.z=nativeValue89.z;
vec4 nativeValue90=(-((r1).yyyy))+((C_cb0[104]).xxxx);r1.y=nativeValue90.y;
vec4 nativeValue91=((r1).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue91.y;
vec4 nativeValue92=sourceSat(((r1).yyyy)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r1.y=nativeValue92.y;
vec4 nativeValue93=fma(-((r1).zzzz),(C_cb0[108]).xxxx,(C_cb0[108]).yyyy);r1.z=nativeValue93.z;
vec4 nativeValue94=sourceSat(fma((r1).xxxx,(C_cb0[108]).xxxx,(r1).zzzz));r1.x=nativeValue94.x;
vec4 nativeValue95=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue95.x;
vec4 nativeValue96=((r1).xxxx)*((C_cb0[11]).yyyy);r1.x=nativeValue96.x;
vec4 nativeValue97=((r1).xxxx)*((C_cb0[121]).xxxx);r1.x=nativeValue97.x;
vec4 nativeValue98=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v5).wwww))*0xffffffffu);r1.y=nativeValue98.y;
vec4 nativeValue99=mix((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r2.z=nativeValue99.z;
vec4 nativeValue100=(r2).xyzx;o0.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(uvec4(lessThan((r2).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue101.x;
vec4 nativeValue102=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o12.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=(v0).xyzw;o3.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=(v1).xyzw;o4.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=(v2).xyzw;o5.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=(v3).xyzw;o6.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=(v4).xyzw;o7.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o10.xy=nativeValue110.xy;
vec4 nativeValue111=(v7).yyyy;o10.z=nativeValue111.z;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o11.xyz=nativeValue112.xyz;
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
out vec4 Native_TEXCOORD30;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v11.xyz=(Attribute_POSITION0).xyz;v12.xy=(Attribute_POSITION1).xy;v13.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyz=o10.xyz;Native_TEXCOORD30.xyz=o11.xyz;gl_Position=vec4(o12.x,-o12.y,2.0*o12.z-o12.w,o12.w);}
