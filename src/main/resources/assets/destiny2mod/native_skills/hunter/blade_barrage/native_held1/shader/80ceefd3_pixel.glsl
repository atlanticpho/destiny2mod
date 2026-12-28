#version 430
uniform vec4 C_cb0[23];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t1_s3;
uniform sampler2D C_t2_s4;
uniform sampler2D C_t0_s3;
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
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(-((C_cb0[13]).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v3).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[12]).xxxx,(r0).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((v3).xxxy,(C_cb0[14]).xxxy,(C_cb0[14]).zzzw);r0.zw=nativeValue5.zw;
vec4 nativeValue6=texture(C_t1_s3,((r0).zwzz).xy).zwxy;r0.zw=nativeValue6.zw;
vec4 nativeValue7=((r0).zzzw)+(-((C_cb0[15]).xxxy));r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma((r0).zwzz,(C_cb0[12]).xxxx,(r0).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t2_s4,((r0).xyxx).xy).xyzw;r0.x=nativeValue9.x;
vec4 nativeValue10=sourceSat(fma((r0).xxxx,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.x=nativeValue10.x;
vec4 nativeValue11=fma((v3).xxyx,(C_cb0[8]).xxyx,(C_cb0[8]).zzwz);r0.yz=nativeValue11.yz;
vec4 nativeValue12=texture(C_t0_s3,((r0).yzyy).xy).yxzw;r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat(fma((r0).yyyy,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue14.x;
vec4 nativeValue15=((v3).yyyy)+((C_cb0[17]).zzzz);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((C_cb0[17]).yyyy,abs((r0).yyyy),(C_cb0[17]).xxxx));r0.y=nativeValue16.y;
vec4 nativeValue17=((v3).xxxx)+((C_cb0[18]).zzzz);r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat(fma((C_cb0[18]).yyyy,abs((r0).zzzz),(C_cb0[18]).xxxx));r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((C_cb0[19]).xyzw);r1.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r0).xxxx)*((r1).xyzw);r0.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=(-((v4).xyzx))+((C_cb12[14]).xyzx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue23.w;
vec4 nativeValue24=inversesqrt((r1).wwww);r1.w=nativeValue24.w;
vec4 nativeValue25=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=mix(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),notEqual(floatBitsToUint((v6).xxxx),uvec4(0u)));r1.w=nativeValue26.w;
vec4 nativeValue27=((r1).wwww)*((v0).xyzx);r2.xyz=nativeValue27.xyz;
vec4 nativeValue28=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r1.x=nativeValue28.x;
vec4 nativeValue29=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((r1).xxxx,(C_cb0[21]).xxxx,(C_cb0[21]).yyyy));r1.x=nativeValue30.x;
vec4 nativeValue31=((r0).xyzw)*((r1).xxxx);r0.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r0).xyzx)*((C_cb0[22]).xxxx);r0.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue38.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[7]).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue41.yzw;
vec4 nativeValue42=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue42.y;
vec4 nativeValue43=sqrt((r1).yyyy);r1.y=nativeValue43.y;
vec4 nativeValue44=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue45.x;
vec4 nativeValue46=sqrt((r1).xxxx);r2.x=nativeValue46.x;
vec4 nativeValue47=((r1).wwww)/((r1).yyyy);r1.x=nativeValue47.x;
vec4 nativeValue48=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue48.y;
vec4 nativeValue49=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue49.y;
vec4 nativeValue50=sqrt((r1).yyyy);r3.z=nativeValue50.z;
vec4 nativeValue51=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue51.y;
vec4 nativeValue52=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue53.xyz;
vec4 nativeValue54=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue54.xy;
vec4 nativeValue55=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue55.x;
vec4 nativeValue56=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue56.y;
vec4 nativeValue57=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue58.x;
vec4 nativeValue59=((r0).wwww)*((r1).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue61.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;v6.x=(uintBitsToFloat(uvec4(gl_FrontFacing?0xffffffffu:0u))).x;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
