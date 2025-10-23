import entities.Bullet
import entities.Cue
import entities.Entity
import entities.Player
import org.w3c.dom.HTMLCanvasElement
import org.w3c.dom.events.Event
import org.w3c.dom.events.MouseEvent
import utils.Mouse
import utils.TileMap
import org.khronos.webgl.WebGLRenderingContext as GL //# GL# we need this for the constants declared ˙HUN˙ a constansok miatt kell
import kotlin.js.Date
import vision.gears.webglmath.UniformProvider
import vision.gears.webglmath.Vec1
import vision.gears.webglmath.Vec2
import vision.gears.webglmath.Vec3
import vision.gears.webglmath.Vec4
import vision.gears.webglmath.Mat4
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.cos

class Scene (
  val gl : WebGL2RenderingContext)  : UniformProvider("scene") {

    val worldMap = map.Map(TileMap("media/tiles.png", 3, 8), gl)
    val player = Player(worldMap,gl)
    val cue = Cue(player,gl)

  val gameObjects = ArrayList<GameObject>()
  val entities = ArrayList<Entity>()


    var mouse = Mouse(0f,0f,-1,down = false, up = false)

    var cooldown = 0f


  init {
      entities.add(player)
      entities.add(cue)
  }

  val camera = OrthoCamera().apply{
    position.set(0f, 0f)
    windowSize.set(20f, 20f)
    updateViewProjMatrix()
  }

  fun resize(canvas : HTMLCanvasElement) {
    gl.viewport(0, 0, canvas.width, canvas.height)//#viewport# tell the rasterizer which part of the canvas to draw to ˙HUN˙ a raszterizáló ide rajzoljon
    camera.setAspectRatio(canvas.width.toFloat()/canvas.height)
  }

  val timeAtFirstFrame = Date().getTime()
  var timeAtLastFrame =  timeAtFirstFrame

  init{
    gl.enable(GL.BLEND)
    gl.blendFunc(
      GL.SRC_ALPHA,
      GL.ONE_MINUS_SRC_ALPHA)
    addComponentsAndGatherUniforms(*Program.all)
  }

    var pos = 0f

  @Suppress("UNUSED_PARAMETER")
  fun update(keysPressed : Set<String>) {
    val timeAtThisFrame = Date().getTime()
    val dt = (timeAtThisFrame - timeAtLastFrame).toFloat() / 1000.0f
    val t = (timeAtThisFrame - timeAtFirstFrame).toFloat() / 1000.0f
    timeAtLastFrame = timeAtThisFrame

    gl.clearColor(0.3f, 0.0f, 0.3f, 1.0f)//## red, green, blue, alpha in [0, 1]
    gl.clearDepth(1.0f)//## will be useful in 3D ˙HUN˙ 3D-ben lesz hasznos
    gl.clear(GL.COLOR_BUFFER_BIT or GL.DEPTH_BUFFER_BIT)//#or# bitwise OR of flags

      if(keysPressed.contains(" ") && cooldown < 0.0001f) {
            cooldown = 1f
          val bullet = Bullet(worldMap, gl);
          val pihalf = PI.toFloat() / 2f
          bullet.velocity.set( Vec2(cos(player.gameObject.roll + pihalf), sin(player.gameObject.roll + pihalf))* 10f )
          bullet.gameObject.position.set(player.position)
          entities.add(bullet)

      } else
          cooldown -= dt

      if(pos > 1f) {
          pos = 0f
      }
      pos += dt

    gameObjects.forEach{ it.move(dt, t, keysPressed, gameObjects) }
      entities.forEach{ it.move(dt, t, keysPressed, mouse) }

    gameObjects.forEach{ it.update() }
      entities.forEach{ it.update(dt) }

      entities.forEach { ent ->

          entities.forEach{ ent2 ->
              ent.collide(ent2)
          }

      }
      camera.position.set(player.position)
      camera.updateViewProjMatrix()

     worldMap.draw(this, camera)

    gameObjects.forEach{ it.draw(this, camera) }
      entities.forEach{ it.draw(this, camera) }
  }
}
