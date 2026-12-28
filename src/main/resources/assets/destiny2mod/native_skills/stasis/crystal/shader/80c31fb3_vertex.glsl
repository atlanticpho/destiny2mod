#version 430
uniform vec4 C_cb0[128];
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
vec4 nativeValue9=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r0.w=nativeValue9.w;
vec4 nativeValue10=fma((r1).xxxx,uintBitsToFloat(uvec4(0xbd8888b5u,0xbd8888b5u,0xbd8888b5u,0xbd8888b5u)),uintBitsToFloat(uvec4(0x3faaaaa8u,0x3faaaaa8u,0x3faaaaa8u,0x3faaaaa8u)));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceSat(sourceMin((r0).wwww,(r1).xxxx));r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).wwww)*((C_cb0[13]).zzzz);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((C_cb0[127]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r1.x=nativeValue14.x;
vec4 nativeValue15=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.w=nativeValue15.w;
vec4 nativeValue16=(r0).wwww;o0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue17.w;
vec4 nativeValue18=vec4(dot(((r0).xyzx).xyz,((C_cb1[0]).xyzx).xyz));r1.y=nativeValue18.y;
vec4 nativeValue19=vec4(dot(((r0).xyzx).xyz,((C_cb1[1]).xyzx).xyz));r1.z=nativeValue19.z;
vec4 nativeValue20=vec4(dot(((r0).xyzx).xyz,((C_cb1[2]).xyzx).xyz));r1.x=nativeValue20.x;
vec4 nativeValue21=(C_cb1[1]).zzzz;r0.y=nativeValue21.y;
vec4 nativeValue22=(C_cb1[2]).zzzz;r0.z=nativeValue22.z;
vec4 nativeValue23=(C_cb1[0]).zzzz;r0.x=nativeValue23.x;
vec4 nativeValue24=((r1).xyzx)*((r0).xyzx);r2.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r0).zxyz,(r1).yzxy,-((r2).xyzx));r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r1.w=nativeValue26.w;
vec4 nativeValue27=inversesqrt((r1).wwww);r2.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue28.w;
vec4 nativeValue29=((r0).xyzx)*((r2).xxxx);r0.xyz=nativeValue29.xyz;
vec4 nativeValue30=(C_cb1[0]).yyyy;r2.z=nativeValue30.z;
vec4 nativeValue31=(C_cb1[1]).yyyy;r2.x=nativeValue31.x;
vec4 nativeValue32=(C_cb1[2]).yyyy;r2.y=nativeValue32.y;
vec4 nativeValue33=mix((r2).xyzx,(r0).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).xyzx)*((r1).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r1).zxyz,(r0).yzxy,-((r2).xyzx));r2.xyz=nativeValue35.xyz;
vec4 nativeValue36=(r1).yyyy;r3.x=nativeValue36.x;
vec4 nativeValue37=(r1).zzzz;r4.x=nativeValue37.x;
vec4 nativeValue38=(r2).xxxx;r3.z=nativeValue38.z;
vec4 nativeValue39=(r0).zzzz;r3.y=nativeValue39.y;
vec4 nativeValue40=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue40.w;
vec4 nativeValue41=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[122]).xxxx);r0.z=nativeValue41.z;
vec4 nativeAngle42=(r0).zzzz;
vec4 nativeValue42=sin(nativeAngle42);r2.x=nativeValue42.x;
vec4 nativeValue43=cos(nativeAngle42);r6.x=nativeValue43.x;
vec4 nativeValue44=fma((v3).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r6.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r6).yzwy)*((r6).xxxx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot(((C_cb0[123]).xyzx).xyz,((C_cb0[123]).xyzx).xyz));r0.z=nativeValue46.z;
vec4 nativeValue47=inversesqrt((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((C_cb0[123]).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r2).xxxx)*((r7).xyzx);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r6).wyzw)*(-((r7).yzxy));r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r6).zwyz,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r6).yzwy).xyz,(-((r7).xyzx)).xyz));r0.z=nativeValue52.z;
vec4 nativeValue53=-((r0).zzzz);r8.w=nativeValue53.w;
vec4 nativeValue54=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r5).yyzx)*((r7).zzxy);r6.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r7).yyzx,(r5).zzxy,-((r6).yyzw));r6.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((r6).xxxx,(r5).xyzx,(r6).yzwy);r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r5).wwww,(r7).xyzx,(r5).xyzx);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r5).xyzx)*(uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40a33334u,0x00000000u)));r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz));r8.x=nativeValue60.x;
vec4 nativeValue61=(r0).xxxx;r4.y=nativeValue61.y;
vec4 nativeValue62=(r0).yyyy;r1.y=nativeValue62.y;
vec4 nativeValue63=(r2).yyyy;r4.z=nativeValue63.z;
vec4 nativeValue64=(r2).zzzz;r1.z=nativeValue64.z;
vec4 nativeValue65=vec4(dot(((r5).xyzx).xyz,((r4).xyzx).xyz));r8.y=nativeValue65.y;
vec4 nativeValue66=vec4(dot(((r5).xyzx).xyz,((r1).xyzx).xyz));r8.z=nativeValue66.z;
vec4 nativeValue67=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue67.x;
vec4 nativeAngle68=(r0).xxxx;
vec4 nativeValue68=sin(nativeAngle68);r0.x=nativeValue68.x;
vec4 nativeValue69=cos(nativeAngle68);r2.x=nativeValue69.x;
vec4 nativeValue70=((r8).xyzx)*((r2).xxxx);r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue71.xyz;
vec4 nativeValue72=(-((r0).zxzx))*((r8).yzxx);r9.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma(-((r8).zxyz),-((r0).zzxz),(r9).xyzx);r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=-((r9).wwww);r8.w=nativeValue74.w;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue75.w;
vec4 nativeValue76=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r0).zzxz)*((r5).yyzx);r2.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r0).zzzx,(r5).zzxy,-((r2).yyzw));r2.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((r2).xxxx,(r5).xxyz,(r2).yyzw);r2.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((r5).wwww,(r0).xxzz,(r2).yyzw);r2.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r2).yyzw)+((v1).xxyz);r2.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r2).zzzz)*((C_cb1[1]).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((C_cb1[0]).xyzx,(r2).yyyy,(r5).xyzx);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb1[2]).xxyz,(r2).wwww,(r5).xxyz);r2.yzw=nativeValue84.yzw;
vec4 nativeValue85=((r2).yyzw)+((C_cb1[3]).xxyz);r2.yzw=nativeValue85.yzw;
vec4 nativeValue86=((r2).zzzz)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((C_cb12[0]).xyzw,(r2).yyyy,(r5).xyzw);r5.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((C_cb12[2]).xyzw,(r2).wwww,(r5).xyzw);r5.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=(-((r2).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=(r5).wwww;o0.w=nativeValue91.w;
vec4 nativeValue92=fma((v4).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue92.xy;
vec4 nativeValue93=(v5).xyzx;r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue94.w;
vec4 nativeValue95=(-((r7).yyzx))*((v5).zzxy);r2.yzw=nativeValue95.yzw;
vec4 nativeValue96=fma((v5).yzxy,-((r7).zxyz),-((r2).yzwy));r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((v5).xyzx).xyz,(-((r7).xyzx)).xyz));r1.w=nativeValue97.w;
vec4 nativeValue98=-((r1).wwww);r9.w=nativeValue98.w;
vec4 nativeValue99=fma((r6).xxxx,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((r7).zzxy)*((r8).yyzx);r2.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r7).yyzx,(r8).zzxy,-((r2).yyzw));r2.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r6).xxxx,(r8).xxyz,(r2).yyzw);r2.yzw=nativeValue102.yzw;
vec4 nativeValue103=fma((r8).wwww,(r7).xxyz,(r2).yyzw);r2.yzw=nativeValue103.yzw;
vec4 nativeValue104=vec4(dot(((r2).yzwy).xyz,((r3).xyzx).xyz));r3.x=nativeValue104.x;
vec4 nativeValue105=vec4(dot(((r2).yzwy).xyz,((r4).xyzx).xyz));r3.y=nativeValue105.y;
vec4 nativeValue106=vec4(dot(((r2).yzwy).xyz,((r1).xyzx).xyz));r3.z=nativeValue106.z;
vec4 nativeValue107=((r2).xxxx)*((r3).xyzx);r1.xyz=nativeValue107.xyz;
vec4 nativeValue108=(-((r0).zxzx))*((r3).yzxx);r4.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=fma(-((r3).zxyz),-((r0).zzxz),(r4).xyzx);r3.xyz=nativeValue109.xyz;
vec4 nativeValue110=-((r4).wwww);r3.w=nativeValue110.w;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue111.w;
vec4 nativeValue112=((r1).xyzw)+((r3).xyzw);r1.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r0).zzxz)*((r1).yyzx);r2.yzw=nativeValue113.yzw;
vec4 nativeValue114=fma((r0).zzzx,(r1).zzxy,-((r2).yyzw));r2.yzw=nativeValue114.yzw;
vec4 nativeValue115=fma((r2).xxxx,(r1).xyzx,(r2).yzwy);r1.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r1).wwww,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((C_cb1[2]).xyzx,(r0).zzzz,(r1).xyzx);o1.xyz=nativeValue119.xyz;
vec4 nativeValue120=(v2).yyyy;o1.w=nativeValue120.w;
vec4 nativeValue121=uintBitsToFloat(uvec4(lessThan((v2).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue121.x;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue122.x;
vec4 nativeValue123=mix((r5).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o3.xyzw=nativeValue123.xyzw;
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
