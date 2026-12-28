#version 430
uniform vec4 C_cb0[4];
uniform vec4 C_cb12[15];
uniform vec4 C_cb1[8];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyz=nativeValue5.xyz;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o4.xyz=nativeValue6.xyz;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.xyz=nativeValue7.xyz;
}else{
vec4 nativeValue8=fma((v0).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[1]).xxxx);r0.w=nativeValue9.w;
vec4 nativeAngle10=(r0).wwww;
vec4 nativeValue10=sin(nativeAngle10);r1.x=nativeValue10.x;
vec4 nativeValue11=cos(nativeAngle10);r2.x=nativeValue11.x;
vec4 nativeValue12=vec4(dot(((C_cb0[0]).xyzx).xyz,((C_cb0[0]).xyzx).xyz));r0.w=nativeValue12.w;
vec4 nativeValue13=inversesqrt((r0).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((C_cb0[0]).xxyz);r1.yzw=nativeValue14.yzw;
vec4 nativeValue15=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).zzxy)*(-((r1).yyzx));r2.yzw=nativeValue16.yzw;
vec4 nativeValue17=fma((r0).yzxy,-((r1).zxyz),-((r2).yzwy));r3.xyz=nativeValue17.xyz;
vec4 nativeValue18=vec4(dot(((r0).xyzx).xyz,(-((r1).xyzx)).xyz));r0.w=nativeValue18.w;
vec4 nativeValue19=-((r0).wwww);r3.w=nativeValue19.w;
vec4 nativeValue20=((r0).xyzx)*((r2).xxxx);r4.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue21.w;
vec4 nativeValue22=((r3).xyzw)+((r4).xyzw);r3.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=((r1).zzxy)*((r3).yyzx);r2.yzw=nativeValue23.yzw;
vec4 nativeValue24=fma((r1).yyzx,(r3).zzxy,-((r2).yyzw));r2.yzw=nativeValue24.yzw;
vec4 nativeValue25=fma((r2).xxxx,(r3).xxyz,(r2).yyzw);r2.yzw=nativeValue25.yzw;
vec4 nativeValue26=fma((r3).wwww,(r1).xxyz,(r2).yyzw);r2.yzw=nativeValue26.yzw;
vec4 nativeValue27=(-((r1).yzxy))*((v1).zxyz);r3.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((v1).yzxy,-((r1).zxyz),-((r3).xyzx));r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((v1).xyzx).xyz,(-((r1).xyzx)).xyz));r0.w=nativeValue29.w;
vec4 nativeValue30=-((r0).wwww);r3.w=nativeValue30.w;
vec4 nativeValue31=(v1).xyzx;r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue32.w;
vec4 nativeValue33=fma((r2).xxxx,(r4).xyzw,(r3).xyzw);r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r1).zxyz)*((r3).yzxy);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r1).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r2).xxxx,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r3).wwww,(r1).xyzx,(r3).xyzx);r3.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r3).xyzx)+(-((v1).xyzx));r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=(-((r1).yzxy))*((v2).zxyz);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((v2).yzxy,-((r1).zxyz),-((r5).xyzx));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((v2).xyzx).xyz,(-((r1).xyzx)).xyz));r0.w=nativeValue41.w;
vec4 nativeValue42=-((r0).wwww);r5.w=nativeValue42.w;
vec4 nativeValue43=(v2).xyzx;r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue44.w;
vec4 nativeValue45=fma((r2).xxxx,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r1).zxyz)*((r5).yzxy);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r1).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r2).xxxx,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r5).wwww,(r1).xyzx,(r5).xyzx);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r1).xyzx)+(-((v2).xyzx));r1.xyz=nativeValue50.xyz;
vec4 nativeValue51=(-((r0).xyzx))+((r2).yzwy);r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=sourceMax(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)),(C_cb0[2]).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r6).xyzx);r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r3).xyzx,(r6).xyzx,-((r3).xyzx));r3.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb0[2]).xyzx,(v2).xyzx,-((v2).xyzx));r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((C_cb0[2]).xyzx,(r2).yzwy,-((r2).yzwy));r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r3).xyzx)+((r4).xyzx);r3.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r1).xyzx)+((r6).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r2).xyzx)+((r5).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r0).xyzx)+((r2).xyzx);r0.xyz=nativeValue60.xyz;
vec4 nativeValue61=(-((C_cb12[7]).xyxz))+((C_cb1[3]).xyxz);r2.xyw=nativeValue61.xyw;
vec4 nativeValue62=(C_cb1[0]).xxxx;r4.x=nativeValue62.x;
vec4 nativeValue63=(C_cb1[1]).xxxx;r4.y=nativeValue63.y;
vec4 nativeValue64=(C_cb1[2]).xxxx;r4.z=nativeValue64.z;
vec4 nativeValue65=(r2).xxxx;r4.w=nativeValue65.w;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.w=nativeValue66.w;
vec4 nativeValue67=vec4(dot(((r4).xyzw).xyzw,((r0).xyzw).xyzw));r4.x=nativeValue67.x;
vec4 nativeValue68=(C_cb1[0]).yyyy;r5.x=nativeValue68.x;
vec4 nativeValue69=(C_cb1[1]).yyyy;r5.y=nativeValue69.y;
vec4 nativeValue70=(C_cb1[2]).yyyy;r5.z=nativeValue70.z;
vec4 nativeValue71=(r2).yyyy;r5.w=nativeValue71.w;
vec4 nativeValue72=vec4(dot(((r5).xyzw).xyzw,((r0).xyzw).xyzw));r4.y=nativeValue72.y;
vec4 nativeValue73=(C_cb1[0]).zzzz;r2.x=nativeValue73.x;
vec4 nativeValue74=(C_cb1[1]).zzzz;r2.y=nativeValue74.y;
vec4 nativeValue75=(C_cb1[2]).zzzz;r2.z=nativeValue75.z;
vec4 nativeValue76=vec4(dot(((r2).xyzw).xyzw,((r0).xyzw).xyzw));r4.z=nativeValue76.z;
vec4 nativeValue77=((r4).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((C_cb12[0]).xyzw,(r4).xxxx,(r0).xyzw);r0.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((C_cb12[2]).xyzw,(r4).zzzz,(r0).xyzw);r0.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r0).xyzw)+((C_cb12[14]).xyzw);o6.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r3).xyzx)+((v1).xyzx);r0.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue82.w;
vec4 nativeValue83=inversesqrt((r0).wwww);r0.w=nativeValue83.w;
vec4 nativeValue84=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r0).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb1[0]).xyxz,(r0).xxxx,(r2).xyxz);r0.xyw=nativeValue86.xyw;
vec4 nativeValue87=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r1).xyzx)+((v2).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue89.w;
vec4 nativeValue90=inversesqrt((r0).wwww);r0.w=nativeValue90.w;
vec4 nativeValue91=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r1).yyyy)*((C_cb1[1]).xyzz);r2.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((C_cb1[0]).xyzz,(r1).xxxx,(r2).xyzw);r2.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma((C_cb1[2]).xyzz,(r1).zzzz,(r2).xyzw);r1.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue95.w;
vec4 nativeValue96=inversesqrt((r0).wwww);r0.w=nativeValue96.w;
vec4 nativeValue97=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r0).wwww)*((r1).xyzw);r1.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r0).zxyz)*((r1).ywxy);r2.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r0).yzxy,(r1).wxyw,-((r2).xyzx));r2.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r2).xyzx)*((v2).wwww);o2.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=sourceSat(((r0).zzzz)*((C_cb1[7]).zzzz));r0.w=nativeValue103.w;
vec4 nativeValue104=sourceSat(((r0).wwww)+((C_cb1[7]).wwww));o0.w=nativeValue104.w;
vec4 nativeValue105=((r4).xyzx)+((C_cb12[7]).xyzx);r2.xyz=nativeValue105.xyz;
vec4 nativeValue106=(-((C_cb12[7]).xyzx))+((C_cb12[10]).xyzx);r3.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r2).xyzx)+((r3).xyzx);o4.xyz=nativeValue107.xyz;
vec4 nativeValue108=(r0).xyzx;o0.xyz=nativeValue108.xyz;
vec4 nativeValue109=(r1).xyzw;o1.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=(v1).xyzx;o5.xyz=nativeValue110.xyz;
}
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_NORMAL0;
in vec4 Attribute_TANGENT0;
in vec4 Attribute_TEXCOORD0;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyz=(Attribute_NORMAL0).xyz;v2.xyzw=(Attribute_TANGENT0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;Native_TEXCOORD6.xyz=o5.xyz;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
