#version 430
uniform vec4 C_cb0[133];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=fract((r0).zzzz);r0.x=nativeValue13.x;
vec4 nativeValue14=fma((r0).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3ecee632u,0x3f4816f0u,0x00000000u,0x00000000u)));r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t0_s1,((r0).xyxx).xy).yzxw;r0.z=nativeValue15.z;
vec4 nativeValue16=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue16.xy;
vec4 nativeValue17=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue17.xy;
vec4 nativeValue18=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue18.xy;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue19.zw;
vec4 nativeValue20=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=texture(C_t2_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue23.x;
vec4 nativeValue24=log2((r1).xxxx);r1.x=nativeValue24.x;
vec4 nativeValue25=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue25.x;
vec4 nativeValue26=exp2((r1).xxxx);r1.x=nativeValue26.x;
vec4 nativeValue27=fma((r1).xxxx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),(v0).wwww);r1.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(fma((r1).xxxx,(C_cb0[132]).xxxx,uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r1.x=nativeValue28.x;
vec4 nativeValue29=((r1).yyyy)+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.y=nativeValue29.y;
vec4 nativeValue30=((r0).wwww)+(-((r1).yyyy));r0.w=nativeValue30.w;
vec4 nativeValue31=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3fb6b50bu,0x00000000u,0x00000000u)));r0.xy=nativeValue32.xy;
vec4 nativeValue33=texture(C_t1_s2,((r0).zyzz).xy).wxyz;r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r1).xxxx)*((r0).yyzw);r1.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r0).yzwy)*(uintBitsToFloat(uvec4(0x425f3a5eu,0x41398000u,0x42113958u,0x00000000u)));r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=sourceSat(((r1).xxxx)*((v0).zzzz));r2.w=nativeValue39.w;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue42.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue43=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue43.y;
vec4 nativeValue44=inversesqrt((r0).yyyy);r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue46.x;
vec4 nativeValue47=inversesqrt((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue49.y;
vec4 nativeValue50=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue50.y;
vec4 nativeValue51=(-((r0).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue51.xy;
vec4 nativeValue52=log2((r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=((r0).yyyy)*((C_cb0[112]).xxxx);r0.y=nativeValue53.y;
vec4 nativeValue54=exp2((r0).yyyy);r0.y=nativeValue54.y;
vec4 nativeValue55=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue55.z;
vec4 nativeValue56=fma((C_cb0[113]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0ec3fe4u,0xc0ec3fe4u,0xc0ec3fe4u,0xc0ec3fe4u)),uintBitsToFloat(uvec4(0x3f7fe7d1u,0x3f7fe7d1u,0x3f7fe7d1u,0x3f7fe7d1u))));r0.y=nativeValue58.y;
vec4 nativeValue59=(-((r0).yyyy))+((C_cb0[109]).xyzw);r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r0).xxxx)*((r1).wwww);r0.x=nativeValue61.x;
vec4 nativeValue62=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue66.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
