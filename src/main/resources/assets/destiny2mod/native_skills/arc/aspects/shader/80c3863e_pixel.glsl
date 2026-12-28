#version 430
uniform vec4 C_cb0[64];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[14];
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
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)*((C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xyxx,(C_cb0[1]).xyxx,(C_cb0[1]).zwzz);r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xxxy)+(-((C_cb0[12]).xxxy));r0.zw=nativeValue2.zw;
vec4 nativeValue3=(-(abs((r0).wwww)))+(abs((r0).zzzz));r1.x=nativeValue3.x;
vec4 nativeValue4=(abs((r0).wwww))+(abs((r0).zzzz));r1.y=nativeValue4.y;
vec4 nativeValue5=((r1).xxxx)/((r1).yyyy);r1.x=nativeValue5.x;
vec4 nativeValue6=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue6.x;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).zzwz))*0xffffffffu);r1.yz=nativeValue7.yz;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan((r0).zwzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue8.xy;
vec4 nativeValue9=vec4(dot((abs((r0).zwzz)).xy,(abs((r0).zwzz)).xy));r3.y=nativeValue9.y;
vec4 nativeValue10=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).yyyz)))+(floatBitsToUint((r2).xxxy)));r0.zw=nativeValue10.zw;
vec4 nativeValue11=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzw))));r0.zw=nativeValue11.zw;
vec4 nativeValue12=fma((r1).xxxx,(r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=fract((r0).zzzz);r3.x=nativeValue15.x;
vec4 nativeValue16=fma((r3).xxxy,(C_cb0[13]).xxxy,(C_cb0[13]).zzzw);r0.zw=nativeValue16.zw;
vec4 nativeValue17=texture(C_t4_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue17.zw;
vec4 nativeValue18=((r0).xyxx)+(-((C_cb0[11]).xyxx));r1.xy=nativeValue18.xy;
vec4 nativeValue19=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r1.z=nativeValue19.z;
vec4 nativeValue20=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue20.z;
vec4 nativeValue21=((r1).zzzz)*((C_cb0[10]).xxxx);r1.z=nativeValue21.z;
vec4 nativeValue22=fma((r1).xyxx,(r1).zzzz,(r0).xyxx);r1.xy=nativeValue22.xy;
vec4 nativeValue23=fma((r0).zzzw,(C_cb0[14]).xxxy,(r1).xxxy);r0.zw=nativeValue23.zw;
vec4 nativeValue24=((r0).zzzw)+((C_cb0[14]).zzzw);r0.zw=nativeValue24.zw;
vec4 nativeValue25=vec4(dot(((C_cb0[16]).xyxx).xy,((r0).zwzz).xy));r1.x=nativeValue25.x;
vec4 nativeValue26=((r1).xxxx)+((C_cb0[16]).zzzz);r1.x=nativeValue26.x;
vec4 nativeValue27=vec4(dot(((C_cb0[17]).xyxx).xy,((r0).zwzz).xy));r1.z=nativeValue27.z;
vec4 nativeValue28=((r1).zzzz)+((C_cb0[17]).zzzz);r1.y=nativeValue28.y;
vec4 nativeValue29=texture(C_t5_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(((r1).xxxx)*((C_cb0[15]).xyzx));r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r1).xyzx)*((C_cb0[61]).xxxx);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((C_cb0[6]).xyzx).xyz,((C_cb0[6]).xyzx).xyz));r1.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r1).wwww);r1.w=nativeValue33.w;
vec4 nativeValue34=((r1).wwww)*((C_cb0[6]).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((C_cb0[57]).xyzx).xyz,((r2).xyzx).xyz));r1.w=nativeValue35.w;
vec4 nativeValue36=sourceSat(-((r1).wwww));r1.w=nativeValue36.w;
vec4 nativeValue37=fma((r1).wwww,(C_cb0[60]).xyzx,(C_cb0[56]).xyzx);r3.xyz=nativeValue37.xyz;
vec4 nativeValue38=sourceSat(vec4(dot(((C_cb0[45]).xyzx).xyz,((r2).xyzx).xyz)));r1.w=nativeValue38.w;
vec4 nativeValue39=fma((r1).wwww,(C_cb0[48]).xyzx,(C_cb0[44]).xyzx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r3).xyzx)+((r4).xyzx);r3.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).yyyy)*((C_cb0[3]).xyzw);r4.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma((C_cb0[2]).xyzw,(r0).xxxx,(r4).xyzw);r4.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r0).xyxx,(C_cb0[22]).xyxx,(C_cb0[22]).zwzz);r0.xy=nativeValue43.xy;
vec4 nativeValue44=((r0).xyxx)+(-((C_cb0[29]).xyxx));r0.xy=nativeValue44.xy;
vec4 nativeValue45=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue45.x;
vec4 nativeValue46=sqrt((r0).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(fma((r0).xxxx,(C_cb0[31]).xxxx,(C_cb0[31]).yyyy));r0.x=nativeValue47.x;
vec4 nativeValue48=fma((C_cb0[4]).xyzw,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)),(r4).xyzw);r4.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r4).xyzw)+((C_cb0[5]).xyzw);r4.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r4).xyzx)/((r4).wwww);r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=(-((r4).xyzx))+((C_cb12[7]).xyzx);r4.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.y=nativeValue52.y;
vec4 nativeValue53=inversesqrt((r0).yyyy);r0.y=nativeValue53.y;
vec4 nativeValue54=fma((r4).xyzx,(r0).yyyy,(C_cb0[51]).xyzx);r4.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.y=nativeValue55.y;
vec4 nativeValue56=inversesqrt((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=((r0).yyyy)*((r4).xyzx);r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=sourceSat(vec4(dot(((r4).xyzx).xyz,((r2).xyzx).xyz)));r0.y=nativeValue58.y;
vec4 nativeValue59=log2((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((C_cb0[50]).xxxx);r0.y=nativeValue60.y;
vec4 nativeValue61=exp2((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*((C_cb0[54]).xyzx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r1).xyzx,(r3).xyzx,(r2).xyzx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((C_cb0[18]).xyxx).xy,((r0).zwzz).xy));r0.y=nativeValue64.y;
vec4 nativeValue65=vec4(dot(((C_cb0[19]).xyxx).xy,((r0).zwzz).xy));r0.z=nativeValue65.z;
vec4 nativeValue66=((r0).zzzz)+((C_cb0[19]).zzzz);r2.y=nativeValue66.y;
vec4 nativeValue67=((r0).yyyy)+((C_cb0[18]).zzzz);r2.x=nativeValue67.x;
vec4 nativeValue68=texture(C_t6_s1,((r2).xyxx).xy).yxzw;r0.y=nativeValue68.y;
vec4 nativeValue69=log2((r0).yyyy);r0.y=nativeValue69.y;
vec4 nativeValue70=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue70.y;
vec4 nativeValue71=exp2((r0).yyyy);r0.y=nativeValue71.y;
vec4 nativeValue72=fma((C_cb0[20]).yyyy,(r0).yyyy,(C_cb0[20]).xxxx);r0.y=nativeValue72.y;
vec4 nativeValue73=(-((C_cb0[23]).wwww))+((C_cb0[24]).wwww);r0.z=nativeValue73.z;
vec4 nativeValue74=fma((r0).xxxx,(r0).zzzz,(C_cb0[23]).wwww);r0.x=nativeValue74.x;
vec4 nativeValue75=((r0).xxxx)+(-((C_cb0[39]).xxxx));r0.z=nativeValue75.z;
vec4 nativeValue76=sourceSat(((r0).zzzz)*((C_cb0[39]).yyyy));r0.z=nativeValue76.z;
vec4 nativeValue77=(-((C_cb0[32]).xxxx))+((C_cb0[33]).xxxx);r0.w=nativeValue77.w;
vec4 nativeValue78=fma((r0).zzzz,(r0).wwww,(C_cb0[32]).xxxx);r0.z=nativeValue78.z;
vec4 nativeValue79=uintBitsToFloat(uvec4(lessThan((r0).xxxx,(C_cb0[36]).xxxx))*0xffffffffu);r0.w=nativeValue79.w;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).wwww)));r0.z=nativeValue80.z;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan((r0).xxxx,(C_cb0[37]).xxxx))*0xffffffffu);r0.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(greaterThanEqual((r0).xxxx,(C_cb0[36]).xxxx))*0xffffffffu);r1.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r1).wwww)));r0.w=nativeValue83.w;
vec4 nativeValue84=((r0).xxxx)+(-((C_cb0[40]).xxxx));r1.w=nativeValue84.w;
vec4 nativeValue85=sourceSat(((r1).wwww)*((C_cb0[40]).yyyy));r1.w=nativeValue85.w;
vec4 nativeValue86=(-((C_cb0[33]).xxxx))+((C_cb0[34]).xxxx);r2.x=nativeValue86.x;
vec4 nativeValue87=fma((r1).wwww,(r2).xxxx,(C_cb0[33]).xxxx);r1.w=nativeValue87.w;
vec4 nativeValue88=mix((r0).zzzz,(r1).wwww,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.z=nativeValue88.z;
vec4 nativeValue89=((r0).xxxx)+(-((C_cb0[41]).xxxx));r0.w=nativeValue89.w;
vec4 nativeValue90=uintBitsToFloat(uvec4(greaterThanEqual((r0).xxxx,(C_cb0[37]).xxxx))*0xffffffffu);r0.x=nativeValue90.x;
vec4 nativeValue91=sourceSat(((r0).wwww)*((C_cb0[41]).yyyy));r0.w=nativeValue91.w;
vec4 nativeValue92=((C_cb0[32]).xxxx)+(-((C_cb0[34]).xxxx));r1.w=nativeValue92.w;
vec4 nativeValue93=fma((r0).wwww,(r1).wwww,(C_cb0[34]).xxxx);r0.w=nativeValue93.w;
vec4 nativeValue94=mix((r0).zzzz,(r0).wwww,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.x=nativeValue94.x;
vec4 nativeValue95=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue95.x;
vec4 nativeValue96=log2((r0).xxxx);r0.x=nativeValue96.x;
vec4 nativeValue97=((r0).xxxx)*((C_cb0[42]).xxxx);r0.x=nativeValue97.x;
vec4 nativeValue98=exp2((r0).xxxx);r0.x=nativeValue98.x;
vec4 nativeValue99=fma((r0).yyyy,(r0).xxxx,-((C_cb0[21]).xxxx));r0.x=nativeValue99.x;
vec4 nativeValue100=sourceSat(fma((C_cb12[13]).yyyy,(r0).xxxx,(C_cb0[21]).xxxx));r0.x=nativeValue100.x;
vec4 nativeValue101=((r0).xxxx)*((C_cb0[63]).xxxx);r0.x=nativeValue101.x;
vec4 nativeValue102=((r0).xxxx)*((C_cb0[62]).xxxx);r0.y=nativeValue102.y;
vec4 nativeValue103=sourceSat(fma(-((r0).xxxx),(C_cb0[62]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));o0.w=nativeValue103.w;
vec4 nativeValue104=((r0).yyyy)*((r1).xyzx);r0.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue105.xyz;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
