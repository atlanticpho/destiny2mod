#version 430
uniform vec4 C_cb0[6];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t3_load;uniform int C_t3_mipCount;uniform vec4 C_t3_outOfBounds;
vec4 sourceLoad_t3(uvec4 address){if(address.w>=uint(C_t3_mipCount))return C_t3_outOfBounds;ivec2 extent=textureSize(C_t3_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t3_outOfBounds;return texelFetch(C_t3_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=intBitsToFloat(sourceFtoi((r0).xyxx));r0.xy=nativeValue1.xy;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue2.zw;
vec4 nativeValue3=sourceLoad_t3(floatBitsToUint((r0).xyzw)).xyzw;r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).yyyy)+((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue5.x;
vec4 nativeValue6=((v0).xxyx)*((C_cb0[2]).zzwz);r0.yz=nativeValue6.yz;
vec4 nativeValue7=textureGather(C_t2_s1,((r0).yzyy).xy,0).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=((r0).xxxx)/((r1).xyzw);r1.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=((r1).xyzw)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=(abs((r1).xyzw))*(abs((r1).xyzw));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=((r1).xyzw)*(uintBitsToFloat(uvec4(0xc3160000u,0xc3160000u,0xc3160000u,0xc3160000u)));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=exp2((r1).xyzw);r1.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=fma((r0).yzyy,(C_cb0[3]).xyxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue13.xy;
vec4 nativeValue14=fract((r2).xyxx);r2.xy=nativeValue14.xy;
vec4 nativeValue15=(-((r2).xxxy))+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r2.zw=nativeValue15.zw;
vec4 nativeValue16=((r2).yyxw)*((r2).zxwz);r2.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=fma((r1).xyzw,(r2).xyzw,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=textureGather(C_t1_s1,((r0).yzyy).xy,0).xyzw;r3.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=vec4(dot(((r3).xyzw).xyzw,((r1).xyzw).xyzw));r0.w=nativeValue19.w;
vec4 nativeValue20=textureGather(C_t2_s1,((r0).yzyy).xy,1).xyzw;r3.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r0).xxxx)/((r3).xyzw);r3.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r3).xyzw)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=(abs((r3).xyzw))*(abs((r3).xyzw));r3.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r3).xyzw)*(uintBitsToFloat(uvec4(0xc3160000u,0xc3160000u,0xc3160000u,0xc3160000u)));r3.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=exp2((r3).xyzw);r3.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=fma((r3).xyzw,(r2).xyzw,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=textureGather(C_t0_s1,((r0).yzyy).xy,0).xyzw;r3.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=vec4(dot(((r3).xyzw).xyzw,((r2).xyzw).xyzw));r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).xxxx)+((r0).wwww);r0.x=nativeValue29.x;
vec4 nativeValue30=vec4(dot(((r1).xyzw).xyzw,(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))).xyzw));r0.w=nativeValue30.w;
vec4 nativeValue31=vec4(dot(((r2).xyzw).xyzw,(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))).xyzw));r3.x=nativeValue31.x;
vec4 nativeValue32=((r0).wwww)+((r3).xxxx);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).xxxx)/((r0).wwww);r3.x=nativeValue33.x;
vec4 nativeValue34=textureGather(C_t1_s1,((r0).yzyy).xy,1).xyzw;r4.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=vec4(dot(((r4).xyzw).xyzw,((r1).xyzw).xyzw));r0.x=nativeValue35.x;
vec4 nativeValue36=textureGather(C_t0_s1,((r0).yzyy).xy,1).xyzw;r4.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=vec4(dot(((r4).xyzw).xyzw,((r2).xyzw).xyzw));r4.x=nativeValue37.x;
vec4 nativeValue38=((r0).xxxx)+((r4).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)/((r0).wwww);r3.y=nativeValue39.y;
vec4 nativeValue40=textureGather(C_t1_s1,((r0).yzyy).xy,2).xyzw;r4.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=vec4(dot(((r4).xyzw).xyzw,((r1).xyzw).xyzw));r0.x=nativeValue41.x;
vec4 nativeValue42=textureGather(C_t0_s1,((r0).yzyy).xy,2).xyzw;r4.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=vec4(dot(((r4).xyzw).xyzw,((r2).xyzw).xyzw));r4.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxxx)+((r4).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=((r0).xxxx)/((r0).wwww);r3.z=nativeValue45.z;
vec4 nativeValue46=textureGather(C_t1_s1,((r0).yzyy).xy,3).xyzw;r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=textureGather(C_t0_s1,((r0).yzyy).xy,3).xyzw;r5.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=vec4(dot(((r5).xyzw).xyzw,((r2).xyzw).xyzw));r0.x=nativeValue48.x;
vec4 nativeValue49=vec4(dot(((r4).xyzw).xyzw,((r1).xyzw).xyzw));r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).xxxx)+((r0).yyyy);r0.x=nativeValue50.x;
vec4 nativeValue51=((r0).xxxx)/((r0).wwww);r3.w=nativeValue51.w;
vec4 nativeValue52=((r3).xyzw)*((C_cb0[5]).xyzw);o0.xyzw=nativeValue52.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
