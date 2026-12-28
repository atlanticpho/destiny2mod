#version 430
uniform vec4 C_cb0[28];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t2_s4;
uniform sampler2D C_t1_s4;
uniform sampler2D C_t15_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;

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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v3).xyxx)+(-((C_cb0[16]).xyxx));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.x=nativeValue7.x;
vec4 nativeValue8=log2((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)*((C_cb0[15]).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=exp2((r0).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue11.xy;
vec4 nativeValue12=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=fract((r0).zzzz);r0.x=nativeValue16.x;
vec4 nativeValue17=fma((r0).xxxy,(C_cb0[17]).xxxy,(C_cb0[17]).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=fma((r0).xyxx,(C_cb0[19]).xyxx,(C_cb0[19]).zwzz);r0.xy=nativeValue18.xy;
vec4 nativeValue19=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue19.xy;
vec4 nativeValue20=texture(C_t0_s3,((r0).zwzz).xy).zwxy;r0.zw=nativeValue20.zw;
vec4 nativeValue21=((v3).xyxx)+(-((C_cb0[8]).xyxx));r1.xy=nativeValue21.xy;
vec4 nativeValue22=(-(abs((r1).yyyy)))+(abs((r1).xxxx));r1.z=nativeValue22.z;
vec4 nativeValue23=(abs((r1).yyyy))+(abs((r1).xxxx));r1.w=nativeValue23.w;
vec4 nativeValue24=((r1).zzzz)/((r1).wwww);r1.z=nativeValue24.z;
vec4 nativeValue25=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue25.z;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xyxx))*0xffffffffu);r2.xy=nativeValue26.xy;
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan((r1).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.zw=nativeValue27.zw;
vec4 nativeValue28=vec4(dot((abs((r1).xyxx)).xy,(abs((r1).xyxx)).xy));r1.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r2).xyxx)))+(floatBitsToUint((r2).zwzz)));r2.xy=nativeValue29.xy;
vec4 nativeValue30=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).xyxx))));r2.xy=nativeValue30.xy;
vec4 nativeValue31=fma((r1).zzzz,(r2).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.z=nativeValue31.z;
vec4 nativeValue32=((r1).zzzz)*((r2).xxxx);r1.z=nativeValue32.z;
vec4 nativeValue33=((r1).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r1.z=nativeValue33.z;
vec4 nativeValue34=fract((r1).zzzz);r1.y=nativeValue34.y;
vec4 nativeValue35=fma((r1).xxxy,(C_cb0[14]).xxxy,(C_cb0[14]).zzzw);r1.zw=nativeValue35.zw;
vec4 nativeValue36=fma((r1).xyxx,(C_cb0[22]).xyxx,(C_cb0[22]).zwzz);r2.xy=nativeValue36.xy;
vec4 nativeValue37=((r1).xxxx)+((C_cb0[9]).zzzz);r1.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(fma((C_cb0[9]).yyyy,abs((r1).xxxx),(C_cb0[9]).xxxx));r1.x=nativeValue38.x;
vec4 nativeValue39=log2((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=((r1).xxxx)*((C_cb0[10]).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=exp2((r1).xxxx);r1.x=nativeValue41.x;
vec4 nativeValue42=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue42.x;
vec4 nativeValue43=fma((C_cb0[12]).xyzw,(r1).xxxx,(C_cb0[11]).xyzw);r3.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r3).xyzw)*((C_cb0[13]).xyzw);r3.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=fma((r0).xyxx,(C_cb0[23]).xyxx,(r2).xyxx);r1.xy=nativeValue45.xy;
vec4 nativeValue46=((r1).xyxx)+((C_cb0[23]).zwzz);r1.xy=nativeValue46.xy;
vec4 nativeValue47=texture(C_t2_s4,((r1).xyxx).xy).xyzw;r1.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(fma((r1).xxxx,(C_cb0[24]).xxxx,(C_cb0[24]).yyyy));r1.x=nativeValue48.x;
vec4 nativeValue49=fma((r0).zzzw,(C_cb0[18]).xxxy,(r1).zzzw);r0.zw=nativeValue49.zw;
vec4 nativeValue50=((r0).zzzw)+((C_cb0[18]).zzzw);r0.zw=nativeValue50.zw;
vec4 nativeValue51=fma((r0).xyxx,(C_cb0[20]).xyxx,(r0).zwzz);r0.xy=nativeValue51.xy;
vec4 nativeValue52=((r0).xyxx)+((C_cb0[20]).zwzz);r0.xy=nativeValue52.xy;
vec4 nativeValue53=texture(C_t1_s4,((r0).xyxx).xy).xyzw;r0.x=nativeValue53.x;
vec4 nativeValue54=sourceSat(fma((r0).xxxx,(C_cb0[21]).xxxx,(C_cb0[21]).yyyy));r0.x=nativeValue54.x;
vec4 nativeValue55=fma((r1).xxxx,(C_cb0[25]).xyzw,(r0).xxxx);r0.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r0).xyzw)*((r3).xyzw);r0.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r0).xyzx)*((C_cb0[26]).xxxx);r0.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r0).wwww)*((C_cb0[27]).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue64.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue65=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[7]).xxxx);r1.x=nativeValue65.x;
vec4 nativeValue66=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue66.x;
vec4 nativeValue67=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue67.yzw;
vec4 nativeValue68=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue68.y;
vec4 nativeValue69=sqrt((r1).yyyy);r1.y=nativeValue69.y;
vec4 nativeValue70=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue70.x;
vec4 nativeValue71=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue71.x;
vec4 nativeValue72=sqrt((r1).xxxx);r2.x=nativeValue72.x;
vec4 nativeValue73=((r1).wwww)/((r1).yyyy);r1.x=nativeValue73.x;
vec4 nativeValue74=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue74.y;
vec4 nativeValue75=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue75.y;
vec4 nativeValue76=sqrt((r1).yyyy);r3.z=nativeValue76.z;
vec4 nativeValue77=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue77.y;
vec4 nativeValue78=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue79.xyz;
vec4 nativeValue80=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue80.xy;
vec4 nativeValue81=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue81.x;
vec4 nativeValue82=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue82.y;
vec4 nativeValue83=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue83.y;
vec4 nativeValue84=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue84.x;
vec4 nativeValue85=((r0).wwww)*((r1).xxxx);r0.w=nativeValue85.w;
vec4 nativeValue86=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue87.w;
return;
}

in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
