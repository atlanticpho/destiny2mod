#version 430
uniform vec4 C_cb0[10];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s3;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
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
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v3).zzzz,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v3).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xyxx)*(uintBitsToFloat(uvec4(0x40400000u,0x3e800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue6.z;
vec4 nativeValue7=inversesqrt((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue9.z;
vec4 nativeValue10=inversesqrt((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((v2).xyzx);r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=sourceSat(fma((r0).zzzz,(v3).xxxx,(v3).yyyy));r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f8c59d1u,0x3f8c59d1u,0x3f8c59d1u,0x3f8c59d1u)),uintBitsToFloat(uvec4(0xbdc59d13u,0xbdc59d13u,0xbdc59d13u,0xbdc59d13u))));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*((r0).wwww);r0.z=nativeValue16.z;
vec4 nativeValue17=texture(C_t0_s1,((v0).xyxx).xy).yzwx;r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).zzzz)*((r0).wwww);r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3ead0e57u,0x3ead0e57u,0x3ead0e57u,0x3ead0e57u)),uintBitsToFloat(uvec4(0x3efef9dbu,0x3efef9dbu,0x3efef9dbu,0x3efef9dbu)));r0.w=nativeValue19.w;
vec4 nativeValue20=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e343957u,0x3e343957u,0x3e343957u,0x3e343957u)),(v0).wwww);r1.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(((r0).zzzz)*((v4).wwww));r0.z=nativeValue21.z;
vec4 nativeValue22=((r1).xxxx)+(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r1.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue23.zw;
vec4 nativeValue24=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue24.xy;
vec4 nativeValue25=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue25.yz;
vec4 nativeValue26=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue26.xy;
vec4 nativeValue27=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue27.y;
vec4 nativeValue28=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue28.y;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(((r1).xxxx)/((r0).wwww));r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)+((v3).wwww);r0.y=nativeValue33.y;
vec4 nativeValue34=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue34.w;
vec4 nativeValue35=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r0).zzzz)*((r1).xyzx);r2.xyz=nativeValue39.xyz;
vec4 nativeValue40=sourceSat(((r0).zzzz)*((v0).zzzz));r0.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r0.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue43.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue44=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue44.y;
vec4 nativeValue45=sqrt((r0).yyyy);r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue46.y;
vec4 nativeValue47=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue47.y;
vec4 nativeValue48=sqrt((r0).yyyy);r3.z=nativeValue48.z;
vec4 nativeValue49=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue49.y;
vec4 nativeValue50=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue50.z;
vec4 nativeValue51=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue51.z;
vec4 nativeValue52=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue52.y;
vec4 nativeValue53=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).wwww)*((r0).xxxx);r0.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue55.x;
vec4 nativeValue56=(v1).wwww;r2.yz=nativeValue56.yz;
vec4 nativeValue57=((r1).xxyz)*((r2).xxyz);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=(v1).wwww;r1.x=nativeValue58.x;
vec4 nativeValue59=(C_cb13[1]).wwww;r1.yz=nativeValue59.yz;
vec4 nativeValue60=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r0).yyyy)*((C_cb13[1]).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=((r0).zzzw)*((C_cb8[7]).yyyz);r0.zw=nativeValue63.zw;
vec4 nativeValue64=((r0).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x3e932b77u,0x3d97fd82u,0x00000000u)));r1.yz=nativeValue64.yz;
vec4 nativeValue65=((r0).yyyy)*((C_cb8[7]).xxxx);r1.x=nativeValue65.x;
vec4 nativeValue66=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue67.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
