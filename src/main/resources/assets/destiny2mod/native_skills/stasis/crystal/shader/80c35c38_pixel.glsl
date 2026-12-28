#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;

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
vec4 r0,r1,r2;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u))));r0.x=nativeValue8.x;
vec4 nativeValue9=fma((r0).xxxx,(r0).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).yyxy)+((r0).yyxy);r0.yz=nativeValue11.yz;
vec4 nativeValue12=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,-((C_cb0[98]).xxxx),(C_cb0[98]).xxxx);r0.y=nativeValue13.y;
vec4 nativeValue14=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*((C_cb0[98]).xxxx);r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(uvec4(lessThan((r0).xxxx,(C_cb0[100]).xxxx))*0xffffffffu);r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).xxxx,(C_cb0[100]).xxxx))*0xffffffffu);r0.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).wwww)));r0.z=nativeValue18.z;
vec4 nativeValue19=sourceSat(mix((r0).zzzz,(r0).yyyy,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u))));r0.x=nativeValue19.x;
vec4 nativeValue20=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(((r0).xxxx)*((C_cb0[104]).xxxx));r0.x=nativeValue21.x;
vec4 nativeValue22=log2((r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[123]).xxxx);r0.y=nativeValue23.y;
vec4 nativeValue24=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue24.x;
vec4 nativeValue25=exp2((r0).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue26.x;
vec4 nativeValue27=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue29.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue30=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue30.y;
vec4 nativeValue31=sqrt((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=sourceSat(fma((r0).yyyy,(C_cb0[121]).xxxx,(C_cb0[121]).yyyy));r0.y=nativeValue32.y;
vec4 nativeValue33=((v3).xxxy)*((C_cb12[12]).zzzw);r0.zw=nativeValue33.zw;
vec4 nativeValue34=texture(C_t11_s1,((r0).zwzz).xy).xyzw;r1.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=texture(C_t13_s1,((r0).zwzz).xy).xyzw;r2.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r1).xyzw)+(-((r2).xyzw));r1.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=fma((r0).yyyy,(r1).xyzw,(r2).xyzw);r1.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r1).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r1).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r1.x=nativeValue41.x;
vec4 nativeValue42=((r1).xxxx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r1).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3d4246e1u,0x3d6b393bu,0x3e000000u)),(r0).yyzw);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue44.xyz;
vec4 nativeValue45=(r0).xxxx;o0.w=nativeValue45.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);// MC pickup display transfer only. Keep premultiplied radiance and
// limit obscuration to the portion illuminated in this render pass.
float mcIceCoverage=min(clamp(o0.a,0.,1.),max(0.,max(o0.r,max(o0.g,o0.b))));
o0.a=mcIceCoverage;
Native_SV_TARGET0.xyzw=o0.xyzw;}
