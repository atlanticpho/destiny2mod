#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[24];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[5];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s2;
uniform sampler2D C_t4_s3;
uniform sampler3D C_t5_s2;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}
uniform sampler2D C_t6_load;uniform int C_t6_mipCount;uniform vec4 C_t6_outOfBounds;
vec4 sourceLoad_t6(uvec4 address){if(address.w>=uint(C_t6_mipCount))return C_t6_outOfBounds;ivec2 extent=textureSize(C_t6_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t6_outOfBounds;return texelFetch(C_t6_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v7).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)*((C_cb12[12]).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=intBitsToFloat(sourceFtoi((r0).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue3.zw;
vec4 nativeValue4=sourceLoad_t0(floatBitsToUint((r0).xyww)).xyzw;r1.x=nativeValue4.x;
vec4 nativeValue5=fma((r1).xxxx,(C_cb9[4]).yyyy,(C_cb9[4]).xxxx);r1.x=nativeValue5.x;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue6.x;
vec4 nativeValue7=((r1).xxxx)/((v6).wwww);r1.x=nativeValue7.x;
vec4 nativeValue8=(-((v1).xxyz))+((v6).xxyz);r1.yzw=nativeValue8.yzw;
vec4 nativeValue9=fma((r1).xxxx,(r1).yzwy,(v1).xyzx);r1.xyz=nativeValue9.xyz;
vec4 nativeValue10=(-(abs((r1).xyzx)))+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue10.xyz;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r2).yyyy))|(floatBitsToUint((r2).xxxx)));r1.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r2).zzzz))|(floatBitsToUint((r1).wwww)));r1.w=nativeValue13.w;
if(floatBitsToUint((r1).wwww).x!=0u)discard;
vec4 nativeValue14=((r1).xyxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue14.xy;
vec4 nativeValue15=sourceLoad_t6(floatBitsToUint((r0).xyzw)).xyzw;r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((r0).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue17.w;
vec4 nativeValue18=sqrt((r0).wwww);r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=dFdxCoarse((r1).xyxx);r2.xy=nativeValue20.xy;
vec4 nativeValue21=dFdyCoarse((r1).xxxy);r2.zw=nativeValue21.zw;
vec4 nativeValue22=vec4(dot(((r2).xzxx).xy,((r2).xzxx).xy));r0.w=nativeValue22.w;
vec4 nativeValue23=sqrt((r0).wwww);r3.x=nativeValue23.x;
vec4 nativeValue24=vec4(dot(((r2).ywyy).xy,((r2).ywyy).xy));r0.w=nativeValue24.w;
vec4 nativeValue25=sqrt((r0).wwww);r3.y=nativeValue25.y;
vec4 nativeValue26=((r1).xyxx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x00000000u,0x00000000u)));r2.xy=nativeValue26.xy;
vec4 nativeValue27=fract((r2).xyxx);r2.xy=nativeValue27.xy;
vec4 nativeValue28=((r2).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue28.xy;
vec4 nativeValue29=fma(abs((r2).xyxx),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue29.xy;
vec4 nativeValue30=((r2).xyxx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x00000000u,0x00000000u)));r2.xy=nativeValue30.xy;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ba3d70au,0x3ba3d70au)))/((r3).xxxy);r2.zw=nativeValue31.zw;
vec4 nativeValue32=sourceSat(fma((r2).xyxx,(r2).zwzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u))));r2.xy=nativeValue32.xy;
vec4 nativeValue33=(-((r2).yyyy))+((r2).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=(-((C_cb0[2]).wwww))+((C_cb0[3]).wwww);r1.w=nativeValue34.w;
vec4 nativeValue35=fma(abs((r0).wwww),(r1).wwww,(C_cb0[2]).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.w=nativeValue36.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue37=fma((r1).xyxx,(C_cb0[0]).xyxx,(C_cb0[0]).zwzz);r2.xy=nativeValue37.xy;
vec4 nativeValue38=texture(C_t2_s1,((r2).xyxx).xy).yzwx;r0.w=nativeValue38.w;
vec4 nativeValue39=fma((r1).xyxx,(C_cb0[1]).xyxx,(C_cb0[1]).zwzz);r2.xy=nativeValue39.xy;
vec4 nativeValue40=texture(C_t3_s2,((r2).xyxx).xy).yzwx;r1.w=nativeValue40.w;
vec4 nativeValue41=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue41.w;
vec4 nativeValue42=fma((C_cb0[4]).yyyy,(r1).wwww,(C_cb0[4]).xxxx);r1.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)*((r1).wwww);r1.w=nativeValue43.w;
vec4 nativeValue44=fma((r1).wwww,(C_cb0[5]).xxxx,(C_cb0[5]).yyyy);r1.w=nativeValue44.w;
vec4 nativeValue45=((r1).xyxx)+(-((C_cb0[6]).xyxx));r2.xy=nativeValue45.xy;
vec4 nativeValue46=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r2).xxxy))*0xffffffffu);r2.zw=nativeValue46.zw;
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan((r2).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.xy=nativeValue47.xy;
vec4 nativeValue48=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r2).zzzw)))+(floatBitsToUint((r3).xxxy)));r2.zw=nativeValue48.zw;
vec4 nativeValue49=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).zzzw))));r2.zw=nativeValue49.zw;
vec4 nativeValue50=(-(abs((r2).yyyy)))+(abs((r2).xxxx));r3.x=nativeValue50.x;
vec4 nativeValue51=(abs((r2).yyyy))+(abs((r2).xxxx));r3.y=nativeValue51.y;
vec4 nativeValue52=((r3).xxxx)/((r3).yyyy);r3.x=nativeValue52.x;
vec4 nativeValue53=((r3).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.x=nativeValue53.x;
vec4 nativeValue54=fma((r3).xxxx,(r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.w=nativeValue54.w;
vec4 nativeValue55=((r2).wwww)*((r2).zzzz);r2.z=nativeValue55.z;
vec4 nativeValue56=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r2.z=nativeValue56.z;
vec4 nativeValue57=fract((r2).zzzz);r3.x=nativeValue57.x;
vec4 nativeValue58=vec4(dot((abs((r2).xyxx)).xy,(abs((r2).xyxx)).xy));r3.y=nativeValue58.y;
vec4 nativeValue59=fma((r3).xyxx,(C_cb0[7]).xyxx,(C_cb0[7]).zwzz);r2.xy=nativeValue59.xy;
vec4 nativeValue60=texture(C_t4_s3,((r2).xyxx).xy).xyzw;r2.x=nativeValue60.x;
vec4 nativeValue61=((r1).xyxx)*((C_cb0[9]).xyxx);r3.xy=nativeValue61.xy;
vec4 nativeValue62=((C_cb0[8]).xxxx)*((C_cb0[9]).zzzz);r3.z=nativeValue62.z;
vec4 nativeValue63=((r3).xxyz)+((C_cb0[10]).xxyz);r2.yzw=nativeValue63.yzw;
vec4 nativeValue64=texture(C_t5_s2,((r2).yzwy).xyz).xyzw;r1.x=nativeValue64.x;
vec4 nativeValue65=fma((C_cb0[11]).yyyy,(r1).xxxx,(C_cb0[11]).xxxx);r1.x=nativeValue65.x;
vec4 nativeValue66=((r1).xxxx)*((r2).xxxx);r1.x=nativeValue66.x;
vec4 nativeValue67=sourceSat(fma((r1).xxxx,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r1.x=nativeValue67.x;
vec4 nativeValue68=fma((C_cb0[13]).yyyy,(r1).xxxx,(C_cb0[13]).xxxx);r1.x=nativeValue68.x;
vec4 nativeValue69=((r1).xxxx)*((r1).wwww);r1.x=nativeValue69.x;
vec4 nativeValue70=((r1).xxxx)*((C_cb0[14]).xxxx);r1.x=nativeValue70.x;
vec4 nativeValue71=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)),(C_cb0[14]).yyyy));r1.x=nativeValue71.x;
vec4 nativeValue72=fma((C_cb0[16]).xyxz,(r1).xxxx,(C_cb0[15]).xyxz);r1.xyw=nativeValue72.xyw;
vec4 nativeValue73=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue73.w;
vec4 nativeValue74=log2((r0).wwww);r0.w=nativeValue74.w;
vec4 nativeValue75=((r0).wwww)*((C_cb0[17]).xxxx);r0.w=nativeValue75.w;
vec4 nativeValue76=exp2((r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue77.w;
vec4 nativeValue78=fma((C_cb0[19]).xyzx,(r0).wwww,(C_cb0[18]).xyzx);r2.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r1).xyxw)*((r2).xyxz);r1.xyw=nativeValue79.xyw;
}else{
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue80.xyw;
}
vec4 nativeValue81=((r1).zzzz)*((r1).zzzz);r0.w=nativeValue81.w;
vec4 nativeValue82=sourceSat(fma((C_cb0[21]).xxxx,(r0).wwww,(C_cb0[21]).yyyy));r0.w=nativeValue82.w;
vec4 nativeValue83=vec4(dot(((r0).xyzx).xyz,(-((v4).xyzx)).xyz));r0.x=nativeValue83.x;
vec4 nativeValue84=sourceSat(fma((r0).xxxx,(C_cb0[20]).xxxx,(C_cb0[20]).yyyy));r0.x=nativeValue84.x;
vec4 nativeValue85=((r0).xxxx)*((r0).wwww);r0.x=nativeValue85.x;
vec4 nativeValue86=((r0).xxxx)*((C_cb0[23]).xxxx);r0.x=nativeValue86.x;
vec4 nativeValue87=((r0).xxxx)*((v5).xxxx);r0.x=nativeValue87.x;
vec4 nativeValue88=((r1).xxyw)*((C_cb13[1]).wwww);r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue89.yzw;
vec4 nativeValue90=((r0).yzwy)*((r0).xxxx);o0.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue91.w;
return;
}

in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v1.xyz=(Native_TEXCOORD1).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
