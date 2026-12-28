#version 430
uniform vec4 C_cb0[33];
uniform vec4 C_cb13[2];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t5_s1;
uniform sampler2D C_t6_s1;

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
vec4 nativeValue0=((v0).xyxx)*((C_cb0[14]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xxxy,(C_cb0[1]).xxxy,(C_cb0[1]).zzzw);r0.zw=nativeValue1.zw;
vec4 nativeValue2=texture(C_t4_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue2.zw;
vec4 nativeValue3=((r0).zzzw)+(-((C_cb0[3]).xxxy));r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).zwzz,(C_cb0[2]).xxxx,(r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).xyxx,(C_cb0[4]).xyxx,(C_cb0[4]).zwzz);r0.xy=nativeValue5.xy;
vec4 nativeValue6=((r0).xxxy)+(-((C_cb0[6]).xxxy));r0.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r1.x=nativeValue7.x;
vec4 nativeValue8=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue8.x;
vec4 nativeValue9=((r1).xxxx)*((C_cb0[5]).xxxx);r1.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).zwzz,(r1).xxxx,(r0).xyxx);r0.xy=nativeValue10.xy;
vec4 nativeValue11=fma((r0).xxxy,(C_cb0[16]).xxxy,(C_cb0[16]).zzzw);r0.zw=nativeValue11.zw;
vec4 nativeValue12=texture(C_t5_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue12.z;
vec4 nativeValue13=log2((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue14.z;
vec4 nativeValue15=exp2((r0).zzzz);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).xyxx,(C_cb0[18]).xyxx,(C_cb0[18]).zwzz);r1.xy=nativeValue17.xy;
vec4 nativeValue18=texture(C_t6_s1,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r1).xyzx,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceSat(((r0).zzzz)*((r1).xyzx));r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r1).xyzx)*((C_cb0[15]).xyzx);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r1).xyzx)*((C_cb0[30]).xxxx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r0).xxxy,(C_cb0[20]).xxxy,(C_cb0[20]).zzzw);r0.zw=nativeValue23.zw;
vec4 nativeValue24=((r0).xyxx)+(-((C_cb0[26]).xyxx));r0.xy=nativeValue24.xy;
vec4 nativeValue25=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue25.x;
vec4 nativeValue26=sqrt((r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=sourceSat(fma((r0).xxxx,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.x=nativeValue27.x;
vec4 nativeValue28=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue28.x;
vec4 nativeValue29=fma((C_cb0[29]).xxxx,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue29.x;
vec4 nativeValue30=((r0).zzwz)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue30.yz;
vec4 nativeValue31=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue31.y;
vec4 nativeValue32=sqrt((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).yyyy)+(-((C_cb0[21]).xxxx));r0.y=nativeValue33.y;
vec4 nativeValue34=sourceSat(((r0).yyyy)*((C_cb0[24]).xxxx));r0.y=nativeValue34.y;
vec4 nativeValue35=fma((r0).yyyy,(C_cb0[25]).xxxx,(C_cb0[22]).xxxx);r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)*((C_cb0[32]).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).xxxx)*((C_cb0[31]).xxxx);r0.y=nativeValue38.y;
vec4 nativeValue39=sourceSat(fma(-((r0).xxxx),(C_cb0[31]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));o0.w=nativeValue39.w;
vec4 nativeValue40=((r0).yyyy)*((r1).xyzx);r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue42.xyz;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
