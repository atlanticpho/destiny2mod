#version 430
uniform vec4 C_cb0[36];
uniform vec4 C_cb12[6];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;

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
vec4 nativeValue0=((v0).xyxx)*((C_cb0[14]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xxxy,(C_cb0[1]).xxxy,(C_cb0[1]).zzzw);r0.zw=nativeValue1.zw;
vec4 nativeValue2=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue2.zw;
vec4 nativeValue3=((r0).zzzw)+(-((C_cb0[3]).xxxy));r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).zwzz,(C_cb0[2]).xxxx,(r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).xyxx,(C_cb0[4]).xyxx,(C_cb0[4]).zwzz);r0.xy=nativeValue5.xy;
vec4 nativeValue6=((r0).xxxy)+(-((C_cb0[6]).xxxy));r0.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r1.x=nativeValue7.x;
vec4 nativeValue8=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue8.x;
vec4 nativeValue9=((r1).xxxx)*((C_cb0[5]).xxxx);r1.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).zwzz,(r1).xxxx,(r0).xyxx);r0.xy=nativeValue10.xy;
vec4 nativeValue11=fma((r0).xxxy,(C_cb0[16]).xxxy,(C_cb0[16]).zzzw);r0.zw=nativeValue11.zw;
vec4 nativeValue12=texture(C_t1_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue12.z;
vec4 nativeValue13=log2((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue14.z;
vec4 nativeValue15=exp2((r0).zzzz);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).xyxx,(C_cb0[18]).xyxx,(C_cb0[18]).zwzz);r1.xy=nativeValue17.xy;
vec4 nativeValue18=texture(C_t2_s1,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r1).xyzx,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceSat(((r0).zzzz)*((r1).xyzx));r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r1).xyzx)*((C_cb0[30]).xxxx);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=vec4(dot(((r1).xyzx).xyz,((C_cb0[31]).xyzx).xyz));r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).xyxx,(C_cb0[1]).xyxx,(C_cb0[1]).zwzz);r1.xy=nativeValue23.xy;
vec4 nativeValue24=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue24.xy;
vec4 nativeValue25=((r1).xyxx)+(-((C_cb0[3]).xyxx));r1.xy=nativeValue25.xy;
vec4 nativeValue26=fma((r1).xyxx,(C_cb0[2]).xxxx,(r0).xyxx);r1.xy=nativeValue26.xy;
vec4 nativeValue27=fma((r1).xyxx,(C_cb0[4]).xyxx,(C_cb0[4]).zwzz);r1.xy=nativeValue27.xy;
vec4 nativeValue28=((r1).xxyx)+(-((C_cb0[6]).xxyx));r1.yz=nativeValue28.yz;
vec4 nativeValue29=vec4(dot(((r1).yzyy).xy,((r1).yzyy).xy));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)*((C_cb0[5]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r1).yyyy,(r0).wwww,(r1).xxxx);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((r0).zzzz);r0.z=nativeValue33.z;
vec4 nativeValue34=(C_cb0[32]).xxxx;r1.y=nativeValue34.y;
vec4 nativeValue35=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue35.x;
vec4 nativeValue36=((r0).xyxy)+((r1).yxxy);r1.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=fma((r1).xyzw,(C_cb0[1]).xyxy,(C_cb0[1]).zwzw);r2.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=texture(C_t0_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue38.xy;
vec4 nativeValue39=texture(C_t0_s1,((r2).zwzz).xy).zwxy;r2.zw=nativeValue39.zw;
vec4 nativeValue40=((r2).xyzw)+(-((C_cb0[3]).xyxy));r2.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((r2).zzzw,(C_cb0[2]).xxxx,(r1).zzzw);r2.zw=nativeValue41.zw;
vec4 nativeValue42=fma((r2).zzzw,(C_cb0[4]).xxxy,(C_cb0[4]).zzzw);r2.zw=nativeValue42.zw;
vec4 nativeValue43=fma((r2).xyxx,(C_cb0[2]).xxxx,(r1).xyxx);r2.xy=nativeValue43.xy;
vec4 nativeValue44=fma((r2).xyxx,(C_cb0[4]).xyxx,(C_cb0[4]).zwzz);r2.xy=nativeValue44.xy;
vec4 nativeValue45=((r2).xyxx)+(-((C_cb0[6]).xyxx));r3.xy=nativeValue45.xy;
vec4 nativeValue46=vec4(dot(((r3).xyxx).xy,((r3).xyxx).xy));r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*((r0).wwww);r0.w=nativeValue47.w;
vec4 nativeValue48=((r0).wwww)*((C_cb0[5]).xxxx);r0.w=nativeValue48.w;
vec4 nativeValue49=fma((r3).xxxx,(r0).wwww,(r2).xxxx);r0.w=nativeValue49.w;
vec4 nativeValue50=fma((r1).xyzw,(C_cb0[16]).xyxy,(C_cb0[16]).zwzw);r3.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((r1).xyzw,(C_cb0[18]).xyxy,(C_cb0[18]).zwzw);r1.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=texture(C_t1_s1,((r3).xyxx).xy).xyzw;r2.x=nativeValue52.x;
vec4 nativeValue53=texture(C_t1_s1,((r3).zwzz).xy).yxzw;r2.y=nativeValue53.y;
vec4 nativeValue54=log2((r2).yyyy);r2.y=nativeValue54.y;
vec4 nativeValue55=((r2).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.y=nativeValue55.y;
vec4 nativeValue56=exp2((r2).yyyy);r2.y=nativeValue56.y;
vec4 nativeValue57=fma((r2).yyyy,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy);r2.y=nativeValue57.y;
vec4 nativeValue58=log2((r2).xxxx);r2.x=nativeValue58.x;
vec4 nativeValue59=((r2).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.x=nativeValue59.x;
vec4 nativeValue60=exp2((r2).xxxx);r2.x=nativeValue60.x;
vec4 nativeValue61=fma((r2).xxxx,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy);r2.x=nativeValue61.x;
vec4 nativeValue62=texture(C_t2_s1,((r1).xyxx).xy).xyzw;r3.xyz=nativeValue62.xyz;
vec4 nativeValue63=texture(C_t2_s1,((r1).zwzz).xy).xyzw;r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r1).xyzx,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=sourceSat(((r1).xyzx)*((r2).yyyy));r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r1).xyzx)*((C_cb0[30]).xxxx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((r1).xyzx).xyz,((C_cb0[31]).xyzx).xyz));r1.x=nativeValue67.x;
vec4 nativeValue68=fma((r3).xxyz,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy);r1.yzw=nativeValue68.yzw;
vec4 nativeValue69=sourceSat(((r1).yyzw)*((r2).xxxx));r1.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r1).yyzw)*((C_cb0[30]).xxxx);r1.yzw=nativeValue70.yzw;
vec4 nativeValue71=vec4(dot(((r1).yzwy).xyz,((C_cb0[31]).xyzx).xyz));r1.y=nativeValue71.y;
vec4 nativeValue72=fma(-((r1).yyyy),(r0).wwww,(r0).zzzz);r0.w=nativeValue72.w;
vec4 nativeValue73=((r0).wwww)*((C_cb0[33]).xxxx);r3.x=nativeValue73.x;
vec4 nativeValue74=((r2).zzwz)+(-((C_cb0[6]).xxyx));r1.yz=nativeValue74.yz;
vec4 nativeValue75=vec4(dot(((r1).yzyy).xy,((r1).yzyy).xy));r0.w=nativeValue75.w;
vec4 nativeValue76=((r0).wwww)*((r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=((r0).wwww)*((C_cb0[5]).xxxx);r0.w=nativeValue77.w;
vec4 nativeValue78=fma((r1).yyyy,(r0).wwww,(r2).zzzz);r0.w=nativeValue78.w;
vec4 nativeValue79=fma(-((r1).xxxx),(r0).wwww,(r0).zzzz);r0.z=nativeValue79.z;
vec4 nativeValue80=((r0).zzzz)*((C_cb0[33]).xxxx);r3.y=nativeValue80.y;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r3.z=nativeValue81.z;
vec4 nativeValue82=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue82.z;
vec4 nativeValue83=inversesqrt((r0).zzzz);r0.z=nativeValue83.z;
vec4 nativeValue84=((r0).zzzz)*((r3).xyzx);r1.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r1).yyyy)*((C_cb0[13]).xyzx);r2.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb0[12]).xyxz,(r1).xxxx,(r2).xyxz);r1.xyw=nativeValue86.xyw;
vec4 nativeValue87=fma((C_cb0[11]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue88.z;
vec4 nativeValue89=inversesqrt((r0).zzzz);r0.z=nativeValue89.z;
vec4 nativeValue90=((r0).zzzz)*((r1).xyzx);r1.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r1).xyzx).xyz,((C_cb12[4]).xyzx).xyz));r2.x=nativeValue91.x;
vec4 nativeValue92=vec4(dot(((r1).xyzx).xyz,(-((C_cb12[5]).xyzx)).xyz));r2.y=nativeValue92.y;
vec4 nativeValue93=fma((r0).xxxy,(C_cb0[20]).xxxy,(C_cb0[20]).zzzw);r0.zw=nativeValue93.zw;
vec4 nativeValue94=((r0).xyxx)+(-((C_cb0[26]).xyxx));r0.xy=nativeValue94.xy;
vec4 nativeValue95=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue95.x;
vec4 nativeValue96=sqrt((r0).xxxx);r0.x=nativeValue96.x;
vec4 nativeValue97=sourceSat(fma((r0).xxxx,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.x=nativeValue97.x;
vec4 nativeValue98=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue98.x;
vec4 nativeValue99=fma((C_cb0[29]).xxxx,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue99.x;
vec4 nativeValue100=((r0).zzwz)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue100.yz;
vec4 nativeValue101=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue101.y;
vec4 nativeValue102=sqrt((r0).yyyy);r0.y=nativeValue102.y;
vec4 nativeValue103=((r0).yyyy)+(-((C_cb0[21]).xxxx));r0.y=nativeValue103.y;
vec4 nativeValue104=sourceSat(((r0).yyyy)*((C_cb0[24]).xxxx));r0.y=nativeValue104.y;
vec4 nativeValue105=fma((r0).yyyy,(C_cb0[25]).xxxx,(C_cb0[22]).xxxx);r0.y=nativeValue105.y;
vec4 nativeValue106=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue106.x;
vec4 nativeValue107=((r0).xxxx)*(-((r2).xyxy));r0.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=((r0).xyzw)*((C_cb0[35]).xxxx);r0.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue109.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
