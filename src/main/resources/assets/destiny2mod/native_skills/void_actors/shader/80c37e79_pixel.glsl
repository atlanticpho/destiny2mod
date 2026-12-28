#version 430
uniform vec4 C_cb0[19];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler3D C_t0_s3;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
uniform sampler2D C_t10_load;uniform int C_t10_mipCount;uniform vec4 C_t10_outOfBounds;
vec4 sourceLoad_t10(uvec4 address){if(address.w>=uint(C_t10_mipCount))return C_t10_outOfBounds;ivec2 extent=textureSize(C_t10_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t10_outOfBounds;return texelFetch(C_t10_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue0=((v3).xyxx)*((C_cb0[5]).xyxx);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((C_cb0[4]).xxxx)*((C_cb0[5]).zzzz);r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).xyzx)+((C_cb0[6]).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=texture(C_t0_s3,((r0).xyzx).xyz).xyzw;r0.x=nativeValue3.x;
vec4 nativeValue4=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue5.x;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue6.zw;
vec4 nativeValue7=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue7.xy;
vec4 nativeValue8=((r2).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue8.yz;
vec4 nativeValue9=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue9.xy;
vec4 nativeValue10=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue10.y;
vec4 nativeValue11=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue11.y;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=(-((v4).xyzx))+((C_cb12[14]).xyzx);r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=vec4(dot(((r1).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r0.z=nativeValue14.z;
vec4 nativeValue15=(-(abs((r0).zzzz)))+((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r0).yyyy,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy));r0.y=nativeValue16.y;
vec4 nativeValue17=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue17.z;
vec4 nativeValue18=sqrt((r0).zzzz);r0.w=nativeValue18.w;
vec4 nativeValue19=inversesqrt((r0).zzzz);r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).zzzz)*((r1).xyzx);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=sourceSat(fma((r0).wwww,(C_cb0[10]).xxxx,(C_cb0[10]).yyyy));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat(fma((r0).zzzz,(C_cb0[8]).xxxx,(C_cb0[8]).yyyy));r0.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r0).zzzz,(C_cb0[7]).xxxx,(C_cb0[7]).yyyy));r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).wwww)*((r0).wwww);r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).yyyy)*((r0).wwww);r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue29.y;
vec4 nativeValue30=fma((C_cb0[12]).xyzw,(r0).yyyy,(C_cb0[11]).xyzw);r1.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=vec4(dot(((v3).xyxx).xy,((C_cb0[16]).xyxx).xy));r0.y=nativeValue31.y;
vec4 nativeValue32=sourceSat(((r0).yyyy)+((C_cb0[16]).zzzz));r0.y=nativeValue32.y;
vec4 nativeValue33=fma((C_cb0[14]).xyzw,(r0).yyyy,(C_cb0[13]).xyzw);r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r1).xyzw)*((r3).xyzw);r1.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r0).xxxx)*((r1).xyzw);r0.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=fma((C_cb0[3]).xxxx,(r0).wwww,uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.x=nativeValue36.x;
vec4 nativeValue37=((r0).xyzw)*((C_cb0[3]).xxxx);r0.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue38.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue39=((r0).xyzx)*((C_cb0[17]).xxxx);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).wwww)*((C_cb0[18]).xxxx);r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=((v4).xyzx)+(-((C_cb12[14]).xyzx));r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.x=nativeValue44.x;
vec4 nativeValue45=sqrt((r1).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue46.y;
vec4 nativeValue47=sourceSat(fma((r1).xxxx,(C_cb0[2]).xxxx,(C_cb0[2]).yyyy));r1.x=nativeValue47.x;
vec4 nativeValue48=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue48.y;
vec4 nativeValue49=sqrt((r1).yyyy);r2.z=nativeValue49.z;
vec4 nativeValue50=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue50.y;
vec4 nativeValue51=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r0).xyzx,(r3).wwww,(r3).xyzx);r0.xyz=nativeValue54.xyz;
vec4 nativeValue55=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue62.xyz;
vec4 nativeValue63=(r0).wwww;o0.w=nativeValue63.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
