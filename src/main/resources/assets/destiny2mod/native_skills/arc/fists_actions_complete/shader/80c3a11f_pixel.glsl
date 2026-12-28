#version 430
uniform vec4 C_cb0[43];
uniform vec4 C_cb13[2];
uniform sampler2D C_t4_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=((v0).xyxx)*((C_cb0[8]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xxxy,(C_cb0[26]).xxxy,(C_cb0[26]).zzzw);r0.zw=nativeValue1.zw;
vec4 nativeValue2=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue2.zw;
vec4 nativeValue3=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue3.z;
vec4 nativeValue4=sqrt((r0).zzzz);r0.z=nativeValue4.z;
vec4 nativeValue5=((r0).zzzz)+(-((C_cb0[32]).xxxx));r0.w=nativeValue5.w;
vec4 nativeValue6=((r0).zzzz)+(-((C_cb0[27]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=sourceSat(((r0).zzzz)*((C_cb0[30]).xxxx));r0.z=nativeValue7.z;
vec4 nativeValue8=fma((r0).zzzz,(C_cb0[31]).xxxx,(C_cb0[28]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=sourceSat(((r0).wwww)*((C_cb0[35]).xxxx));r0.w=nativeValue9.w;
vec4 nativeValue10=fma((r0).wwww,(C_cb0[36]).xxxx,(C_cb0[33]).xxxx);r0.w=nativeValue10.w;
vec4 nativeValue11=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue11.w;
vec4 nativeValue12=log2((r0).wwww);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((C_cb0[37]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=exp2((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r0).zzzz,(r0).zzzz,(r0).wwww);r0.z=nativeValue15.z;
vec4 nativeValue16=texture(C_t4_s1,((r0).xyxx).xy).yzwx;r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r0).xyxx,(C_cb0[15]).xyxx,(C_cb0[15]).zwzz);r0.xy=nativeValue17.xy;
vec4 nativeValue18=((r0).xyxx)+(-((C_cb0[22]).xyxx));r0.xy=nativeValue18.xy;
vec4 nativeValue19=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue19.x;
vec4 nativeValue20=sqrt((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma((r0).xxxx,(C_cb0[24]).xxxx,(C_cb0[24]).yyyy));r0.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(fma((r0).wwww,(C_cb0[10]).xxxx,(C_cb0[9]).xxxx));r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(fma((C_cb0[12]).xyzw,(r0).yyyy,(C_cb0[11]).xyzw));r1.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=fma((r1).xyzw,(C_cb0[14]).xxxx,(C_cb0[13]).xyzw);r1.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=sourceSat(((r0).zzzz)*((r1).wwww));r0.y=nativeValue25.y;
vec4 nativeValue26=((r1).xyzx)*((C_cb0[40]).xxxx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=(-((C_cb0[16]).wwww))+((C_cb0[17]).wwww);r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).xxxx,(r0).zzzz,(C_cb0[16]).wwww);r0.x=nativeValue28.x;
vec4 nativeValue29=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue29.x;
vec4 nativeValue30=log2((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r0).xxxx)*((C_cb0[25]).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=exp2((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=sourceSat(fma((r0).xxxx,(C_cb0[38]).xxxx,(r0).yyyy));r0.x=nativeValue33.x;
vec4 nativeValue34=((r0).xxxx)*((C_cb0[39]).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=((r0).xxxx)*((C_cb0[42]).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)*((C_cb0[41]).xxxx);r0.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(fma(-((r0).xxxx),(C_cb0[41]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));o0.w=nativeValue37.w;
vec4 nativeValue38=((r0).yyyy)*((r1).xyzx);r0.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue40.xyz;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
