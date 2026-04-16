package entities.projectiles

import engine.GameEngine
import ProjectileType.{FlourBomb, Pin, Piping, Sprinkle}
import entities.Enemy
import entities.towers.*
import utilities.*

import scalafx.scene.image.Image
import scala.collection.mutable
import scala.math.hypot

enum ProjectileType:
  case Sprinkle
  case Piping
  case Pin
  case FlourBomb

trait Projectile(var x: Double, var y: Double, val tower: Tower, target: Enemy, val projectileType: ProjectileType, val engine: GameEngine):
  var speed: Double = tower.projSpeed
  var isSlowed = false
  var atGoal = false
  
  val hitEnemies = mutable.Buffer[Enemy]()

  val rotationAngle = tower.currentAngle

  // Animation
  var animationFrames = Seq[Image]()
  var frameClock = 0
  var currentAnimFrame = 0
  val animationSpeed: Double = Config.animationSpeed

  // Updates the projectile's animation
  def updateAnimation() =
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0
      if !atGoal && animationFrames.nonEmpty then
        currentAnimFrame = (currentAnimFrame + 1) % animationFrames.length

  // Calculates the distance x and y components between the enemy and projectile
  def getDistanceXY: (Double, Double) =
    val (targetX, targetY) = (target.x, target.y)
    val distX = targetX - x
    val distY = targetY - y

    (distX, distY)

  // Calculates the distance between the projectile and target
  def getDistance: Double =
   val distX = getDistanceXY._1
   val distY = getDistanceXY._2

    hypot(distX, distY)

  // Apllies a slowing effect on the projectile
  def applySlowing(amount: Double) =
    speed = tower.projSpeed * amount
    isSlowed = true

  // Handles hitting the target
  def hitEnemy() = target.takeDamage(tower.damage)

  // Updates the projectile movement and hitting logic
  def updateProjectile() =
    val (targetX, targetY) = (target.x, target.y)
    val (distX, distY) = getDistanceXY

    if getDistance < speed then
      x = targetX
      y = targetY
      atGoal = true
      hitEnemy()
    else
      if getDistance > 0 then
        x += (distX / getDistance) * speed
        y += (distY / getDistance) * speed

  // Updates whole projectile
  def update(): Unit =
    updateProjectile()
    updateAnimation()