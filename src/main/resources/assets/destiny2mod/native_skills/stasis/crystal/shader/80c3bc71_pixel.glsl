#version 430
uniform vec4 C_cb0[47];
uniform vec4 C_cb12[6];
uniform sampler3D C_t0_s1;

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
vec4 nativeValue0=(-((C_cb0[20]).wwww))+((C_cb0[21]).wwww);r0.x=nativeValue0.x;
vec4 nativeValue1=((v0).xxyx)*((C_cb0[9]).zzwz);r0.yz=nativeValue1.yz;
vec4 nativeValue2=fma((r0).yzyy,(C_cb0[1]).xyxx,(C_cb0[1]).zwzz);r1.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r1).xxyx,(C_cb0[12]).xxyx,(C_cb0[12]).zzwz);r0.yz=nativeValue3.yz;
vec4 nativeValue4=((r0).yzyy)+(-((C_cb0[26]).xyxx));r2.xy=nativeValue4.xy;
vec4 nativeValue5=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r0.w=nativeValue5.w;
vec4 nativeValue6=sqrt((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=sourceSat(fma((r0).wwww,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.w=nativeValue7.w;
vec4 nativeValue8=fma((r0).wwww,(r0).xxxx,(C_cb0[20]).wwww);r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)*((r0).wwww);r0.w=nativeValue9.w;
vec4 nativeValue10=fma((r0).yzyy,(C_cb0[35]).xyxx,(C_cb0[35]).zwzz);r2.xy=nativeValue10.xy;
vec4 nativeValue11=fma((r0).yyzy,(C_cb0[31]).xxyx,(C_cb0[31]).zzwz);r0.yz=nativeValue11.yz;
vec4 nativeValue12=((r0).yyzy)+(-((C_cb0[32]).xxyx));r0.yz=nativeValue12.yz;
vec4 nativeValue13=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue13.y;
vec4 nativeValue14=sqrt((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(fma((r0).yyyy,(C_cb0[34]).xxxx,(C_cb0[34]).yyyy));r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyw)*((r0).yyyw);r0.yw=nativeValue17.yw;
vec4 nativeValue18=((r2).xyxx)+(-((C_cb0[36]).xyxx));r2.xy=nativeValue18.xy;
vec4 nativeValue19=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r0.z=nativeValue19.z;
vec4 nativeValue20=sqrt((r0).zzzz);r0.z=nativeValue20.z;
vec4 nativeValue21=sourceSat(fma((r0).zzzz,(C_cb0[38]).xxxx,(C_cb0[38]).yyyy));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=((r0).wwww)*((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=((r1).yyyy)+((C_cb0[10]).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=sourceSat(fma((C_cb0[10]).yyyy,abs((r0).zzzz),(C_cb0[10]).xxxx));r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).zzzz)*((C_cb0[11]).wwww);r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,(C_cb0[39]).xxxx,(r0).yyyy);r0.y=nativeValue28.y;
vec4 nativeValue29=((r1).xxxy)+(-((C_cb0[26]).xxxy));r0.zw=nativeValue29.zw;
vec4 nativeValue30=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue30.z;
vec4 nativeValue31=sqrt((r0).zzzz);r0.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(fma((r0).zzzz,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.z=nativeValue32.z;
vec4 nativeValue33=fma((r0).zzzz,(r0).xxxx,(C_cb0[20]).wwww);r0.x=nativeValue33.x;
vec4 nativeValue34=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=fma((r1).xxxy,(C_cb0[35]).xxxy,(C_cb0[35]).zzzw);r0.zw=nativeValue36.zw;
vec4 nativeValue37=((r0).zzzw)+(-((C_cb0[36]).xxxy));r0.zw=nativeValue37.zw;
vec4 nativeValue38=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue38.z;
vec4 nativeValue39=sqrt((r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(fma((r0).zzzz,(C_cb0[38]).xxxx,(C_cb0[38]).yyyy));r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue42.x;
vec4 nativeValue43=fma((r1).xxxy,(C_cb0[31]).xxxy,(C_cb0[31]).zzzw);r0.zw=nativeValue43.zw;
vec4 nativeValue44=((r0).zzzw)+(-((C_cb0[32]).xxxy));r0.zw=nativeValue44.zw;
vec4 nativeValue45=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue45.z;
vec4 nativeValue46=sqrt((r0).zzzz);r0.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(fma((r0).zzzz,(C_cb0[34]).xxxx,(C_cb0[34]).yyyy));r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue50.x;
vec4 nativeValue51=fma((r0).yyyy,(C_cb0[40]).wwww,-((r0).xxxx));r0.z=nativeValue51.z;
vec4 nativeValue52=((r0).yyyy)*((C_cb0[40]).wwww);r0.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).yyyy,(r0).zzzz,(r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=(C_cb0[13]).xxxx;r1.z=nativeValue54.z;
vec4 nativeValue55=fma((r1).xxyz,(C_cb0[41]).xxyz,(C_cb0[42]).xxyz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r0).yzwy,(C_cb0[16]).xyzx,(C_cb0[17]).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r0).yyzw,(C_cb0[18]).xxyz,(C_cb0[19]).xxyz);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=texture(C_t0_s1,((r0).yzwy).xyz).yxzw;r0.y=nativeValue58.y;
vec4 nativeValue59=texture(C_t0_s1,((r2).xyzx).xyz).yzxw;r0.z=nativeValue59.z;
vec4 nativeValue60=(-((r0).yyyy))+((r0).zzzz);r0.y=nativeValue60.y;
vec4 nativeValue61=(C_cb0[43]).xxxx;r2.y=nativeValue61.y;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.x=nativeValue62.x;
vec4 nativeValue63=((r1).xyxx)+((r2).yxyy);r3.xy=nativeValue63.xy;
vec4 nativeValue64=((r1).xyxx)+((r2).xyxx);r1.xy=nativeValue64.xy;
vec4 nativeValue65=(C_cb0[13]).xxxx;r3.z=nativeValue65.z;
vec4 nativeValue66=fma((r3).xyzx,(C_cb0[41]).xyzx,(C_cb0[42]).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r2).xyzx,(C_cb0[16]).xyzx,(C_cb0[17]).xyzx);r3.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r2).xyzx,(C_cb0[18]).xyzx,(C_cb0[19]).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=texture(C_t0_s1,((r2).xyzx).xyz).yzxw;r0.z=nativeValue69.z;
vec4 nativeValue70=texture(C_t0_s1,((r3).xyzx).xyz).yzwx;r0.w=nativeValue70.w;
vec4 nativeValue71=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue71.z;
vec4 nativeValue72=(-(abs((r0).zzzz)))+(abs((r0).yyyy));r0.z=nativeValue72.z;
vec4 nativeValue73=((r0).zzzz)*((C_cb0[44]).xxxx);r2.x=nativeValue73.x;
vec4 nativeValue74=(C_cb0[13]).xxxx;r1.z=nativeValue74.z;
vec4 nativeValue75=fma((r1).xyzx,(C_cb0[41]).xyzx,(C_cb0[42]).xyzx);r1.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r1).xyzx,(C_cb0[16]).xyzx,(C_cb0[17]).xyzx);r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r1).xyzx,(C_cb0[18]).xyzx,(C_cb0[19]).xyzx);r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=texture(C_t0_s1,((r1).xyzx).xyz).yzxw;r0.z=nativeValue78.z;
vec4 nativeValue79=texture(C_t0_s1,((r3).xyzx).xyz).yzwx;r0.w=nativeValue79.w;
vec4 nativeValue80=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue80.z;
vec4 nativeValue81=(-(abs((r0).zzzz)))+(abs((r0).yyyy));r0.y=nativeValue81.y;
vec4 nativeValue82=((r0).yyyy)*((C_cb0[44]).xxxx);r2.y=nativeValue82.y;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.z=nativeValue83.z;
vec4 nativeValue84=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue84.y;
vec4 nativeValue85=inversesqrt((r0).yyyy);r0.y=nativeValue85.y;
vec4 nativeValue86=((r0).yyyy)*((r2).xxyz);r0.yzw=nativeValue86.yzw;
vec4 nativeValue87=((r0).zzzz)*((C_cb0[8]).xyzx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((C_cb0[7]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb0[6]).xxyz,(r0).wwww,(r1).xxyz);r0.yzw=nativeValue89.yzw;
vec4 nativeValue90=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue90.x;
vec4 nativeValue91=inversesqrt((r1).xxxx);r1.x=nativeValue91.x;
vec4 nativeValue92=((r0).yyzw)*((r1).xxxx);r0.yzw=nativeValue92.yzw;
vec4 nativeValue93=vec4(dot(((r0).yzwy).xyz,((C_cb12[4]).xyzx).xyz));r1.x=nativeValue93.x;
vec4 nativeValue94=vec4(dot(((r0).yzwy).xyz,(-((C_cb12[5]).xyzx)).xyz));r1.y=nativeValue94.y;
vec4 nativeValue95=((r0).xxxx)*(-((r1).xyxy));r0.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r0).xyzw)*((C_cb0[46]).xxxx);r0.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue97.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
