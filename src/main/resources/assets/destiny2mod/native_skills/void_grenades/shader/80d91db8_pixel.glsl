#version 430
uniform vec4 C_cb0[104];
uniform vec4 C_cb12[13];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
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
vec4 r0,r1,r2;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=fract((r0).zzzz);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=fma((r1).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue14.zw;
vec4 nativeValue15=texture(C_t2_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue15.z;
vec4 nativeValue16=vec4(dot((uintBitsToFloat(uvec4(0x3e9901adu,0x3f744d33u,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.w=nativeValue16.w;
vec4 nativeValue17=vec4(dot((uintBitsToFloat(uvec4(0xbf744d33u,0x3e9901adu,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue19.x;
vec4 nativeValue20=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue20.x;
vec4 nativeValue21=log2((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue22.x;
vec4 nativeValue23=exp2((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue24.x;
vec4 nativeValue25=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(((r0).xxxx)*((v0).zzzz));r1.z=nativeValue27.z;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue28=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue28.x;
vec4 nativeValue29=inversesqrt((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue31.w;
vec4 nativeValue32=inversesqrt((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue34.x;
vec4 nativeValue35=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3dcccc47u,0x3dcccc47u,0x3dcccc47u,0x3dcccc47u)),uintBitsToFloat(uvec4(0x3f66658cu,0x3f66658cu,0x3f66658cu,0x3f66658cu)));r0.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f6c2b41u,0xbf800000u,0x00000000u,0x00000000u)),(C_cb0[103]).xywx);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u));r1.xy=nativeValue40.xy;
vec4 nativeValue41=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue41.xyz;
vec4 nativeValue42=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue42.xy;
vec4 nativeValue43=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue43.xy;
vec4 nativeValue44=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue44.xy;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue45.zw;
vec4 nativeValue46=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xzwy;r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue47.w;
vec4 nativeValue48=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u))));r0.w=nativeValue48.w;
vec4 nativeValue49=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue49.w;
vec4 nativeValue50=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue50.w;
vec4 nativeValue51=((r0).wwww)*((r0).zzzz);r0.z=nativeValue51.z;
vec4 nativeValue52=((r0).zzzz)*((r0).xyxy);r0.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue53.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
