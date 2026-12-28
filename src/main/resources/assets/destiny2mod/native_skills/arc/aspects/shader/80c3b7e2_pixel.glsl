#version 430
uniform vec4 C_cb0[114];
uniform vec4 C_cb12[13];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)))*((C_cb0[13]).zzzz);r0.x=nativeValue0.x;
vec4 nativeAngle1=-((r0).xxxx);
vec4 nativeValue1=sin(nativeAngle1);r1.z=nativeValue1.z;

vec4 nativeAngle3=(r0).xxxx;
vec4 nativeValue3=sin(nativeAngle3);r0.x=nativeValue3.x;
vec4 nativeValue4=cos(nativeAngle3);r1.x=nativeValue4.x;
vec4 nativeValue5=(r0).xxxx;r1.y=nativeValue5.y;
vec4 nativeValue6=((r1).xyzx)+((r1).xyzx);r0.xyz=nativeValue6.xyz;
vec4 nativeValue7=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)*((r0).wwww);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)*(uintBitsToFloat(uvec4(0xc1a00000u,0xc1a00000u,0xc1a00000u,0xc1a00000u)));r0.w=nativeValue10.w;
vec4 nativeValue11=fma((r1).xyxx,(r0).wwww,(v0).xyxx);r1.xy=nativeValue11.xy;
vec4 nativeValue12=((r1).xxxy)+(-((C_cb0[13]).yyyx));r1.zw=nativeValue12.zw;
vec4 nativeValue13=vec4(dot(((r0).xyxx).xy,((r1).zwzz).xy));r0.y=nativeValue13.y;
vec4 nativeValue14=vec4(dot(((r0).zxzz).xy,((r1).zwzz).xy));r0.x=nativeValue14.x;
vec4 nativeValue15=((r0).yxyy)+((C_cb0[13]).yxyy);r2.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t3_s1,((r2).xyxx).xy).xyzw;r0.xy=nativeValue16.xy;
vec4 nativeValue17=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u)),(r1).xyxx);r0.xy=nativeValue17.xy;
vec4 nativeValue18=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf200000u,0xbf200000u,0x00000000u,0x00000000u)));r0.xy=nativeValue18.xy;
vec4 nativeValue19=(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)))*((C_cb0[12]).wwww);r0.z=nativeValue19.z;
vec4 nativeAngle20=-((r0).zzzz);
vec4 nativeValue20=sin(nativeAngle20);r1.z=nativeValue20.z;

vec4 nativeAngle22=(r0).zzzz;
vec4 nativeValue22=sin(nativeAngle22);r2.x=nativeValue22.x;
vec4 nativeValue23=cos(nativeAngle22);r1.x=nativeValue23.x;
vec4 nativeValue24=(r2).xxxx;r1.y=nativeValue24.y;
vec4 nativeValue25=((r1).xyzx)*((v3).xxxx);r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=vec4(dot(((r1).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(dot(((r1).zxzz).xy,((r0).xyxx).xy));r0.x=nativeValue27.x;
vec4 nativeValue28=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue29.x;
vec4 nativeValue30=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue30.xy;
vec4 nativeValue31=sourceMax((v3).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue31.z;
vec4 nativeValue32=log2((r0).zzzz);r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue33.z;
vec4 nativeValue34=exp2((r0).zzzz);r0.z=nativeValue34.z;
vec4 nativeValue35=(-((r0).zzzz))+((r0).xyxx);r0.xy=nativeValue35.xy;
vec4 nativeValue36=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue36.z;
vec4 nativeValue37=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).xyxx)/((r0).zzzz);r0.xy=nativeValue38.xy;
vec4 nativeValue39=sourceMax((r0).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue39.xy;
vec4 nativeValue40=fma((r0).xyxx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue40.xy;
vec4 nativeValue41=((r0).xyxx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x00000000u,0x00000000u)));r0.xy=nativeValue41.xy;
vec4 nativeValue42=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue42.w;
vec4 nativeValue43=inversesqrt((r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue45.w;
vec4 nativeValue46=inversesqrt((r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue48.w;
vec4 nativeValue49=sourceMin(abs((r0).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue49.w;
vec4 nativeValue50=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue50.w;
vec4 nativeValue51=log2((r0).wwww);r0.w=nativeValue51.w;
vec4 nativeValue52=((r0).wwww)*((C_cb0[112]).xxxx);r0.w=nativeValue52.w;
vec4 nativeValue53=exp2((r0).wwww);r0.w=nativeValue53.w;
vec4 nativeValue54=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue54.x;
vec4 nativeValue55=fma((C_cb0[113]).xxxx,(r1).xxxx,(r0).wwww);r0.w=nativeValue55.w;
vec4 nativeValue56=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue56.w;
vec4 nativeValue57=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u)),uintBitsToFloat(uvec4(0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u))));r0.w=nativeValue57.w;
vec4 nativeValue58=(-((r0).wwww))+((C_cb0[109]).xywx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=texture(C_t2_s1,((v0).xyxx).xy).yzwx;r0.w=nativeValue59.w;
vec4 nativeValue60=log2((r0).wwww);r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue61.w;
vec4 nativeValue62=exp2((r0).wwww);r0.w=nativeValue62.w;
vec4 nativeValue63=sourceSat(((r0).wwww)*((v3).zzzz));r0.w=nativeValue63.w;
vec4 nativeValue64=sourceSat(((r0).wwww)*((v0).zzzz));r0.z=nativeValue64.z;
vec4 nativeValue65=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue65.xyz;
vec4 nativeValue66=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue66.xy;
vec4 nativeValue67=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue67.xy;
vec4 nativeValue68=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue68.xy;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue69.zw;
vec4 nativeValue70=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xzwy;r0.w=nativeValue70.w;
vec4 nativeValue71=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue71.w;
vec4 nativeValue72=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x40aaaaabu,0x40aaaaabu,0x40aaaaabu,0x40aaaaabu))));r0.w=nativeValue72.w;
vec4 nativeValue73=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue73.w;
vec4 nativeValue74=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue74.w;
vec4 nativeValue75=((r0).wwww)*((r0).zzzz);r0.z=nativeValue75.z;
vec4 nativeValue76=((r0).zzzz)*((r0).xyxy);r0.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue77.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
