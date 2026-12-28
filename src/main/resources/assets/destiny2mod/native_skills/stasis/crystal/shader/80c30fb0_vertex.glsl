#version 430
uniform vec4 C_cb0[130];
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
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[13]).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*((C_cb0[129]).xxxx);r0.x=nativeValue11.x;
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
vec4 nativeValue23=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[0]).xyzx).xyz));r4.y=nativeValue23.y;
vec4 nativeValue24=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[1]).xyzx).xyz));r4.z=nativeValue24.z;
vec4 nativeValue25=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[2]).xyzx).xyz));r4.x=nativeValue25.x;
vec4 nativeValue26=((r3).xxyz)*((r4).xxyz);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=fma((r3).zzxy,(r4).yyzx,-((r0).yyzw));r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r2.w=nativeValue28.w;
vec4 nativeValue29=inversesqrt((r2).wwww);r3.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r2).wwww))*0xffffffffu);r2.w=nativeValue30.w;
vec4 nativeValue31=((r0).yyzw)*((r3).xxxx);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=mix((r2).xxyz,(r0).yyzw,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).yzwy)*((r4).xyzx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r4).zxyz,(r0).zwyz,-((r2).xyzx));r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=(r4).yyyy;r3.x=nativeValue35.x;
vec4 nativeValue36=(r4).zzzz;r5.x=nativeValue36.x;
vec4 nativeValue37=(r2).xxxx;r3.z=nativeValue37.z;
vec4 nativeValue38=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue38.w;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[123]).xxxx);r2.x=nativeValue39.x;
vec4 nativeAngle40=(r2).xxxx;
vec4 nativeValue40=sin(nativeAngle40);r2.x=nativeValue40.x;
vec4 nativeValue41=cos(nativeAngle40);r7.x=nativeValue41.x;
vec4 nativeValue42=fma((v4).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r7.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r7).yzwy)*((r7).xxxx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((C_cb0[124]).xyzx).xyz,((C_cb0[124]).xyzx).xyz));r2.w=nativeValue44.w;
vec4 nativeValue45=inversesqrt((r2).wwww);r2.w=nativeValue45.w;
vec4 nativeValue46=((r2).wwww)*((C_cb0[124]).xyzx);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r2).xxxx)*((r8).xyzx);r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r7).wyzw)*(-((r8).yzxy));r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r7).zwyz,-((r8).zxyz),-((r9).xyzx));r9.xyz=nativeValue49.xyz;
vec4 nativeValue50=vec4(dot(((r7).yzwy).xyz,(-((r8).xyzx)).xyz));r2.x=nativeValue50.x;
vec4 nativeValue51=-((r2).xxxx);r9.w=nativeValue51.w;
vec4 nativeValue52=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r6).yyzx)*((r8).zzxy);r7.yzw=nativeValue53.yzw;
vec4 nativeValue54=fma((r8).yyzx,(r6).zzxy,-((r7).yyzw));r7.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r7).xxxx,(r6).xyzx,(r7).yzwy);r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r6).wwww,(r8).xyzx,(r6).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r6).xyzx)*((C_cb0[14]).wwww);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r6).xyzx)*((C_cb0[12]).xyzx);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=(r0).wwww;r3.y=nativeValue59.y;
vec4 nativeValue60=vec4(dot(((r6).xyzx).xyz,((r3).xyzx).xyz));r9.x=nativeValue60.x;
vec4 nativeValue61=(r0).yyyy;r5.y=nativeValue61.y;
vec4 nativeValue62=(r0).zzzz;r4.y=nativeValue62.y;
vec4 nativeValue63=(r2).yyyy;r5.z=nativeValue63.z;
vec4 nativeValue64=(r2).zzzz;r4.z=nativeValue64.z;
vec4 nativeValue65=vec4(dot(((r6).xyzx).xyz,((r5).xyzx).xyz));r9.y=nativeValue65.y;
vec4 nativeValue66=vec4(dot(((r6).xyzx).xyz,((r4).xyzx).xyz));r9.z=nativeValue66.z;
vec4 nativeValue67=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue67.y;
vec4 nativeAngle68=(r0).yyyy;
vec4 nativeValue68=sin(nativeAngle68);r2.x=nativeValue68.x;
vec4 nativeValue69=cos(nativeAngle68);r6.x=nativeValue69.x;
vec4 nativeValue70=((r9).xyzx)*((r6).xxxx);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=(-((r0).wywy))*((r9).yzxx);r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma(-((r9).zxyz),-((r0).wwyw),(r2).xyzx);r9.xyz=nativeValue73.xyz;
vec4 nativeValue74=-((r2).wwww);r9.w=nativeValue74.w;
vec4 nativeValue75=((r1).xyzw)+((r9).xyzw);r1.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r0).wyww)*((r1).yzxy);r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r0).wwyw,(r1).zxyz,-((r2).xyzx));r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r6).xxxx,(r1).xyzx,(r2).xyzx);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r1).wwww,(r0).ywwy,(r1).xyzx);r1.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r1).xyzx)+((v1).xyzx);r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r1).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb1[0]).xyxz,(r1).xxxx,(r2).xyxz);r1.xyw=nativeValue82.xyw;
vec4 nativeValue83=fma((C_cb1[2]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r1).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((C_cb12[0]).xyzw,(r1).xxxx,(r2).xyzw);r2.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((C_cb12[2]).xyzw,(r1).zzzz,(r2).xyzw);r2.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r2).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=(r1).wwww;o0.w=nativeValue90.w;
vec4 nativeValue91=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue91.xy;
vec4 nativeValue92=(v6).xyzx;r2.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue93.w;
vec4 nativeValue94=(-((r8).yyzx))*((v6).zzxy);r6.yzw=nativeValue94.yzw;
vec4 nativeValue95=fma((v6).yzxy,-((r8).zxyz),-((r6).yzwy));r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((v6).xyzx).xyz,(-((r8).xyzx)).xyz));r3.w=nativeValue96.w;
vec4 nativeValue97=-((r3).wwww);r9.w=nativeValue97.w;
vec4 nativeValue98=fma((r7).xxxx,(r2).xyzw,(r9).xyzw);r2.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r2).yyzx)*((r8).zzxy);r6.yzw=nativeValue99.yzw;
vec4 nativeValue100=fma((r8).yyzx,(r2).zzxy,-((r6).yyzw));r6.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r7).xxxx,(r2).xyzx,(r6).yzwy);r2.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r2).wwww,(r8).xyzx,(r2).xyzx);r2.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((r2).xyzx).xyz,((r3).xyzx).xyz));r3.x=nativeValue103.x;
vec4 nativeValue104=vec4(dot(((r2).xyzx).xyz,((r5).xyzx).xyz));r3.y=nativeValue104.y;
vec4 nativeValue105=vec4(dot(((r2).xyzx).xyz,((r4).xyzx).xyz));r3.z=nativeValue105.z;
vec4 nativeValue106=((r3).xyzx)*((r6).xxxx);r2.xyz=nativeValue106.xyz;
vec4 nativeValue107=(-((r0).wywy))*((r3).yzxx);r4.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=fma(-((r3).zxyz),-((r0).wwyw),(r4).xyzx);r3.xyz=nativeValue108.xyz;
vec4 nativeValue109=-((r4).wwww);r3.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue110.w;
vec4 nativeValue111=((r2).xyzw)+((r3).xyzw);r2.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r0).wyww)*((r2).yzxy);r3.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r0).wwyw,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r6).xxxx,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r2).wwww,(r0).yyzw,(r2).xxyz);r0.yzw=nativeValue115.yzw;
vec4 nativeValue116=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue118.xyz;
vec4 nativeValue119=(v3).xxxx;o1.w=nativeValue119.w;
vec4 nativeValue120=(v2).xywx;o3.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.w=nativeValue121.w;
vec4 nativeValue122=uintBitsToFloat(uvec4(lessThan((v3).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue122.y;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue123.x;
vec4 nativeValue124=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue124.xyzw;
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
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD4.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
