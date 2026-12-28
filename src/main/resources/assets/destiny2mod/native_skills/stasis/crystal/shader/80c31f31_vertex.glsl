#version 430
uniform vec4 C_cb0[139];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=((v3).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v3).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v3).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=((v5).zzzz)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue8.z;
vec4 nativeValue9=fract((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((C_cb0[110]).xxxx);r0.w=nativeValue10.w;
vec4 nativeValue11=(-((r0).zzzz))+((C_cb0[116]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.z=nativeValue13.z;
vec4 nativeValue14=fma(-((r0).wwww),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),(r0).wwww);r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(sourceMin((r0).yyyy,(r0).xxxx));r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*((C_cb0[10]).yyyy);r0.x=nativeValue18.x;
vec4 nativeValue19=((r0).xxxx)*((C_cb0[138]).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v3).wwww))*0xffffffffu);r0.y=nativeValue20.y;
vec4 nativeValue21=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue21.x;
vec4 nativeValue22=(r0).xxxx;o0.z=nativeValue22.z;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue23.x;
vec4 nativeValue24=(C_cb1[1]).zzzz;r1.z=nativeValue24.z;
vec4 nativeValue25=(C_cb1[2]).zzzz;r1.x=nativeValue25.x;
vec4 nativeValue26=(C_cb1[0]).zzzz;r1.y=nativeValue26.y;
vec4 nativeValue27=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue27.y;
vec4 nativeValue28=inversesqrt((r0).yyyy);r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).yyyy)*((v2).xxyz);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r0).zwyz)*((r1).xyzx);r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r1).zxyz,(r0).wyzw,-((r2).xyzx));r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r1).wwww);r2.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue34.w;
vec4 nativeValue35=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=(C_cb1[0]).yyyy;r2.x=nativeValue36.x;
vec4 nativeValue37=(C_cb1[1]).yyyy;r2.y=nativeValue37.y;
vec4 nativeValue38=(C_cb1[2]).yyyy;r2.z=nativeValue38.z;
vec4 nativeValue39=mix((r2).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).wyzw)*((r1).yzxy);r2.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r0).zwyz,(r1).zxyz,-((r2).xyzx));r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue42.w;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[125]).xxxx);r1.w=nativeValue43.w;
vec4 nativeAngle44=(r1).wwww;
vec4 nativeValue44=sin(nativeAngle44);r4.x=nativeValue44.x;
vec4 nativeValue45=cos(nativeAngle44);r5.x=nativeValue45.x;
vec4 nativeValue46=fma((v7).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r4.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r4).yzwy)*((r5).xxxx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((C_cb0[126]).xyzx).xyz,((C_cb0[126]).xyzx).xyz));r1.w=nativeValue48.w;
vec4 nativeValue49=inversesqrt((r1).wwww);r1.w=nativeValue49.w;
vec4 nativeValue50=((r1).wwww)*((C_cb0[126]).xxyz);r5.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r4).xxxx)*((r5).yyzw);r5.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r4).wyzw)*(-((r5).zwyz));r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r4).zwyz,-((r5).wyzw),-((r6).xyzx));r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r4).yzwy).xyz,(-((r5).yzwy)).xyz));r1.w=nativeValue54.w;
vec4 nativeValue55=-((r1).wwww);r6.w=nativeValue55.w;
vec4 nativeValue56=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r3).yzxy)*((r5).wyzw);r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r5).zwyz,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r5).xxxx,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r3).wwww,(r5).yzwy,(r3).xyzx);r3.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r3).xyzx)*((C_cb0[12]).yyyy);r3.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r3).xyzx)*((v4).xyzx);r3.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r1).xyzx)*((r3).yyyy);r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r3).xxxx,(r0).yzyw,(r4).xyxz);r3.xyw=nativeValue64.xyw;
vec4 nativeValue65=fma((r3).zzzz,(r2).xyzx,(r3).xywx);r3.xyz=nativeValue65.xyz;
vec4 nativeValue66=((v4).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue66.w;
vec4 nativeAngle67=(r1).wwww;
vec4 nativeValue67=sin(nativeAngle67);r4.x=nativeValue67.x;
vec4 nativeValue68=cos(nativeAngle67);r6.x=nativeValue68.x;
vec4 nativeValue69=((r3).xyzx)*((r6).xxxx);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue70.w;
vec4 nativeValue71=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r3).yzxx)*(-((r4).zxzx));r8.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma(-((r3).zxyz),-((r4).zzxz),(r8).xyzx);r3.xyz=nativeValue73.xyz;
vec4 nativeValue74=-((r8).wwww);r3.w=nativeValue74.w;
vec4 nativeValue75=((r7).xyzw)+((r3).xyzw);r3.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r3).yyzx)*((r4).zzxz);r6.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r4).zzzx,(r3).zzxy,-((r6).yyzw));r6.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r6).xxxx,(r3).xyzx,(r6).yzwy);r3.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r3).wwww,(r4).xzzx,(r3).xyzx);r3.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r3).xyzx)+((v3).xyzx);r3.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r3).yyyy)*((C_cb1[1]).xxyz);r6.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((C_cb1[0]).xyxz,(r3).xxxx,(r6).yzyw);r3.xyw=nativeValue82.xyw;
vec4 nativeValue83=fma((C_cb1[2]).xyzx,(r3).zzzz,(r3).xywx);r3.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r3).yyyy)*((C_cb12[1]).xyzw);r7.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((C_cb12[0]).xyzw,(r3).xxxx,(r7).xyzw);r7.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((C_cb12[2]).xyzw,(r3).zzzz,(r7).xyzw);r7.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=(-((r3).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r7).xyzw)+((C_cb12[3]).xyzw);r3.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=(r3).wwww;o0.w=nativeValue90.w;
vec4 nativeValue91=fma((v8).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue91.xy;
vec4 nativeValue92=(v9).xyzx;r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue93.w;
vec4 nativeValue94=(-((r5).zzwy))*((v9).zzxy);r6.yzw=nativeValue94.yzw;
vec4 nativeValue95=fma((v9).yzxy,-((r5).wyzw),-((r6).yzwy));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((v9).xyzx).xyz,(-((r5).yzwy)).xyz));r1.w=nativeValue96.w;
vec4 nativeValue97=-((r1).wwww);r8.w=nativeValue97.w;
vec4 nativeValue98=fma((r5).xxxx,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r5).wwyz)*((r7).yyzx);r6.yzw=nativeValue99.yzw;
vec4 nativeValue100=fma((r5).zzwy,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r5).xxxx,(r7).xxyz,(r6).yyzw);r6.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r7).wwww,(r5).yzwy,(r6).yzwy);r5.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r1).xyzx)*((r5).yyyy);r1.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r5).xxxx,(r0).yyzw,(r1).xxyz);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=fma((r5).zzzz,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r0).yzwy)*((r6).xxxx);r1.xyz=nativeValue106.xyz;
vec4 nativeValue107=(-((r4).zxzx))*((r0).zwyy);r2.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=fma(-((r0).wyzw),-((r4).zzxz),(r2).xyzx);r5.xyz=nativeValue108.xyz;
vec4 nativeValue109=-((r2).wwww);r5.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue110.w;
vec4 nativeValue111=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r1).yyzx)*((r4).zzxz);r0.yzw=nativeValue112.yzw;
vec4 nativeValue113=fma((r4).zzzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue113.yzw;
vec4 nativeValue114=fma((r6).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue114.yzw;
vec4 nativeValue115=fma((r1).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb1[2]).xyzx,(r0).wwww,(r1).xyzx);o1.xyz=nativeValue118.xyz;
vec4 nativeValue119=(v0).xyzw;o3.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=(v1).xyzw;o4.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=(v5).xyxx;o5.xy=nativeValue121.xy;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.zw=nativeValue122.zw;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.x=nativeValue123.x;
vec4 nativeValue124=(v5).wwww;o6.y=nativeValue124.y;
vec4 nativeValue125=(v6).xxxx;o6.z=nativeValue125.z;
vec4 nativeValue126=uintBitsToFloat(uvec4(lessThan((v5).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue126.y;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue127.x;
vec4 nativeValue128=mix((r3).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o7.xyzw=nativeValue128.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyz=(Attribute_POSITION0).xyz;v8.xy=(Attribute_POSITION1).xy;v9.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyz=o6.xyz;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
