#version 430
uniform vec4 C_cb0[122];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*(uintBitsToFloat(uvec4(0x4479ffffu,0x4479ffffu,0x4479ffffu,0x4479ffffu)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[121]).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue11.y;
vec4 nativeValue12=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue12.x;
vec4 nativeValue13=(r0).xxxx;o0.z=nativeValue13.z;
vec4 nativeValue14=(C_cb1[1]).zzzz;r1.z=nativeValue14.z;
vec4 nativeValue15=(C_cb1[2]).zzzz;r1.x=nativeValue15.x;
vec4 nativeValue16=(C_cb1[0]).zzzz;r1.y=nativeValue16.y;
vec4 nativeValue17=((r1).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=fma((r1).zzxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)),-((r0).yyzw));r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=vec4(dot(((r0).ywyy).xy,((r0).ywyy).xy));r1.x=nativeValue19.x;
vec4 nativeValue20=inversesqrt((r1).xxxx);r1.y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).xxxx))*0xffffffffu);r1.x=nativeValue21.x;
vec4 nativeValue22=((r0).yyzw)*((r1).yyyy);r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=(C_cb1[0]).yyyy;r2.x=nativeValue23.x;
vec4 nativeValue24=(C_cb1[1]).yyyy;r2.y=nativeValue24.y;
vec4 nativeValue25=(C_cb1[2]).yyyy;r2.z=nativeValue25.z;
vec4 nativeValue26=mix((r2).xxyz,(r0).yyzw,notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r0).zwyz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r0).wyzw,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),-((r1).xyzx));r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue29.w;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[115]).xxxx);r1.w=nativeValue30.w;
vec4 nativeAngle31=(r1).wwww;
vec4 nativeValue31=sin(nativeAngle31);r3.x=nativeValue31.x;
vec4 nativeValue32=cos(nativeAngle31);r4.x=nativeValue32.x;
vec4 nativeValue33=fma((v3).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r3.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r3).yzwy)*((r4).xxxx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((C_cb0[116]).xyzx).xyz,((C_cb0[116]).xyzx).xyz));r1.w=nativeValue35.w;
vec4 nativeValue36=inversesqrt((r1).wwww);r1.w=nativeValue36.w;
vec4 nativeValue37=((r1).wwww)*((C_cb0[116]).xxyz);r4.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r3).xxxx)*((r4).yyzw);r4.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r3).wyzw)*(-((r4).zwyz));r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r3).zwyz,-((r4).wyzw),-((r5).xyzx));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((r3).yzwy).xyz,(-((r4).yzwy)).xyz));r1.w=nativeValue41.w;
vec4 nativeValue42=-((r1).wwww);r5.w=nativeValue42.w;
vec4 nativeValue43=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r2).zxyy)*((r4).yzww);r3.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=fma((r4).wyzz,(r2).xyzz,-((r3).xyzw));r3.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r4).xxxx,(r2).yzxx,(r3).xyzw);r3.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((r2).wwww,(r4).zwyy,(r3).xyzw);r2.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=fma((r2).xyzw,(v2).yyyy,uintBitsToFloat(uvec4(0xbe4ccccdu,0x00000000u,0x00000000u,0x00000000u)));r2.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r2).xyzw)*(uintBitsToFloat(uvec4(0x40400000u,0x3f800000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma((r2).xxxx,(r0).yyzw,(r2).zzwz);r2.xzw=nativeValue50.xzw;
vec4 nativeValue51=fma((r2).yyyy,(r1).xyzx,(r2).xzwx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((v1).wwww)+(uintBitsToFloat(uvec4(0xbfa0d1b7u,0xbfa0d1b7u,0xbfa0d1b7u,0xbfa0d1b7u)));r1.w=nativeValue52.w;
vec4 nativeValue53=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue53.w;
vec4 nativeAngle54=(r1).wwww;
vec4 nativeValue54=sin(nativeAngle54);r3.x=nativeValue54.x;
vec4 nativeValue55=cos(nativeAngle54);r5.x=nativeValue55.x;
vec4 nativeValue56=((r2).xyzx)*((r5).xxxx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue57.w;
vec4 nativeValue58=((r3).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r2).yzxy)*(-((r3).zzyy));r7.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma(-((r2).zxyz),-((r3).yzzy),(r7).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=-((r7).wwww);r2.w=nativeValue61.w;
vec4 nativeValue62=((r6).xyzw)+((r2).xyzw);r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r2).yyzx)*((r3).zzzy);r5.yzw=nativeValue63.yzw;
vec4 nativeValue64=fma((r3).yyzz,(r2).zzxy,-((r5).yyzw));r5.yzw=nativeValue64.yzw;
vec4 nativeValue65=fma((r5).xxxx,(r2).xyzx,(r5).yzwy);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r2).wwww,(r3).zyzz,(r2).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r2).xyzx)+((v1).xyzx);r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r2).yyyy)*((C_cb1[1]).xxyz);r5.yzw=nativeValue68.yzw;
vec4 nativeValue69=fma((C_cb1[0]).xyxz,(r2).xxxx,(r5).yzyw);r2.xyw=nativeValue69.xyw;
vec4 nativeValue70=fma((C_cb1[2]).xyzx,(r2).zzzz,(r2).xywx);r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xyzx)+((C_cb1[3]).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r2).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((C_cb12[0]).xyzw,(r2).xxxx,(r6).xyzw);r6.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((C_cb12[2]).xyzw,(r2).zzzz,(r6).xyzw);r6.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r6).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=(r2).wwww;o0.w=nativeValue77.w;
vec4 nativeValue78=fma((v4).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue78.xy;
vec4 nativeValue79=(v5).xyzx;r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue80.w;
vec4 nativeValue81=(-((r4).zzwy))*((v5).zzxy);r5.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((v5).yzxy,-((r4).wyzw),-((r5).yzwy));r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((v5).xyzx).xyz,(-((r4).yzwy)).xyz));r1.w=nativeValue83.w;
vec4 nativeValue84=-((r1).wwww);r7.w=nativeValue84.w;
vec4 nativeValue85=fma((r4).xxxx,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r4).wwyz)*((r6).yyzx);r5.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((r4).zzwy,(r6).zzxy,-((r5).yyzw));r5.yzw=nativeValue87.yzw;
vec4 nativeValue88=fma((r4).xxxx,(r6).xxyz,(r5).yyzw);r5.yzw=nativeValue88.yzw;
vec4 nativeValue89=fma((r6).wwww,(r4).yzwy,(r5).yzwy);r4.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r0).yyzw)*((r4).yyyy);r0.yzw=nativeValue90.yzw;
vec4 nativeValue91=fma((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),(r0).yyzw);r0.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((r4).zzzz,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r0).yzwy)*((r5).xxxx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=(-((r3).zzyy))*((r0).zwyz);r4.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma(-((r0).wyzw),-((r3).yzzy),(r4).xyzx);r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=-((r4).wwww);r6.w=nativeValue96.w;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue97.w;
vec4 nativeValue98=((r1).xyzw)+((r6).xyzw);r1.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r1).yyzx)*((r3).zzzy);r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=fma((r3).yyzz,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r5).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r1).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue102.yzw;
vec4 nativeValue103=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((C_cb1[2]).xyzx,(r0).wwww,(r1).xyzx);o1.xyz=nativeValue105.xyz;
vec4 nativeValue106=(v2).yzwy;o3.xyz=nativeValue106.xyz;
vec4 nativeValue107=((v2).zzzz)+(uintBitsToFloat(uvec4(0xbd0f5c29u,0xbd0f5c29u,0xbd0f5c29u,0xbd0f5c29u)));r0.y=nativeValue107.y;
vec4 nativeValue108=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue108.xy;
vec4 nativeValue109=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue109.x;
vec4 nativeValue110=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue110.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyz=(Attribute_POSITION0).xyz;v4.xy=(Attribute_POSITION1).xy;v5.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyz=o3.xyz;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
