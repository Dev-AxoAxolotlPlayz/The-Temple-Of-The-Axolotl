#version 150
#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;
uniform vec2 TotaCameraXZ;
uniform float TotaCameraY;

out float vertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;
out vec4 lightMapColor;
out float totaWater;
out vec2 totaWorldXZ;
out float totaWorldY;

void main() {
    // Celestial water is visual-only: never translate water vertices.
    vec3 p = Position + ChunkOffset;
    float alphaByte = floor(Color.a * 255.0 + 0.5);
    // The water-only marker is set on all water faces by the lightweight mixin.
    // Non-water translucent geometry must never receive Starry Seas effects.
    totaWater = (alphaByte == 251.0) ? 1.0 : 0.0;
    totaWorldXZ = p.xz + TotaCameraXZ;
    totaWorldY = p.y + TotaCameraY;

    vec3 viewPosition = (ModelViewMat * vec4(p, 1.0)).xyz;
    gl_Position = ProjMat * vec4(viewPosition, 1.0);
    vertexDistance = length(viewPosition);
    vertexColor = Color;
    texCoord0 = UV0;
    lightMapColor = texelFetch(Sampler2, UV2 / 16, 0);
}
