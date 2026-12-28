#version 430
uniform vec4 C_cb0[35];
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
vec4 nativeValue11=fma((r0).yyyx,(C_cb0[19]).yyyx,(C_cb0[19]).wwwz);r0.zw=nativeValue11.zw;
vec4 nativeValue12=roundEven((r0).zwzz);r1.xy=nativeValue12.xy;
vec4 nativeValue13=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue13.zw;
vec4 nativeValue14=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue14.xy;
vec4 nativeValue15=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue15.zw;
vec4 nativeValue16=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue16.xy;
vec4 nativeValue17=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue17.zw;
vec4 nativeValue18=fma((C_cb0[20]).yyyx,(r0).zzzw,(r0).xxxy);r0.zw=nativeValue18.zw;
vec4 nativeValue19=fma((r0).zzzw,(C_cb0[21]).xxxy,(C_cb0[21]).zzzw);r0.zw=nativeValue19.zw;
vec4 nativeValue20=texture(C_t5_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue20.z;
vec4 nativeValue21=log2((r0).zzzz);r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue22.z;
vec4 nativeValue23=exp2((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r0).zzzz,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).yxyy,(C_cb0[23]).yxyy,(C_cb0[23]).wzww);r1.xy=nativeValue25.xy;
vec4 nativeValue26=roundEven((r1).xxxy);r1.zw=nativeValue26.zw;
vec4 nativeValue27=(-((r1).zwzz))+((r1).xyxx);r1.xy=nativeValue27.xy;
vec4 nativeValue28=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r1.zw=nativeValue28.zw;
vec4 nativeValue29=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue29.xy;
vec4 nativeValue30=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r1.zw=nativeValue30.zw;
vec4 nativeValue31=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue31.xy;
vec4 nativeValue32=fma((C_cb0[24]).yxyy,(r1).xyxx,(r0).xyxx);r1.xy=nativeValue32.xy;
vec4 nativeValue33=fma((r1).xyxx,(C_cb0[25]).xyxx,(C_cb0[25]).zwzz);r1.xy=nativeValue33.xy;
vec4 nativeValue34=texture(C_t6_s1,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r0).zzzz)*((r1).xyzx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r0).yyyy)+((C_cb0[15]).zzzz);r0.z=nativeValue36.z;
vec4 nativeValue37=fma((r0).xyxx,(C_cb0[26]).xyxx,(C_cb0[26]).zwzz);r0.xy=nativeValue37.xy;
vec4 nativeValue38=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue38.xy;
vec4 nativeValue39=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue39.x;
vec4 nativeValue40=sqrt((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)+(-((C_cb0[27]).xxxx));r0.x=nativeValue41.x;
vec4 nativeValue42=sourceSat(((r0).xxxx)*((C_cb0[30]).xxxx));r0.x=nativeValue42.x;
vec4 nativeValue43=fma((r0).xxxx,(C_cb0[31]).xxxx,(C_cb0[28]).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxxx)*((C_cb0[34]).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((C_cb0[15]).yyyy,abs((r0).zzzz),(C_cb0[15]).xxxx));r0.y=nativeValue45.y;
vec4 nativeValue46=log2((r0).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=((r0).yyyy)*((C_cb0[16]).xxxx);r0.y=nativeValue47.y;
vec4 nativeValue48=exp2((r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=fma((C_cb0[17]).yyyy,(r0).yyyy,(C_cb0[17]).xxxx);r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)+((C_cb0[18]).xxyz);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r1).xxyz)*((r0).yyzw);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).yyzw)*((C_cb0[32]).xxxx);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r0).xxxx)*((C_cb0[33]).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=sourceSat(fma(-((r0).xxxx),(C_cb0[33]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));o0.w=nativeValue54.w;
vec4 nativeValue55=((r0).yzwy)*((r1).xxxx);r0.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue57.xyz;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
