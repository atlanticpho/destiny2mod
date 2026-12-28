#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[16];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[5];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}
uniform sampler2D C_t5_load;uniform int C_t5_mipCount;uniform vec4 C_t5_outOfBounds;
vec4 sourceLoad_t5(uvec4 address){if(address.w>=uint(C_t5_mipCount))return C_t5_outOfBounds;ivec2 extent=textureSize(C_t5_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t5_outOfBounds;return texelFetch(C_t5_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue15=sourceLoad_t5(floatBitsToUint((r0).xyzw)).xyzw;r0.xyz=nativeValue15.xyz;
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
vec4 nativeValue34=(-((C_cb0[4]).wwww))+((C_cb0[5]).wwww);r1.w=nativeValue34.w;
vec4 nativeValue35=fma(abs((r0).wwww),(r1).wwww,(C_cb0[4]).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.w=nativeValue36.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue37=((r1).xyxx)+(-((C_cb0[0]).xyxx));r2.xy=nativeValue37.xy;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r2).xxxy))*0xffffffffu);r2.zw=nativeValue38.zw;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan((r2).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.xy=nativeValue39.xy;
vec4 nativeValue40=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r2).zzzw)))+(floatBitsToUint((r3).xxxy)));r2.zw=nativeValue40.zw;
vec4 nativeValue41=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).zzzw))));r2.zw=nativeValue41.zw;
vec4 nativeValue42=(-(abs((r2).yyyy)))+(abs((r2).xxxx));r0.w=nativeValue42.w;
vec4 nativeValue43=(abs((r2).yyyy))+(abs((r2).xxxx));r1.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)/((r1).wwww);r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue45.w;
vec4 nativeValue46=fma((r0).wwww,(r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*((r2).zzzz);r0.w=nativeValue47.w;
vec4 nativeValue48=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue48.w;
vec4 nativeValue49=fract((r0).wwww);r3.x=nativeValue49.x;
vec4 nativeValue50=vec4(dot((abs((r2).xyxx)).xy,(abs((r2).xyxx)).xy));r3.y=nativeValue50.y;
vec4 nativeValue51=fma((r3).xyxx,(C_cb0[1]).xyxx,(C_cb0[1]).zwzz);r2.xy=nativeValue51.xy;
vec4 nativeValue52=texture(C_t2_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue52.xy;
vec4 nativeValue53=((r2).xyxx)+(-((C_cb0[3]).xyxx));r2.xy=nativeValue53.xy;
vec4 nativeValue54=fma((r2).xyxx,(C_cb0[2]).xxxx,(r1).xyxx);r1.xy=nativeValue54.xy;
vec4 nativeValue55=texture(C_t3_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue55.w;
vec4 nativeValue56=sourceSat(fma((r0).wwww,(C_cb0[6]).xxxx,(C_cb0[6]).yyyy));r0.w=nativeValue56.w;
vec4 nativeValue57=((r0).wwww)*((C_cb0[7]).xyzx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=texture(C_t4_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue58.w;
vec4 nativeValue59=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue59.w;
vec4 nativeValue60=log2((r0).wwww);r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)*((C_cb0[8]).xxxx);r0.w=nativeValue61.w;
vec4 nativeValue62=exp2((r0).wwww);r0.w=nativeValue62.w;
vec4 nativeValue63=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue63.w;
vec4 nativeValue64=fma((r0).wwww,(C_cb0[9]).xyxz,-((r2).xyxz));r1.xyw=nativeValue64.xyw;
vec4 nativeValue65=fma((C_cb0[10]).xxxx,(r1).xyxw,(r2).xyxz);r1.xyw=nativeValue65.xyw;
vec4 nativeValue66=((r1).xyxw)*((C_cb0[11]).xyxz);r1.xyw=nativeValue66.xyw;
}else{
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue67.xyw;
}
vec4 nativeValue68=((r1).zzzz)*((r1).zzzz);r0.w=nativeValue68.w;
vec4 nativeValue69=sourceSat(fma((C_cb0[13]).xxxx,(r0).wwww,(C_cb0[13]).yyyy));r0.w=nativeValue69.w;
vec4 nativeValue70=vec4(dot(((r0).xyzx).xyz,(-((v4).xyzx)).xyz));r0.x=nativeValue70.x;
vec4 nativeValue71=sourceSat(fma((r0).xxxx,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r0.x=nativeValue71.x;
vec4 nativeValue72=((r0).xxxx)*((r0).wwww);r0.x=nativeValue72.x;
vec4 nativeValue73=((r0).xxxx)*((C_cb0[15]).xxxx);r0.x=nativeValue73.x;
vec4 nativeValue74=((r0).xxxx)*((v5).xxxx);r0.x=nativeValue74.x;
vec4 nativeValue75=((r1).xxyw)*((C_cb13[1]).wwww);r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r0).yzwy)*((r0).xxxx);o0.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue78.w;
return;
}

in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v1.xyz=(Native_TEXCOORD1).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
