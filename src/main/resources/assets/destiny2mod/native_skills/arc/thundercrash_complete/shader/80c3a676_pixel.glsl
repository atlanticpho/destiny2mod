#version 430
uniform vec4 C_cb0[51];
uniform vec4 C_cb13[2];
uniform sampler2D C_t5_s1;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t7_s1;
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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxx)*((C_cb0[8]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((C_cb0[11]).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)+((C_cb0[11]).zzzz);r1.x=nativeValue2.x;
vec4 nativeValue3=vec4(dot(((C_cb0[12]).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+((C_cb0[12]).zzzz);r1.y=nativeValue4.y;
vec4 nativeValue5=fma((r1).xxxy,(C_cb0[13]).xxxy,(C_cb0[13]).zzzw);r0.zw=nativeValue5.zw;
vec4 nativeValue6=texture(C_t5_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue6.z;
vec4 nativeValue7=sourceSat(fma((r0).zzzz,(C_cb0[14]).xxxx,(C_cb0[14]).yyyy));r0.z=nativeValue7.z;
vec4 nativeValue8=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t4_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma((r1).xyxx,(C_cb0[10]).xyxx,(r0).xyxx);r1.xy=nativeValue10.xy;
vec4 nativeValue11=fma((r0).xyxx,(C_cb0[44]).xyxx,(C_cb0[44]).zwzz);r0.xy=nativeValue11.xy;
vec4 nativeValue12=texture(C_t7_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue12.x;
vec4 nativeValue13=fma((C_cb0[45]).yyyy,(r0).xxxx,(C_cb0[45]).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((r1).xxxy)+((C_cb0[10]).zzzw);r0.yw=nativeValue14.yw;
vec4 nativeValue15=vec4(dot(((C_cb0[15]).xyxx).xy,((r0).ywyy).xy));r1.x=nativeValue15.x;
vec4 nativeValue16=((r1).xxxx)+((C_cb0[15]).zzzz);r1.x=nativeValue16.x;
vec4 nativeValue17=vec4(dot(((C_cb0[16]).xyxx).xy,((r0).ywyy).xy));r1.z=nativeValue17.z;
vec4 nativeValue18=((r1).zzzz)+((C_cb0[16]).zzzz);r1.y=nativeValue18.y;
vec4 nativeValue19=fma((r1).xyxx,(C_cb0[17]).xyxx,(C_cb0[17]).zwzz);r1.xy=nativeValue19.xy;
vec4 nativeValue20=texture(C_t6_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue20.x;
vec4 nativeValue21=((r0).zzzz)*((r1).xxxx);r1.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(fma((r1).xxxx,(C_cb0[32]).xxxx,(C_cb0[32]).yyyy));r1.y=nativeValue22.y;
vec4 nativeValue23=sourceSat((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=fma((C_cb0[36]).xxyz,(r1).xxxx,(C_cb0[35]).xxyz);r1.xzw=nativeValue24.xzw;
vec4 nativeValue25=fma((C_cb0[34]).xyzx,(r1).yyyy,(C_cb0[33]).xyzx);r2.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r1).xzwx)+((r2).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r1).xyzx)*((C_cb0[31]).xyzx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=vec4(dot(((C_cb0[18]).xyxx).xy,((r0).ywyy).xy));r1.w=nativeValue28.w;
vec4 nativeValue29=((r1).wwww)+((C_cb0[18]).zzzz);r2.x=nativeValue29.x;
vec4 nativeValue30=vec4(dot(((C_cb0[19]).xyxx).xy,((r0).ywyy).xy));r1.w=nativeValue30.w;
vec4 nativeValue31=((r1).wwww)+((C_cb0[19]).zzzz);r2.y=nativeValue31.y;
vec4 nativeValue32=fma((r2).xyxx,(C_cb0[20]).xyxx,(C_cb0[20]).zwzz);r2.xy=nativeValue32.xy;
vec4 nativeValue33=texture(C_t6_s1,((r2).xyxx).xy).xzwy;r1.w=nativeValue33.w;
vec4 nativeValue34=((r0).zzzz)*((r1).wwww);r0.z=nativeValue34.z;
vec4 nativeValue35=sourceSat(fma((r0).zzzz,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r1.w=nativeValue35.w;
vec4 nativeValue36=sourceSat((r0).zzzz);r0.z=nativeValue36.z;
vec4 nativeValue37=fma((C_cb0[29]).xyzx,(r0).zzzz,(C_cb0[28]).xyzx);r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((C_cb0[27]).xyzx,(r1).wwww,(C_cb0[26]).xyzx);r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r2).xyzx)+((r3).xyzx);r2.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r2).xyzx,(C_cb0[30]).xyzx,(r1).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((C_cb0[21]).xyxx).xy,((r0).ywyy).xy));r0.z=nativeValue41.z;
vec4 nativeValue42=vec4(dot(((C_cb0[22]).xyxx).xy,((r0).ywyy).xy));r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).yyyy)+((C_cb0[22]).zzzz);r2.y=nativeValue43.y;
vec4 nativeValue44=((r0).zzzz)+((C_cb0[21]).zzzz);r2.x=nativeValue44.x;
vec4 nativeValue45=texture(C_t6_s1,((r2).xyxx).xy).yxzw;r0.y=nativeValue45.y;
vec4 nativeValue46=sourceSat((r0).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=fma((C_cb0[24]).xxyz,(r0).yyyy,(C_cb0[23]).xxyz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=sourceSat(((r1).xxyz)+((r0).yyzw));r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).yyzw)*((C_cb0[48]).xxxx);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=fma((v0).xyxx,(C_cb0[8]).zwzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue50.xy;
vec4 nativeValue51=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r1.x=nativeValue51.x;
vec4 nativeValue52=sqrt((r1).xxxx);r1.x=nativeValue52.x;
vec4 nativeValue53=((r1).xxxx)+(-((C_cb0[38]).xxxx));r1.x=nativeValue53.x;
vec4 nativeValue54=sourceSat(((r1).xxxx)*((C_cb0[41]).xxxx));r1.x=nativeValue54.x;
vec4 nativeValue55=fma((r1).xxxx,(C_cb0[42]).xxxx,(C_cb0[39]).xxxx);r1.x=nativeValue55.x;
vec4 nativeValue56=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=log2((r1).xxxx);r1.x=nativeValue57.x;
vec4 nativeValue58=((r1).xxxx)*((C_cb0[43]).xxxx);r1.x=nativeValue58.x;
vec4 nativeValue59=exp2((r1).xxxx);r1.x=nativeValue59.x;
vec4 nativeValue60=fma((v0).yyyy,(C_cb0[8]).wwww,(C_cb0[37]).zzzz);r1.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(fma((C_cb0[37]).yyyy,abs((r1).yyyy),(C_cb0[37]).xxxx));r1.y=nativeValue61.y;
vec4 nativeValue62=((r1).xxxx)*((r1).yyyy);r1.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=sourceMax((r0).xxxx,(C_cb0[46]).xxxx);r0.x=nativeValue64.x;
vec4 nativeValue65=sourceMin((r0).xxxx,(C_cb0[47]).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=((r0).xxxx)*((C_cb0[50]).xxxx);r0.x=nativeValue66.x;
vec4 nativeValue67=((r0).xxxx)*((C_cb0[49]).xxxx);r0.x=nativeValue67.x;
vec4 nativeValue68=((r0).xxxx)*((r0).yzwy);r0.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue71.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
