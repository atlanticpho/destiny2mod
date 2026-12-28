#version 430
uniform vec4 C_cb0[9];
uniform vec4 C_cb13[6];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform usampler2D C_t0_load;uniform int C_t0_mipCount;uniform uvec4 C_t0_outOfBounds;
uvec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}

void d2SourcePixel(vec4 v0,vec4 v1,out vec4 o0,out vec4 o1){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=texture(C_t1_s1,((v1).xyxx).xy).xyzw;r0.xyzw=nativeValue0.xyzw;
vec4 nativeValue1=(-((r0).zwzw))+((r0).xyxy);r0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=fma((r0).xyzw,(C_cb0[4]).xyxy,(v1).xyxy);r0.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=fma((C_cb0[7]).zwzw,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x3f000000u,0xbf000000u)),(r0).zwzw);r1.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=texture(C_t2_s2,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=texture(C_t2_s2,((r1).zwzz).xy).xyzw;r1.xyzw=nativeValue5.xyzw;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r2).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r3.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r3).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r3.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r3.x=nativeValue8.x;
vec4 nativeValue9=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r3).xxxx)));r3.x=nativeValue9.x;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r3).xxxx)));r3.x=nativeValue10.x;
vec4 nativeValue11=mix((C_cb0[5]).xyzw,(r2).xyzw,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceMin((r2).xyzw,(C_cb13[5]).zzzz);r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r1).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r3.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r3).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r3.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r3).xxxx)));r3.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r3).xxxx)));r3.x=nativeValue17.x;
vec4 nativeValue18=mix((C_cb0[5]).xyzw,(r1).xyzw,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r1.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=sourceMin((r1).xyzw,(C_cb13[5]).zzzz);r1.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r1).xyzw)+((r2).xyzw);r1.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=fma((C_cb0[7]).zwzw,uintBitsToFloat(uvec4(0xbf000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).zwzw);r2.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r0).xyzw)+((C_cb0[2]).xyzw);r0.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=texture(C_t2_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=texture(C_t2_s2,((r2).zwzz).xy).xyzw;r2.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r3).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r4.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r4).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r4.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r4).yyyy))&(floatBitsToUint((r4).xxxx)));r4.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r4).zzzz))&(floatBitsToUint((r4).xxxx)));r4.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r4).wwww))&(floatBitsToUint((r4).xxxx)));r4.x=nativeValue29.x;
vec4 nativeValue30=mix((C_cb0[5]).xyzw,(r3).xyzw,notEqual(floatBitsToUint((r4).xxxx),uvec4(0u)));r3.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=sourceMin((r3).xyzw,(C_cb13[5]).zzzz);r3.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r1).xyzw)+((r3).xyzw);r1.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r2).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r3).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r3.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r3).xxxx)));r3.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r3).xxxx)));r3.x=nativeValue37.x;
vec4 nativeValue38=mix((C_cb0[5]).xyzw,(r2).xyzw,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r2.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=sourceMin((r2).xyzw,(C_cb13[5]).zzzz);r2.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r1).xyzw)+((r2).xyzw);r1.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r1).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r1).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r2.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r2).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r2.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.w=nativeValue44.w;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue45.w;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue46.w;
vec4 nativeValue47=mix((C_cb0[5]).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.w=nativeValue48.w;
vec4 nativeValue49=((r1).wwww)*((r1).wwww);r2.w=nativeValue49.w;
vec4 nativeValue50=((r1).wwww)*((C_cb0[8]).yyyy);r3.x=nativeValue50.x;
vec4 nativeValue51=(r1).wwww;o0.w=nativeValue51.w;
vec4 nativeValue52=fma((r2).wwww,(C_cb0[8]).xxxx,(r3).xxxx);r1.w=nativeValue52.w;
vec4 nativeValue53=((r1).wwww)+((C_cb0[8]).zzzz);r1.w=nativeValue53.w;
vec4 nativeValue54=((r1).wwww)*((r2).xyzx);o0.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r0).xyxw,(C_cb0[1]).xyxy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r2.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r0).zyzw,(C_cb0[1]).xyxy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=intBitsToFloat(sourceFtoi((r0).zwxy));r0.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=intBitsToFloat(sourceFtoi((r2).zwxy));r2.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=(r2).zwzz;r3.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue60.zw;
vec4 nativeValue61=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r3).xyzw)).xzwy);r1.w=nativeValue61.w;
vec4 nativeValue62=vec4(floatBitsToUint((r1).wwww));r3.x=nativeValue62.x;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue63.zw;
vec4 nativeValue64=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r2).xyzw)).xzwy);r1.w=nativeValue64.w;
vec4 nativeValue65=vec4(floatBitsToUint((r1).wwww));r3.y=nativeValue65.y;
vec4 nativeValue66=(r0).zwzz;r2.xy=nativeValue66.xy;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue67.zw;
vec4 nativeValue68=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r2).xyzw)).xzwy);r1.w=nativeValue68.w;
vec4 nativeValue69=vec4(floatBitsToUint((r1).wwww));r3.z=nativeValue69.z;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue70.zw;
vec4 nativeValue71=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r0).xyzw)).yxzw);r0.x=nativeValue71.x;
vec4 nativeValue72=vec4(floatBitsToUint((r0).xxxx));r3.w=nativeValue72.w;
vec4 nativeValue73=((r3).xyzw)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).xyzw))*0xffffffffu);r0.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r0.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=vec4(dot(((r0).xyzw).xyzw,(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))).xyzw));r0.x=nativeValue76.x;
vec4 nativeValue77=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue77.x;
vec4 nativeValue78=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue78.x;
vec4 nativeValue79=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[3]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.y=nativeValue79.y;
vec4 nativeValue80=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o1.w=nativeValue80.w;
vec4 nativeValue81=((r0).yyyy)*((r1).xyzx);o1.xyz=nativeValue81.xyz;
return;
}

in vec4 Native_TEXCOORD0;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 o0;vec4 o1;d2SourcePixel(gl_FragCoord,Native_TEXCOORD0,o0,o1);Native_SV_TARGET0=o0;Native_SV_TARGET1=o1;}
