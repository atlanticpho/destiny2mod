#version 150
// 80C0E274, specialised for its actual 80A9F497 opaque-white input,
// transparent inner colour, white outer colour and zero colour-composite mode.
// Shape: CuiStandard row6.xy, row3.x, row3.z. Other width factors are zero.
uniform vec4 Shape;
uniform float Opacity;
in vec2 uv;
out vec4 fragColor;
void main() {
    vec2 extent = vec2(1.0,Shape.y/Shape.x);
    vec2 point = (uv-0.5)*2.0*extent;
    vec2 derivative = abs(dFdx(point))+abs(dFdy(point));
    float radius = Shape.z*min(1.0,extent.y);
    vec2 edge = abs(point)-(extent+0.125*derivative-radius);
    float distance = min(0.0,max(edge.x,edge.y))+length(max(edge,vec2(0.0)))-radius;
    float inside = clamp(-distance/derivative.x,0.0,1.0);
    float border = clamp((distance+Shape.w/(Shape.x*0.5))/derivative.x,0.0,1.0);
    inside = inside*inside*(3.0-2.0*inside);
    border = border*border*(3.0-2.0*border);
    float alpha = Opacity*inside*border;
    fragColor = vec4(vec3(alpha),alpha);
}
