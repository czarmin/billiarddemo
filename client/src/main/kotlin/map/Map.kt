package map

import GameObject
import Material
import Mesh
import OrthoCamera
import Program
import Scene
import Shader
import Texture2D
import TexturedQuadGeometry
import WebGL2RenderingContext
import entities.Entity
import org.khronos.webgl.Float32Array
import org.khronos.webgl.WebGLRenderingContext as GL
import utils.GameMath
import utils.TileMap
import vision.gears.webglmath.Mat4
import vision.gears.webglmath.UniformProvider
import vision.gears.webglmath.Vec2
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.atan2
import kotlin.math.floor

class Map(val tileMap: TileMap, val gl: WebGL2RenderingContext) {

    val tileMapTex = Texture2D(gl, tileMap.path)
    val width = 24
    val height = 24

    val background = intArrayOf(
        0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,
        0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,2,1,0,
        0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,0,
        0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,
    ).map { it.toFloat() }

    val foreground = intArrayOf(
        3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,4,4,4,4,4,4,4,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,4,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,4,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,4,0,0,0,0,0,3,
        3,0,0,0,0,0,4,4,0,0,0,0,0,0,0,0,0,4,0,0,0,0,0,3,
        3,0,0,0,0,0,4,4,0,0,0,0,0,0,0,0,0,4,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,4,4,4,4,4,4,4,4,4,4,4,4,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,3,
        3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,3,
    ).map { it.toFloat() }

    val fsMap = Shader(gl, GL.FRAGMENT_SHADER, "map-fs.glsl")
    val vsMap = Shader(gl, GL.VERTEX_SHADER, "map-vs.glsl")
    val mapProgram = Program(gl, vsMap, fsMap)

    val quadGeometry = TexturedQuadGeometry(gl)
    val mat = Material(mapProgram).apply {
        this["tileMap"]?.set(tileMapTex)
        this["tileSize"]?.set(tileMap.tileSize.toFloat())
        this["tileMapSize"]?.set(tileMap.size.toFloat())
        this["mapWidth"]?.set(width.toFloat())
        this["mapHeight"]?.set(height.toFloat())
    }

    val mesh = Mesh(mat, quadGeometry)
    val gameObject = GameObject(mesh)

    init {
        gameObject.scale.set(width.toFloat(), height.toFloat(), 1f)
        gameObject.update()
    }

    fun directedCollision(entityPos: Vec2, entitySize: Vec2): Vec2 {
        val tileSize = Vec2(2f, 2f)    // each tile is 2x2 world units

        foreground.forEachIndexed { ind, el ->
            if (el.toInt() != 0) {
                val tileX = ind % width
                val tileY = floor(ind.toFloat() / width).toInt()

                // Convert to world-space coordinates:
                val tilePos = Vec2(
                    -width.toFloat() + tileX.toFloat() * 2f,    // X: from -24 → +24
                    height.toFloat() - tileY.toFloat() * 2f - 2f     // Y: from +24 → -24
                ) + tileSize/2f

                val dir = GameMath.directedCollide(entityPos, entitySize, tilePos, tileSize)
                if(dir.length() != 0f) {
                    return dir
                }

            }
        }

        return Vec2(0f, 0f)
    }

    fun draw(vararg uniformProviders: UniformProvider) {
        val worldLoc = gl.getUniformLocation(mapProgram.glProgram, "world")

        // Draw Background Layer
        gl.uniform1fv(worldLoc, Float32Array(background.toTypedArray()))
        gameObject.draw(*uniformProviders)

        // Draw Foreground Layer
        gl.uniform1fv(worldLoc, Float32Array(foreground.toTypedArray()))
        gameObject.draw(*uniformProviders)
    }
}
