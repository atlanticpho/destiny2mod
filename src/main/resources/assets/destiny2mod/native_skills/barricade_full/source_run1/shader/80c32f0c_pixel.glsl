#version 430
uniform vec4 C_cb0[13];
uniform vec4 C_cb12[13];
uniform sampler2D C_t2_s2;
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
vec4 r0,r1;
vec4 nativeValue0=((v3).xyxx)+(-((C_cb0[2]).xyxx));r0.xy=nativeValue0.xy;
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
vec4 nativeValue14=fma((r0).xyxx,(C_cb0[3]).xyxx,(C_cb0[3]).zwzz);r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue15.x;
vec4 nativeValue16=((v3).xxxx)+((C_cb0[4]).zzzz);r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat(fma((C_cb0[4]).yyyy,abs((r0).yyyy),(C_cb0[4]).xxxx));r1.x=nativeValue17.x;
vec4 nativeValue18=((v3).yyyy)+((C_cb0[5]).zzzz);r0.y=nativeValue18.y;
vec4 nativeValue19=sourceSat(fma((C_cb0[5]).yyyy,abs((r0).yyyy),(C_cb0[5]).xxxx));r1.y=nativeValue19.y;
vec4 nativeValue20=fma((r1).xxyx,(C_cb0[6]).xxyx,(C_cb0[6]).zzwz);r0.yz=nativeValue20.yz;
vec4 nativeValue21=texture(C_t2_s2,((r0).yzyy).xy).yxzw;r0.y=nativeValue21.y;
vec4 nativeValue22=(-((r0).xxxx))+((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((C_cb0[7]).xxxx,(r0).yyyy,(r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=fma((C_cb0[8]).yyyy,(r0).xxxx,(C_cb0[8]).xxxx);r0.x=nativeValue24.x;
vec4 nativeValue25=fma((v3).xxyx,(C_cb0[1]).xxyx,(C_cb0[1]).zzwz);r0.yz=nativeValue25.yz;
vec4 nativeValue26=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue27.x;
vec4 nativeValue28=(-((v4).xxyz))+((C_cb12[7]).xxyz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue29.x;
vec4 nativeValue30=vec4(dot(((r0).yzwy).xyz,((C_cb12[6]).xyzx).xyz));r0.y=nativeValue30.y;
vec4 nativeValue31=sqrt((r1).xxxx);r0.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(fma((r0).zzzz,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy));r0.z=nativeValue32.z;
vec4 nativeValue33=fma((C_cb0[10]).yyyy,(r0).zzzz,(C_cb0[10]).xxxx);r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=((v5).xxxy)*((C_cb12[12]).zzzw);r0.zw=nativeValue35.zw;
vec4 nativeValue36=vec4(vec2(textureSize(C_t0_load,int((floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))).x))),0.0,float(C_t0_mipCount));r1.xy=nativeValue36.xy;
vec4 nativeValue37=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue37.zw;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue38.xy;
vec4 nativeValue39=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue39.zw;
vec4 nativeValue40=sourceLoad_t0(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue40.z;
vec4 nativeValue41=(-(abs((r0).yyyy)))+((r0).zzzz);r0.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(fma((r0).yyyy,(C_cb0[11]).xxxx,(C_cb0[11]).yyyy));r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue43.x;
vec4 nativeValue44=vec4(dot(((v0).xyzx).xyz,((C_cb12[4]).xyzx).xyz));r1.x=nativeValue44.x;
vec4 nativeValue45=vec4(dot(((v0).xyzx).xyz,(-((C_cb12[5]).xyzx)).xyz));r1.y=nativeValue45.y;
vec4 nativeValue46=((r0).xxxx)*(-((r1).xyxy));r0.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r0).xyzw)*((C_cb0[12]).xxxx);r0.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue48.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
