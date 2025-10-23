package entities

import GameObject
import org.khronos.webgl.WebGLRenderingContext
import utils.GameMath
import utils.Mouse
import utils.TileMap
import vision.gears.webglmath.UniformProvider
import vision.gears.webglmath.Vec2
import vision.gears.webglmath.Vec3

abstract class Entity(val gl: WebGLRenderingContext) {

    abstract val width : Float
    abstract val height : Float
    abstract val tileMap: TileMap

    abstract val gameObject: GameObject
    val position : Vec3
        get() = Vec3(gameObject.position)


    abstract val maxHealth : Float
    abstract var health : Float

    // RigidBody
    abstract val mass : Float
    var velocity = Vec2()
    var acceleration = Vec2()

    var angularVelocity = 0f
    var angularAcceleration = 0f

    val friction = .99f

    abstract val collidable : Boolean

    fun damage(damage : Float) {
        health -= damage
        if(health <= 0f) {
            die();
        }
    }

    abstract fun move(
        dt : Float = 0.016666f,
        t : Float = 0.0f,
        keysPressed : Set<String> = emptySet<String>(),
        mouse: Mouse
    )
    abstract fun update(delta : Float)
    abstract fun draw(vararg uniformProviders : UniformProvider)
    abstract fun die()
    fun collide( other : Entity) {
        if(other == this) return
        if(!collidable || !other.collidable) return


        if(GameMath.intersects(
                position.xy,
                Vec2(width, height),
            other.position.xy,
            Vec2(other.width, other.height)
            )) {
        console.log(this, other)

        val combinedVelocity = velocity.length() + other.velocity.length() * .8f * .5f
        val axis = (velocity + other.velocity).normalize()
        val vNorm = velocity.clone().normalize()
        val v2Norm = other.velocity.clone().normalize()

        velocity = (axis * 2f * (vNorm.dot(axis)/axis.dot(axis)) - vNorm) * combinedVelocity
        other.velocity = (axis * 2f * (v2Norm.dot(axis)/axis.dot(axis)) - v2Norm) * combinedVelocity

        }


    }

}