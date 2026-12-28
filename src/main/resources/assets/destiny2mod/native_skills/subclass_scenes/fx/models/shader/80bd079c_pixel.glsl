#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[16];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t15_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v5).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s3,((v3).xyxx).xy).yzwx;r0.w=nativeValue1.w;
vec4 nativeValue2=((r0).wwww)*((C_cb0[8]).xyzw);r1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=fma((v3).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r2.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t1_s3,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=fma((v3).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r3.xy=nativeValue5.xy;
vec4 nativeValue6=texture(C_t1_s3,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=((r2).xyzw)+((r3).xyzw);r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=((r1).xyzx)*((C_cb0[14]).xxxx);r1.xyz=nativeValue9.xyz;
vec4 nativeValue10=((r1).wwww)*((r1).xyzx);r2.xyz=nativeValue10.xyz;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r0.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r0).wwww)));r0.w=nativeValue13.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue14=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[13]).xxxx))*0xffffffffu);r0.w=nativeValue14.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue15=dFdxCoarse((v3).xyxx);r2.xy=nativeValue15.xy;
vec4 nativeValue16=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r0.w=nativeValue16.w;
vec4 nativeValue17=sqrt((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=dFdyCoarse((v3).xyxx);r2.xy=nativeValue18.xy;
vec4 nativeValue19=vec4(dot(((r2).xyxx).xy,((r2).xyxx).xy));r2.x=nativeValue19.x;
vec4 nativeValue20=sqrt((r2).xxxx);r2.x=nativeValue20.x;
vec4 nativeValue21=sourceMax((r0).wwww,(r2).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=log2((r0).wwww);r0.w=nativeValue23.w;
vec4 nativeValue24=floor((r0).wwww);r2.x=nativeValue24.x;
vec4 nativeValue25=exp2((r2).xxxx);r2.x=nativeValue25.x;
vec4 nativeValue26=ceil((r0).wwww);r2.y=nativeValue26.y;
vec4 nativeValue27=exp2((r2).yyyy);r2.y=nativeValue27.y;
vec4 nativeValue28=((r2).xxxx)*((v3).xxyx);r2.xz=nativeValue28.xz;
vec4 nativeValue29=floor((r2).xxzx);r2.xz=nativeValue29.xz;
vec4 nativeValue30=vec4(dot(((r2).xzxx).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r2.w=nativeValue30.w;
vec4 nativeAngle31=(r2).wwww;
vec4 nativeValue31=sin(nativeAngle31);r2.w=nativeValue31.w;

vec4 nativeValue33=((r2).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r2.w=nativeValue33.w;
vec4 nativeValue34=fma((r2).zzzz,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).xxxx);r2.x=nativeValue34.x;
vec4 nativeAngle35=(r2).xxxx;
vec4 nativeValue35=sin(nativeAngle35);r2.x=nativeValue35.x;

vec4 nativeValue37=(abs((r2).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue37.x;
vec4 nativeValue38=((r2).xxxx)*((r2).wwww);r2.x=nativeValue38.x;
vec4 nativeValue39=((r2).yyyy)*((v3).xxyx);r2.yz=nativeValue39.yz;
vec4 nativeValue40=floor((r2).yyzy);r2.yz=nativeValue40.yz;
vec4 nativeValue41=vec4(dot(((r2).yzyy).xy,(uintBitsToFloat(uvec4(0x41880000u,0x3dcccccdu,0x00000000u,0x00000000u))).xy));r2.w=nativeValue41.w;
vec4 nativeAngle42=(r2).wwww;
vec4 nativeValue42=sin(nativeAngle42);r2.w=nativeValue42.w;

vec4 nativeValue44=((r2).wwww)*(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r2.w=nativeValue44.w;
vec4 nativeValue45=fma((r2).zzzz,uintBitsToFloat(uvec4(0x41500000u,0x41500000u,0x41500000u,0x41500000u)),(r2).yyyy);r2.y=nativeValue45.y;
vec4 nativeAngle46=(r2).yyyy;
vec4 nativeValue46=sin(nativeAngle46);r2.y=nativeValue46.y;

vec4 nativeValue48=(abs((r2).yyyy))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.y=nativeValue48.y;
vec4 nativeValue49=((r2).yyyy)*((r2).wwww);r2.y=nativeValue49.y;
vec4 nativeValue50=fract((r2).xyxx);r2.xy=nativeValue50.xy;
vec4 nativeValue51=fract((r0).wwww);r0.w=nativeValue51.w;
vec4 nativeValue52=(-((r2).xxxx))+((r2).yyyy);r2.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).wwww,(r2).yyyy,(r2).xxxx);r2.x=nativeValue53.x;
vec4 nativeValue54=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue54.y;
vec4 nativeValue55=sourceMin((r0).wwww,(r2).yyyy);r0.w=nativeValue55.w;
vec4 nativeValue56=((r0).wwww)+((r0).wwww);r2.z=nativeValue56.z;
vec4 nativeValue57=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue57.w;
vec4 nativeValue58=((r2).xxwx)*((r2).xxzx);r2.yz=nativeValue58.yz;
vec4 nativeValue59=((r2).yyyy)/((r2).zzzz);r2.y=nativeValue59.y;
vec4 nativeValue60=fma(-((r0).wwww),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r2).xxxx);r3.x=nativeValue60.x;
vec4 nativeValue61=((r3).xxxx)/((r2).wwww);r3.x=nativeValue61.x;
vec4 nativeValue62=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue62.y;
vec4 nativeValue63=((r3).yyyy)*((r3).yyyy);r3.y=nativeValue63.y;
vec4 nativeValue64=((r3).yyyy)/((r2).zzzz);r2.z=nativeValue64.z;
vec4 nativeValue65=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue65.z;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan((r2).xxxx,(r2).wwww))*0xffffffffu);r2.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r2).xxxx,(r0).wwww))*0xffffffffu);r0.w=nativeValue67.w;
vec4 nativeValue68=mix((r3).xxxx,(r2).yyyy,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.w=nativeValue68.w;
vec4 nativeValue69=mix((r2).zzzz,(r0).wwww,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.w=nativeValue69.w;
vec4 nativeValue70=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(C_cb0[12]).xxxx))*0xffffffffu);r2.x=nativeValue70.x;
vec4 nativeValue71=((C_cb0[12]).xxxx)+((C_cb0[12]).xxxx);r2.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).wwww,-((r2).yyyy),(r2).yyyy);r2.y=nativeValue72.y;
vec4 nativeValue73=fma((C_cb0[12]).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r2.z=nativeValue73.z;
vec4 nativeValue74=fma((r0).wwww,(r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue74.w;
vec4 nativeValue75=mix((r0).wwww,(r2).yyyy,notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r0.w=nativeValue75.w;
}else{
vec4 nativeValue76=(C_cb0[12]).xxxx;r0.w=nativeValue76.w;
}
vec4 nativeValue77=(-((r0).wwww))+((C_cb0[11]).xxxx);r0.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue78.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue79=((v4).xyzx)+(-((C_cb12[14]).xyzx));r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r1).wwww)*((C_cb0[15]).xxxx);r0.w=nativeValue80.w;
vec4 nativeValue81=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue82.xyz;
vec4 nativeValue83=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[7]).xxxx);r1.w=nativeValue83.w;
vec4 nativeValue84=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue84.w;
vec4 nativeValue85=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r2.x=nativeValue85.x;
vec4 nativeValue86=sqrt((r2).xxxx);r2.x=nativeValue86.x;
vec4 nativeValue87=((r2).zzzz)/((r2).xxxx);r2.y=nativeValue87.y;
vec4 nativeValue88=(-((r1).wwww))+((r2).xxxx);r1.w=nativeValue88.w;
vec4 nativeValue89=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.w=nativeValue89.w;
vec4 nativeValue90=sqrt((r1).wwww);r3.x=nativeValue90.x;
vec4 nativeValue91=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.y=nativeValue91.y;
vec4 nativeValue92=textureLod(C_t15_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r2.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue93.w;
vec4 nativeValue94=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue94.w;
vec4 nativeValue95=sqrt((r1).wwww);r0.z=nativeValue95.z;
vec4 nativeValue96=textureLod(C_t21_s1,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue96.z;
vec4 nativeValue97=textureLod(C_t20_s1,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r0.x=nativeValue97.x;
vec4 nativeValue98=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue98.x;
vec4 nativeValue99=fma((r0).zzzz,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue99.x;
vec4 nativeValue100=((r1).xyzx)*((r2).yzwy);r1.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r0).xxxx)*((r0).wwww);r0.x=nativeValue101.x;
vec4 nativeValue102=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue102.xyz;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue103.w;
return;
}

in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
