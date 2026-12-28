#version 430
uniform vec4 C_cb0[118];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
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
vec4 r0,r1;
vec4 nativeValue0=((v0).yyyy)+((v0).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=(v0).yyyy;r0.y=nativeValue2.y;
vec4 nativeValue3=fma((r0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue3.zw;
vec4 nativeValue4=texture(C_t2_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue4.zw;
vec4 nativeValue5=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t3_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue7.x;
vec4 nativeValue8=fma((r0).zzwz,(C_cb0[117]).xxxx,(r1).xxyx);r0.yz=nativeValue8.yz;
vec4 nativeValue9=texture(C_t2_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue11.y;
vec4 nativeValue12=inversesqrt((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue14.x;
vec4 nativeValue15=inversesqrt((r1).xxxx);r1.y=nativeValue15.y;
vec4 nativeValue16=sqrt((r1).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r1.x=nativeValue17.x;
vec4 nativeValue18=((r1).yyyy)*((v2).xxyz);r1.yzw=nativeValue18.yzw;
vec4 nativeValue19=vec4(dot(((r1).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue19.y;
vec4 nativeValue20=fma(-((r0).yyyy),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue20.z;
vec4 nativeValue21=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3faaaaa8u,0x00000000u,0xbfaaaaa8u)),uintBitsToFloat(uvec4(0x00000000u,0xbe2aaac1u,0x00000000u,0x3fd55558u))));r0.yw=nativeValue22.yw;
vec4 nativeValue23=((r0).yyyw)*((r0).yyyw);r0.yw=nativeValue23.yw;
vec4 nativeValue24=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)*((r1).xxxx);r1.x=nativeValue25.x;
vec4 nativeValue26=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=((r0).yyzy)*((r0).yyzy);r0.yz=nativeValue27.yz;
vec4 nativeValue28=((r0).wwww)*((r0).yyyy);r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=((r0).zzzz)*((r0).zzzz);r0.y=nativeValue30.y;
vec4 nativeValue31=fma((r0).yyyy,(r0).yyyy,uintBitsToFloat(uvec4(0xbecccccdu,0xbecccccdu,0xbecccccdu,0xbecccccdu)));r0.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x3fd55558u,0x3fd55558u,0x3fd55558u,0x3fd55558u))));r0.w=nativeValue32.w;
vec4 nativeValue33=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).yyyy)*((r0).yyyy);r1.x=nativeValue34.x;
vec4 nativeValue35=fma(-((r0).yyyy),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r1).xxxx)*(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)));r1.y=nativeValue36.y;
vec4 nativeValue37=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue37.y;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r1).xxxx,(C_cb0[100]).xxxx))*0xffffffffu);r1.z=nativeValue38.z;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual((r1).xxxx,(C_cb0[100]).xxxx))*0xffffffffu);r1.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).zzzz)));r1.y=nativeValue40.y;
vec4 nativeValue41=mix((r1).yyyy,(r0).wwww,notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).zzzz,(r0).yyyy,(r0).wwww);r0.y=nativeValue42.y;
vec4 nativeValue43=fma((v0).xyxx,(C_cb0[13]).xyxx,(C_cb0[13]).zwzz);r1.xy=nativeValue43.xy;
vec4 nativeValue44=texture(C_t2_s2,((r1).xyxx).xy).yzxw;r0.z=nativeValue44.z;
vec4 nativeValue45=fma((v0).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r1.xy=nativeValue45.xy;
vec4 nativeValue46=texture(C_t2_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue46.x;
vec4 nativeValue47=((r0).zzzz)+((r1).xxxx);r0.z=nativeValue47.z;
vec4 nativeValue48=texture(C_t3_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue48.x;
vec4 nativeValue49=fma((r1).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue50.z;
vec4 nativeValue51=fma((r0).zzzz,(C_cb0[107]).xxxx,(r0).wwww);r0.z=nativeValue51.z;
vec4 nativeValue52=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u))));r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue53.y;
vec4 nativeValue54=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3df5c28fu,0x3df5c28fu,0x3df5c28fu,0x3df5c28fu)),-((r0).xxxx));r0.z=nativeValue55.z;
vec4 nativeValue56=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3df5c28fu,0x3df5c28fu,0x3df5c28fu,0x3df5c28fu)));r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).yyyy,(r0).zzzz,(r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=texture(C_t1_s1,((v0).xyxx).xy).zxyw;r0.y=nativeValue58.y;
vec4 nativeValue59=(C_cb0[97]).xxxx;r0.z=nativeValue59.z;
vec4 nativeValue60=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue60.y;
vec4 nativeValue61=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue61.x;
vec4 nativeValue62=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue62.x;
vec4 nativeValue63=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue64.x;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue65=((v3).xxyx)*((C_cb12[12]).zzwz);r0.yz=nativeValue65.yz;
vec4 nativeValue66=((r0).yyzy)*((C_cb12[12]).xxyx);r0.yz=nativeValue66.yz;
vec4 nativeValue67=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue67.xy;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue68.zw;
vec4 nativeValue69=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue69.y;
vec4 nativeValue70=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue70.y;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue71.y;
vec4 nativeValue72=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue72.y;
vec4 nativeValue73=((C_cb0[19]).yyyy)+((C_cb0[19]).yyyy);r0.z=nativeValue73.z;
vec4 nativeValue74=sourceSat(((r0).yyyy)/((r0).zzzz));r0.y=nativeValue74.y;
vec4 nativeValue75=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue75.y;
vec4 nativeValue76=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue76.y;
vec4 nativeValue77=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue77.x;
vec4 nativeValue78=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r0.y=nativeValue78.y;
vec4 nativeValue79=((r0).yyyy)*((C_cb8[7]).xxyz);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x43082127u,0x4332aab3u,0x43e9195fu)));r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue82.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
