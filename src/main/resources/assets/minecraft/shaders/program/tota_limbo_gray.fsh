#version 150
uniform sampler2D DiffuseSampler;
in vec2 texCoord;
out vec4 fragColor;
void main(){vec4 c=texture(DiffuseSampler,texCoord);float g=dot(c.rgb,vec3(0.299,0.587,0.114));fragColor=vec4(vec3(g),c.a);}
