#version 430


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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5){
vec4 r0,r1,r2;
vec4 nativeValue0=(v0).xyzw;o0.xyzw=nativeValue0.xyzw;
vec4 nativeValue1=(v1).xyzw;o1.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=(v2).xxxx;o2.w=nativeValue2.w;
vec4 nativeValue3=vec4(dot(((v0).xyzx).xyz,((v0).xyzx).xyz));r0.x=nativeValue3.x;
vec4 nativeValue4=sqrt((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3fcccccdu,0x3fcccccdu,0x3fcccccdu,0x3fcccccdu)));r0.x=nativeValue5.x;
vec4 nativeValue6=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue6.x;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceSat((v2).yzyy);r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x3e873c2eu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3e57ee0bu,0x00000000u)));r2.xyz=nativeValue9.xyz;
vec4 nativeValue10=((r0).xyzx)*((r2).xyyx);o2.xyz=nativeValue10.xyz;
vec4 nativeValue11=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f066666u,0x3f066666u,0x3f066666u,0x3f066666u)));r0.x=nativeValue11.x;
vec4 nativeValue12=((r1).xxxx)*((r1).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d0c3c10u,0x3e650d6cu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f0c64aau,0x3dde5109u,0x00000000u)));o3.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r2).zzzz,(r0).yyyy,(r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat((v0).wwww);r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc386e26fu,0x435dfb7fu,0x40faaaaau,0x44086f6cu)),uintBitsToFloat(uvec4(0x4202941au,0xc417b78cu,0x00000000u,0xc320daffu)));r1.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r1).xxxy,(r0).zzzz,(r1).zzzw);r0.zw=nativeValue19.zw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e162fe0u,0x3f4e81bau,0x3f800000u))))*0xffffffffu);r1.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r1).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r1.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=((r1).yzwy)+((r1).xyzx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r1).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=fract((r1).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).zzwz)*((r1).xxzx);r1.xz=nativeValue27.xz;
vec4 nativeValue28=((r1).xxxy)+((r1).xxxy);r0.zw=nativeValue28.zw;
vec4 nativeValue29=((r0).wwww)+((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((r1).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*((r0).xxxx);o3.w=nativeValue31.w;
vec4 nativeValue32=fma((v0).wwww,uintBitsToFloat(uvec4(0x41419b42u,0x40f7ea71u,0x403318abu,0x405fded5u)),uintBitsToFloat(uvec4(0x3f051eb8u,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r1.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=roundEven((r1).xyzw);r2.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r1).xyzw)+(-((r2).xyzw));r1.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma(abs((r1).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r2.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r1).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=vec4(dot(((r1).xyzw).xyzw,((r2).xyzw).xyzw));r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)*((r0).xxxx);r0.z=nativeValue39.z;
vec4 nativeValue40=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f4c2d9du,0x3f4c2d9du,0x3f4c2d9du,0x3f4c2d9du)),uintBitsToFloat(uvec4(0x3d25d4a6u,0x3d25d4a6u,0x3d25d4a6u,0x3d25d4a6u))));r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=((r0).yyyy)*((r0).xxxx);o4.x=nativeValue44.x;
vec4 nativeValue45=(v2).yyzy;o4.yz=nativeValue45.yz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.w=nativeValue46.w;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u));o5.xyzw=nativeValue47.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyzw=o2.xyzw;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
