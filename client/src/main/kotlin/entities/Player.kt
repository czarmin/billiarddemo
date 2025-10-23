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
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.floor
import org.khronos.webgl.WebGLRenderingContext as GL //# GL# we need this for the constants declared ˙HUN˙ a constansok miatt kell

class Player(val map: map.Map, gl: WebGL2RenderingContext) : Entity(gl) {

    var fsTextured = Shader(gl, GL.FRAGMENT_SHADER, "textured-fs.glsl")
    var vsTextured = Shader(gl, GL.VERTEX_SHADER, "textured-vs.glsl")
    var program = Program(gl, vsTextured, fsTextured)
    var quad = TexturedQuadGeometry(gl)
    var mat = Material(program)
    var mesh = Mesh(mat, quad)

    override val gameObject = GameObject(mesh)


    override val collidable = true
    override val width = .5f
    override val height = .5f

    override val tileMap = TileMap("media/ball.png", 4, 32)
    val texture = Texture2D(gl, tileMap.path)
    override val maxHealth = 3f
    override var health = 3f

    override val mass = .1f

    var animationTime = 0f;

    init {
        mat["colorTexture"]?.set(texture)
        mat["spriteSize"]?.set(tileMap.tileSize.toFloat());
        mat["animationTime"]?.set(0f);
        mat["animationNumber"]?.set(tileMap.size.toFloat());
    }

    override fun move(dt: Float, t: Float, keysPressed: Set<String>, mouse: Mouse) {}

    override fun update(delta: Float) {

        velocity = velocity * friction
        val nextStep = position + Vec3(velocity, 0f) / mass * delta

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

        gameObject.update();
        mat["animationTime"]?.set(floor(animationTime));
        animationTime += velocity.length() * 20f * delta;
        if(animationTime >= tileMap.size) {
            animationTime = 0f;
        }
    }

    override fun draw(vararg uniformProviders: UniformProvider) {
        gameObject.draw(*uniformProviders)
    }

    override fun die() {
    }



}