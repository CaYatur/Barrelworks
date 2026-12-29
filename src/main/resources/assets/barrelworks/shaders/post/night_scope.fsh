#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(location = 0) out vec4 fragColor;

// Gece dürbünü: karanlık açılır, her şey yeşile döner, ince satırlar görünür.
void main() {
    vec3 color = texture(InSampler, texCoord).rgb;
    float light = pow(dot(color, vec3(0.30, 0.59, 0.11)), 0.62) * 1.25 + 0.02;
    float line = 0.94 + 0.06 * step(1.0, mod(texCoord.y * InSize.y, 3.0));
    fragColor = vec4(vec3(0.14, 1.0, 0.30) * min(light, 1.15) * line, 1.0);
}
