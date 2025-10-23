package entities

import GameObject
import Material
import Mesh
import Program
import Shader
import Texture2D
import TexturedQuadGeometry
import WebGL2RenderingContext
import org.khronos.webgl.WebGLRenderingContext
import utils.Mouse
import utils.TileMap
import vision.gears.webglmath.UniformProvider
import vision.gears.webglmath.Vec2
import vision.gears.webglmath.Vec3
import kotlin.math.PI
import kotlin.math.atan2
import org.khronos.webgl.WebGLRenderingContext as GL //# GL# we need this for the constants declared ˙HUN˙ a constansok miatt kell

class Bullet(val map: map.Map, gl: WebGL2RenderingContext) : Entity(gl) {

    override val collidable = true

    override val width = 1.5f
    override val height = 1.5f
    override val tileMap = TileMap("media/bullet.png", 1, 32)

    val texture = Texture2D(gl, tileMap.path)

    var fsTextured = Shader(gl, GL.FRAGMENT_SHADER, "textured-fs.glsl")
    var vsTextured = Shader(gl, GL.VERTEX_SHADER, "textured-vs.glsl")
    var program = Program(gl, vsTextured, fsTextured)
    var quad = TexturedQuadGeometry(gl)
    var mat = Material(program)
    var mesh = Mesh(mat, quad)

    override val gameObject = GameObject(mesh)

    init {

        mat["colorTexture"]?.set(texture)
        mat["spriteSize"]?.set(tileMap.tileSize.toFloat());
        mat["animationTime"]?.set(0f);
        mat["animationNumber"]?.set(tileMap.size.toFloat());

    }

    override val maxHealth = 0f
    override var health = 0f

    override val mass = .2f

    override fun move(
        dt: Float,
        t: Float,
        keysPressed: Set<String>,
        mouse: Mouse
    ) {

        velocity = velocity * friction
        val nextStep = position + Vec3(velocity, 0f) / mass * dt

        if(velocity.length() != 0f) {
            val normVel = velocity/velocity.length()

            val deg = atan2(normVel.y, normVel.x) - PI.toFloat() * .5f
            gameObject.roll = deg
        }

        val coll = map.directedCollision(nextStep.xy, Vec2(.5f, .5f) )
        if(coll.x != 0f)
            velocity.x *= -1f
        else if( coll.y != 0f)
            velocity.y *= -1f
        else
            gameObject.position.set(nextStep)
    }

    override fun update(delta: Float) {
        gameObject.update()
    }

    override fun draw(vararg uniformProviders: UniformProvider) {
        gameObject.draw(*uniformProviders)
    }

    override fun die() {
    }
}