#version 430
uniform vec4 C_cb0[125];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t23_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v5).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=texture(C_t1_s1,((v0).xyxx).xy).yzwx;r2.w=nativeValue6.w;
vec4 nativeValue7=sourceSat(((r2).wwww)*((v4).wwww));r2.w=nativeValue7.w;
vec4 nativeValue8=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.x=nativeValue8.x;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.x=nativeValue9.x;
if(floatBitsToUint((r3).xxxx).x!=0u)discard;
vec4 nativeValue10=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r3.xy=nativeValue10.xy;
vec4 nativeValue11=texture(C_t0_s1,((r3).xyxx).xy).xyzw;r3.xy=nativeValue11.xy;
vec4 nativeValue12=((r3).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r3).xyxx,(C_cb0[98]).xxxx,(r0).xyxx);r3.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t23_s2,((r3).xyxx).xy).xyzw;r3.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r3).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r3.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r3.xyz=nativeValue16.xyz;
vec4 nativeValue17=sourceMax((r3).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceMax((r4).yyyy,(r4).xxxx);r3.w=nativeValue22.w;
vec4 nativeValue23=sourceMax((r4).zzzz,(r3).wwww);r3.w=nativeValue23.w;
vec4 nativeValue24=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.w=nativeValue24.w;
vec4 nativeValue25=log2((r3).wwww);r3.w=nativeValue25.w;
vec4 nativeValue26=floor((r3).wwww);r3.w=nativeValue26.w;
vec4 nativeValue27=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue27.z;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.w=nativeValue28.w;
vec4 nativeValue29=exp2((r4).zzzz);r4.w=nativeValue29.w;
vec4 nativeValue30=((r4).wwww)*((C_cb3[6]).xyzx);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=((C_cb3[0]).xyzx)/((r5).xyzx);r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=floor((r6).xyzx);r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma(-((r6).xyzx),(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r2).xyzx)/((r4).wwww);r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue37.xy;
vec4 nativeValue38=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue39.z;
vec4 nativeValue40=((r2).xyxx)*((C_cb3[2]).xyxx);r4.xy=nativeValue40.xy;
vec4 nativeValue41=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r4.w=nativeValue41.w;
vec4 nativeValue42=((r4).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=(C_cb8[4]).zwzz;r4.xy=nativeValue44.xy;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue45.z;
vec4 nativeValue46=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r2.xyz=nativeValue46.xyz;
vec4 nativeValue47=textureLod(C_t16_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=textureLod(C_t17_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=textureLod(C_t18_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue50.w;
vec4 nativeValue51=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue52.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue53=textureLod(C_t16_s4,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=textureLod(C_t17_s4,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=textureLod(C_t18_s4,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue61.xyzw;
}
vec4 nativeValue62=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue62.w;
vec4 nativeValue63=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue63.x;
vec4 nativeValue64=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue64.y;
vec4 nativeValue65=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue65.z;
vec4 nativeValue66=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue66.xyz;
vec4 nativeValue67=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue67.w;
vec4 nativeValue68=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue68.w;
vec4 nativeValue69=log2((r1).wwww);r1.w=nativeValue69.w;
vec4 nativeValue70=((r1).wwww)*((C_cb0[120]).xxxx);r1.w=nativeValue70.w;
vec4 nativeValue71=exp2((r1).wwww);r1.w=nativeValue71.w;
vec4 nativeValue72=textureLod(C_t19_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue72.x;
vec4 nativeValue73=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue73.x;
vec4 nativeValue74=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue74.w;
vec4 nativeValue75=sourceSat(vec4(dot(((C_cb0[118]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue75.x;
vec4 nativeValue76=((r1).wwww)*((C_cb0[117]).xxyz);r1.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r1).xyzx)*((r3).xyzx);r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue81.w;
vec4 nativeValue82=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue83.w;
vec4 nativeValue84=sqrt((r1).wwww);r1.w=nativeValue84.w;
vec4 nativeValue85=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue85.x;
vec4 nativeValue86=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue86.x;
vec4 nativeValue87=sqrt((r2).xxxx);r0.z=nativeValue87.z;
vec4 nativeValue88=textureLod(C_t21_s6,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue88.z;
vec4 nativeValue89=textureLod(C_t20_s6,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=sourceSat(fma((r1).wwww,(C_cb0[124]).xxxx,(C_cb0[124]).yyyy));r0.z=nativeValue92.z;
vec4 nativeValue93=texture(C_t11_s5,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=texture(C_t13_s5,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r3).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r3).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue102.xyz;
vec4 nativeValue103=(r0).wwww;o0.w=nativeValue103.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
