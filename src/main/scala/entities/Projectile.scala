package entities

import engine.GameEngine
import entities.Enemy
import entities.ProjectileType.{FlourBomb, Pin, Piping, Sprinkle}
import map.Tile
import scalafx.scene.image.Image
import utilities.*

import scala.collection.mutable
import scala.math.{exp, hypot, toRadians}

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

  def updateAnimation() =
    frameClock += 1
    if frameClock >= animationSpeed then
      frameClock = 0

      if !atGoal && animationFrames.nonEmpty then
        currentAnimFrame = (currentAnimFrame + 1) % animationFrames.length

  // Returns the target's location as (x, y)
  def getXY: (Double, Double) =
    target match
      case enemy: Enemy => (enemy.x, enemy.y)
      case obstacle: Tile => (obstacle.worldPos()._1, obstacle.worldPos()._2)

  def getDistanceXY: (Double, Double) =
    val (targetX, targetY) = getXY
    val distX = targetX - x
    val distY = targetY - y

    (distX, distY)

  def getDistance: Double =
   val distX = getDistanceXY._1
   val distY = getDistanceXY._2

    hypot(distX, distY)

  def applySlowing(amount: Double) =
    speed = tower.projSpeed * amount
    isSlowed = true

  def hitEnemy() = target.takeDamage(tower.damage)

  def updateProjectile() =
    val (targetX, targetY) = getXY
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

  def update(): Unit =
    updateProjectile()
    updateAnimation()

class Sprinkle(x: Double, y: Double, tower: SprinkleGun, target: Enemy, engine: GameEngine) extends Projectile(x, y, tower, target, Sprinkle, engine)

class Piping(x: Double, y: Double, tower: PipingBag, target: Enemy, engine: GameEngine) extends Projectile(x, y, tower, target, Piping, engine):
  var effectClock: Int = 0

  override def update(): Unit =
    super.update()

    if atGoal then
      target match
        case enemy: Enemy => enemy.applySlowing(tower.effectAmount, tower.effectTime)
        case _ => ()

class Pin(startX: Double, startY: Double, tower: RollingPin, target: Enemy, engine: GameEngine) extends Projectile(startX, startY, tower, target, Pin, engine):
  val (targetX, targetY) = getXY
  val angle = Math.atan2(targetY - startY, targetX - startX)
  val velocityX = Math.cos(angle) * speed
  val velocityY = Math.sin(angle) * speed

  animationFrames = Seq(pin1, pin2, pin3, pin4)

  def colliding(enemy: Enemy): Boolean =
    Math.hypot(enemy.x - x, enemy.y - y) < Config.tileSize / 2

  override def updateProjectile() =
    x += velocityX
    y += velocityY

    engine.enemies.foreach( enemy =>
      if hitEnemies.size < 6 && !hitEnemies.contains(enemy) && colliding(enemy) then
        enemy.takeDamage(tower.damage)
        hitEnemies += enemy
    )

    if x < 0 || x > Config.defaultWidth || y < 0 || y > Config.defaultHeight then
      atGoal = true


class FlourBomb(x: Double, y: Double, tower: FlourMortar, target: Enemy, engine: GameEngine) extends Projectile(x, y, tower, target, FlourBomb, engine):

  animationFrames = Seq(flourBomb1, flourBomb2, flourBomb3, flourBomb4)

  override def hitEnemy() =
    val impactX = target.x
    val impactY = target.y

    super.hitEnemy()

    val splashTargets = engine.enemies.filter( other =>
      other != target && other.isAlive && hypot(other.x - impactX, other.y - impactY) <= tower.splashRadius
    )
    splashTargets.foreach( _.takeDamage(tower.damage / 1.2) )