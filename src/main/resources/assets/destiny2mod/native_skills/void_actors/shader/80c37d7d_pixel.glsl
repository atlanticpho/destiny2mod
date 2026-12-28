#version 430
uniform vec4 C_cb0[22];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t3_s3;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t20_s1;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t15_s2;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue0=mix(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),notEqual(floatBitsToUint((v6).xxxx),uvec4(0u)));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)*((v0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=(-((v4).xyzx))+((C_cb12[14]).xyzx);r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r1.w=nativeValue4.w;
vec4 nativeValue5=sqrt((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=sourceSat(fma((r0).wwww,(C_cb0[18]).xxxx,(C_cb0[18]).yyyy));r0.w=nativeValue6.w;
vec4 nativeValue7=((r1).wwww)*((r1).xyzx);r2.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r1.x=nativeValue8.x;
vec4 nativeValue9=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=sourceSat(fma((r0).xxxx,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r0.x=nativeValue11.x;
vec4 nativeValue12=((r0).xxxx)*((r0).wwww);r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue13.zw;
vec4 nativeValue14=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue14.xy;
vec4 nativeValue15=((r3).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue15.yz;
vec4 nativeValue16=intBitsToFloat(sourceFtoi((r0).yzyy));r2.xy=nativeValue16.xy;
vec4 nativeValue17=sourceLoad_t0(floatBitsToUint((r2).xyzw)).yxzw;r0.y=nativeValue17.y;
vec4 nativeValue18=fma((r0).yyyy,(C_cb0[1]).yyyy,(C_cb0[1]).xxxx);r0.y=nativeValue18.y;
vec4 nativeValue19=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=(-(abs((r1).xxxx)))+((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=sourceSat(fma((r0).yyyy,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r1.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue22.y;
vec4 nativeValue23=texture(C_t3_s3,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).yzwy)*((C_cb0[17]).xyzx);r1.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((v3).yyyy)+((C_cb0[14]).zzzz);r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat(fma((C_cb0[14]).yyyy,abs((r0).yyyy),(C_cb0[14]).xxxx));r0.y=nativeValue26.y;
vec4 nativeValue27=((v3).xxxx)+((C_cb0[15]).zzzz);r0.z=nativeValue27.z;
vec4 nativeValue28=sourceSat(fma((C_cb0[15]).yyyy,abs((r0).zzzz),(C_cb0[15]).xxxx));r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=((r1).xyzw)*((r0).yyyy);r1.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r0).xxxx)*((r1).xyzw);r0.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((v3).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue32.xy;
vec4 nativeValue33=texture(C_t1_s3,((r1).xyxx).xy).xyzw;r1.xy=nativeValue33.xy;
vec4 nativeValue34=((r1).xyxx)+(-((C_cb0[11]).xyxx));r1.xy=nativeValue34.xy;
vec4 nativeValue35=fma((r1).xyxx,(C_cb0[10]).xxxx,(v3).xyxx);r1.xy=nativeValue35.xy;
vec4 nativeValue36=fma((r1).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r1.xy=nativeValue36.xy;
vec4 nativeValue37=texture(C_t2_s3,((r1).xyxx).xy).xyzw;r1.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=sourceSat(fma((r1).xyzw,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy));r1.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r0).xyzx)*((C_cb0[20]).xxxx);r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).wwww)*((C_cb0[21]).xxxx);r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue47.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue48=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r1.x=nativeValue48.x;
vec4 nativeValue49=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue50.yzw;
vec4 nativeValue51=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue51.y;
vec4 nativeValue52=sqrt((r1).yyyy);r1.y=nativeValue52.y;
vec4 nativeValue53=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.z=nativeValue53.z;
vec4 nativeValue54=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue54.z;
vec4 nativeValue55=sqrt((r1).zzzz);r3.z=nativeValue55.z;
vec4 nativeValue56=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue56.z;
vec4 nativeValue57=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=((r0).wwww)*((r1).xxxx);r0.w=nativeValue58.w;
vec4 nativeValue59=((r1).wwww)/((r1).yyyy);r1.x=nativeValue59.x;
vec4 nativeValue60=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue60.y;
vec4 nativeValue61=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue62.x;
vec4 nativeValue63=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue63.x;
vec4 nativeValue64=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue64.x;
vec4 nativeValue65=sqrt((r1).xxxx);r2.x=nativeValue65.x;
vec4 nativeValue66=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue69.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;v6.x=(uintBitsToFloat(uvec4(gl_FrontFacing?0xffffffffu:0u))).x;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
