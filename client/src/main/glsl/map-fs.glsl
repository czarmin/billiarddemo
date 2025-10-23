#version 300 es

precision highp float;

in vec2 texCoord;

uniform float world[578];

uniform struct {
  sampler2D tileMap;

  float tileSize;
  float tileMapSize;

  float mapWidth;
  float mapHeight;
} material;

uniform struct {

  vec2 position;
  mat4 viewProjMatrix;

} camera;

out vec4 fragmentColor;

vec4 getPixelFromTile(int tileId, vec2 coord) {
   float atlasSize = material.tileMapSize;
   float tileSizeUV = 1.0 / atlasSize;

   vec2 tileOffset = vec2(
       float(tileId % int(atlasSize)) * tileSizeUV,
       float(tileId / int(atlasSize)) * tileSizeUV
   );

   vec2 texelSize = 1.0 / vec2(atlasSize * material.tileSize, atlasSize * material.tileSize);

   vec2 newCoord = tileOffset + coord * (tileSizeUV - texelSize);
   return texture(material.tileMap, newCoord);
}

void main(void) {

  vec2 texCoordScaled = texCoord;

  vec2 worldSize = vec2(material.mapWidth, material.mapHeight) * material.tileSize;

  vec2 posInMap = texCoordScaled * vec2(material.mapWidth, material.mapHeight);
  ivec2 tileCoord = ivec2(floor(posInMap));
  vec2 coordInTile = fract(posInMap);

  if (tileCoord.x < 0 || tileCoord.x >= int(material.mapWidth) ||
      tileCoord.y < 0 || tileCoord.y >= int(material.mapHeight)) {
      fragmentColor = vec4(1,0,0,1); // outside map
      return;
  }

  int frontTile = int(world[tileCoord.y*int(material.mapWidth) + tileCoord.x]);
  fragmentColor = getPixelFromTile(frontTile, coordInTile);
}
