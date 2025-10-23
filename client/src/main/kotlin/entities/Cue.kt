package entities

import GameObject
import Material
import Mesh
import Program
import Shader
import Texture2D
import TexturedQuadGeometry
import WebGL2RenderingContext
import utils.Mouse
import utils.TileMap
import vision.gears.webglmath.UniformProvider
import vision.gears.webglmath.Vec2
import vision.gears.webglmath.Vec3
import kotlin.coroutines.suspendCoroutine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import org.khronos.webgl.WebGLRenderingContext as GL //# GL# we need this for the constants declared ˙HUN˙ a constansok miatt kell

class Cue(val player: Player, gl: WebGL2RenderingContext) : Entity(gl) {

    var radius = 1f

    var fsTextured = Shader(gl, GL.FRAGMENT_SHADER, "textured-fs.glsl")
    var vsTextured = Shader(gl, GL.VERTEX_SHADER, "textured-vs.glsl")
    var program = Program(gl, vsTextured, fsTextured)
    var quad = TexturedQuadGeometry(gl)
    var mat = Material(program)
    var mesh = Mesh(mat, quad)

    override val collidable = false

    override val width = 1f
    override val height = 1f
    override val tileMap = TileMap("media/cue.png", 1, 64)

    val texture = Texture2D(gl, tileMap.path)

    override val gameObject = GameObject(mesh)

    override val maxHealth = 0f
    override var health = 0f
    override val mass = 0f

    val outAnimation = arrayOf(1f, 2f)
    val inAnimation = arrayOf(2f, .5f)
    var animationTime = 0f
    var currentAnimation = 0
    var charge = 0f

    init {
        mat["colorTexture"]?.set(texture)
        mat["spriteSize"]?.set(tileMap.tileSize.toFloat());
        mat["animationTime"]?.set(0f);
        mat["animationNumber"]?.set(tileMap.size.toFloat());

        gameObject.pivot.set(Vec3(0f, .9f, 0f))
    }

    override fun move(dt: Float, t: Float, keysPressed: Set<String>, mouse: Mouse) {
        val mousePos = (Vec2(mouse.x, mouse.y)).normalize()

        val deg = -atan2(mousePos.y, mousePos.x) + PI.toFloat() * .5f

        gameObject.roll = deg

        gameObject.position.set(player.position + Vec3(cos(deg + PI.toFloat() * .5f), sin(deg + PI.toFloat() * .5f), 0f) * radius)

        if(mouse.down) {
            if(animationTime > 0 && currentAnimation != 1)
                animationTime = 0f
            currentAnimation = 1
            animationTime += dt
            if(animationTime >= 1f)
                animationTime = 1f
            charge = animationTime
        }
        if(mouse.up && (currentAnimation == 1 || currentAnimation == 2)) {
            if(animationTime > 0 && currentAnimation != 2) {
                animationTime = (1-animationTime)
            }
            currentAnimation = 2
            animationTime += 10f*dt
            if(animationTime >= 1f) {
                currentAnimation = 0
                player.velocity.set(player.velocity - Vec2(cos(deg + PI.toFloat() * .5f), sin(deg + PI.toFloat() * .5f)) * charge )
                charge = 0f
            }

        }
    }

    override fun update(delta: Float) {

        if(currentAnimation == 0) {
            radius = 1f;
        } else if(currentAnimation == 1) {
            radius = outAnimation[1] * animationTime + outAnimation[0] * (1 - animationTime)
        } else {
            radius = inAnimation[1] * animationTime + inAnimation[0] * (1 - animationTime)
        }

        gameObject.update()
    }

    override fun draw(vararg uniformProviders: UniformProvider) {
        gameObject.draw(*uniformProviders)
    }

    override fun die() {
    }
}