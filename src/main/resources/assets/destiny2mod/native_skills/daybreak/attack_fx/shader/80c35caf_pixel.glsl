#version 430
uniform vec4 C_cb0[112];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t3_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbe800000u,0x00000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=sourceSat(fma((r0).xxxx,(v1).wwww,uintBitsToFloat(uvec4(0xbe90e560u,0xbe90e560u,0xbe90e560u,0xbe90e560u))));r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue3.y;
vec4 nativeValue4=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue4.w;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue5.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue6=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=inversesqrt((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue9.w;
vec4 nativeValue10=inversesqrt((r0).wwww);r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue12.x;
vec4 nativeValue13=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue13.x;
vec4 nativeValue14=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue14.x;
vec4 nativeValue15=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xbfd6c87au,0xbfd6c87au,0xbfd6c87au,0xbfd6c87au)),uintBitsToFloat(uvec4(0x3fcd292cu,0x3fcd292cu,0x3fcd292cu,0x3fcd292cu))));r0.x=nativeValue16.x;
vec4 nativeValue17=(-((r0).xxxx))+((C_cb0[106]).xyzw);r0.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r2.xy=nativeValue18.xy;
vec4 nativeValue19=texture(C_t3_s3,((r2).xyxx).xy).xyzw;r2.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r2).xyxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u)),(v0).xyxx);r2.xy=nativeValue20.xy;
vec4 nativeValue21=((r2).xyxx)+(uintBitsToFloat(uvec4(0xbe000000u,0xbe000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue21.xy;
vec4 nativeValue22=fma((r2).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r2.xy=nativeValue22.xy;
vec4 nativeValue23=texture(C_t0_s3,((r2).xyxx).xy).yzxw;r2.z=nativeValue23.z;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue24.zw;
vec4 nativeValue25=((v3).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue25.xy;
vec4 nativeValue26=((r4).xyxx)*((C_cb12[12]).xyxx);r5.xy=nativeValue26.xy;
vec4 nativeValue27=intBitsToFloat(sourceFtoi((r5).xyxx));r3.xy=nativeValue27.xy;
vec4 nativeValue28=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzwx;r2.w=nativeValue28.w;
vec4 nativeValue29=fma((r2).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r2.w=nativeValue29.w;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).wwww);r2.w=nativeValue30.w;
vec4 nativeValue31=((r2).wwww)+(-((v0).wwww));r2.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(((r2).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r2.w=nativeValue32.w;
vec4 nativeValue33=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3fbdf3b6u,0x00000000u,0x00000000u)));r2.xy=nativeValue33.xy;
vec4 nativeValue34=texture(C_t1_s4,((r2).zyzz).xy).wxyz;r2.yzw=nativeValue34.yzw;
vec4 nativeValue35=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue35.x;
vec4 nativeValue36=((r2).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r2.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r2).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r2.yzw=nativeValue37.yzw;
vec4 nativeValue38=sourceMax((r2).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r2).yyzw)*((C_cb0[14]).xxyz);r2.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r2).yzwy)*((C_cb0[17]).xxxx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r2).xxxx)*((r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue46.x;
vec4 nativeValue47=sqrt((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue48.y;
vec4 nativeValue49=sourceSat(fma((r1).xxxx,(C_cb0[111]).xxxx,(C_cb0[111]).yyyy));r1.x=nativeValue49.x;
vec4 nativeValue50=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r1).yyyy);r4.z=nativeValue51.z;
vec4 nativeValue52=textureLod(C_t21_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue52.y;
vec4 nativeValue53=textureLod(C_t20_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r0).xyzx,(r2).wwww,(r2).xyzx);r0.xyz=nativeValue56.xyz;
vec4 nativeValue57=texture(C_t11_s1,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=texture(C_t13_s1,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue64.xyz;
vec4 nativeValue65=(r0).wwww;o0.w=nativeValue65.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
