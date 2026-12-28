#version 430
uniform vec4 C_cb0[74];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[8];
uniform sampler2D C_t7_s1;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t6_s1;
uniform sampler2D C_t5_s1;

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
vec4 nativeValue2=((r0).xxxy)+(-((C_cb0[23]).xxxy));r0.zw=nativeValue2.zw;
vec4 nativeValue3=(-(abs((r0).wwww)))+(abs((r0).zzzz));r1.x=nativeValue3.x;
vec4 nativeValue4=(abs((r0).wwww))+(abs((r0).zzzz));r1.y=nativeValue4.y;
vec4 nativeValue5=((r1).xxxx)/((r1).yyyy);r1.x=nativeValue5.x;
vec4 nativeValue6=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue6.x;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).zzwz))*0xffffffffu);r1.yz=nativeValue7.yz;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan((r0).zwzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue8.xy;
vec4 nativeValue9=vec4(dot((abs((r0).zwzz)).xy,(abs((r0).zwzz)).xy));r0.z=nativeValue9.z;
vec4 nativeValue10=log2((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((C_cb0[22]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=exp2((r0).zzzz);r3.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).yyyz)))+(floatBitsToUint((r2).xxxy)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzw))));r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma((r1).xxxx,(r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)*((r0).zzzz);r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=fract((r0).zzzz);r3.y=nativeValue18.y;
vec4 nativeValue19=fma((r3).yyyx,(C_cb0[24]).xxxy,(C_cb0[24]).zzzw);r0.zw=nativeValue19.zw;
vec4 nativeValue20=fma((r3).xyxx,(C_cb0[25]).xyxx,(C_cb0[25]).zwzz);r1.xy=nativeValue20.xy;
vec4 nativeValue21=texture(C_t7_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue21.x;
vec4 nativeValue22=texture(C_t7_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue22.z;
vec4 nativeValue23=(-((r1).xxxx))+((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat(fma(abs((r0).zzzz),(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)*((C_cb0[27]).xxxx);r0.z=nativeValue25.z;
vec4 nativeValue26=(-((C_cb0[29]).wwww))+((C_cb0[30]).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).xyxx,(C_cb0[28]).xyxx,(C_cb0[28]).zwzz);r1.xy=nativeValue27.xy;
vec4 nativeValue28=((r1).xyxx)+(-((C_cb0[35]).xyxx));r1.xy=nativeValue28.xy;
vec4 nativeValue29=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r1.x=nativeValue29.x;
vec4 nativeValue30=sqrt((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(fma((r1).xxxx,(C_cb0[37]).xxxx,(C_cb0[37]).yyyy));r1.x=nativeValue31.x;
vec4 nativeValue32=fma((r1).xxxx,(r0).wwww,(C_cb0[29]).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((r0).zzzz);r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).xyxx)+(-((C_cb0[12]).xyxx));r1.xy=nativeValue34.xy;
vec4 nativeValue35=(-(abs((r1).yyyy)))+(abs((r1).xxxx));r0.w=nativeValue35.w;
vec4 nativeValue36=(abs((r1).yyyy))+(abs((r1).xxxx));r1.z=nativeValue36.z;
vec4 nativeValue37=((r0).wwww)/((r1).zzzz);r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue38.w;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xxxy))*0xffffffffu);r1.zw=nativeValue39.zw;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan((r1).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue40.xy;
vec4 nativeValue41=vec4(dot((abs((r1).xyxx)).xy,(abs((r1).xyxx)).xy));r1.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).zzzw)))+(floatBitsToUint((r2).xxxy)));r1.zw=nativeValue42.zw;
vec4 nativeValue43=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).zzzw))));r1.zw=nativeValue43.zw;
vec4 nativeValue44=fma((r0).wwww,(r1).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)*((r1).zzzz);r0.w=nativeValue45.w;
vec4 nativeValue46=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue46.w;
vec4 nativeValue47=fract((r0).wwww);r1.x=nativeValue47.x;
vec4 nativeValue48=fma((r1).xyxx,(C_cb0[13]).xyxx,(C_cb0[13]).zwzz);r1.xy=nativeValue48.xy;
vec4 nativeValue49=texture(C_t4_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue49.xy;
vec4 nativeValue50=((r0).xxxy)+(-((C_cb0[11]).xxxy));r1.zw=nativeValue50.zw;
vec4 nativeValue51=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r0.w=nativeValue51.w;
vec4 nativeValue52=((r0).wwww)*((r0).wwww);r0.w=nativeValue52.w;
vec4 nativeValue53=((r0).wwww)*((C_cb0[10]).xxxx);r0.w=nativeValue53.w;
vec4 nativeValue54=fma((r1).zzzw,(r0).wwww,(r0).xxxy);r1.zw=nativeValue54.zw;
vec4 nativeValue55=fma((r1).xyxx,(C_cb0[14]).xyxx,(r1).zwzz);r1.xy=nativeValue55.xy;
vec4 nativeValue56=((r1).xyxx)+((C_cb0[14]).zwzz);r1.xy=nativeValue56.xy;
vec4 nativeValue57=vec4(dot(((C_cb0[19]).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue57.w;
vec4 nativeValue58=((r0).wwww)+((C_cb0[19]).zzzz);r2.x=nativeValue58.x;
vec4 nativeValue59=vec4(dot(((C_cb0[20]).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).wwww)+((C_cb0[20]).zzzz);r2.y=nativeValue60.y;
vec4 nativeValue61=texture(C_t6_s1,((r2).xyxx).xy).yzwx;r0.w=nativeValue61.w;
vec4 nativeValue62=log2((r0).wwww);r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue63.w;
vec4 nativeValue64=exp2((r0).wwww);r0.w=nativeValue64.w;
vec4 nativeValue65=fma((C_cb0[21]).yyyy,(r0).wwww,(C_cb0[21]).xxxx);r2.w=nativeValue65.w;
vec4 nativeValue66=vec4(dot(((C_cb0[16]).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue66.w;
vec4 nativeValue67=vec4(dot(((C_cb0[17]).xyxx).xy,((r1).xyxx).xy));r1.x=nativeValue67.x;
vec4 nativeValue68=((r1).xxxx)+((C_cb0[17]).zzzz);r1.y=nativeValue68.y;
vec4 nativeValue69=((r0).wwww)+((C_cb0[16]).zzzz);r1.x=nativeValue69.x;
vec4 nativeValue70=texture(C_t5_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue70.w;
vec4 nativeValue71=sourceSat(fma((r0).wwww,(C_cb0[18]).xxxx,(C_cb0[18]).yyyy));r0.w=nativeValue71.w;
vec4 nativeValue72=((r0).wwww)*((C_cb0[15]).xyzx);r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r0).zzzz,(C_cb0[38]).xxxx,(r2).xyzw);r1.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r1).xyzw,(C_cb0[39]).xxxx,(r2).xyzw);r1.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=sourceSat(((r1).xyzx)*((C_cb0[51]).xyzx));r1.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r1).xyzx)*((C_cb0[71]).xxxx);r1.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((C_cb0[6]).xyzx).xyz,((C_cb0[6]).xyzx).xyz));r0.z=nativeValue77.z;
vec4 nativeValue78=inversesqrt((r0).zzzz);r0.z=nativeValue78.z;
vec4 nativeValue79=((r0).zzzz)*((C_cb0[6]).xyzx);r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((C_cb0[67]).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue80.z;
vec4 nativeValue81=sourceSat(-((r0).zzzz));r0.z=nativeValue81.z;
vec4 nativeValue82=fma((r0).zzzz,(C_cb0[70]).xyzx,(C_cb0[66]).xyzx);r3.xyz=nativeValue82.xyz;
vec4 nativeValue83=sourceSat(vec4(dot(((C_cb0[55]).xyzx).xyz,((r2).xyzx).xyz)));r0.z=nativeValue83.z;
vec4 nativeValue84=fma((r0).zzzz,(C_cb0[58]).xyzx,(C_cb0[54]).xyzx);r4.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r3).xyzx)+((r4).xyzx);r3.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r0).yyyy)*((C_cb0[3]).xyzw);r4.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((C_cb0[2]).xyzw,(r0).xxxx,(r4).xyzw);r4.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r0).xyxx,(C_cb0[40]).xyxx,(C_cb0[40]).zwzz);r0.xy=nativeValue88.xy;
vec4 nativeValue89=((r0).xyxx)+(-((C_cb0[47]).xyxx));r0.xy=nativeValue89.xy;
vec4 nativeValue90=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue90.x;
vec4 nativeValue91=sqrt((r0).xxxx);r0.x=nativeValue91.x;
vec4 nativeValue92=sourceSat(fma((r0).xxxx,(C_cb0[49]).xxxx,(C_cb0[49]).yyyy));r0.x=nativeValue92.x;
vec4 nativeValue93=fma((C_cb0[4]).xyzw,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)),(r4).xyzw);r4.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r4).xyzw)+((C_cb0[5]).xyzw);r4.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r4).xxyz)/((r4).wwww);r0.yzw=nativeValue95.yzw;
vec4 nativeValue96=(-((r0).yyzw))+((C_cb12[7]).xxyz);r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r2.w=nativeValue97.w;
vec4 nativeValue98=inversesqrt((r2).wwww);r2.w=nativeValue98.w;
vec4 nativeValue99=fma((r0).yyzw,(r2).wwww,(C_cb0[61]).xxyz);r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r2.w=nativeValue100.w;
vec4 nativeValue101=inversesqrt((r2).wwww);r2.w=nativeValue101.w;
vec4 nativeValue102=((r0).yyzw)*((r2).wwww);r0.yzw=nativeValue102.yzw;
vec4 nativeValue103=sourceSat(vec4(dot(((r0).yzwy).xyz,((r2).xyzx).xyz)));r0.y=nativeValue103.y;
vec4 nativeValue104=log2((r0).yyyy);r0.y=nativeValue104.y;
vec4 nativeValue105=((r0).yyyy)*((C_cb0[60]).xxxx);r0.y=nativeValue105.y;
vec4 nativeValue106=exp2((r0).yyyy);r0.y=nativeValue106.y;
vec4 nativeValue107=((r0).yyyy)*((C_cb0[64]).xxyz);r0.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r1).xxyz,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue108.yzw;
vec4 nativeValue109=(-((C_cb0[41]).wwww))+((C_cb0[42]).wwww);r1.x=nativeValue109.x;
vec4 nativeValue110=fma((r0).xxxx,(r1).xxxx,(C_cb0[41]).wwww);r0.x=nativeValue110.x;
vec4 nativeValue111=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue111.x;
vec4 nativeValue112=log2((r0).xxxx);r0.x=nativeValue112.x;
vec4 nativeValue113=((r0).xxxx)*((C_cb0[50]).xxxx);r0.x=nativeValue113.x;
vec4 nativeValue114=exp2((r0).xxxx);r0.x=nativeValue114.x;
vec4 nativeValue115=((r0).xxxx)*((r1).wwww);r0.x=nativeValue115.x;
vec4 nativeValue116=sourceSat(((r0).xxxx)*((C_cb0[52]).xxxx));r0.x=nativeValue116.x;
vec4 nativeValue117=((r0).xxxx)*((C_cb0[73]).xxxx);r0.x=nativeValue117.x;
vec4 nativeValue118=((r0).xxxx)*((C_cb0[72]).xxxx);r1.x=nativeValue118.x;
vec4 nativeValue119=sourceSat(fma(-((r0).xxxx),(C_cb0[72]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));o0.w=nativeValue119.w;
vec4 nativeValue120=((r0).yzwy)*((r1).xxxx);r0.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r0).xyzx)*((C_cb13[1]).xxxx);o0.xyz=nativeValue121.xyz;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
