#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s4;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s3,((r0).xyxx).xy).xywz;r0.xz=nativeValue5.xz;
vec4 nativeValue6=sourceSat(((r0).zzzz)*((v3).yyyy));r0.z=nativeValue6.z;
vec4 nativeValue7=((r0).zzzz)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue7.w;
vec4 nativeValue8=sourceSat(((r0).zzzz)*((v0).zzzz));r1.w=nativeValue8.w;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue9.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue10=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue10.z;
vec4 nativeValue11=inversesqrt((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*((v1).xyzx);r2.xyz=nativeValue12.xyz;
vec4 nativeValue13=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue13.z;
vec4 nativeValue14=inversesqrt((r0).zzzz);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*((v2).xyzx);r3.xyz=nativeValue15.xyz;
vec4 nativeValue16=vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceMin(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue18.z;
vec4 nativeValue19=fma(-((r0).zzzz),(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc1f20eb7u,0xc1f20eb7u,0xc1f20eb7u,0xc1f20eb7u)),uintBitsToFloat(uvec4(0x41f20eb7u,0x41f20eb7u,0x41f20eb7u,0x41f20eb7u)));r0.z=nativeValue20.z;
vec4 nativeValue21=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue21.z;
vec4 nativeValue22=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbdeaec8du,0xbd9647bbu,0xbf7f164cu,0xbf800000u)),(C_cb0[109]).xyzw);r2.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue23.zw;
vec4 nativeValue24=((v4).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue24.xy;
vec4 nativeValue25=((r4).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue25.zw;
vec4 nativeValue26=intBitsToFloat(sourceFtoi((r0).zwzz));r3.xy=nativeValue26.xy;
vec4 nativeValue27=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzxw;r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue28.z;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue30.z;
vec4 nativeValue31=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u))));r0.z=nativeValue31.z;
vec4 nativeValue32=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).zzzz)+((v3).xxxx);r0.y=nativeValue33.y;
vec4 nativeValue34=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue34.z;
vec4 nativeValue35=texture(C_t1_s4,((r0).xyxx).xy).xywz;r0.xyw=nativeValue35.xyw;
vec4 nativeValue36=((r0).xyxw)+(uintBitsToFloat(uvec4(0xbe0867d0u,0xbe0867d0u,0x00000000u,0xbe0867d0u)));r0.xyw=nativeValue36.xyw;
vec4 nativeValue37=((r0).xyxw)*(uintBitsToFloat(uvec4(0x3f93abc9u,0x3f93abc9u,0x00000000u,0x3f93abc9u)));r0.xyw=nativeValue37.xyw;
vec4 nativeValue38=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue38.xyw;
vec4 nativeValue39=((r0).xywx)*(uintBitsToFloat(uvec4(0x437a0000u,0x437a0000u,0x437a0000u,0x00000000u)));r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r1).xyxz)*((C_cb13[1]).wwww);r0.xyw=nativeValue41.xyw;
vec4 nativeValue42=((r0).zzzz)*((r1).wwww);r0.z=nativeValue42.z;
vec4 nativeValue43=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue43.xyw;
vec4 nativeValue44=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue44.xyw;
vec4 nativeValue45=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue45.x;
vec4 nativeValue46=sqrt((r1).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue47.y;
vec4 nativeValue48=sourceSat(fma((r1).xxxx,(C_cb0[116]).xxxx,(C_cb0[116]).yyyy));r1.x=nativeValue48.x;
vec4 nativeValue49=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue49.y;
vec4 nativeValue50=sqrt((r1).yyyy);r4.z=nativeValue50.z;
vec4 nativeValue51=textureLod(C_t21_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue51.y;
vec4 nativeValue52=textureLod(C_t20_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r0).xyxw,(r2).wwww,(r2).xyxz);r0.xyw=nativeValue55.xyw;
vec4 nativeValue56=texture(C_t11_s1,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=texture(C_t13_s1,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r1).xyxz,(C_cb13[1]).xxxx,(r0).xyxw);r0.xyw=nativeValue62.xyw;
vec4 nativeValue63=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue63.xyz;
vec4 nativeValue64=(r0).zzzz;o0.w=nativeValue64.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xy=(Native_TEXCOORD3).xy;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
