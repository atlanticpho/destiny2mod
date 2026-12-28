#version 430
uniform vec4 C_cb0[126];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler3D C_t16_s2;
uniform sampler3D C_t17_s2;
uniform sampler3D C_t18_s2;
uniform sampler3D C_t19_s1;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v4).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*((v2).yzxy);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=vec4(dot(((r3).zxyz).xyz,((r1).xyzx).xyz));r2.w=nativeValue9.w;
vec4 nativeValue10=((r1).zxyz)*((r3).xyzx);r4.xyz=nativeValue10.xyz;
vec4 nativeValue11=fma((r1).yzxy,(r3).yzxy,-((r4).xyzx));r3.xyz=nativeValue11.xyz;
vec4 nativeValue12=((r3).xyzx)*((C_cb0[101]).xyzx);r3.xyz=nativeValue12.xyz;
vec4 nativeValue13=sourceSat(vec4(dot(((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz)));r3.x=nativeValue13.x;
vec4 nativeValue14=fma((r3).xxxx,uintBitsToFloat(uvec4(0xbd2b1f68u,0xbe1a8debu,0xbf6165f5u,0x00000000u)),(C_cb0[103]).xyzx);r3.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r2).wwww)*((r2).wwww);r2.w=nativeValue15.w;
vec4 nativeValue16=fma((r2).wwww,uintBitsToFloat(uvec4(0x4036db6eu,0xc0a00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbfedb6ddu,0x3f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue16.xy;
vec4 nativeValue17=sourceMax((r4).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.w=nativeValue17.w;
vec4 nativeValue18=((r2).wwww)*((r2).wwww);r2.w=nativeValue18.w;
vec4 nativeValue19=((r2).wwww)*((r3).xyzx);r3.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceSat((r4).xxxx);r4.x=nativeValue20.x;
vec4 nativeValue21=((r4).xxxx)*((r4).xxxx);r2.w=nativeValue21.w;
vec4 nativeValue22=((r2).wwww)*((r2).wwww);r2.w=nativeValue22.w;
vec4 nativeValue23=((r2).wwww)*((C_cb0[107]).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r3).xyzx,(C_cb0[108]).xxxx,(r4).xyzx);r3.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb0[100]).xyzx,(C_cb0[109]).xxxx,(r3).xyzx);r3.xyz=nativeValue25.xyz;
vec4 nativeValue26=sourceMax((r3).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue26.xyz;
vec4 nativeValue27=sourceMin((r3).xyzx,(C_cb0[111]).xxxx);r3.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r3).xyzx)+(-((C_cb0[99]).xyzx));r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((v3).zzzz,(r3).xyzx,(C_cb0[99]).xyzx);r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r3).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=sourceMax((r3).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r3).xyzx)*(uintBitsToFloat(uvec4(0x40010415u,0x4021e97du,0x40400000u,0x00000000u)));r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=sourceMax((r4).yyyy,(r4).xxxx);r2.w=nativeValue38.w;
vec4 nativeValue39=sourceMax((r4).zzzz,(r2).wwww);r2.w=nativeValue39.w;
vec4 nativeValue40=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r2.w=nativeValue40.w;
vec4 nativeValue41=log2((r2).wwww);r2.w=nativeValue41.w;
vec4 nativeValue42=floor((r2).wwww);r2.w=nativeValue42.w;
vec4 nativeValue43=((r2).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue43.z;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r2.w=nativeValue44.w;
vec4 nativeValue45=exp2((r4).zzzz);r3.w=nativeValue45.w;
vec4 nativeValue46=((r3).wwww)*((C_cb3[6]).xyzx);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((C_cb3[0]).xyzx)/((r5).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=floor((r6).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma(-((r6).xyzx),(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)/((r3).wwww);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue53.xy;
vec4 nativeValue54=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue55.z;
vec4 nativeValue56=((r2).xyxx)*((C_cb3[2]).xyxx);r4.xy=nativeValue56.xy;
vec4 nativeValue57=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r4.w=nativeValue57.w;
vec4 nativeValue58=((r4).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=(C_cb8[4]).zwzz;r4.xy=nativeValue60.xy;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue61.z;
vec4 nativeValue62=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=textureLod(C_t16_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=textureLod(C_t17_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=textureLod(C_t18_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue66.w;
vec4 nativeValue67=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r2.w=nativeValue68.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue69=textureLod(C_t16_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=textureLod(C_t17_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=textureLod(C_t18_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue77.xyzw;
}
vec4 nativeValue78=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue78.w;
vec4 nativeValue79=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue79.x;
vec4 nativeValue80=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue80.y;
vec4 nativeValue81=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue81.z;
vec4 nativeValue82=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue82.xyz;
vec4 nativeValue83=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue83.w;
vec4 nativeValue84=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue84.w;
vec4 nativeValue85=log2((r1).wwww);r1.w=nativeValue85.w;
vec4 nativeValue86=((r1).wwww)*((C_cb0[121]).xxxx);r1.w=nativeValue86.w;
vec4 nativeValue87=exp2((r1).wwww);r1.w=nativeValue87.w;
vec4 nativeValue88=textureLod(C_t19_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue88.x;
vec4 nativeValue89=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue89.x;
vec4 nativeValue90=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue90.w;
vec4 nativeValue91=sourceSat(vec4(dot(((C_cb0[119]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue91.x;
vec4 nativeValue92=((r1).wwww)*((C_cb0[118]).xxyz);r1.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue93.yzw;
vec4 nativeValue94=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r1).xyzx)*((r3).xyzx);r1.xyz=nativeValue96.xyz;
vec4 nativeValue97=sourceSat((v0).zzzz);r0.w=nativeValue97.w;
vec4 nativeValue98=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue99.w;
vec4 nativeValue100=sqrt((r1).wwww);r1.w=nativeValue100.w;
vec4 nativeValue101=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue101.x;
vec4 nativeValue102=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue102.x;
vec4 nativeValue103=sqrt((r2).xxxx);r0.z=nativeValue103.z;
vec4 nativeValue104=textureLod(C_t21_s4,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue104.z;
vec4 nativeValue105=textureLod(C_t20_s4,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=sourceSat(fma((r1).wwww,(C_cb0[125]).xxxx,(C_cb0[125]).yyyy));r0.z=nativeValue108.z;
vec4 nativeValue109=texture(C_t11_s3,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=texture(C_t13_s3,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r3).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r3).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue118.xyz;
vec4 nativeValue119=(r0).wwww;o0.w=nativeValue119.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
