#version 300 es

precision highp float;

in vec4 texCoord;

uniform struct {
  sampler2D colorTexture;
  float spriteSize;
  float animationTime;
  float animationNumber;
} material;

out vec4 fragmentColor;

void main(void) {
  vec2 tex = vec2(texCoord.x * (1.0f / material.animationNumber), texCoord.y) + vec2((1.0f / material.animationNumber) * material.animationTime, 0.0f);
  fragmentColor = texture(material.colorTexture, tex);
}