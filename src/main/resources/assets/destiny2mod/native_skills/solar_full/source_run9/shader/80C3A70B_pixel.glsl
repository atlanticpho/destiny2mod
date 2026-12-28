#version 430
uniform vec4 C_cb0[33];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[14];
uniform sampler2D C_t5_s2;
uniform sampler2D C_t6_s2;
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
vec4 nativeValue1=fma((r0).xxxy,(C_cb0[14]).xxxy,(C_cb0[14]).zzzw);r0.zw=nativeValue1.zw;
vec4 nativeValue2=texture(C_t5_s2,((r0).zwzz).xy).zwxy;r0.zw=nativeValue2.zw;
vec4 nativeValue3=fma((r0).zzzw,(C_cb0[15]).xxxy,(r0).xxxy);r0.zw=nativeValue3.zw;
vec4 nativeValue4=((r0).zzzw)+((C_cb0[15]).zzzw);r0.zw=nativeValue4.zw;
vec4 nativeValue5=fma((r0).zwzz,(C_cb0[16]).xyxx,(C_cb0[16]).zwzz);r1.xy=nativeValue5.xy;
vec4 nativeValue6=fma((r0).zzzw,(C_cb0[17]).xxxy,(C_cb0[17]).zzzw);r0.zw=nativeValue6.zw;
vec4 nativeValue7=texture(C_t6_s2,((r0).zwzz).xy).yzxw;r0.z=nativeValue7.z;
vec4 nativeValue8=texture(C_t6_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue8.w;
vec4 nativeValue9=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue9.z;
vec4 nativeValue10=fma((C_cb0[18]).yyyy,abs((r0).zzzz),(C_cb0[18]).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)+((C_cb0[19]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=fma((r0).xyxx,(C_cb0[20]).xyxx,(C_cb0[20]).zwzz);r1.xy=nativeValue12.xy;
vec4 nativeValue13=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue13.xy;
vec4 nativeValue14=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue14.w;
vec4 nativeValue15=sqrt((r0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)+(-((C_cb0[21]).xxxx));r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat(((r0).wwww)*((C_cb0[24]).xxxx));r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,(C_cb0[25]).xxxx,(C_cb0[22]).xxxx);r0.w=nativeValue18.w;
vec4 nativeValue19=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue19.w;
vec4 nativeValue20=log2((r0).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=((r0).wwww)*((C_cb0[26]).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=exp2((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)*((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=texture(C_t4_s1,((r0).xyxx).xy).yzwx;r0.w=nativeValue24.w;
vec4 nativeValue25=vec4(dot(((C_cb0[11]).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue25.x;
vec4 nativeValue26=((r0).xxxx)+((C_cb0[11]).zzzz);r0.x=nativeValue26.x;
vec4 nativeValue27=((r0).xxxx)+((C_cb0[12]).zzzz);r0.x=nativeValue27.x;
vec4 nativeValue28=sourceSat(fma((C_cb0[12]).yyyy,abs((r0).xxxx),(C_cb0[12]).xxxx));r0.x=nativeValue28.x;
vec4 nativeValue29=log2((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=((r0).xxxx)*((C_cb0[13]).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=exp2((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(((r0).wwww)*((C_cb0[28]).xxxx));r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(((r0).wwww)*((C_cb0[27]).xxxx));r0.w=nativeValue33.w;
vec4 nativeValue34=(-((r0).yyyw))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)));r0.yw=nativeValue34.yw;
vec4 nativeValue35=(-((r0).wwww))+((r0).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=fma((C_cb0[29]).xxxx,(r0).yyyy,(r0).wwww);r0.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(((r0).yyyy)*((r0).zzzz));r0.y=nativeValue37.y;
vec4 nativeValue38=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)*((C_cb12[13]).yyyy);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)*((C_cb0[32]).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)*((C_cb0[31]).xxxx);r0.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(fma(-((r0).xxxx),(C_cb0[31]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));o0.w=nativeValue42.w;
vec4 nativeValue43=((C_cb0[9]).xxyz)*((C_cb12[13]).yyyy);r0.xzw=nativeValue43.xzw;
vec4 nativeValue44=((r0).xxzw)*((C_cb0[30]).xxxx);r0.xzw=nativeValue44.xzw;
vec4 nativeValue45=((r0).yyyy)*((r0).xzwx);r0.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue47.xyz;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
