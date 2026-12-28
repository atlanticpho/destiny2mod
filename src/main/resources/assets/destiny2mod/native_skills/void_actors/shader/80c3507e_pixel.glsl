#version 430
uniform vec4 C_cb0[13];
uniform vec4 C_cb12[13];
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
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r1.x=nativeValue2.x;
vec4 nativeValue3=sqrt((r0).wwww);r0.w=nativeValue3.w;
vec4 nativeValue4=sourceSat(fma((r0).wwww,(C_cb0[8]).xxxx,(C_cb0[8]).yyyy));r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).xyzx)*((r1).xxxx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r0).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue8.y;
vec4 nativeValue9=sourceSat(fma((r0).yyyy,(C_cb0[1]).xxxx,(C_cb0[1]).yyyy));r0.y=nativeValue9.y;
vec4 nativeValue10=log2((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((C_cb0[2]).xxxx);r0.y=nativeValue11.y;
vec4 nativeValue12=exp2((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r1).xxxy,(C_cb0[4]).xxxy,(C_cb0[4]).zzzw);r1.zw=nativeValue14.zw;
vec4 nativeValue15=fma((r1).zwzz,(C_cb0[6]).xyxx,(C_cb0[6]).zwzz);r2.xy=nativeValue15.xy;
vec4 nativeValue16=fma((r1).zzzw,(C_cb0[5]).xxxy,(C_cb0[5]).zzzw);r1.zw=nativeValue16.zw;
vec4 nativeValue17=texture(C_t1_s1,((r1).zwzz).xy).yzxw;r0.z=nativeValue17.z;
vec4 nativeValue18=texture(C_t1_s1,((r2).xyxx).xy).yzxw;r1.z=nativeValue18.z;
vec4 nativeValue19=(-((r0).zzzz))+((r1).zzzz);r1.z=nativeValue19.z;
vec4 nativeValue20=fma((C_cb0[7]).xxxx,(r1).zzzz,(r0).zzzz);r0.z=nativeValue20.z;
vec4 nativeValue21=((r0).wwww)*((r0).zzzz);r0.z=nativeValue21.z;
vec4 nativeValue22=fma((C_cb0[9]).yyyy,(r0).zzzz,(C_cb0[9]).xxxx);r0.z=nativeValue22.z;
vec4 nativeValue23=((v3).yyyy)+((C_cb0[10]).zzzz);r0.w=nativeValue23.w;
vec4 nativeValue24=sourceSat(fma((C_cb0[10]).yyyy,abs((r0).wwww),(C_cb0[10]).xxxx));r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*((r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=vec4(vec2(textureSize(C_t0_load,0)),0.0,0.0).zwxy;r0.zw=nativeValue27.zw;
vec4 nativeValue28=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue28.zw;
vec4 nativeValue29=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue29.xy;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue30.zw;
vec4 nativeValue31=sourceLoad_t0(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue31.z;
vec4 nativeValue32=(-(abs((r0).xxxx)))+((r0).zzzz);r0.x=nativeValue32.x;
vec4 nativeValue33=sourceSat(fma((r0).xxxx,(C_cb0[11]).xxxx,(C_cb0[11]).yyyy));r0.x=nativeValue33.x;
vec4 nativeValue34=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=vec4(dot(((v0).xyzx).xyz,((C_cb12[4]).xyzx).xyz));r1.x=nativeValue35.x;
vec4 nativeValue36=vec4(dot(((v0).xyzx).xyz,(-((C_cb12[5]).xyzx)).xyz));r1.y=nativeValue36.y;
vec4 nativeValue37=((r0).xxxx)*(-((r1).xyxy));r0.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r0).xyzw)*((C_cb0[12]).xxxx);r0.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue39.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
