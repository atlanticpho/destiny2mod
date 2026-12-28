#version 430
uniform vec4 C_cb0[125];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[6];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t10_s2;
uniform sampler3D C_t16_s4;
uniform sampler3D C_t17_s4;
uniform sampler3D C_t18_s4;
uniform sampler3D C_t19_s3;
uniform sampler3D C_t21_s6;
uniform sampler2D C_t20_s6;
uniform sampler2D C_t11_s5;
uniform sampler2D C_t13_s5;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v4).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r3.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t2_s1,((r3).xyxx).xy).xyzw;r3.xy=nativeValue7.xy;
vec4 nativeValue8=((r3).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r3).xyxx,(v3).wwww,(v0).xyxx);r3.xy=nativeValue9.xy;
vec4 nativeValue10=texture(C_t0_s1,((r3).xyxx).xy).yzwx;r2.w=nativeValue10.w;
vec4 nativeValue11=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x3f9cac08u,0x3f9cac08u,0x3f9cac08u,0x3f9cac08u)),uintBitsToFloat(uvec4(0xbe656042u,0xbe656042u,0xbe656042u,0xbe656042u))));r2.w=nativeValue11.w;
vec4 nativeValue12=((r3).xyxx)+(uintBitsToFloat(uvec4(0x3e083127u,0x00000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t1_s1,((r3).xyxx).xy).xyzw;r3.x=nativeValue13.x;
vec4 nativeValue14=sourceSat(fma((r3).xxxx,uintBitsToFloat(uvec4(0x3fb9999au,0x3fb9999au,0x3fb9999au,0x3fb9999au)),uintBitsToFloat(uvec4(0xbee66666u,0xbee66666u,0xbee66666u,0xbee66666u))));r3.x=nativeValue14.x;
vec4 nativeValue15=fma((r3).xxxx,(C_cb0[100]).xxxx,(r2).wwww);r2.w=nativeValue15.w;
vec4 nativeValue16=sourceSat(((r2).wwww)*((v1).wwww));r2.w=nativeValue16.w;
vec4 nativeValue17=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.x=nativeValue18.x;
if(floatBitsToUint((r3).xxxx).x!=0u)discard;
vec4 nativeValue19=texture(C_t10_s2,((r0).xyxx).xy).ywxz;r3.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan((v0).wwww,(r3).xxxx))*0xffffffffu);r3.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r3).xxxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r3.z=nativeValue21.z;
vec4 nativeValue22=((r3).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.y=nativeValue22.y;
vec4 nativeValue23=fma((C_cb2[5]).xxxx,(r3).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue23.y;
vec4 nativeValue24=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r3.x=nativeValue24.x;
vec4 nativeValue25=fma((r3).yyyy,(r3).xxxx,(r3).zzzz);r3.x=nativeValue25.x;
vec4 nativeValue26=((v3).xyzx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)));r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r2).xyzx)+(-((C_cb3[0]).xyzx));r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=(abs((r5).xyzx))/((C_cb3[6]).xyzx);r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r6.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r5).xyzx)/((r6).xyzx);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceMax((r5).yyyy,(r5).xxxx);r3.y=nativeValue31.y;
vec4 nativeValue32=sourceMax((r5).zzzz,(r3).yyyy);r3.y=nativeValue32.y;
vec4 nativeValue33=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.y=nativeValue33.y;
vec4 nativeValue34=log2((r3).yyyy);r3.y=nativeValue34.y;
vec4 nativeValue35=floor((r3).yyyy);r3.y=nativeValue35.y;
vec4 nativeValue36=((r3).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue36.z;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.y=nativeValue37.y;
vec4 nativeValue38=exp2((r5).zzzz);r3.w=nativeValue38.w;
vec4 nativeValue39=((r3).wwww)*((C_cb3[6]).xyzx);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=floor((r7).xyzx);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r2).xyzx)/((r3).wwww);r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue46.xy;
vec4 nativeValue47=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue48.z;
vec4 nativeValue49=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue49.xy;
vec4 nativeValue50=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue50.w;
vec4 nativeValue51=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=(C_cb8[4]).zwzz;r5.xy=nativeValue53.xy;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue54.z;
vec4 nativeValue55=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).yyyy),uvec4(0u)));r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=textureLod(C_t16_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=textureLod(C_t17_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=textureLod(C_t18_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue60.w;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.y=nativeValue61.y;
if(floatBitsToUint((r3).yyyy).x!=0u){
vec4 nativeValue62=textureLod(C_t16_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=textureLod(C_t17_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=textureLod(C_t18_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r6).xyzw)+(-((r9).xyzw));r11.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r0).wwww,(r11).xyzw,(r9).xyzw);r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r7).xyzw)+(-((r10).xyzw));r9.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r0).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(-((r5).xyzw))+((r8).xyzw);r9.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r0).wwww,(r9).xyzw,(r5).xyzw);r8.xyzw=nativeValue70.xyzw;
}
vec4 nativeValue71=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue71.w;
vec4 nativeValue72=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue72.x;
vec4 nativeValue73=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue73.y;
vec4 nativeValue74=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue74.z;
vec4 nativeValue75=sourceMax((r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue76.w;
vec4 nativeValue77=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue77.w;
vec4 nativeValue78=log2((r1).wwww);r1.w=nativeValue78.w;
vec4 nativeValue79=((r1).wwww)*((C_cb0[120]).xxxx);r1.w=nativeValue79.w;
vec4 nativeValue80=exp2((r1).wwww);r1.w=nativeValue80.w;
vec4 nativeValue81=textureLod(C_t19_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue81.x;
vec4 nativeValue82=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue82.x;
vec4 nativeValue83=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue83.w;
vec4 nativeValue84=sourceSat(vec4(dot(((C_cb0[118]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue84.x;
vec4 nativeValue85=((r1).wwww)*((C_cb0[117]).xxyz);r1.yzw=nativeValue85.yzw;
vec4 nativeValue86=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue86.yzw;
vec4 nativeValue87=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r5).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r1).xyzx)*((r4).xyzx);r1.xyz=nativeValue89.xyz;
vec4 nativeValue90=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue90.w;
vec4 nativeValue91=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue92.w;
vec4 nativeValue93=sqrt((r1).wwww);r1.w=nativeValue93.w;
vec4 nativeValue94=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue94.x;
vec4 nativeValue95=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue95.x;
vec4 nativeValue96=sqrt((r2).xxxx);r0.z=nativeValue96.z;
vec4 nativeValue97=textureLod(C_t21_s6,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue97.z;
vec4 nativeValue98=textureLod(C_t20_s6,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=sourceSat(fma((r1).wwww,(C_cb0[124]).xxxx,(C_cb0[124]).yyyy));r0.z=nativeValue101.z;
vec4 nativeValue102=texture(C_t11_s5,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=texture(C_t13_s5,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r3).xxxx)*((r0).wwww);r1.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r3).zzzz)*((r0).wwww);r2.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r0).xyzx)*((r1).wwww);o0.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r0).xyzx)*((r2).xyzx);o1.xyz=nativeValue114.xyz;
vec4 nativeValue115=(r1).wwww;o0.w=nativeValue115.w;
vec4 nativeValue116=(r2).wwww;o1.w=nativeValue116.w;
vec4 nativeValue117=(r1).xyzw;o2.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=(r2).xyzw;o3.xyzw=nativeValue118.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD4).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
