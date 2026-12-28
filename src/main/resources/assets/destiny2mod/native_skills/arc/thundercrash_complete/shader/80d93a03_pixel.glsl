#version 430
uniform vec4 C_cb0[9];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[5];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue20=texture(C_t2_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r1.w=nativeValue21.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue22=sourceSat((-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r2.y=nativeValue22.y;
vec4 nativeValue23=sourceSat((C_cb0[1]).xxxx);r3.y=nativeValue23.y;
vec4 nativeValue24=((r0).wwww)*((C_cb0[0]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=(-((r2).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.x=nativeValue26.x;
}else{
vec4 nativeValue27=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));r2.xy=nativeValue30.xy;
}
vec4 nativeValue31=fma((r1).xyxx,(C_cb0[2]).xyxx,(C_cb0[2]).zwzz);r1.xy=nativeValue31.xy;
vec4 nativeValue32=texture(C_t3_s2,((r1).xyxx).xy).xyzw;r5.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r5).xyzw)*((C_cb0[3]).xyzw);r6.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r6).wwww))*0xffffffffu);r1.w=nativeValue34.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue35=sourceSat(fma(-((r5).wwww),(C_cb0[3]).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r1.w=nativeValue35.w;
vec4 nativeValue36=sourceSat((C_cb0[1]).xxxx);r2.z=nativeValue36.z;
vec4 nativeValue37=texture(C_t4_s1,((r1).xyxx).xy).xyzw;r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r5).xyxx,(C_cb0[4]).xxxx,(C_cb0[4]).yyyy);r1.xy=nativeValue38.xy;
vec4 nativeValue39=sourceSat(((r5).zzzz)+((C_cb0[4]).zzzz));r2.w=nativeValue39.w;
vec4 nativeValue40=sourceMin((r2).wwww,(r2).zzzz);r3.z=nativeValue40.z;
vec4 nativeValue41=((r6).xyzx)*((r6).wwww);r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r1).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3f800000u));r3.xw=nativeValue43.xw;
vec4 nativeValue44=((r3).zzzw)*((r6).wwww);r2.zw=nativeValue44.zw;
vec4 nativeValue45=fma((r1).wwww,(r3).xyxx,(r2).wzww);r3.xy=nativeValue45.xy;
vec4 nativeValue46=((r1).xyxx)*((r6).wwww);r1.xy=nativeValue46.xy;
vec4 nativeValue47=((r2).xxxy)*((r1).wwww);r2.zw=nativeValue47.zw;
vec4 nativeValue48=fma(-((r1).wwww),(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue48.w;
vec4 nativeValue49=(r2).zwzz;r2.xy=nativeValue49.xy;
}else{
vec4 nativeValue50=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r3.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue51.xy;
}
vec4 nativeValue52=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue52.z;
vec4 nativeValue53=sourceSat(fma((C_cb0[6]).xxxx,(r1).zzzz,(C_cb0[6]).yyyy));r1.z=nativeValue53.z;
vec4 nativeValue54=vec4(dot(((r0).xyzx).xyz,(-((v4).xyzx)).xyz));r0.x=nativeValue54.x;
vec4 nativeValue55=sourceSat(fma((r0).xxxx,(C_cb0[5]).xxxx,(C_cb0[5]).yyyy));r0.x=nativeValue55.x;
vec4 nativeValue56=((r0).xxxx)*((r1).zzzz);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((C_cb0[8]).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.y=nativeValue58.y;
vec4 nativeValue59=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=sqrt((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=((r1).yyyy)*((v3).xxyz);r1.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((r1).xxxx,(v2).xyzx,(r1).yzwy);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r0).yyyy,-((v4).xyzx),(r1).xyzx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue65.y;
vec4 nativeValue66=inversesqrt((r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=((r0).yyyy)*((r1).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r0).xxxx)*((v5).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)*((r0).wwww);r5.xw=nativeValue69.xw;
vec4 nativeValue70=((r0).xxxx)*((r4).xyzx);o0.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));o0.w=nativeValue72.w;
vec4 nativeValue73=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.y=nativeValue73.y;
vec4 nativeValue74=sourceSat(fma((r1).xyzx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));r1.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r5).xwwx)*((r1).xyzx);o1.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma(-((r0).wwww),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));o1.w=nativeValue76.w;
vec4 nativeValue77=sourceSat((r3).xxxx);r3.x=nativeValue77.x;
vec4 nativeValue78=((r3).xxxx)*((r5).wwww);r5.y=nativeValue78.y;
vec4 nativeValue79=((r2).xxxx)*((r5).wwww);r5.z=nativeValue79.z;
vec4 nativeValue80=fma((r5).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f4ccccdu,0xbf800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));o2.xyzw=nativeValue80.xyzw;
return;
}

in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyzw=(Native_TEXCOORD2).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
